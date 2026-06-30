package com.petclinic.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.HashMap;
import java.util.Map;

public class CodeGenerator {

    public static void main(String[] args) {

        String projectPath = System.getProperty("user.dir");

        Map<OutputFile, String> pathInfo = new HashMap<>();
        pathInfo.put(OutputFile.xml, projectPath + "/src/main/resources/mapper");

        // ================= 1️⃣ 生成业务模块（含 Controller） =================
        FastAutoGenerator.create(
                        GeneratorConfig.DB_URL,
                        GeneratorConfig.DB_USERNAME,
                        GeneratorConfig.DB_PASSWORD
                )
                .globalConfig(builder -> builder
                        .author(GeneratorConfig.AUTHOR)
                        .disableOpenDir()
                        .outputDir(projectPath + "/src/main/java")
                )
                .packageConfig(builder -> builder
                        .parent(GeneratorConfig.PARENT_PACKAGE)
                        .moduleName(GeneratorConfig.MODULE_NAME)
                        .pathInfo(pathInfo)
                )
                .strategyConfig(builder -> builder
                        .addInclude(GeneratorConfig.BIZ_TABLES)

                        // Entity：极简
                        .entityBuilder()
                        .enableLombok()
                        .enableTableFieldAnnotation() // ❗ 不生成 @TableField
                        .enableFileOverride()

                        // Mapper
                        .mapperBuilder()
                        .enableMapperAnnotation()
                        .enableFileOverride()

                        // Service
                        .serviceBuilder()
                        .enableFileOverride()

                        // Controller（只给业务表）
                        .controllerBuilder()
                        .enableRestStyle()
                        .enableFileOverride()
                )
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();

        // ================= 2️⃣ 生成系统表（无 Controller） =================
        FastAutoGenerator.create(
                        GeneratorConfig.DB_URL,
                        GeneratorConfig.DB_USERNAME,
                        GeneratorConfig.DB_PASSWORD
                )
                .globalConfig(builder -> builder
                        .author(GeneratorConfig.AUTHOR)
                        .disableOpenDir()
                        .outputDir(projectPath + "/src/main/java")
                )
                .packageConfig(builder -> builder
                        .parent(GeneratorConfig.PARENT_PACKAGE)
                        .moduleName(GeneratorConfig.MODULE_NAME)
                        .pathInfo(pathInfo)
                )
                .strategyConfig(builder -> builder
                        .addInclude(GeneratorConfig.SYS_TABLES)

                        .entityBuilder()
                        .enableLombok()
                        .enableTableFieldAnnotation()
                        .enableFileOverride()

                        .mapperBuilder()
                        .enableMapperAnnotation()
                        .enableFileOverride()

                        .serviceBuilder()
                        .enableFileOverride()

                        // ❌ 不生成 Controller
                        .controllerBuilder()
                        .disable()
                )
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();

        System.out.println("✅ 极简 Generator 执行完成（无冗余代码）");
    }
}
