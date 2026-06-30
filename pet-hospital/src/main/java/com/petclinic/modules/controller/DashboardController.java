package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    /**
     * 首页统计数据
     */
    @GetMapping("/stat")
    public Result<Map<String, Object>> stat() {
        return Result.success(dashboardService.getHomeStat());
    }
}