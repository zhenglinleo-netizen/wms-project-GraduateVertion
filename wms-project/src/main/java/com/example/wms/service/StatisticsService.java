package com.example.wms.service;

import java.util.Map;
import java.util.List;

public interface StatisticsService {

    /**
     * 获取系统概览统计数据
     */
    Map<String, Object> getOverviewStatistics(Long userId, String role);
    
    /**
     * 获取采购金额趋势数据
     */
    Map<String, Object> getPurchaseTrendData(Long userId, String role);
    
    /**
     * 获取采购类别占比数据
     */
    Map<String, Object> getPurchaseCategoryData(Long userId, String role);
    
    /**
     * 获取采购数量分布数据
     */
    Map<String, Object> getPurchaseQuantityData(Long userId, String role);
    
    /**
     * 获取库存水平趋势数据
     */
    Map<String, Object> getInventoryLevelData(Long productId);
    
    /**
     * 获取库存价值分布数据
     */
    Map<String, Object> getInventoryValueData();
    
    /**
     * 获取库存周转率数据
     */
    Map<String, Object> getInventoryTurnoverData();
    
    /**
     * 获取本月采购额
     */
    Map<String, Object> getMonthlyPurchaseAmount(Long userId, String role);
    
    /**
     * 获取销售业绩数据
     */
    Map<String, Object> getSalesPerformance(Long salesmanId);
}
