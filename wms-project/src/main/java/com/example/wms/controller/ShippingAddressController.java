package com.example.wms.controller;

import com.example.wms.entity.ShippingAddress;
import com.example.wms.service.ShippingAddressService;
import com.example.wms.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 收货地址控制器
 */
@RestController
@RequestMapping("/shipping-address")
public class ShippingAddressController {

    @Autowired
    private ShippingAddressService shippingAddressService;

    /**
     * 根据ID查询收货地址
     */
    @GetMapping("/getById/{id}")
    public Result<ShippingAddress> getById(@PathVariable Long id) {
        ShippingAddress shippingAddress = shippingAddressService.getShippingAddressById(id);
        return Result.success(shippingAddress);
    }

    /**
     * 根据用户ID查询收货地址列表
     */
    @GetMapping("/getByUserId/{userId}")
    public Result<List<ShippingAddress>> getByUserId(@PathVariable Long userId) {
        List<ShippingAddress> shippingAddresses = shippingAddressService.getShippingAddressesByUserId(userId);
        return Result.success(shippingAddresses);
    }

    /**
     * 查询用户的默认收货地址
     */
    @GetMapping("/getDefault/{userId}")
    public Result<ShippingAddress> getDefault(@PathVariable Long userId) {
        ShippingAddress shippingAddress = shippingAddressService.getDefaultShippingAddressByUserId(userId);
        return Result.success(shippingAddress);
    }

    /**
     * 添加收货地址
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody ShippingAddress shippingAddress) {
        shippingAddressService.addShippingAddress(shippingAddress);
        return Result.success("添加成功");
    }

    /**
     * 更新收货地址
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody ShippingAddress shippingAddress) {
        shippingAddressService.updateShippingAddress(shippingAddress);
        return Result.success("更新成功");
    }

    /**
     * 删除收货地址
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        shippingAddressService.deleteShippingAddress(id);
        return Result.success("删除成功");
    }

    /**
     * 设置默认收货地址
     */
    @PutMapping("/setDefault/{id}/{userId}")
    public Result<?> setDefault(@PathVariable Long id, @PathVariable Long userId) {
        shippingAddressService.setDefaultShippingAddress(id, userId);
        return Result.success("设置成功");
    }
}