package com.ugomall.product.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDetailResponse {

    private Long id;

    private String name;

    private BigDecimal price;

    private Integer stock;

    private Integer status;
}
