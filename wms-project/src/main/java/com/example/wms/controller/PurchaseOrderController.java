package com.example.wms.controller;

import com.example.wms.annotation.RequireRoles;
import com.example.wms.common.Result;
import com.example.wms.entity.PurchaseOrder;
import com.example.wms.entity.PaymentRecord;
import com.example.wms.entity.LogisticsRecord;
import com.example.wms.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/purchase-order")
@RequireRoles({"admin", "salesman", "purchaser", "buyer"})
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;
    
    @GetMapping("/list")
    public Result<Map<String, Object>> getPurchaseOrderList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return purchaseOrderService.getPurchaseOrderList(keyword, status, creatorId, page, pageSize);
    }
    
    @GetMapping("/detail/{id}")
    public Result<PurchaseOrder> getPurchaseOrderDetail(@PathVariable Long id) {
        return purchaseOrderService.getPurchaseOrderDetail(id);
    }
    
    @PostMapping("/create-from-requirement/{requirementId}/{addressId}")
    public Result<Void> createPurchaseOrderFromRequirement(@PathVariable Long requirementId, @PathVariable Long addressId) {
        return purchaseOrderService.createPurchaseOrderFromRequirement(requirementId, addressId);
    }
    
    @PutMapping("/status/{id}")
    public Result<Void> updatePurchaseOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        return purchaseOrderService.updatePurchaseOrderStatus(id, status);
    }
    
    @PutMapping("/item/status/{itemId}")
    public Result<Void> updateOrderItemStatus(@PathVariable Long itemId, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        return purchaseOrderService.updateOrderItemStatus(itemId, status);
    }
    
    @PutMapping("/item/supplier/{itemId}")
    public Result<Void> updateOrderItemSupplier(@PathVariable Long itemId, @RequestBody Map<String, Object> request) {
        Long supplierId = Long.valueOf(request.get("supplierId").toString());
        String supplierName = request.get("supplierName").toString();
        return purchaseOrderService.updateOrderItemSupplier(itemId, supplierId, supplierName);
    }
    
    @DeleteMapping("/delete/{id}")
    public Result<Void> deletePurchaseOrder(@PathVariable Long id) {
        return purchaseOrderService.deletePurchaseOrder(id);
    }
    
    // 回收站相关接口
    @GetMapping("/recycle/list")
    @RequireRoles({"admin"})
    public Result<Map<String, Object>> getRecycledPurchaseOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return purchaseOrderService.getRecycledPurchaseOrders(keyword, page, pageSize);
    }
    
    @PutMapping("/recycle/restore/{id}")
    @RequireRoles({"admin"})
    public Result<Void> restorePurchaseOrder(@PathVariable Long id) {
        return purchaseOrderService.restorePurchaseOrder(id);
    }
    
    @PutMapping("/recycle/extend/{id}")
    @RequireRoles({"admin"})
    public Result<Void> extendDeleteTime(@PathVariable Long id) {
        return purchaseOrderService.extendDeleteTime(id);
    }
    
    @DeleteMapping("/recycle/delete/{id}")
    @RequireRoles({"admin"})
    public Result<Void> permanentDeletePurchaseOrder(@PathVariable Long id) {
        return purchaseOrderService.permanentDeletePurchaseOrder(id);
    }
    
    // 支付相关接口
    @PostMapping("/payment/{orderId}")
    @RequireRoles({"admin", "purchaser", "buyer"})
    public Result<PaymentRecord> processPayment(@PathVariable Long orderId, @RequestBody Map<String, String> request) {
        String paymentMethod = request.get("paymentMethod");
        String remark = request.get("remark");
        return purchaseOrderService.processPayment(orderId, paymentMethod, remark);
    }
    
    @GetMapping("/payment/records/{orderId}")
    public Result<List<PaymentRecord>> getPaymentRecords(@PathVariable Long orderId) {
        return purchaseOrderService.getPaymentRecordsByOrderId(orderId);
    }
    
    // 物流相关接口
    @PutMapping("/logistics/{orderId}")
    @RequireRoles({"admin", "purchaser", "buyer"})
    public Result<Void> updateLogisticsStatus(@PathVariable Long orderId, @RequestBody Map<String, String> request) {
        String logisticsStatus = request.get("logisticsStatus");
        String logisticsCompany = request.get("logisticsCompany");
        String trackingNumber = request.get("trackingNumber");
        String description = request.get("description");
        return purchaseOrderService.updateLogisticsStatus(orderId, logisticsStatus, logisticsCompany, trackingNumber, description);
    }
    
    @GetMapping("/logistics/records/{orderId}")
    public Result<List<LogisticsRecord>> getLogisticsRecords(@PathVariable Long orderId) {
        return purchaseOrderService.getLogisticsRecordsByOrderId(orderId);
    }
    
    // 统计相关接口
    @GetMapping("/statistics/material/{materialId}")
    public Result<java.math.BigDecimal> getMaterialPurchaseQuantity(@PathVariable Long materialId) {
        return purchaseOrderService.getMaterialPurchaseQuantity(materialId);
    }
    
    @GetMapping("/statistics/materials")
    public Result<List<java.util.Map<String, Object>>> getAllMaterialsPurchaseQuantity() {
        return purchaseOrderService.getAllMaterialsPurchaseQuantity();
    }
    
    // 确认收货接口
    @PutMapping("/receipt/{orderId}")
    public Result<Void> confirmReceipt(@PathVariable Long orderId) {
        return purchaseOrderService.confirmReceipt(orderId);
    }
}
