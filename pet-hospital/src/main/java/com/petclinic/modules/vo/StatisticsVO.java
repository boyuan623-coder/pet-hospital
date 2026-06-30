package com.petclinic.modules.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticsVO {

    /** 日期 yyyy-MM-dd */
    private String date;

    /** 预约数量 */
    private Integer appointmentCount;

    /** 预约收入 */
    private BigDecimal appointmentIncome;

    /** 药品收入 */
    private BigDecimal drugIncome;

    /** 总收入 */
    private BigDecimal totalIncome;

    /** 兼容旧字段：等同 totalIncome */
    private BigDecimal income;
}