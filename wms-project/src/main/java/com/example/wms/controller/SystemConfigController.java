package com.example.wms.controller;

import com.example.wms.annotation.RequireAdmin;
import com.example.wms.common.Result;
import com.example.wms.entity.SystemConfig;
import com.example.wms.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/config")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 获取所有系统配置
     */
    @GetMapping("/list")
    @RequireAdmin
    public Result<List<SystemConfig>> getAllConfigs() {
        List<SystemConfig> configs = systemConfigService.getAllConfigs();
        return Result.success(configs);
    }

    /**
     * 根据配置键获取配置
     */
    @GetMapping("/get/{configKey}")
    @RequireAdmin
    public Result<SystemConfig> getConfigByKey(@PathVariable String configKey) {
        SystemConfig config = systemConfigService.getConfigByKey(configKey);
        return Result.success(config);
    }

    /**
     * 保存或更新配置
     */
    @PostMapping("/save")
    @RequireAdmin
    public Result<Boolean> saveConfig(@RequestBody SystemConfig config) {
        boolean result = systemConfigService.saveConfig(config);
        return Result.success(result);
    }

    /**
     * 删除配置
     */
    @DeleteMapping("/delete/{configKey}")
    @RequireAdmin
    public Result<Boolean> deleteConfig(@PathVariable String configKey) {
        boolean result = systemConfigService.deleteConfig(configKey);
        return Result.success(result);
    }

    /**
     * 获取推荐系统的相似度阈值配置
     */
    @GetMapping("/recommendation-threshold")
    public Result<Float> getRecommendationThreshold() {
        float threshold = systemConfigService.getFloatConfigValue("recommendation.similarity.threshold", 0.1f);
        return Result.success(threshold);
    }

    /**
     * 设置推荐系统的相似度阈值配置
     */
    @PostMapping("/recommendation-threshold")
    @RequireAdmin
    public Result<Boolean> setRecommendationThreshold(@RequestParam float threshold) {
        SystemConfig config = new SystemConfig();
        config.setConfigKey("recommendation.similarity.threshold");
        config.setConfigValue(String.valueOf(threshold));
        config.setDescription("推荐系统的相似度阈值，低于此阈值的结果将被过滤");
        boolean result = systemConfigService.saveConfig(config);
        return Result.success(result);
    }
}