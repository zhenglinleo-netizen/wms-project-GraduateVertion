package com.example.wms.service.impl;

import com.example.wms.entity.SystemConfig;
import com.example.wms.mapper.SystemConfigMapper;
import com.example.wms.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemConfigServiceImpl implements SystemConfigService {

    @Autowired
    private SystemConfigMapper systemConfigMapper;

    @Override
    public SystemConfig getConfigByKey(String configKey) {
        return systemConfigMapper.findByKey(configKey);
    }

    @Override
    public List<SystemConfig> getAllConfigs() {
        return systemConfigMapper.findAll();
    }

    @Override
    public boolean saveConfig(SystemConfig config) {
        SystemConfig existingConfig = systemConfigMapper.findByKey(config.getConfigKey());
        if (existingConfig != null) {
            return systemConfigMapper.update(config) > 0;
        } else {
            return systemConfigMapper.insert(config) > 0;
        }
    }

    @Override
    public boolean deleteConfig(String configKey) {
        return systemConfigMapper.delete(configKey) > 0;
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        SystemConfig config = systemConfigMapper.findByKey(configKey);
        return config != null ? config.getConfigValue() : defaultValue;
    }

    @Override
    public float getFloatConfigValue(String configKey, float defaultValue) {
        SystemConfig config = systemConfigMapper.findByKey(configKey);
        if (config != null) {
            try {
                return Float.parseFloat(config.getConfigValue());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    @Override
    public int getIntConfigValue(String configKey, int defaultValue) {
        SystemConfig config = systemConfigMapper.findByKey(configKey);
        if (config != null) {
            try {
                return Integer.parseInt(config.getConfigValue());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    @Override
    public boolean getBooleanConfigValue(String configKey, boolean defaultValue) {
        SystemConfig config = systemConfigMapper.findByKey(configKey);
        if (config != null) {
            return Boolean.parseBoolean(config.getConfigValue());
        }
        return defaultValue;
    }
}