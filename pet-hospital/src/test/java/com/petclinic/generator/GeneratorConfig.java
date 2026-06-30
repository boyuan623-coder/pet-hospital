package com.petclinic.generator;

import java.util.List;

public class GeneratorConfig {

    public static final String DB_URL =
            "jdbc:mysql://localhost:3306/VeterinaryHospital" +
                    "?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8" +
                    "&allowPublicKeyRetrieval=true";

    public static final String DB_USERNAME = "root";
    public static final String DB_PASSWORD = "root";

    public static final String AUTHOR = "Boyuan";

    public static final String PARENT_PACKAGE = "com.petclinic";
    public static final String MODULE_NAME = "modules";

    /** ① 业务主表（生成 Controller） */
    public static final List<String> BIZ_TABLES = List.of(
            "pet",
            "doctor_schedule",
            "appointment",
            "medical_record",
            "prescription",
            "prescription_item",
            "drug",
            "drug_stock",
            "drug_stock_log",
            "hospitalization",
            "follow_up"
    );

    /** ② 权限/中间表（不生成 Controller） */
    public static final List<String> SYS_TABLES = List.of(
            "sys_user",
            "sys_role",
            "sys_permission",
            "sys_user_role",
            "sys_role_permission"
    );
}
