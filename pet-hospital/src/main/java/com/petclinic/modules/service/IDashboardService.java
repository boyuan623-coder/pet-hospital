package com.petclinic.modules.service;

import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

public interface IDashboardService {

    /**
     * 首页统计
     */
    Map<String, Object> getHomeStat();
}