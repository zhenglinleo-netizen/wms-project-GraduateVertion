package com.example.wms.entity;

import lombok.Data;

@Data
public class SearchRequest {
    private String text;
    private Integer limit;
    private Double threshold;
}