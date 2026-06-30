package com.petclinic.modules.config.common;

import lombok.Getter;

@Getter
public enum DrugStatus {
    DISABLED(0),
    ENABLED(1);

    private final int code;

    DrugStatus(int code) {
        this.code = code;
    }
}