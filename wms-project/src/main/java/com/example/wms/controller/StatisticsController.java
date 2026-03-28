package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取系统概览统计数据
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverviewStatistics(@RequestAttribute(value = "userId", required = false) Long userId, @RequestAttribute(value = "role", required = false) String role) {
        Map<String, Object> statistics = statisticsService.getOverviewStatistics(userId, role);
        return Result.success("获取系统概览统计数据成功", statistics);
    }
    
    /**
     * 获取采购金额趋势数据
     */
    @GetMapping("/purchase/trend")
    public Result<Map<String, Object>> getPurchaseTrendData(@RequestAttribute(value = "userId", required = false) Long userId, @RequestAttribute(value = "role", required = false) String role) {
        Map<String, Object> data = statisticsService.getPurchaseTrendData(userId, role);
        return Result.success("获取采购金额趋势数据成功", data);
    }
    
    /**
     * 获取采购类别占比数据
     */
    @GetMapping("/purchase/category")
    public Result<Map<String, Object>> getPurchaseCategoryData(@RequestAttribute(value = "userId", required = false) Long userId, @RequestAttribute(value = "role", required = false) String role) {
        Map<String, Object> data = statisticsService.getPurchaseCategoryData(userId, role);
        return Result.success("获取采购类别占比数据成功", data);
    }
    
    /**
     * 获取采购数量分布数据
     */
    @GetMapping("/purchase/quantity")
    public Result<Map<String, Object>> getPurchaseQuantityData(@RequestAttribute(value = "userId", required = false) Long userId, @RequestAttribute(value = "role", required = false) String role) {
        Map<String, Object> data = statisticsService.getPurchaseQuantityData(userId, role);
        return Result.success("获取采购数量分布数据成功", data);
    }
    
    /**
     * 获取库存水平趋势数据
     */
    @GetMapping("/inventory/level")
    public Result<Map<String, Object>> getInventoryLevelData(@RequestParam(value = "productId", required = false) Long productId) {
        Map<String, Object> data = statisticsService.getInventoryLevelData(productId);
        return Result.success("获取库存水平趋势数据成功", data);
    }
    
    /**
     * 获取库存价值分布数据
     */
    @GetMapping("/inventory/value")
    public Result<Map<String, Object>> getInventoryValueData() {
        Map<String, Object> data = statisticsService.getInventoryValueData();
        return Result.success("获取库存价值分布数据成功", data);
    }
    
    /**
     * 获取库存周转率数据
     */
    @GetMapping("/inventory/turnover")
    public Result<Map<String, Object>> getInventoryTurnoverData() {
        Map<String, Object> data = statisticsService.getInventoryTurnoverData();
        return Result.success("获取库存周转率数据成功", data);
    }
    
    /**
     * 获取本月采购额
     */
    @GetMapping("/purchase/monthly")
    public Result<Map<String, Object>> getMonthlyPurchaseAmount(@RequestAttribute(value = "userId", required = false) Long userId, @RequestAttribute(value = "role", required = false) String role) {
        Map<String, Object> data = statisticsService.getMonthlyPurchaseAmount(userId, role);
        return Result.success("获取本月采购额成功", data);
    }
    
    /**
     * 获取销售业绩数据
     */
    @GetMapping("/sales/performance")
    public Result<Map<String, Object>> getSalesPerformance(@RequestParam(value = "salesmanId", required = false) Long salesmanId) {
        Map<String, Object> data = statisticsService.getSalesPerformance(salesmanId);
        return Result.success("获取销售业绩数据成功", data);
    }
}
