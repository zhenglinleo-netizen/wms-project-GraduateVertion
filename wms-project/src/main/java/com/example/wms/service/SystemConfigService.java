package com.example.wms.service;

import com.example.wms.entity.SystemConfig;

import java.util.List;

public interface SystemConfigService {
    SystemConfig getConfigByKey(String configKey);
    List<SystemConfig> getAllConfigs();
    boolean saveConfig(SystemConfig config);
    boolean deleteConfig(String configKey);
    String getConfigValue(String configKey, String defaultValue);
    float getFloatConfigValue(String configKey, float defaultValue);
    int getIntConfigValue(String configKey, int defaultValue);
    boolean getBooleanConfigValue(String configKey, boolean defaultValue);
}