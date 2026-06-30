package com.petclinic.modules.service.impl;

import com.petclinic.modules.mapper.StatisticsMapper;
import com.petclinic.modules.service.StatisticsService;
import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final StatisticsMapper statisticsMapper;

    @Override
    public List<StatisticsVO> statistics(String startDate, String endDate) {
        return statisticsMapper.statistics(normalizeStart(startDate), normalizeEnd(endDate));
    }

    @Override
    public PageResult<StatisticsVO> statisticsPage(
            String startDate,
            String endDate,
            Integer pageNum,
            Integer pageSize) {

        int offset = (pageNum - 1) * pageSize;
        String start = normalizeStart(startDate);
        String end = normalizeEnd(endDate);

        List<StatisticsVO> list =
                statisticsMapper.statisticsPage(start, end, offset, pageSize);

        Long total = statisticsMapper.statisticsCount(start, end);

        return new PageResult<>(list, total);
    }

    private String normalizeStart(String startDate) {
        return startDate.contains(" ") ? startDate : startDate + " 00:00:00";
    }

    private String normalizeEnd(String endDate) {
        return endDate.contains(" ") ? endDate : endDate + " 23:59:59";
    }
}
