package com.example.wms.mapper;

import com.example.wms.entity.PurchaseOrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface PurchaseOrderItemMapper {
    
    List<PurchaseOrderItem> selectByOrderId(Long orderId);
    
    int insert(PurchaseOrderItem item);
    
    int batchInsert(@Param("items") List<PurchaseOrderItem> items);
    
    int updateById(PurchaseOrderItem item);
    
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    
    int updateSupplier(@Param("id") Long id, @Param("supplierId") Long supplierId, @Param("supplierName") String supplierName);
    
    int deleteByOrderId(Long orderId);

    /**
     * 根据辅料ID删除所有订单明细
     */
    int deleteByMaterialId(@Param("materialId") Long materialId);
    
    /**
     * 统计单个辅料的成交数量
     */
    BigDecimal countMaterialQuantity(@Param("materialId") Long materialId);
    
    /**
     * 统计所有辅料的成交数量
     */
    List<Map<String, Object>> countAllMaterialsQuantity();
}
