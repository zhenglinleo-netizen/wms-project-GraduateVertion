package com.example.wms.service.impl;

import com.example.wms.entity.Inventory;
import com.example.wms.entity.Notice;
import com.example.wms.entity.Product;
import com.example.wms.mapper.InventoryMapper;
import com.example.wms.mapper.ProductMapper;
import com.example.wms.service.InventoryService;
import com.example.wms.service.InventoryLogService;
import com.example.wms.service.NoticeService;
import com.example.wms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private NoticeService noticeService;
    
    @Autowired
    private UserService userService;

    @Autowired
    private InventoryLogService inventoryLogService;

    @Override
    public List<Inventory> getAllInventories() {
        return inventoryMapper.selectAll();
    }

    @Override
    public List<Inventory> getInventoriesByProduct(Long productId) {
        return inventoryMapper.selectByProductId(productId);
    }

    @Override
    public Inventory getInventory(Long productId) {
        return inventoryMapper.selectByProductId(productId).stream().findFirst().orElse(null);
    }
    
    @Override
    public void updateInventory(Inventory inventory, String reason) {
        // 根据productId查询product
        Product product = productMapper.selectById(inventory.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        
        // 检查是否已存在库存记录（不依赖仓库ID）
        List<Inventory> existingInventories = inventoryMapper.selectByProductId(inventory.getProductId());
        Inventory existingInventory = existingInventories.stream().findFirst().orElse(null);
        
        BigDecimal beforeStock = BigDecimal.ZERO;
        if (existingInventory != null) {
            // 记录操作前库存
            beforeStock = existingInventory.getQuantity();
            // 如果存在，直接更新库存数量
            existingInventory.setQuantity(inventory.getQuantity());
            // 更新预警阈值
            if (inventory.getAlertThreshold() != null) {
                existingInventory.setAlertThreshold(inventory.getAlertThreshold());
            }
            inventoryMapper.update(existingInventory);
        } else {
            // 如果不存在，创建新的库存记录
            Inventory newInventory = new Inventory();
            newInventory.setWarehouseId(inventory.getWarehouseId() != null ? inventory.getWarehouseId() : 1L); // 默认仓库ID
            newInventory.setProductId(inventory.getProductId());
            newInventory.setQuantity(inventory.getQuantity());
            newInventory.setAlertThreshold(inventory.getAlertThreshold() != null ? inventory.getAlertThreshold() : BigDecimal.ZERO);
            inventoryMapper.insert(newInventory);
        }
        
        // 记录库存操作日志
        String operationType = beforeStock.compareTo(inventory.getQuantity()) < 0 ? "increase" : "decrease";
        BigDecimal quantity = inventory.getQuantity().subtract(beforeStock).abs();
        
        // 获取当前用户信息
        Long currentUserId = getCurrentUserId();
        String currentUserName = getCurrentUserName();
        String currentUserRole = getCurrentUserRole();
        
        // 保留原始操作原因，不进行覆盖
        String detailedReason = reason;
        
        inventoryLogService.recordInventoryLog(
                product.getId(),
                product.getProductCode(),
                product.getName(),
                quantity,
                operationType,
                beforeStock,
                inventory.getQuantity(),
                currentUserId,
                currentUserName,
                detailedReason
        );
        
        // 检查库存是否超出阈值范围，发送预警通知
        checkInventoryThreshold(product.getId(), inventory.getQuantity());
    }
    
    /**
     * 检查库存是否超出阈值范围，发送预警通知
     */
    private void checkInventoryThreshold(Long productId, BigDecimal quantity) {
        // 获取库存记录，使用新的 alert_threshold 字段
        List<Inventory> inventories = inventoryMapper.selectByProductId(productId);
        Inventory inventory = inventories.stream().findFirst().orElse(null);
        if (inventory == null) {
            return;
        }
        
        // 获取预警阈值
        BigDecimal alertThreshold = inventory.getAlertThreshold() != null ? inventory.getAlertThreshold() : new BigDecimal(100);
        
        // 检查库存是否低于预警阈值
        if (quantity.compareTo(alertThreshold) < 0) {
            // 库存低于预警阈值，发送预警通知
            Product product = productMapper.selectById(productId);
            if (product != null) {
                sendInventoryAlert(product, quantity, alertThreshold, new BigDecimal(50), "库存低于预警阈值");
            }
        }
    }
    
    /**
     * 发送库存预警通知
     */
    private void sendInventoryAlert(Product product, BigDecimal quantity, BigDecimal stockThreshold, BigDecimal alertRange, String alertType) {
        // 创建通知内容
        String content = String.format("%s：%s，当前库存：%s，库存预警阈值：%s，预警范围：±%s", 
                alertType, product.getName(), quantity, stockThreshold, alertRange);
        
        // 发送通知给所有管理员用户和业务员
        noticeService.sendNoticeToAdmins("库存预警", content, "warning", product.getId());
        noticeService.sendNoticeToSalesmen("库存预警", content, "warning", product.getId());
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                Long userId = (Long) attributes.getRequest().getAttribute("userId");
                return userId != null ? userId : 1L;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1L;
    }

    /**
     * 获取当前用户姓名
     */
    private String getCurrentUserName() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                String userName = (String) attributes.getRequest().getAttribute("username");
                return userName != null ? userName : "系统";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "系统";
    }
    
    /**
     * 获取当前用户角色
     */
    private String getCurrentUserRole() {
        try {
            org.springframework.web.context.request.ServletRequestAttributes attributes = 
                (org.springframework.web.context.request.ServletRequestAttributes) 
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                String role = (String) attributes.getRequest().getAttribute("role");
                return role != null ? role : "system";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "system";
    }
}




