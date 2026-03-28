package com.example.wms.service;

import com.example.wms.entity.PurchaseCart;
import com.example.wms.entity.PurchaseCartItem;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public interface PurchaseCartService {
    PurchaseCart getActiveCart(Integer userId);
    PurchaseCart createCart(Integer userId);
    PurchaseCart updateCartStatus(Integer cartId, String status);
    void deleteCart(Integer cartId);
    List<PurchaseCart> getCartsByUserId(Integer userId);

    PurchaseCartItem addItem(Integer cartId, Integer productId, Integer quantity, Double unitPrice);
    PurchaseCartItem updateItem(Integer itemId, Integer quantity);
    void removeItem(Integer itemId);
    List<Map<String, Object>> getItemsByCartId(Integer cartId);

    Long generateProjectScheme(Integer cartId, String projectName);
    Long generateProjectScheme(Integer cartId, String projectName, List<Integer> itemIds);
}
