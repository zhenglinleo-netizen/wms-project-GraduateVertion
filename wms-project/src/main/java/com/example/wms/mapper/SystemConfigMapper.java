package com.example.wms.mapper;

import com.example.wms.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SystemConfigMapper {
    SystemConfig findByKey(@Param("configKey") String configKey);
    List<SystemConfig> findAll();
    int insert(SystemConfig config);
    int update(SystemConfig config);
    int delete(@Param("configKey") String configKey);
}