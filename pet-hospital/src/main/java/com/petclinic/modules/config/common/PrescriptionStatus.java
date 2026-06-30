package com.petclinic.modules.config.common;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum PrescriptionStatus {

    PENDING("PENDING", "待发药"),
    DISPENSED("DISPENSED", "已发药"),
    PAID("PAID", "已结算"),
    CANCELLED("CANCELLED", "已取消");

    @EnumValue
    private final String code;
    private final String desc;

    PrescriptionStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
