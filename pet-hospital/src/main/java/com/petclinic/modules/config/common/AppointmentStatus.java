package com.petclinic.modules.config.common;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum AppointmentStatus {

    PENDING("PENDING", "待确认"),   // ⭐ 新增（锁号）
    CONFIRMED("CONFIRMED", "已确认"),              // 已支付
    FINISHED("FINISHED", "已完成"),
    CANCELLED("CANCELLED", "已取消"),
    EXPIRED("EXPIRED", "已过期");                 // ⭐ 新增（释放号源）

    @EnumValue
    private final String code;
    private final String desc;

    AppointmentStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 是否为结束态
     */
    public boolean isFinalStatus() {
        return this == FINISHED || this == CANCELLED || this == EXPIRED;
    }
}