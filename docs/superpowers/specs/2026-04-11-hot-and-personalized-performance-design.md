# 热点与个性化推荐接口性能优化设计

> 日期：2026-04-11
> 适用项目：`E:\code\news-project`
> 目标：在不改变现有接口路径与返回结构的前提下，优化 `/api/news/hot`、`/api/recommend/hot` 与 `/api/recommend/personalized/{userId}` 的读取性能，降低高并发下的响应延迟，并保留现有新闻、行为、热点分数更新链路。

## 1. 背景与基线

本次设计只针对后端热点新闻接口与个性化推荐接口的性能瓶颈，不扩展新业务能力，也不修改前端调用方式。

2026-04-10 23:53:52 的基线压测结果如下：

| 接口 | 并发 | 平均RPS | 平均延迟(ms) | P90(ms) | P99(ms) | 完成率(%) |
|---|---:|---:|---:|---:|---:|---:|
| `GET /api/news/hot?limit=10` | 100 | 1700.84 | 88.24 | 124 | 173 | 98.580 |
| `GET /api/news/hot?limit=10` | 200 | 1321.75 | 150.14 | 212 | 358 | 98.755 |
| `GET /api/recommend/personalized/3?limit=10` | 50 | 149.75 | 331.01 | 426 | 550 | 97.293 |
| `GET /api/recommend/personalized/3?limit=10` | 100 | 149.50 | 655.30 | 810 | 951 | 94.720 |
| `GET /api/recommend/personalized/3?limit=10` | 200 | 167.17 | 1133.71 | 1277 | 1469 | 90.934 |

结论很明确：

- 热点接口当前可用，但仍然存在“Redis 取 ID，随后回库补全对象”的额外数据库读取。
- 个性化推荐接口在 50 并发后延迟急剧上升，瓶颈明显比热点接口更严重。
- 当前瓶颈更像是缓存命中路径设计不合理与数据库查询链路过长，而不是纯 CPU 计算不足。

## 2. 现状问题拆解

### 2.1 热点接口当前问题

当前 `RecommendServiceImpl#getHotRecommend` 的逻辑是：

1. 从 Redis ZSet `hot:news:list` 读取热点新闻 ID
2. 命中后调用 `newsMapper.findByIds(ids)` 回库取完整新闻对象
3. 未命中时调用 `newsMapper.findHotNews(limit)`，随后执行 `refreshHotNewsCache()`

问题在于：

- 即使 Redis 命中，也仍然需要一次数据库查询，热点接口不是纯缓存读取。
- `refreshHotNewsCache()` 会扫描全量新闻并重建热点集合，回源成本偏高。
- 热点接口有两个控制器入口：`/api/news/hot` 与 `/api/recommend/hot`，但底层没有对象级结果缓存。

### 2.2 个性化推荐接口当前问题

当前 `RecommendServiceImpl#getPersonalizedRecommend` 的主要问题更严重：

1. 先尝试从 Redis ZSet `user:preferences:{userId}` 取 ID，但当前代码没有稳定地写入该缓存。
2. 缓存未命中后，读取 `user_behavior` 列表。
3. 对每条行为执行一次 `newsMapper.findById(behavior.getNewsId())`，形成典型 `N+1` 查询。
4. 计算分类偏好后，再对每个分类调用一次 `newsMapper.findByCategoryId(categoryId)`。
5. 不足部分再调用热点推荐兜底。

问题在于：

- 行为数越多，单请求数据库往返次数越多。
- 同一个用户、同一个 `limit` 的推荐结果在短时间内会被重复计算。
- 用户行为写入链路当前只更新热度，不失效个性化推荐缓存，后续若直接加缓存容易读到旧数据。

## 3. 设计目标

本次性能优化必须满足以下目标：

1. 保持现有接口签名、路径和返回结构不变，仍然返回 `Result<List<News>>`。
2. 热点接口优先走 Redis 对象缓存，命中时不再额外访问 MySQL。
3. 个性化推荐接口把现有多次数据库往返收敛为固定数量查询，并增加结果缓存。
4. 用户行为、新闻变更、热点分数更新后，缓存失效链路必须明确，不能长期返回脏数据。
5. 所有新增缓存都必须有 TTL 兜底，避免异常情况下的永久陈旧。
6. 优化后需使用与基线相同的压测参数再次复测，生成前后对比数据。

## 4. 非目标

本次设计明确不做以下事情：

- 不改推荐算法本身，不引入协同过滤、向量召回或机器学习模型。
- 不新增前端字段，不要求前端改接口调用。
- 不把系统整体改成离线推荐或消息队列架构。
- 不动无关接口，例如 `/api/news/list`、评论接口、收藏分页等。

## 5. 总体方案

采用“短 TTL 的对象结果缓存 + 定点失效 + 数据库聚合查询收敛”的方案。

核心思路如下：

1. 热点接口新增热点新闻对象列表缓存，缓存的是完整 `List<News>`，不是单纯的新闻 ID。
2. 个性化推荐接口新增“用户推荐结果缓存”，键按 `userId + limit` 组织。
3. 个性化推荐计算过程改为两段式：
   - 数据库直接聚合出用户对各分类的偏好分数
   - 基于分类优先级一次性批量取候选新闻，再在 Java 中去重和补热点
4. 用户行为写入后，主动失效该用户的推荐结果缓存，而不是等 TTL 被动过期。
5. 新闻内容、热点分数、外部同步等会影响热点榜单的动作，统一失效热点新闻对象缓存。

## 6. 缓存设计

### 6.1 热点新闻缓存

新增热点对象缓存键：

- `recommend:hot:list`

缓存内容：

- `List<News>`，默认缓存热点新闻前 `200` 条完整对象

读取规则：

1. `/api/news/hot` 与 `/api/recommend/hot` 都先读取 `recommend:hot:list`
2. 命中后按请求的 `limit` 截断返回
3. 未命中时执行一次数据库查询 `findHotNews(200)`，写回缓存，再截断返回

TTL：

- `10` 分钟

这样设计的理由：

- 热点接口最常见的 `limit` 是 10，但压测和后续页面可能出现其他值，缓存 200 条后再切片可以避免生成过多热点键。
- 热点数据天然有排序，直接缓存对象列表可以彻底取消命中路径上的数据库补全查询。

### 6.2 个性化推荐缓存

新增用户推荐结果缓存键：

- `recommend:user:list:{userId}:{limit}`

新增用户缓存索引键：

- `recommend:user:keys:{userId}`

缓存内容：

- `recommend:user:list:{userId}:{limit}` 存储完整 `List<News>`
- `recommend:user:keys:{userId}` 存储该用户已生成的所有结果缓存键名，便于精确失效

读取规则：

1. 个性化接口先读取 `recommend:user:list:{userId}:{limit}`
2. 命中后直接返回结果
3. 未命中时执行推荐计算
4. 计算完成后写入结果缓存，并把缓存键记录到 `recommend:user:keys:{userId}`

TTL：

- `10` 分钟

这样设计的理由：

- 个性化推荐的主要收益来自“同一用户、同一 limit 的重复请求”命中缓存。
- 单纯使用前缀删除不够稳，用用户级键集合记录缓存键能避免模糊扫描 Redis。

## 7. 数据访问层优化

### 7.1 用户分类偏好聚合查询

新增 `UserBehaviorMapper` 聚合查询，直接在 SQL 中完成行为权重累计：

- 输入：`userId`
- 输出：`categoryId + preferenceScore`，按分数倒序排列

权重仍沿用现有规则：

- 浏览：`1`
- 点赞：`3`
- 评论：`5`
- 收藏：`4`
- 分享：`2`

查询约束：

- 只统计已存在且 `status = 1` 的新闻
- 过滤 `category_id is null` 的新闻
- 结果按 `score DESC` 排序

这样可以替换当前“先查行为，再循环按 `newsId` 单条查新闻”的 `N+1` 路径。

### 7.2 候选新闻批量查询

新增 `NewsMapper` 批量候选查询：

- 输入：有序分类 ID 列表、候选上限
- 输出：符合这些分类的已发布新闻，按“分类优先级 + 热度分数 + 发布时间”排序

排序规则：

1. 优先按用户偏好分类顺序排序
2. 同分类内按 `hot_score DESC`
3. 若热度相同，再按 `publish_time DESC`

候选上限规则：

- 默认按 `limit * 3` 或 `50` 的较大值抓取候选，避免热门分类被少量数据截断

Java 侧再做：

- 去重
- 截断到请求 `limit`
- 不足时按热点新闻补足

### 7.3 索引优化

在 `user_behavior` 表新增组合索引：

- `idx_user_behavior_user_time`：`(user_id, create_time)`
- `idx_user_behavior_user_news_type`：`(user_id, news_id, behavior_type)`

在 `news` 表新增组合索引：

- `idx_news_status_hot_publish`：`(status, hot_score, publish_time)`
- `idx_news_status_category_hot_publish`：`(status, category_id, hot_score, publish_time)`

索引目标：

- 支撑热点榜单按 `status + hot_score + publish_time` 的排序读取
- 支撑个性化推荐按 `user_id` 聚合行为，再按分类与热度提取候选新闻

## 8. 服务层改造

### 8.1 `getHotRecommend` 改造

`RecommendServiceImpl#getHotRecommend` 调整为：

1. 先从 `recommend:hot:list` 读取完整热点对象列表
2. 命中则截断返回，不访问数据库
3. 未命中时调用数据库查询前 200 条热点新闻
4. 写入缓存后再截断返回

保留内容：

- 现有 `updateHotScore(newsId)` 的热度分数计算逻辑继续保留

调整内容：

- 热点接口不再依赖“ZSet ID -> `findByIds`”作为主要读取路径

### 8.2 `getPersonalizedRecommend` 改造

`RecommendServiceImpl#getPersonalizedRecommend` 调整为：

1. 先读 `recommend:user:list:{userId}:{limit}`
2. 命中直接返回
3. 未命中时执行聚合查询，得到用户偏好分类
4. 若没有偏好分类，直接返回热点推荐结果，同时写入用户缓存
5. 若有偏好分类，批量读取候选新闻
6. 去重并按 `limit` 截断
7. 不足部分用热点新闻补齐
8. 写入用户缓存和用户缓存键集合

这样可以把当前个性化推荐从“行为数驱动的多次查询”变成“固定 2 到 3 次查询 + Redis 缓存”。

### 8.3 缓存失效服务

新增统一的缓存失效辅助方法，至少覆盖：

- 失效热点缓存：`evictHotRecommendCache()`
- 失效某个用户的推荐缓存：`evictUserRecommendCache(userId)`

`evictUserRecommendCache(userId)` 的规则：

1. 读取 `recommend:user:keys:{userId}`
2. 删除集合中的所有结果缓存键
3. 删除 `recommend:user:keys:{userId}` 本身

## 9. 失效策略设计

### 9.1 热点缓存失效时机

以下动作必须失效 `recommend:hot:list`：

- 新增新闻
- 修改新闻
- 删除新闻
- 外部新闻同步成功
- 浏览量变更
- 点赞数变更
- 评论数变更
- 收藏数变更
- 分享数变更
- 显式刷新热点缓存

原因：

- 这些动作都会影响热点排序或热点榜单中的对象内容

### 9.2 用户推荐缓存失效时机

以下动作必须失效 `recommend:user:*` 中对应用户的缓存：

- 用户浏览新闻
- 用户点赞新闻
- 用户评论新闻
- 用户收藏新闻
- 用户分享新闻
- 后续若接入新的用户行为类型，也必须走同样失效链路

原因：

- 这些行为会改变用户兴趣画像，个性化推荐结果必须跟着刷新

### 9.3 失效范围控制

本次不做“全站推荐缓存一键清空”，避免不必要的缓存雪崩。

策略如下：

- 热点缓存是单键，直接删除
- 个性化推荐缓存只删除当前用户命中的缓存键

## 10. 兼容性与影响分析

### 10.1 直接影响分析

受影响的主要方法与调用方如下：

- `RecommendService#getHotRecommend(Integer limit)`
- `RecommendService#getPersonalizedRecommend(Long userId, Integer limit)`
- `NewsServiceImpl#recordView`
- `NewsServiceImpl#recordLike`
- `NewsServiceImpl#recordComment`
- `NewsServiceImpl#recordCollect`
- `NewsServiceImpl#recordShare`

调用关系：

- `/api/news/hot` 通过 `NewsController` 调用 `getHotRecommend`
- `/api/recommend/hot` 通过 `RecommendController` 调用 `getHotRecommend`
- `/api/recommend/personalized/{userId}` 通过 `RecommendController` 调用 `getPersonalizedRecommend`

向后兼容性要求：

- 不改控制器签名
- 不改 `RecommendService` 对外方法签名
- 不改 `News` 返回字段结构

### 10.2 间接影响分析

调用链上下游会产生以下变化：

- 用户行为写入链路会新增“失效用户推荐缓存”的副作用
- 热度更新链路会新增“失效热点缓存”的副作用
- 个性化推荐读取时对 MySQL 的压力会下降，但对 Redis 的对象序列化压力会增加

共享状态变化：

- Redis 中新增热点对象缓存键
- Redis 中新增用户推荐结果缓存键及用户缓存键集合

事件触发时机变化：

- 之前用户行为写入只更新热点分数，现在还要同步失效个性化缓存

### 10.3 数据结构兼容性

本次不改接口 JSON 结构，不删除数据库字段，不变更现有字段类型。

新增内容仅包括：

- Redis 键
- Mapper 查询
- 数据库索引

因此：

- 旧数据可继续读取
- 旧接口返回字段不受影响
- 新增索引不会破坏既有业务逻辑

## 11. 测试与验证设计

### 11.1 单元测试

新增或补充以下测试：

1. 热点缓存命中时不访问数据库
2. 热点缓存未命中时访问数据库并回填缓存
3. 个性化推荐缓存命中时不重复计算
4. 个性化推荐缓存未命中时按聚合分类偏好生成结果
5. 用户无行为时回退到热点推荐
6. 用户行为写入后会失效对应用户的推荐缓存
7. 新闻热度变更后会失效热点缓存

### 11.2 集成验证

至少验证以下场景：

1. `/api/news/hot?limit=10` 返回结构不变
2. `/api/recommend/hot?limit=10` 返回结构不变
3. `/api/recommend/personalized/3?limit=10` 返回结构不变
4. 用户产生新行为后，推荐结果会重新计算
5. 新闻热度数据变更后，热点榜单会刷新

### 11.3 压测复测

优化完成后，必须使用与基线一致的参数重新压测：

- 工具：`npx autocannon`
- 热身：`2` 秒
- 正式压测：`12` 秒
- 并发档位：`1 / 10 / 50 / 100 / 200`
- 接口：`/api/news/hot?limit=10`、`/api/recommend/personalized/3?limit=10`

输出要求：

- 生成新的 `output/pressure-test-<timestamp>` 目录
- 保留原始 `ndjson`
- 生成汇总 `summary.csv`
- 输出优化前后对比表

## 12. 成功标准

本次优化完成后，以基线为参照，至少满足以下标准：

1. 热点接口命中缓存时不再访问数据库
2. 个性化推荐接口不再存在“按行为逐条查新闻”的 `N+1` 查询
3. 个性化推荐接口在 `100` 并发下平均延迟明显低于 2026-04-10 23:53:52 的 `655.30ms`
4. 两个目标接口的返回结构与现有前端兼容
5. 所有新增测试通过，且优化前后压测报告可追溯

## 13. 风险与取舍

### 13.1 Redis 内存占用上升

对象级缓存会比只缓存 ID 占用更多内存，但当前系统新闻体量较小，热点前 200 条和少量用户推荐结果缓存是可接受的。

### 13.2 个性化结果短时陈旧

即使有主动失效，异常情况下仍可能出现短时间陈旧数据，因此必须保留 TTL 作为兜底，并在用户行为写入路径上优先保证失效逻辑执行。

### 13.3 索引变更成本

新增组合索引会增加写入成本，但当前瓶颈在读路径，且行为写入量远低于热点与推荐读取量，本次取舍倾向于读性能。
