package com.news.recommend.controller;

import com.news.recommend.pojo.Admin;
import com.news.recommend.pojo.Result;
import com.news.recommend.pojo.User;
import com.news.recommend.service.AdminService;
import com.news.recommend.service.UserService;
import com.news.recommend.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${file.upload-path:./uploads/avatars}")
    private String uploadPath;

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        try {
            userService.register(user);
            return Result.success("注册成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User user, HttpServletRequest request) {
        String username = user.getUsername();
        String password = user.getPassword();
        logger.info("登录请求 - 用户名: {}", username);
        
        try {
            String clientIp = getClientIp(request);
            
            Admin admin = adminService.findByUsername(username);
            logger.info("查询管理员结果: {}", admin != null ? "找到管理员" : "未找到管理员");
            
            if (admin != null) {
                logger.info("管理员登录 - 用户名: {}, 数据库密码: {}, 输入密码MD5: {}", 
                    username, admin.getPassword(), jwtUtil.encryptPassword(password));
                
                Admin loginAdmin = adminService.login(username, password, clientIp);
                String token = jwtUtil.generateToken(loginAdmin.getId(), loginAdmin.getUsername());
                
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", loginAdmin.getId());
                userInfo.put("username", loginAdmin.getUsername());
                userInfo.put("nickname", loginAdmin.getRealName());
                userInfo.put("avatar", loginAdmin.getAvatar());
                userInfo.put("email", loginAdmin.getEmail());
                userInfo.put("phone", loginAdmin.getPhone());
                userInfo.put("isAdmin", true);
                userInfo.put("role", loginAdmin.getRole());
                data.put("user", userInfo);
                
                logger.info("管理员登录成功 - 用户名: {}", username);
                return Result.success(data);
            }
            
            User loginUser = userService.login(username, password);
            String token = jwtUtil.generateToken(loginUser.getId(), loginUser.getUsername());
            
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", loginUser.getId());
            userInfo.put("username", loginUser.getUsername());
            userInfo.put("nickname", loginUser.getNickname());
            userInfo.put("avatar", loginUser.getAvatar());
            userInfo.put("email", loginUser.getEmail());
            userInfo.put("phone", loginUser.getPhone());
            userInfo.put("isAdmin", false);
            data.put("user", userInfo);
            
            logger.info("普通用户登录成功 - 用户名: {}", username);
            return Result.success(data);
        } catch (Exception e) {
            logger.error("登录失败 - 用户名: {}, 错误: {}", username, e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping
    public Result<String> update(@RequestBody User user) {
        userService.updateUserInfo(user);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功");
    }

    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Long userId) {
        try {
            if (file.isEmpty()) {
                return Result.error("请选择要上传的文件");
            }
            
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
                return Result.error("只支持JPG和PNG格式的图片");
            }
            
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过2MB");
            }
            
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
            String newFilename = UUID.randomUUID().toString() + extension;
            
            Path filePath = Paths.get(uploadPath, newFilename);
            Files.write(filePath, file.getBytes());
            
            String avatarUrl = "/uploads/avatars/" + newFilename;
            userService.updateAvatar(userId, avatarUrl);
            
            Map<String, String> data = new HashMap<>();
            data.put("avatarUrl", avatarUrl);
            return Result.success(data);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/password")
    public Result<String> updatePassword(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.valueOf(params.get("userId").toString());
            String oldPassword = params.get("oldPassword").toString();
            String newPassword = params.get("newPassword").toString();
            
            userService.updatePassword(userId, oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/username")
    public Result<String> updateUsername(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.valueOf(params.get("userId").toString());
            String newUsername = params.get("newUsername").toString();
            
            userService.updateUsername(userId, newUsername);
            return Result.success("用户名修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
