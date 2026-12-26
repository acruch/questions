package com.example.wxlogin.controller;

import com.example.wxlogin.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查接口（已在 WebConfig 放行），供云托管健康检查/端口探测使用。
 */
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Result<String> health() {
        return Result.ok("UP");
    }
}
