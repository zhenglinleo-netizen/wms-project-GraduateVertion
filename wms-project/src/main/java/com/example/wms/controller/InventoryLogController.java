package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.service.InventoryLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/api/inventory-log")
public class InventoryLogController {

    @Autowired
    private InventoryLogService inventoryLogService;

    /**
     * 获取库存操作记录列表
     */
    @GetMapping("/list")
    public Result<?> getInventoryLogList(
            @RequestParam(value = "productCode", required = false) String productCode,
            @RequestParam(value = "operationType", required = false) String operationType,
            @RequestParam(value = "startTime", required = false) String startTimeStr,
            @RequestParam(value = "endTime", required = false) String endTimeStr,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize
    ) {
        Date startTime = null;
        Date endTime = null;
        
        try {
            if (startTimeStr != null && !startTimeStr.isEmpty()) {
                startTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(startTimeStr);
            }
            if (endTimeStr != null && !endTimeStr.isEmpty()) {
                endTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(endTimeStr);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        
        return inventoryLogService.getInventoryLogList(productCode, operationType, startTime, endTime, page, pageSize);
    }

    /**
     * 根据辅料ID获取库存操作记录
     */
    @GetMapping("/by-product-id")
    public Result<?> getInventoryLogByProductId(@RequestParam("productId") Long productId) {
        return inventoryLogService.getInventoryLogByProductId(productId);
    }

    /**
     * 根据辅料编码获取库存操作记录
     */
    @GetMapping("/by-product-code")
    public Result<?> getInventoryLogByProductCode(@RequestParam("productCode") String productCode) {
        return inventoryLogService.getInventoryLogByProductCode(productCode);
    }
}
