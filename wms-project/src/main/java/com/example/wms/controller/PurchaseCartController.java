package com.example.wms.controller;

import com.example.wms.common.Result;
import com.example.wms.entity.PurchaseCart;
import com.example.wms.entity.PurchaseCartItem;
import com.example.wms.service.PurchaseCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase-cart")
public class PurchaseCartController {

    @Autowired
    private PurchaseCartService purchaseCartService;

    @GetMapping("/active")
    public Result<PurchaseCart> getActiveCart(@RequestParam Integer userId) {
        PurchaseCart cart = purchaseCartService.getActiveCart(userId);
        return Result.success(cart);
    }

    @PostMapping("/item")
    public Result<PurchaseCartItem> addItem(@RequestParam Integer cartId, @RequestParam Integer productId, @RequestParam Integer quantity, @RequestParam Double unitPrice) {
        PurchaseCartItem item = purchaseCartService.addItem(cartId, productId, quantity, unitPrice);
        return Result.success(item);
    }

    @PutMapping("/item/{id}")
    public Result<PurchaseCartItem> updateItem(@PathVariable Integer id, @RequestParam Integer quantity) {
        PurchaseCartItem item = purchaseCartService.updateItem(id, quantity);
        return Result.success(item);
    }

    @DeleteMapping("/item/{id}")
    public Result<Void> removeItem(@PathVariable Integer id) {
        purchaseCartService.removeItem(id);
        return Result.success(null);
    }

    @GetMapping("/items")
    public Result<List<Map<String, Object>>> getItems(@RequestParam Integer cartId) {
        List<Map<String, Object>> items = purchaseCartService.getItemsByCartId(cartId);
        return Result.success(items);
    }

    @PostMapping("/generate-scheme")
    public Result<Long> generateProjectScheme(@RequestBody Map<String, Object> request) {
        Integer cartId = (Integer) request.get("cartId");
        String projectName = (String) request.get("projectName");
        List<Integer> itemIds = (List<Integer>) request.get("itemIds");
        Long projectId = purchaseCartService.generateProjectScheme(cartId, projectName, itemIds);
        return Result.success(projectId);
    }

    @GetMapping("/user")
    public Result<List<PurchaseCart>> getCartsByUserId(@RequestParam Integer userId) {
        List<PurchaseCart> carts = purchaseCartService.getCartsByUserId(userId);
        return Result.success(carts);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCart(@PathVariable Integer id) {
        purchaseCartService.deleteCart(id);
        return Result.success(null);
    }
}
