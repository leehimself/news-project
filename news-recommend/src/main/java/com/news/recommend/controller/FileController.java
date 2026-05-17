package com.news.recommend.controller;

import com.news.recommend.pojo.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 50 * 1024 * 1024;
    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/gif", "image/webp", "image/svg+xml");
    private static final Set<String> VIDEO_TYPES = Set.of("video/mp4", "video/webm", "video/ogg");

    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "images", IMAGE_TYPES, MAX_IMAGE_SIZE);
    }

    @PostMapping("/video")
    public Result<Map<String, String>> uploadVideo(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "videos", VIDEO_TYPES, MAX_VIDEO_SIZE);
    }

    private Result<Map<String, String>> handleUpload(MultipartFile file, String subDir, Set<String> allowedTypes, long maxSize) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        if (file.getSize() > maxSize) {
            return Result.error("文件大小超过限制");
        }
        if (!allowedTypes.contains(file.getContentType())) {
            return Result.error("不支持的文件类型: " + file.getContentType());
        }

        try {
            String uploadPath = System.getProperty("user.dir") + File.separator + "upload" + File.separator + subDir;
            Path dir = Paths.get(uploadPath);
            Files.createDirectories(dir);

            String originalName = file.getOriginalFilename();
            String ext = originalName != null && originalName.contains(".") ? originalName.substring(originalName.lastIndexOf(".")) : "";
            String newName = UUID.randomUUID().toString() + ext;

            Path targetPath = dir.resolve(newName);
            file.transferTo(targetPath.toFile());

            String url = "/upload/" + subDir + "/" + newName;

            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("name", originalName);

            logger.info("文件上传成功: {}", url);
            return Result.success(result);
        } catch (IOException e) {
            logger.error("文件上传失败", e);
            return Result.error("文件上传失败");
        }
    }
}
