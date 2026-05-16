package com.news.recommend.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
@Profile("dev")
public class TestController {
}
