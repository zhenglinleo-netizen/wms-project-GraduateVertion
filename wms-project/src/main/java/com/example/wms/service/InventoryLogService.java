package com.example.wms.service;

import com.example.wms.entity.InventoryLog;
import com.example.wms.common.Result;

import java.util.Date;
import java.util.Map;

public interface InventoryLogService {
    /**
     * 记录库存操作
     */
    void recordInventoryLog(
            Long productId,
            String productCode,
            String productName,
            java.math.BigDecimal quantity,
            String operationType,
            java.math.BigDecimal beforeStock,
            java.math.BigDecimal afterStock,
            Long operatorId,
            String operator,
            String reason
    );

    /**
     * 获取库存操作记录列表
     */
    Result<Map<String, Object>> getInventoryLogList(
            String productCode,
            String operationType,
            Date startTime,
            Date endTime,
            Integer page,
            Integer pageSize
    );

    /**
     * 根据辅料ID获取库存操作记录
     */
    Result<?> getInventoryLogByProductId(Long productId);

    /**
     * 根据辅料编码获取库存操作记录
     */
    Result<?> getInventoryLogByProductCode(String productCode);
}
