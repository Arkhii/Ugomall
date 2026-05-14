package com.ugomall.payment.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import com.ugomall.payment.client.OrderClient;
import com.ugomall.payment.dto.PaymentCreateRequest;
import com.ugomall.payment.dto.PaymentCreateResponse;
import com.ugomall.payment.dto.PaymentDetailResponse;
import com.ugomall.payment.entity.PaymentEntity;
import com.ugomall.payment.mapper.PaymentMapper;
import com.ugomall.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, PaymentEntity> implements PaymentService {

    private static final int PAYMENT_STATUS_CREATED = 1;
    private static final int PAYMENT_STATUS_SUCCESS = 2;

    private final OrderClient orderClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentCreateResponse create(Long userId, PaymentCreateRequest request) {
        PaymentEntity entity = new PaymentEntity();
        entity.setPaymentNo(generatePaymentNo());
        entity.setUserId(userId);
        entity.setOrderId(request.getOrderId());
        entity.setAmount(request.getAmount());
        entity.setChannel(request.getChannel());
        entity.setStatus(PAYMENT_STATUS_CREATED);
        save(entity);
        return new PaymentCreateResponse(entity.getPaymentNo());
    }

    @Override
    public PaymentDetailResponse getDetail(Long userId, String paymentNo) {
        PaymentEntity entity = lambdaQuery()
                .eq(PaymentEntity::getUserId, userId)
                .eq(PaymentEntity::getPaymentNo, paymentNo)
                .one();
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "payment not found");
        }
        return toDetail(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markSuccess(String paymentNo) {
        PaymentEntity entity = lambdaQuery()
                .eq(PaymentEntity::getPaymentNo, paymentNo)
                .one();
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "payment not found");
        }
        if (entity.getStatus() != null && entity.getStatus() == PAYMENT_STATUS_SUCCESS) {
            return;
        }
        if (entity.getStatus() == null || entity.getStatus() != PAYMENT_STATUS_CREATED) {
            throw new BusinessException(ResultCode.PAY_FAIL, "invalid payment status");
        }

        try {
            orderClient.markPaid(entity.getOrderId());
        } catch (Exception e) {
            throw new BusinessException(ResultCode.PAY_FAIL, "mark order paid failed");
        }
        entity.setStatus(PAYMENT_STATUS_SUCCESS);
        updateById(entity);
    }

    private String generatePaymentNo() {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        int random = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "P" + ts + random;
    }

    private PaymentDetailResponse toDetail(PaymentEntity entity) {
        PaymentDetailResponse response = new PaymentDetailResponse();
        response.setPaymentNo(entity.getPaymentNo());
        response.setOrderId(entity.getOrderId());
        response.setAmount(entity.getAmount());
        response.setChannel(entity.getChannel());
        response.setStatus(entity.getStatus());
        return response;
    }
}
