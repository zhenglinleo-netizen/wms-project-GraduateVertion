package com.example.wms.service.impl;

import com.example.wms.mapper.UserMapper;
import com.example.wms.mapper.ProjectMapper;
import com.example.wms.mapper.ProductMapper;
import com.example.wms.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Map<String, Object> getOverviewStatistics(Long userId, String role) {
        Map<String, Object> statistics = new HashMap<>();

        // 统计用户数量
        int userCount = userMapper.countUsers();
        statistics.put("userCount", userCount);

        // 统计项目数量
        int projectCount = projectMapper.countProjects();
        statistics.put("projectCount", projectCount);

        // 统计辅料种类数量
        int productCount = productMapper.countProducts();
        statistics.put("productCount", productCount);

        return statistics;
    }

    @Override
    public Map<String, Object> getPurchaseTrendData(Long userId, String role) {
        Map<String, Object> data = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Double> amounts = new ArrayList<>();
        
        // 从数据库获取真实数据
        try {
            // 按周分组查询采购金额
            List<Map<String, Object>> result = productMapper.getPurchaseTrendData(userId, role);
            for (Map<String, Object> item : result) {
                dates.add((String) item.get("week"));
                // 正确处理类型转换
                Object totalAmount = item.get("totalAmount");
                if (totalAmount != null) {
                    if (totalAmount instanceof Number) {
                        amounts.add(((Number) totalAmount).doubleValue());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        data.put("dates", dates);
        data.put("amounts", amounts);
        return data;
    }

    @Override
    public Map<String, Object> getPurchaseCategoryData(Long userId, String role) {
        Map<String, Object> data = new HashMap<>();
        List<String> categories = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        
        // 从数据库获取真实数据
        try {
            // 按物料类别分组查询采购金额
            List<Map<String, Object>> result = productMapper.getPurchaseCategoryData(userId, role);
            for (Map<String, Object> item : result) {
                categories.add((String) item.get("category"));
                // 正确处理类型转换
                Object totalAmount = item.get("totalAmount");
                if (totalAmount != null) {
                    if (totalAmount instanceof Number) {
                        values.add(((Number) totalAmount).doubleValue());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        data.put("categories", categories);
        data.put("values", values);
        return data;
    }

    @Override
    public Map<String, Object> getPurchaseQuantityData(Long userId, String role) {
        Map<String, Object> data = new HashMap<>();
        List<String> ranges = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        
        // 从数据库获取真实数据
        try {
            // 按采购数量范围分组查询采购次数
            List<Map<String, Object>> result = productMapper.getPurchaseQuantityData(userId, role);
            for (Map<String, Object> item : result) {
                ranges.add((String) item.get("range"));
                // 正确处理类型转换
                Object count = item.get("count");
                if (count != null) {
                    if (count instanceof Number) {
                        counts.add(((Number) count).longValue());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        data.put("ranges", ranges);
        data.put("counts", counts);
        return data;
    }

    @Override
    public Map<String, Object> getInventoryLevelData(Long productId) {
        Map<String, Object> data = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Double> levels = new ArrayList<>();
        
        // 从数据库获取真实数据
        try {
            // 根据productId查询库存水平趋势
            List<Map<String, Object>> result = productMapper.getInventoryLevelData(productId);
            for (Map<String, Object> item : result) {
                dates.add((String) item.get("date"));
                // 正确处理类型转换
                Object level = item.get("level");
                if (level != null) {
                    if (level instanceof Number) {
                        levels.add(((Number) level).doubleValue());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        data.put("dates", dates);
        data.put("levels", levels);
        return data;
    }

    @Override
    public Map<String, Object> getInventoryValueData() {
        Map<String, Object> data = new HashMap<>();
        List<String> categories = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        
        // 这里应该从数据库获取真实数据
        // 暂时返回空数据，确保前端显示"暂无数据"提示
        
        data.put("categories", categories);
        data.put("values", values);
        return data;
    }

    @Override
    public Map<String, Object> getInventoryTurnoverData() {
        Map<String, Object> data = new HashMap<>();
        List<String> months = new ArrayList<>();
        List<Double> rates = new ArrayList<>();
        
        // 这里应该从数据库获取真实数据
        // 暂时返回空数据，确保前端显示"暂无数据"提示
        
        data.put("months", months);
        data.put("rates", rates);
        return data;
    }

    @Override
    public Map<String, Object> getMonthlyPurchaseAmount(Long userId, String role) {
        Map<String, Object> data = new HashMap<>();
        
        // 从数据库获取本月采购额
        try {
            Double monthlyAmount = productMapper.getMonthlyPurchaseAmount(userId, role);
            // 转换为万元单位
            data.put("monthlyAmount", monthlyAmount != null ? monthlyAmount / 10000 : 0);
        } catch (Exception e) {
            e.printStackTrace();
            data.put("monthlyAmount", 0);
        }
        
        return data;
    }

    @Override
    public Map<String, Object> getSalesPerformance(Long salesmanId) {
        Map<String, Object> data = new HashMap<>();
        
        // 从数据库获取销售业绩数据
        try {
            Map<String, Object> performance = productMapper.getSalesPerformance(salesmanId);
            
            // 处理返回的数据
            if (performance != null) {
                // 转换销售额为万元单位
                Object monthlySales = performance.get("monthlySales");
                if (monthlySales != null) {
                    data.put("monthlySales", monthlySales instanceof Number ? ((Number) monthlySales).doubleValue() / 10000 : 0);
                } else {
                    data.put("monthlySales", 0);
                }
                
                // 订单数
                Object orderCount = performance.get("orderCount");
                data.put("orderCount", orderCount != null ? orderCount : 0);
                
                // 客户数量
                Object customerCount = performance.get("customerCount");
                data.put("customerCount", customerCount != null ? customerCount : 0);
            } else {
                data.put("monthlySales", 0);
                data.put("orderCount", 0);
                data.put("customerCount", 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
            data.put("monthlySales", 0);
            data.put("orderCount", 0);
            data.put("customerCount", 0);
        }
        
        return data;
    }
}
