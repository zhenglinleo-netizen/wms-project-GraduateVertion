package com.example.wms.mapper;

import com.example.wms.entity.LogisticsRecord;
import java.util.List;

public interface LogisticsRecordMapper {
    LogisticsRecord selectById(Long id);
    List<LogisticsRecord> selectByOrderId(Long orderId);
    int insert(LogisticsRecord logisticsRecord);
    int updateById(LogisticsRecord logisticsRecord);
    int deleteById(Long id);
}