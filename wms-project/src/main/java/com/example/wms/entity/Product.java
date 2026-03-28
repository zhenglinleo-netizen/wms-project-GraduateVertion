package com.example.wms.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体类
 */
@Data
public class Product {
    private Long id;
    private Long categoryId;
    private Long supplierId;
    private String productCode;
    private String productName;
    private String category;
    private String type;
    private String material;
    private String color;
    private String style;
    private String specification;
    private String unit;
    private BigDecimal price;
    private String description;
    private Integer expectedDeliveryDays;
    private Integer status;
    private String fileHash;
    private String imageUrl;
    private String images;
    private Float similarity;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private BigDecimal stock;
    private Integer minStock;
    private BigDecimal maxStock;
    private BigDecimal stockThreshold;
    private BigDecimal alertThreshold;
    private Integer alertRange;
    
    // 为了兼容getName()方法的调用
    public String getName() {
        return this.productName;
    }
}




