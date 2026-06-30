package com.petclinic.modules.config.common;

import lombok.Getter;

@Getter
public enum StockBizType {
    IN("IN"),                  // 入库
    PRESCRIPTION("PRESCRIPTION"), // 处方出库
    MANUAL("MANUAL");          // 扩展：手动调整

    private final String code;

    StockBizType(String code) {
        this.code = code;
    }
}