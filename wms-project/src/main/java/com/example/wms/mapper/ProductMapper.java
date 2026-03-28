package com.example.wms.mapper;

import com.example.wms.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface ProductMapper {
    Product selectById(Long id);
    Product selectByCode(String productCode);
    List<Product> selectAll();
    List<Product> selectByCondition(Product product);
    List<Product> selectDeleted();
    Product selectByFileHash(String fileHash);
    int insert(Product product);
    int update(Product product);
    int updateInventory(Product product);
    int deleteById(Long id);
    int countProducts();
    
    // 统计方法
    List<Map<String, Object>> getPurchaseTrendData(@Param("userId") Long userId, @Param("role") String role);
    List<Map<String, Object>> getPurchaseCategoryData(@Param("userId") Long userId, @Param("role") String role);
    List<Map<String, Object>> getPurchaseQuantityData(@Param("userId") Long userId, @Param("role") String role);
    List<Map<String, Object>> getInventoryLevelData(@Param("productId") Long productId);
    Double getMonthlyPurchaseAmount(@Param("userId") Long userId, @Param("role") String role);
    Map<String, Object> getSalesPerformance(@Param("salesmanId") Long salesmanId);
}




