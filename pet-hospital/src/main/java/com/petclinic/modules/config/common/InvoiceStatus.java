package com.petclinic.modules.config.common;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum InvoiceStatus {

    UNPAID("UNPAID", "待支付"),
    PAID("PAID", "已支付"),
    CANCELLED("CANCELLED", "已取消");

    @EnumValue
    private final String code;
    private final String desc;

    InvoiceStatus(String code, String desc) {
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
