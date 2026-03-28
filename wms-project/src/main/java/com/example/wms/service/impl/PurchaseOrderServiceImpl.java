package com.example.wms.service.impl;

import com.example.wms.common.Result;
import com.example.wms.entity.*;
import com.example.wms.mapper.*;
import com.example.wms.service.PurchaseOrderService;
import com.example.wms.service.UserBehaviorService;
import com.example.wms.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;
    
    @Autowired
    private PurchaseOrderItemMapper purchaseOrderItemMapper;
    
    @Autowired
    private RequirementMapper requirementMapper;
    
    @Autowired
    private RequirementItemMapper requirementItemMapper;
    
    @Autowired
    private SupplierMapper supplierMapper;
    
    @Autowired
    private PaymentRecordMapper paymentRecordMapper;
    
    @Autowired
    private LogisticsRecordMapper logisticsRecordMapper;
    
    @Autowired
    private UserBehaviorService userBehaviorService;
    
    @Autowired
    private com.example.wms.service.ShippingAddressService shippingAddressService;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private SchemeMapper schemeMapper;
    
    @Autowired
    private SchemeItemMapper schemeItemMapper;
    
    @Autowired
    private NoticeService noticeService;
    
    private Long getCurrentUserId() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                Long userId = (Long) attributes.getRequest().getAttribute("userId");
                return userId;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1L;
    }
    
    @Override
    public Result<Map<String, Object>> getPurchaseOrderList(String keyword, String status, Long creatorId, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        
        List<PurchaseOrder> orders = purchaseOrderMapper.selectList(keyword, status, creatorId, offset, pageSize);
        int total = purchaseOrderMapper.selectCount(keyword, status, creatorId);
        
        Map<String, Object> pageData = new HashMap<>();
        pageData.put("records", orders);
        pageData.put("total", total);
        
        return Result.success(pageData);
    }
    
    @Override
    public Result<PurchaseOrder> getPurchaseOrderDetail(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("采购订单不存在");
        }
        
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectByOrderId(id);
        order.setItems(items);
        
        return Result.success(order);
    }
    
    @Override
    @Transactional
    public Result<Void> createPurchaseOrderFromRequirement(Long requirementId, Long addressId) {
        try {
            System.out.println("=== 开始创建采购订单，需求单ID: " + requirementId + ", 收货地址ID: " + addressId);
            
            Requirement requirement = requirementMapper.selectById(requirementId);
            if (requirement == null) {
                System.out.println("=== 需求单不存在，需求单ID: " + requirementId);
                return Result.error("需求单不存在");
            }
            
            System.out.println("=== 需求单信息: ID=" + requirement.getId() + ", 需求单号=" + requirement.getRequirementCode() + ", 创建者ID=" + requirement.getCreatorId());
            
            PurchaseOrder existingOrder = purchaseOrderMapper.selectByRequirementId(requirementId);
            if (existingOrder != null) {
                System.out.println("=== 该需求单已创建采购订单，采购订单ID: " + existingOrder.getId());
                return Result.error("该需求单已创建采购订单");
            }
            
            List<RequirementItem> requirementItems = requirementItemMapper.selectByRequirementId(requirementId);
            if (requirementItems.isEmpty()) {
                System.out.println("=== 需求单无明细，无法创建采购订单，需求单ID: " + requirementId);
                return Result.error("需求单无明细，无法创建采购订单");
            }
            
            System.out.println("=== 需求单明细数量: " + requirementItems.size());
            
            PurchaseOrder order = new PurchaseOrder();
            order.setRequirementId(requirementId);
            order.setOrderCode("PO" + System.currentTimeMillis());
            order.setStatus("pending");
            order.setCreatorId(requirement.getCreatorId()); // 使用需求单的创建者ID
            order.setCreateTime(new Date());
            order.setOrderDate(new Date());
            
            // 设置收货地址信息
            if (addressId != null) {
                // 获取收货地址
                com.example.wms.entity.ShippingAddress address = shippingAddressService.getShippingAddressById(addressId);
                if (address != null) {
                    order.setShippingAddressId(addressId);
                    order.setConsignee(address.getConsignee());
                    order.setPhone(address.getPhone());
                    order.setShippingAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
                    System.out.println("=== 设置收货地址信息: 收货人=" + address.getConsignee() + ", 电话=" + address.getPhone() + ", 地址=" + order.getShippingAddress());
                } else {
                    System.out.println("=== 未找到收货地址，使用默认值");
                    // 使用默认值
                    order.setShippingAddressId(addressId);
                    order.setConsignee("默认收货人");
                    order.setPhone("13800138000");
                    order.setShippingAddress("默认收货地址");
                }
            }
            
            System.out.println("=== 采购订单信息: 订单号=" + order.getOrderCode() + ", 创建者ID=" + order.getCreatorId());
            
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<PurchaseOrderItem> orderItems = new ArrayList<>();
            
            for (RequirementItem item : requirementItems) {
                System.out.println("=== 处理需求明细: 辅料ID=" + item.getMaterialId() + ", 辅料名称=" + item.getMaterialName() + ", 数量=" + item.getQuantity() + ", 单价=" + item.getPrice() + ", 议价单价=" + item.getPrice());
                
                PurchaseOrderItem orderItem = new PurchaseOrderItem();
                orderItem.setMaterialId(item.getMaterialId());
                orderItem.setMaterialName(item.getMaterialName());
                orderItem.setMaterialCode(item.getMaterialCode());
                orderItem.setSpecification(item.getSpecification());
                orderItem.setQuantity(item.getQuantity() != null ? BigDecimal.valueOf(item.getQuantity()) : BigDecimal.ZERO);
                orderItem.setUnit(item.getUnit());
                
                BigDecimal negotiatedPrice = item.getPrice() != null ? BigDecimal.valueOf(item.getPrice()) : null;
                BigDecimal originalPrice = item.getPrice() != null ? BigDecimal.valueOf(item.getPrice()) : BigDecimal.ZERO;
                BigDecimal unitPrice = negotiatedPrice != null && negotiatedPrice.compareTo(BigDecimal.ZERO) > 0 
                    ? negotiatedPrice : originalPrice;
                orderItem.setUnitPrice(unitPrice);
                orderItem.setTotalPrice(unitPrice.multiply(orderItem.getQuantity()));
                orderItem.setStatus("pending");
                totalAmount = totalAmount.add(orderItem.getTotalPrice());
                orderItems.add(orderItem);
                
                System.out.println("=== 生成订单明细: 辅料名称=" + orderItem.getMaterialName() + ", 数量=" + orderItem.getQuantity() + ", 单价=" + orderItem.getUnitPrice() + ", 总价=" + orderItem.getTotalPrice());
            }
            
            order.setTotalAmount(totalAmount);
            System.out.println("=== 订单总金额: " + totalAmount);
            
            // 不再设置供应商ID，因为数据库表中已删除该字段
            System.out.println("=== 跳过供应商设置，数据库表中已删除supplier_id字段");
            
            System.out.println("=== 准备插入采购订单");
            purchaseOrderMapper.insert(order);
            System.out.println("=== 采购订单插入成功，订单ID: " + order.getId());
            
            for (PurchaseOrderItem item : orderItems) {
                item.setOrderId(order.getId());
            }
            System.out.println("=== 准备插入订单明细，数量：" + orderItems.size());
            purchaseOrderItemMapper.batchInsert(orderItems);
            System.out.println("=== 订单明细插入成功");
            
            // 记录用户采购行为（每个辅料明细记录一次）
            Long userId = order.getCreatorId();
            if (userId != null) {
                try {
                    for (PurchaseOrderItem item : orderItems) {
                        if (item.getMaterialId() != null) {
                            userBehaviorService.recordBehavior(userId, item.getMaterialId(), "purchase");
                            System.out.println("=== 记录采购行为：userId=" + userId + ", materialId=" + item.getMaterialId());
                        }
                    }
                } catch (Exception e) {
                    System.err.println("=== 记录采购行为失败：" + e.getMessage());
                    e.printStackTrace();
                    // 不抛出异常，不影响采购订单创建
                }
            }
            
            System.out.println("=== 采购订单创建成功，订单 ID: " + order.getId());
            return Result.success(null);
        } catch (Exception e) {
            System.out.println("=== 创建采购订单失败，需求单ID: " + requirementId);
            e.printStackTrace();
            return Result.error("创建采购订单失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<Void> updatePurchaseOrderStatus(Long id, String status) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("采购订单不存在");
        }
        
        String oldStatus = order.getStatus();
        purchaseOrderMapper.updateStatus(id, status);
        
        // 发送通知给采购订单的创建者
        try {
            String title = "采购订单状态更新通知";
            String content = "订单号：" + order.getOrderCode() + "\n" +
                           "原状态：" + oldStatus + "\n" +
                           "新状态：" + status + "\n\n" +
                           "您的采购订单状态已更新，请及时查看。";
            String type = "业务通知";
            
            // 发送通知给订单创建者
            Notice notice = new Notice();
            notice.setTitle(title);
            notice.setContent(content);
            notice.setType(type);
            notice.setUserId(order.getCreatorId());
            notice.setRelatedId(order.getId());
            notice.setIsRead(0);
            
            noticeService.createNotice(notice);
            System.out.println("采购订单状态更新通知已发送给用户：" + order.getCreatorId());
        } catch (Exception e) {
            System.err.println("发送采购订单状态更新通知失败：" + e.getMessage());
            e.printStackTrace();
            // 不影响状态更新流程
        }
        
        return Result.success(null);
    }
    
    @Override
    public Result<Void> updateOrderItemStatus(Long itemId, String status) {
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectByOrderId(itemId);
        boolean found = false;
        for (PurchaseOrderItem item : items) {
            if (item.getId().equals(itemId)) {
                found = true;
                break;
            }
        }
        if (!found) {
            return Result.error("订单明细不存在");
        }
        
        purchaseOrderItemMapper.updateStatus(itemId, status);
        return Result.success(null);
    }
    
    @Override
    public Result<Void> updateOrderItemSupplier(Long itemId, Long supplierId, String supplierName) {
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectByOrderId(itemId);
        boolean found = false;
        for (PurchaseOrderItem item : items) {
            if (item.getId().equals(itemId)) {
                found = true;
                break;
            }
        }
        if (!found) {
            return Result.error("订单明细不存在");
        }
        
        purchaseOrderItemMapper.updateSupplier(itemId, supplierId, supplierName);
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<Void> deletePurchaseOrder(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("采购订单不存在");
        }
        
        // 管理员可以删除任何状态的订单
        // 检查订单状态，只有已完成的订单才能被删除
        // if (!"completed".equals(order.getStatus())) {
        //     return Result.error("只能删除已完成的订单");
        // }
        
        // 软删除订单
        purchaseOrderMapper.deleteById(id);
        
        // 删除相关的项目方案
        if (order.getRequirementId() != null) {
            Requirement requirement = requirementMapper.selectById(order.getRequirementId());
            if (requirement != null) {
                // 删除需求单
                requirementItemMapper.deleteByRequirementId(requirement.getId());
                requirementMapper.deleteById(requirement.getId());
                
                // 删除项目方案
                if (requirement.getProjectId() != null) {
                    // 删除项目的所有方案
                List<Scheme> schemes = schemeMapper.getSchemeListByProjectId(requirement.getProjectId());
                for (Scheme scheme : schemes) {
                    schemeItemMapper.deleteSchemeItemsBySchemeId(scheme.getId());
                    schemeMapper.deleteScheme(scheme.getId());
                }
                // 删除项目
                projectMapper.deleteProject(requirement.getProjectId());
                }
            }
        }
        
        return Result.success(null);
    }
    
    @Override
    public Result<Map<String, Object>> getRecycledPurchaseOrders(String keyword, Integer page, Integer pageSize) {
        int offset = (page - 1) * pageSize;
        
        List<PurchaseOrder> orders = purchaseOrderMapper.selectRecycledList(keyword, offset, pageSize);
        int total = purchaseOrderMapper.selectRecycledCount(keyword);
        
        Map<String, Object> pageData = new HashMap<>();
        pageData.put("records", orders);
        pageData.put("total", total);
        
        return Result.success(pageData);
    }
    
    @Override
    public Result<Void> restorePurchaseOrder(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("采购订单不存在");
        }
        
        if (order.getIsDeleted() == null || order.getIsDeleted() != 1) {
            return Result.error("该订单不在回收站中");
        }
        
        purchaseOrderMapper.restoreById(id);
        return Result.success(null);
    }
    
    @Override
    public Result<Void> extendDeleteTime(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("采购订单不存在");
        }
        
        if (order.getIsDeleted() == null || order.getIsDeleted() != 1) {
            return Result.error("该订单不在回收站中");
        }
        
        purchaseOrderMapper.extendDeleteTime(id);
        return Result.success(null);
    }
    
    @Override
    public Result<Void> permanentDeletePurchaseOrder(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            return Result.error("采购订单不存在");
        }
        
        if (order.getIsDeleted() == null || order.getIsDeleted() != 1) {
            return Result.error("该订单不在回收站中");
        }
        
        // 先删除订单明细
        purchaseOrderItemMapper.deleteByOrderId(id);
        // 再永久删除订单
        purchaseOrderMapper.permanentDeleteById(id);
        
        return Result.success(null);
    }
    
    @Override
    @Transactional
    public Result<PaymentRecord> processPayment(Long orderId, String paymentMethod, String remark) {
        try {
            PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("采购订单不存在");
            }
            
            if (order.getPaymentStatus() != null && "paid".equals(order.getPaymentStatus())) {
                return Result.error("该订单已支付");
            }
            
            // 模拟支付过程
            PaymentRecord paymentRecord = new PaymentRecord();
            paymentRecord.setOrderId(orderId);
            paymentRecord.setOrderCode(order.getOrderCode());
            paymentRecord.setAmount(order.getTotalAmount());
            paymentRecord.setPaymentMethod(paymentMethod);
            paymentRecord.setPaymentStatus("success");
            paymentRecord.setTransactionId("TRX" + System.currentTimeMillis());
            paymentRecord.setPaymentTime(new Date());
            paymentRecord.setRemark(remark);
            paymentRecord.setCreateTime(new Date());
            
            paymentRecordMapper.insert(paymentRecord);
            
            // 更新订单支付状态
            order.setPaymentStatus("paid");
            order.setPaymentMethod(paymentMethod);
            order.setPaymentTime(new Date());
            order.setTransactionId(paymentRecord.getTransactionId());
            purchaseOrderMapper.updateById(order);
            
            // 支付成功后向所有业务员发送通知
            try {
                String title = "支付成功通知";
                String content = "订单号：" + order.getOrderCode() + "\n" +
                               "支付金额：" + order.getTotalAmount() + "\n" +
                               "支付时间：" + new Date() + "\n" +
                               "支付方式：" + paymentMethod + "\n\n" +
                               "订单已支付成功，等待发货。";
                String type = "payment";
                
                // 发送通知给所有业务员
                noticeService.sendNoticeToSalesmen(title, content, type, order.getId());
                System.out.println("支付成功通知已发送给所有业务员");
            } catch (Exception e) {
                System.err.println("发送支付成功通知失败：" + e.getMessage());
                e.printStackTrace();
                // 不影响支付流程
            }
            
            return Result.success(paymentRecord);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("支付处理失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<List<PaymentRecord>> getPaymentRecordsByOrderId(Long orderId) {
        List<PaymentRecord> records = paymentRecordMapper.selectByOrderId(orderId);
        return Result.success(records);
    }
    
    @Override
    @Transactional
    public Result<Void> updateLogisticsStatus(Long orderId, String logisticsStatus, String logisticsCompany, String trackingNumber, String description) {
        try {
            PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("采购订单不存在");
            }
            
            // 创建物流记录
            LogisticsRecord logisticsRecord = new LogisticsRecord();
            logisticsRecord.setOrderId(orderId);
            logisticsRecord.setOrderCode(order.getOrderCode());
            logisticsRecord.setLogisticsCompany(logisticsCompany);
            logisticsRecord.setTrackingNumber(trackingNumber);
            logisticsRecord.setStatus(logisticsStatus);
            logisticsRecord.setDescription(description);
            logisticsRecord.setCreateTime(new Date());
            
            logisticsRecordMapper.insert(logisticsRecord);
            
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("物流状态更新失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<List<LogisticsRecord>> getLogisticsRecordsByOrderId(Long orderId) {
        List<LogisticsRecord> records = logisticsRecordMapper.selectByOrderId(orderId);
        return Result.success(records);
    }
    
    @Override
    public Result<BigDecimal> getMaterialPurchaseQuantity(Long materialId) {
        try {
            BigDecimal quantity = purchaseOrderItemMapper.countMaterialQuantity(materialId);
            return Result.success(quantity);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("统计辅料成交数量失败: " + e.getMessage());
        }
    }
    
    @Override
    public Result<List<Map<String, Object>>> getAllMaterialsPurchaseQuantity() {
        try {
            List<Map<String, Object>> result = purchaseOrderItemMapper.countAllMaterialsQuantity();
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("统计所有辅料成交数量失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public Result<Void> confirmReceipt(Long orderId) {
        try {
            PurchaseOrder order = purchaseOrderMapper.selectById(orderId);
            if (order == null) {
                return Result.error("采购订单不存在");
            }
            
            if (!"delivered".equals(order.getStatus())) {
                return Result.error("只有已送达的订单才能确认收货");
            }
            
            // 更新订单状态为已完成
            order.setStatus("completed");
            order.setCompletionTime(new Date());
            purchaseOrderMapper.updateById(order);
            
            // 发送确认收货通知给订单创建者
            try {
                String title = "采购订单确认收货通知";
                String content = "订单号：" + order.getOrderCode() + "\n" +
                               "订单状态：已完成\n\n" +
                               "您的采购订单已确认收货，订单流程已完成。";
                String type = "业务通知";
                
                // 发送通知给订单创建者
                Notice notice = new Notice();
                notice.setTitle(title);
                notice.setContent(content);
                notice.setType(type);
                notice.setUserId(order.getCreatorId());
                notice.setRelatedId(order.getId());
                notice.setIsRead(0);
                
                noticeService.createNotice(notice);
                System.out.println("采购订单确认收货通知已发送给用户：" + order.getCreatorId());
            } catch (Exception e) {
                System.err.println("发送采购订单确认收货通知失败：" + e.getMessage());
                e.printStackTrace();
                // 不影响确认收货流程
            }
            
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("确认收货失败: " + e.getMessage());
        }
    }
}
