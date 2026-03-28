package com.example.wms.service;

import com.example.wms.entity.ShippingAddress;
import java.util.List;

/**
 * 收货地址服务接口
 */
public interface ShippingAddressService {
    /**
     * 根据ID查询收货地址
     */
    ShippingAddress getShippingAddressById(Long id);

    /**
     * 根据用户ID查询收货地址列表
     */
    List<ShippingAddress> getShippingAddressesByUserId(Long userId);

    /**
     * 查询用户的默认收货地址
     */
    ShippingAddress getDefaultShippingAddressByUserId(Long userId);

    /**
     * 添加收货地址
     */
    void addShippingAddress(ShippingAddress shippingAddress);

    /**
     * 更新收货地址
     */
    void updateShippingAddress(ShippingAddress shippingAddress);

    /**
     * 删除收货地址
     */
    void deleteShippingAddress(Long id);

    /**
     * 设置默认收货地址
     */
    void setDefaultShippingAddress(Long id, Long userId);
}