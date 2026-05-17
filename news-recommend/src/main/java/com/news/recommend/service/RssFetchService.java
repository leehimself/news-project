package com.news.recommend.service;

import com.news.recommend.mapper.NewsMapper;
import com.news.recommend.mapper.RssFeedMapper;
import com.news.recommend.pojo.News;
import com.news.recommend.pojo.RssFeed;
import com.news.recommend.service.impl.RecommendServiceImpl;
import com.news.recommend.service.RecommendService;
import com.rometools.rome.feed.synd.*;
import com.rometools.rome.io.SyndFeedInput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RssFetchService {

    private static final Logger logger = LoggerFactory.getLogger(RssFetchService.class);

    private static final Map<Long, List<String>> CATEGORY_KEYWORDS = Map.of(
        1L, List.of("AI","人工智能","量子","芯片","科技","技术","发明","创新","航天","太空","火箭","卫星","神舟","天宫","飞船","空间站","计算机","机器人","5G","6G","数字化","新能源","风电","光伏","核电","碳中","生物","基因","医学","医疗","手术","药物","试验","实验","研究","科学","科学家","大数据","云计算","区块链","自动驾驶","黑科技","互联网","网络安全","泄密","密码","数据"),
        2L, List.of("经济","金融","股市","楼市","房产","房地产","GDP","通胀","通缩","利率","降息","加息","货币","汇率","央行","银行","财政","税务","税收","减税","营商","消费","市场","监管","上市公司","创业板","证券","基金","债券","期货","并购","上市","退市","投资","进出口","贸易","出口","进口","关税","跨境","营收","利润","增收","票房","价格","物价","退市","退货","电商","采购","退休","社保","保险"),
        3L, List.of("体育","运动","比赛","赛事","运动员","冠军","奥运","世界杯","联赛","足球","篮球","排球","田径","游泳","乒乓球","羽毛球","网球","拳击","格斗","马拉松","冬奥","亚运","全运会","冠军赛","锦标赛","NBA","CBA","中超","英超","西甲"),
        4L, List.of("娱乐","电影","电视","综艺","音乐","明星","演员","导演","歌手","演唱会","票房","上映","首映","节目","文化","艺术","博物馆","展览","非遗","文创","文学","阅读","读书","书店","图书馆","戏曲","话剧","舞蹈","演出","电影节","纪录片","动画","动漫","游戏","旅游","景区","景点","游客","旅行","文创"),
        5L, List.of("国际","外交","总统","首相","联合国","北约","欧盟","东盟","西方","会谈","峰会","访华","出访","军事","军演","导弹","武器","航母","战舰","袭击","冲突","战争","叛军","武装","爆炸","枪击","恐怖","制裁","域外","驻外","驻日","驻韩","间谍","情报","南海","台海","中东","伊朗","以色列","巴勒斯坦","乌克兰","俄罗斯","美国","日本","韩国","英国","法国","德国","印度","巴西","非洲","拉美","欧洲","亚洲","委内瑞拉","哥伦比亚","菲律宾","泰国","印尼","厄瓜多尔","墨西哥","加拿大","澳大利亚","新西兰")
    );

    @Autowired
    private RssFeedMapper rssFeedMapper;

    @Autowired
    private NewsMapper newsMapper;

    @Autowired
    private RecommendService recommendService;

    public Map<String, Object> fetchAllActiveFeeds() {
        List<RssFeed> feeds = rssFeedMapper.findActive();
        int totalNew = 0;
        List<String> errors = new ArrayList<>();

        for (RssFeed feed : feeds) {
            try {
                int before = countNews();
                fetchSingleFeed(feed);
                int after = countNews();
                int added = after - before;
                totalNew += added;
                rssFeedMapper.updateLastFetchTime(feed.getId(), LocalDateTime.now());
            } catch (Exception e) {
                logger.error("抓取RSS源失败: {} ({})", feed.getName(), feed.getUrl(), e);
                errors.add(feed.getName() + ": " + e.getMessage());
            }
        }

        if (totalNew > 0) {
            recommendService.refreshHotNewsCache();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("feedsChecked", feeds.size());
        result.put("newArticles", totalNew);
        result.put("errors", errors);
        return result;
    }

    public Map<String, Object> fetchFeedById(Long feedId) {
        RssFeed feed = rssFeedMapper.findById(feedId);
        if (feed == null) {
            throw new RuntimeException("RSS源不存在");
        }
        int before = countNews();
        fetchSingleFeed(feed);
        int after = countNews();
        rssFeedMapper.updateLastFetchTime(feed.getId(), LocalDateTime.now());

        if (after > before) {
            recommendService.refreshHotNewsCache();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("newArticles", after - before);
        return result;
    }

    private void fetchSingleFeed(RssFeed feed) {
        logger.info("正在抓取RSS源: {} ({})", feed.getName(), feed.getUrl());
        try {
            String xmlContent = readUrlWithBomStrip(feed.getUrl());
            SyndFeedInput input = new SyndFeedInput();
            SyndFeed syndFeed = input.build(new StringReader(xmlContent));

            List<SyndEntry> entries = syndFeed.getEntries();
            int count = 0;
            for (SyndEntry entry : entries) {
                try {
                    if (insertEntry(entry, feed)) count++;
                } catch (DuplicateKeyException e) {
                    // skip duplicate
                }
            }
            logger.info("RSS源 {} 抓取完成, 新增 {} 篇 (共 {} 篇)", feed.getName(), count, entries.size());
        } catch (Exception e) {
            throw new RuntimeException("解析RSS失败: " + e.getMessage(), e);
        }
    }

    private boolean insertEntry(SyndEntry entry, RssFeed feed) {
        String title = entry.getTitle() != null ? entry.getTitle().trim() : "";
        if (title.isEmpty()) return false;

        String link = entry.getLink() != null ? entry.getLink() : "";
        String sourceUrl = link.isEmpty() ? null : link;

        News news = new News();
        news.setTitle(title.length() > 200 ? title.substring(0, 197) + "..." : title);
        news.setContent(buildHtmlContent(entry));
        news.setSummary(buildSummary(entry));
        news.setCoverImage(extractImageUrl(entry));
        news.setSourceUrl(sourceUrl);
        String content = (entry.getDescription() != null ? entry.getDescription().getValue() : "") + " " + title;
        news.setCategoryId(detectCategory(content));
        news.setAuthorId(1L);
        news.setViewCount(0);
        news.setLikeCount(0);
        news.setCommentCount(0);
        news.setCollectCount(0);
        news.setShareCount(0);
        news.setHotScore(0.0);
        news.setStatus(1);

        if (entry.getPublishedDate() != null) {
            news.setPublishTime(LocalDateTime.ofInstant(entry.getPublishedDate().toInstant(), ZoneId.systemDefault()));
        } else {
            news.setPublishTime(LocalDateTime.now());
        }

        news.setCreateTime(LocalDateTime.now());
        news.setUpdateTime(LocalDateTime.now());

        newsMapper.insert(news);
        return true;
    }

    private String buildHtmlContent(SyndEntry entry) {
        StringBuilder html = new StringBuilder();

        String body = null;
        List<SyndContent> contents = entry.getContents();
        if (contents != null && !contents.isEmpty()) {
            body = contents.get(0).getValue();
        }
        if (body == null && entry.getDescription() != null) {
            body = entry.getDescription().getValue();
        }

        if (body != null) {
            String videoGuid = extractVideoGuid(body);
            body = convertCctvVideoCodes(body);
            body = sanitizeHtml(body);
            body = body.replaceAll("<img[^>]+src=\"([^\"]+)\"[^>]*>", "<img src=\"$1\" style=\"max-width:100%;height:auto;margin:12px 0;border-radius:8px\" />");

            if (videoGuid != null) {
                String hlsUrl = fetchCctvHlsUrl(videoGuid);
                if (hlsUrl != null && !hlsUrl.isEmpty()) {
                    html.append("<div style=\"position:relative;margin:16px 0;border-radius:8px;overflow:hidden;background:#000\">");
                    html.append("<video controls playsinline preload=\"metadata\" ");
                    html.append("style=\"width:100%;aspect-ratio:16/9;display:block\" ");
                    html.append("data-hls=\"").append(hlsUrl).append("\">");
                    html.append("<source src=\"").append(hlsUrl).append("\" type=\"application/x-mpegURL\">");
                    html.append("</video>");
                    html.append("</div>");
                }
            }
            html.append(body);
        }

        if (entry.getEnclosures() != null && !entry.getEnclosures().isEmpty()) {
            for (SyndEnclosure enc : entry.getEnclosures()) {
                String url = enc.getUrl();
                String type = enc.getType() != null ? enc.getType() : "";
                if (type.startsWith("image/")) {
                    html.append("<p><img src=\"").append(url).append("\" style=\"max-width:100%;height:auto;margin:12px 0;border-radius:8px\" /></p>");
                } else if (type.startsWith("video/")) {
                    html.append("<p><video controls style=\"max-width:100%;margin:12px 0;border-radius:8px\"><source src=\"").append(url).append("\" type=\"").append(type).append("\"></video></p>");
                }
            }
        }

        return html.toString();
    }

    private String extractVideoGuid(String html) {
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("\\[!--begin:htmlVideoCode--\\]([^,\\]]+)")
            .matcher(html);
        return m.find() ? m.group(1) : null;
    }

    private String fetchCctvHlsUrl(String guid) {
        String apiUrl = "https://vdn.apps.cntv.cn/api/getHttpVideoInfo.do?pid=" + guid;
        try {
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new URL(apiUrl).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Referer", "https://news.cctv.com/");
            try (InputStream is = conn.getInputStream();
                 java.util.Scanner scanner = new java.util.Scanner(is, "UTF-8")) {
                String json = scanner.useDelimiter("\\A").next();
                int idx = json.indexOf("\"hls_url\"");
                if (idx < 0) return null;
                idx = json.indexOf("\"", idx + 10);
                if (idx < 0) return null;
                int end = json.indexOf("\"", idx + 1);
                if (end < 0) return null;
                return json.substring(idx + 1, end);
            }
        } catch (Exception e) {
            logger.warn("获取CCTV HLS URL失败: {} {}", guid, e.getMessage());
            return null;
        }
    }

    private String convertCctvVideoCodes(String html) {
        return html.replaceAll(
            "\\[!--begin:htmlVideoCode--\\][^\\]]*\\[!--end:htmlVideoCode--\\]",
            ""
        );
    }

    private String buildSummary(SyndEntry entry) {
        if (entry.getDescription() != null && entry.getDescription().getValue() != null) {
            String desc = entry.getDescription().getValue();
            desc = desc.replaceAll("\\[!--begin:htmlVideoCode--\\][^\\]]*\\[!--end:htmlVideoCode--\\]", "");
            desc = stripTags(sanitizeHtml(desc));
            if (desc.length() > 250) desc = desc.substring(0, 247) + "...";
            return desc;
        }
        return "";
    }

    private String extractImageUrl(SyndEntry entry) {
        if (entry.getDescription() != null && entry.getDescription().getValue() != null) {
            String desc = entry.getDescription().getValue();
            desc = desc.replaceAll("\\[!--begin:htmlVideoCode--\\][^\\]]*\\[!--end:htmlVideoCode--\\]", "");
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("<img[^>]+src=\"([^\"]+)\"").matcher(desc);
            if (m.find()) return m.group(1);
        }
        if (entry.getEnclosures() != null && !entry.getEnclosures().isEmpty()) {
            return entry.getEnclosures().get(0).getUrl();
        }
        return null;
    }

    private String readUrlWithBomStrip(String urlStr) throws IOException {
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; NewsBot/1.0)");
        try (InputStream is = conn.getInputStream(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) baos.write(buf, 0, n);
            byte[] bytes = baos.toByteArray();
            int start = (bytes.length >= 3 && bytes[0] == (byte) 0xEF && bytes[1] == (byte) 0xBB && bytes[2] == (byte) 0xBF) ? 3 : 0;
            return new String(bytes, start, bytes.length - start, "UTF-8");
        } finally {
            conn.disconnect();
        }
    }

    private String stripTags(String html) {
        if (html == null) return "";
        return html.replaceAll("<[^>]*>", "").replaceAll("&nbsp;", " ").replaceAll("&amp;", "&")
                .replaceAll("&lt;", "<").replaceAll("&gt;", ">").replaceAll("&quot;", "\"")
                .replaceAll("\\s+", " ").trim();
    }

    private int countNews() {
        Long count = newsMapper.count();
        return count != null ? count.intValue() : 0;
    }

    private Long detectCategory(String text) {
        Map<Long, Integer> scores = new HashMap<>();
        for (Map.Entry<Long, List<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            int score = 0;
            for (String keyword : entry.getValue()) {
                int idx = 0;
                while ((idx = text.indexOf(keyword, idx)) != -1) {
                    score++;
                    idx += keyword.length();
                }
            }
            if (score > 0) scores.put(entry.getKey(), score);
        }
        if (scores.isEmpty()) return 5L;
        return scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(5L);
    }

    public int recategorizeAllNews() {
        List<News> allNews = newsMapper.findAll();
        int updated = 0;
        for (News news : allNews) {
            String text = (news.getTitle() != null ? news.getTitle() : "") + " " +
                          (news.getSummary() != null ? news.getSummary() : "");
            Long newCategoryId = detectCategory(text);
            if (!newCategoryId.equals(news.getCategoryId())) {
                newsMapper.updateCategory(news.getId(), newCategoryId);
                updated++;
            }
        }
        if (updated > 0) {
            recommendService.refreshHotNewsCache();
        }
        return updated;
    }

    private String sanitizeHtml(String html) {
        if (html == null) return null;
        html = html.replaceAll("(?i)<script[^>]*>.*?</script>", "");
        html = html.replaceAll("(?i)<iframe[^>]*>.*?</iframe>", "");
        html = html.replaceAll("(?i)<script[^>]*/>", "");
        html = html.replaceAll("(?i)<iframe[^>]*/>", "");
        html = html.replaceAll("(?i)\\s+on\\w+\\s*=\\s*\"[^\"]*\"", "");
        html = html.replaceAll("(?i)\\s+on\\w+\\s*=\\s*'[^']*'", "");
        html = html.replaceAll("(?i)\\s+on\\w+\\s*=\\s*[^\\s>]+", "");
        return html;
    }
}
