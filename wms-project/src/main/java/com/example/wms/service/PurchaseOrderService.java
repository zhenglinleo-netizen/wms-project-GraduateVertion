package com.example.wms.service;

import com.example.wms.common.Result;
import com.example.wms.entity.PurchaseOrder;
import com.example.wms.entity.PaymentRecord;
import com.example.wms.entity.LogisticsRecord;
import java.util.Map;
import java.util.List;

public interface PurchaseOrderService {
    
    Result<Map<String, Object>> getPurchaseOrderList(String keyword, String status, Long creatorId, Integer page, Integer pageSize);
    
    Result<PurchaseOrder> getPurchaseOrderDetail(Long id);
    
    Result<Void> createPurchaseOrderFromRequirement(Long requirementId, Long addressId);
    
    Result<Void> updatePurchaseOrderStatus(Long id, String status);
    
    Result<Void> updateOrderItemStatus(Long itemId, String status);
    
    Result<Void> updateOrderItemSupplier(Long itemId, Long supplierId, String supplierName);
    
    Result<Void> deletePurchaseOrder(Long id);
    
    // 支付相关方法
    Result<PaymentRecord> processPayment(Long orderId, String paymentMethod, String remark);
    Result<List<PaymentRecord>> getPaymentRecordsByOrderId(Long orderId);
    
    // 物流相关方法
    Result<Void> updateLogisticsStatus(Long orderId, String logisticsStatus, String logisticsCompany, String trackingNumber, String description);
    Result<List<LogisticsRecord>> getLogisticsRecordsByOrderId(Long orderId);
    
    // 统计相关方法
    Result<java.math.BigDecimal> getMaterialPurchaseQuantity(Long materialId);
    Result<List<Map<String, Object>>> getAllMaterialsPurchaseQuantity();
    
    // 回收站相关方法
    Result<Map<String, Object>> getRecycledPurchaseOrders(String keyword, Integer page, Integer pageSize);
    Result<Void> restorePurchaseOrder(Long id);
    Result<Void> extendDeleteTime(Long id);
    Result<Void> permanentDeletePurchaseOrder(Long id);
    
    // 确认收货方法
    Result<Void> confirmReceipt(Long orderId);
}
