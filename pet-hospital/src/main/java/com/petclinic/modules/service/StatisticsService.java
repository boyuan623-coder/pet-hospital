package com.petclinic.modules.service;

import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.StatisticsVO;

import java.util.List;

public interface StatisticsService {

    List<StatisticsVO> statistics(String startDate, String endDate);
    PageResult<StatisticsVO> statisticsPage(
            String startDate,
            String endDate,
            Integer pageNum,
            Integer pageSize
    );

}