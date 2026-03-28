package com.example.wms.mapper;

import com.example.wms.entity.ShippingAddress;
import java.util.List;

/**
 * 收货地址Mapper接口
 */
public interface ShippingAddressMapper {
    /**
     * 根据ID查询收货地址
     */
    ShippingAddress selectById(Long id);

    /**
     * 根据用户ID查询收货地址列表
     */
    List<ShippingAddress> selectByUserId(Long userId);

    /**
     * 查询用户的默认收货地址
     */
    ShippingAddress selectDefaultByUserId(Long userId);

    /**
     * 插入收货地址
     */
    int insert(ShippingAddress shippingAddress);

    /**
     * 更新收货地址
     */
    int update(ShippingAddress shippingAddress);

    /**
     * 删除收货地址
     */
    int deleteById(Long id);

    /**
     * 将用户的所有收货地址设置为非默认
     */
    int updateAllNonDefaultByUserId(Long userId);
}