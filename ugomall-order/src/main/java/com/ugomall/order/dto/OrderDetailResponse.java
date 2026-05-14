package com.ugomall.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderDetailResponse {

    private Long id;

    private Long productId;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private Integer status;
}
