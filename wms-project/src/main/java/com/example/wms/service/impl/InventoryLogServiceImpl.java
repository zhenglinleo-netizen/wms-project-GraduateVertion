package com.example.wms.service.impl;

import com.example.wms.common.Result;
import com.example.wms.entity.InventoryLog;
import com.example.wms.mapper.InventoryLogMapper;
import com.example.wms.service.InventoryLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InventoryLogServiceImpl implements InventoryLogService {

    @Autowired
    private InventoryLogMapper inventoryLogMapper;

    @Override
    public void recordInventoryLog(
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
    ) {
        InventoryLog log = new InventoryLog();
        log.setProductId(productId);
        log.setProductCode(productCode);
        log.setProductName(productName);
        log.setQuantity(quantity);
        log.setOperationType(operationType);
        log.setBeforeStock(beforeStock);
        log.setAfterStock(afterStock);
        log.setOperatorId(operatorId);
        log.setOperator(operator);
        log.setReason(reason);
        log.setOperationTime(new Date());
        
        inventoryLogMapper.insert(log);
    }

    @Override
    public Result<Map<String, Object>> getInventoryLogList(
            String productCode,
            String operationType,
            Date startTime,
            Date endTime,
            Integer page,
            Integer pageSize
    ) {
        int offset = (page - 1) * pageSize;
        
        List<InventoryLog> logs = inventoryLogMapper.selectByCondition(
                productCode,
                operationType,
                startTime,
                endTime,
                offset,
                pageSize
        );
        
        int total = inventoryLogMapper.selectCountByCondition(
                productCode,
                operationType,
                startTime,
                endTime
        );
        
        Map<String, Object> pageData = new HashMap<>();
        pageData.put("records", logs);
        pageData.put("total", total);
        
        return Result.success(pageData);
    }

    @Override
    public Result<?> getInventoryLogByProductId(Long productId) {
        List<InventoryLog> logs = inventoryLogMapper.selectByProductId(productId);
        return Result.success(logs);
    }

    @Override
    public Result<?> getInventoryLogByProductCode(String productCode) {
        List<InventoryLog> logs = inventoryLogMapper.selectByProductCode(productCode);
        return Result.success(logs);
    }
}
