package com.news.recommend.controller;

import com.news.recommend.pojo.Result;
import com.news.recommend.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/md5")
    public Result<Map<String, String>> testMd5(@RequestParam String password) {
        Map<String, String> data = new HashMap<>();
        data.put("input", password);
        data.put("md5", jwtUtil.encryptPassword(password));
        return Result.success(data);
    }
}
