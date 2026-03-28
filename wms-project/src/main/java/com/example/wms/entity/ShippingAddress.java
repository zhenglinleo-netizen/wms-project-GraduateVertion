package com.example.wms.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 收货地址实体类
 */
@Data
public class ShippingAddress {
    private Long id;
    private Long userId;
    private String consignee;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String detailAddress;
    private Integer isDefault;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}