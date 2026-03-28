package com.example.wms.service.impl;

import com.example.wms.entity.*;
import com.example.wms.mapper.*;
import com.example.wms.service.PurchaseCartService;
import com.example.wms.service.RequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Service
public class PurchaseCartServiceImpl implements PurchaseCartService {

    @Autowired
    private PurchaseCartMapper purchaseCartMapper;

    @Autowired
    private PurchaseCartItemMapper purchaseCartItemMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private SchemeMapper schemeMapper;

    @Autowired
    private SchemeItemMapper schemeItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RequirementService requirementService;

    @Override
    public PurchaseCart getActiveCart(Integer userId) {
        PurchaseCart cart = purchaseCartMapper.selectActiveByUserId(userId);
        if (cart == null) {
            cart = createCart(userId);
        }
        return cart;
    }

    @Override
    public PurchaseCart createCart(Integer userId) {
        PurchaseCart cart = new PurchaseCart();
        cart.setUserId(userId);
        cart.setStatus("active");
        cart.setCreatedAt(new Date());
        cart.setUpdatedAt(new Date());
        purchaseCartMapper.insert(cart);
        return cart;
    }

    @Override
    public PurchaseCart updateCartStatus(Integer cartId, String status) {
        PurchaseCart cart = purchaseCartMapper.selectById(cartId);
        if (cart != null) {
            cart.setStatus(status);
            cart.setUpdatedAt(new Date());
            purchaseCartMapper.update(cart);
        }
        return cart;
    }

    @Override
    public void deleteCart(Integer cartId) {
        purchaseCartItemMapper.deleteByCartId(cartId);
        purchaseCartMapper.deleteById(cartId);
    }

    @Override
    public List<PurchaseCart> getCartsByUserId(Integer userId) {
        return purchaseCartMapper.selectByUserId(userId);
    }

    @Override
    public PurchaseCartItem addItem(Integer cartId, Integer productId, Integer quantity, Double unitPrice) {
        PurchaseCartItem existingItem = purchaseCartItemMapper.selectByCartIdAndProductId(cartId, productId);
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            existingItem.setTotalPrice(existingItem.getUnitPrice().multiply(BigDecimal.valueOf(existingItem.getQuantity())));
            purchaseCartItemMapper.update(existingItem);
            return existingItem;
        } else {
            PurchaseCartItem item = new PurchaseCartItem();
            item.setCartId(cartId);
            item.setProductId(productId);
            item.setQuantity(quantity);
            item.setUnitPrice(BigDecimal.valueOf(unitPrice));
            item.setTotalPrice(BigDecimal.valueOf(unitPrice).multiply(BigDecimal.valueOf(quantity)));
            purchaseCartItemMapper.insert(item);
            return item;
        }
    }

    @Override
    public PurchaseCartItem updateItem(Integer itemId, Integer quantity) {
        PurchaseCartItem item = purchaseCartItemMapper.selectById(itemId);
        if (item != null) {
            item.setQuantity(quantity);
            item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
            purchaseCartItemMapper.update(item);
        }
        return item;
    }

    @Override
    public void removeItem(Integer itemId) {
        purchaseCartItemMapper.deleteById(itemId);
    }

    @Override
    public List<Map<String, Object>> getItemsByCartId(Integer cartId) {
        List<PurchaseCartItem> items = purchaseCartItemMapper.selectByCartId(cartId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (PurchaseCartItem item : items) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("id", item.getId());
            itemMap.put("cartId", item.getCartId());
            itemMap.put("productId", item.getProductId());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("unitPrice", item.getUnitPrice());
            itemMap.put("totalPrice", item.getTotalPrice());
            
            // 查询辅料信息
            Product product = productMapper.selectById(item.getProductId().longValue());
            if (product != null) {
                itemMap.put("materialName", product.getProductName());
                itemMap.put("materialCode", product.getProductCode());
                itemMap.put("unit", product.getUnit());
                itemMap.put("price", product.getPrice());
                itemMap.put("imageUrl", product.getImageUrl()); // 添加图片URL
                itemMap.put("purpose", ""); // 默认用途为空
                itemMap.put("status", "待处理"); // 默认状态为待处理
            }
            
            result.add(itemMap);
        }
        
        return result;
    }

    @Override
    @Transactional
    public Long generateProjectScheme(Integer cartId, String projectName) {
        PurchaseCart cart = purchaseCartMapper.selectById(cartId);
        if (cart == null) {
            throw new RuntimeException("采购车不存在");
        }

        List<PurchaseCartItem> items = purchaseCartItemMapper.selectByCartId(cartId);
        if (items.isEmpty()) {
            throw new RuntimeException("采购车为空");
        }

        return generateProjectScheme(cart, projectName, items);
    }

    @Override
    @Transactional
    public Long generateProjectScheme(Integer cartId, String projectName, List<Integer> itemIds) {
        PurchaseCart cart = purchaseCartMapper.selectById(cartId);
        if (cart == null) {
            throw new RuntimeException("采购车不存在");
        }

        if (itemIds == null || itemIds.isEmpty()) {
            throw new RuntimeException("请选择要生成项目方案的辅料");
        }

        List<PurchaseCartItem> items = new ArrayList<>();
        for (Integer itemId : itemIds) {
            PurchaseCartItem item = purchaseCartItemMapper.selectById(itemId);
            if (item != null && item.getCartId().equals(cartId)) {
                items.add(item);
            }
        }

        if (items.isEmpty()) {
            throw new RuntimeException("未找到选中的辅料");
        }

        return generateProjectScheme(cart, projectName, items);
    }

    private Long generateProjectScheme(PurchaseCart cart, String projectName, List<PurchaseCartItem> items) {
        Project project = new Project();
        project.setProjectName(projectName);
        project.setProjectCode("PROJ" + System.currentTimeMillis()); // 生成唯一的项目编码
        project.setOwnerId(cart.getUserId().longValue());
        project.setStatus("已完成");
        projectMapper.addProject(project);

        Scheme scheme = new Scheme();
        scheme.setProjectId(project.getId());
        scheme.setSchemeCode("SCH" + System.currentTimeMillis()); // 生成唯一的方案编码
        scheme.setSchemeName("快速采购");
        scheme.setCreatorId(cart.getUserId().longValue()); // 设置创建者ID
        scheme.setStatus("待确定");
        schemeMapper.addScheme(scheme);

        for (PurchaseCartItem item : items) {
            Product product = productMapper.selectById(item.getProductId().longValue());
            if (product != null) {
                SchemeItem schemeItem = new SchemeItem();
                schemeItem.setSchemeId(scheme.getId());
                schemeItem.setMaterialId(item.getProductId().longValue());
                schemeItem.setQuantity(item.getQuantity().doubleValue());
                schemeItem.setPrice(item.getUnitPrice().doubleValue());
                schemeItem.setUnit(product.getUnit());
                schemeItem.setProductName(product.getProductName());
                schemeItem.setProductCode(product.getProductCode());
                schemeItem.setCategory(product.getCategory());
                schemeItem.setSpecification(product.getSpecification());
                schemeItemMapper.addSchemeItem(schemeItem);
            }
        }

        // 不要将采购车标记为已完成，保留未选中的辅料
        // cart.setStatus("completed");
        // cart.setUpdatedAt(new Date());
        // purchaseCartMapper.update(cart);

        // 自动创建采购需求单
        requirementService.createRequirementFromScheme(scheme.getId());

        return project.getId();
    }
}
