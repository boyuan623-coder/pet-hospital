package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.service.StatisticsService;
import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/statistics")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping
    public Result<List<StatisticsVO>> statistics(
            @RequestParam String startDate,
            @RequestParam String endDate
    ) {
        return Result.success(statisticsService.statistics(startDate, endDate));
    }

    @GetMapping("/page")
    public Result<PageResult<StatisticsVO>> statisticsPage(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize
    ) {
        return Result.success(
                statisticsService.statisticsPage(startDate, endDate, pageNum, pageSize)
        );
    }
}
