package com.petclinic.modules.mapper;

import com.petclinic.modules.vo.StatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface StatisticsMapper {

    List<StatisticsVO> statistics(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    List<StatisticsVO> statisticsPage(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    Long statisticsCount(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    BigDecimal sumDrugIncomeToday(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    BigDecimal sumAppointmentIncomeToday(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
}
