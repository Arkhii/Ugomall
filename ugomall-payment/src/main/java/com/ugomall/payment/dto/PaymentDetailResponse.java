package com.ugomall.payment.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentDetailResponse {

    private String paymentNo;

    private Long orderId;

    private BigDecimal amount;

    private String channel;

    private Integer status;
}
