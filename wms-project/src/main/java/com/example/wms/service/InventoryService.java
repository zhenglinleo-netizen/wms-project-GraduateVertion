package com.example.wms.service;

import com.example.wms.entity.Inventory;
import java.util.List;

public interface InventoryService {
    List<Inventory> getAllInventories();

    List<Inventory> getInventoriesByProduct(Long productId);

    Inventory getInventory(Long productId);

    void updateInventory(Inventory inventory, String reason);
}




