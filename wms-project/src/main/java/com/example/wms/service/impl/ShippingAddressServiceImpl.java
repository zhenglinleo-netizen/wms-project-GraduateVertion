package com.example.wms.service.impl;

import com.example.wms.entity.ShippingAddress;
import com.example.wms.mapper.ShippingAddressMapper;
import com.example.wms.service.ShippingAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 收货地址服务实现类
 */
@Service
public class ShippingAddressServiceImpl implements ShippingAddressService {

    @Autowired
    private ShippingAddressMapper shippingAddressMapper;

    @Override
    public ShippingAddress getShippingAddressById(Long id) {
        return shippingAddressMapper.selectById(id);
    }

    @Override
    public List<ShippingAddress> getShippingAddressesByUserId(Long userId) {
        return shippingAddressMapper.selectByUserId(userId);
    }

    @Override
    public ShippingAddress getDefaultShippingAddressByUserId(Long userId) {
        return shippingAddressMapper.selectDefaultByUserId(userId);
    }

    @Override
    public void addShippingAddress(ShippingAddress shippingAddress) {
        // 如果是默认地址，先将用户的所有地址设置为非默认
        if (shippingAddress.getIsDefault() != null && shippingAddress.getIsDefault() == 1) {
            shippingAddressMapper.updateAllNonDefaultByUserId(shippingAddress.getUserId());
        }
        shippingAddressMapper.insert(shippingAddress);
    }

    @Override
    public void updateShippingAddress(ShippingAddress shippingAddress) {
        // 如果是默认地址，先将用户的所有地址设置为非默认
        if (shippingAddress.getIsDefault() != null && shippingAddress.getIsDefault() == 1) {
            shippingAddressMapper.updateAllNonDefaultByUserId(shippingAddress.getUserId());
        }
        shippingAddressMapper.update(shippingAddress);
    }

    @Override
    public void deleteShippingAddress(Long id) {
        shippingAddressMapper.deleteById(id);
    }

    @Override
    public void setDefaultShippingAddress(Long id, Long userId) {
        // 先将用户的所有地址设置为非默认
        shippingAddressMapper.updateAllNonDefaultByUserId(userId);
        // 将指定地址设置为默认
        ShippingAddress shippingAddress = new ShippingAddress();
        shippingAddress.setId(id);
        shippingAddress.setIsDefault(1);
        shippingAddressMapper.update(shippingAddress);
    }
}