package com.ugomall.payment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ugomall.payment.dto.PaymentCreateRequest;
import com.ugomall.payment.dto.PaymentCreateResponse;
import com.ugomall.payment.dto.PaymentDetailResponse;
import com.ugomall.payment.entity.PaymentEntity;

public interface PaymentService extends IService<PaymentEntity> {

    PaymentCreateResponse create(Long userId, PaymentCreateRequest request);

    PaymentDetailResponse getDetail(Long userId, String paymentNo);

    void markSuccess(String paymentNo);
}
