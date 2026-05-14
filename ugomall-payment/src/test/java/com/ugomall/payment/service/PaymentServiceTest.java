package com.ugomall.payment.service;

import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import com.ugomall.payment.client.OrderClient;
import com.ugomall.payment.dto.PaymentCreateRequest;
import com.ugomall.payment.dto.PaymentCreateResponse;
import com.ugomall.payment.dto.PaymentDetailResponse;
import com.ugomall.payment.entity.PaymentEntity;
import com.ugomall.payment.mapper.PaymentMapper;
import com.ugomall.payment.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private OrderClient orderClient;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceImpl(orderClient);
        ReflectionTestUtils.setField(paymentService, "baseMapper", paymentMapper);
    }

    @Test
    void createShouldPersistPayment() {
        when(paymentMapper.insert(any(PaymentEntity.class))).thenAnswer(invocation -> {
            PaymentEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        PaymentCreateRequest request = new PaymentCreateRequest();
        request.setOrderId(3001L);
        request.setAmount(new BigDecimal("199.80"));
        request.setChannel("ALIPAY");

        PaymentCreateResponse response = paymentService.create(2001L, request);

        assertNotNull(response.getPaymentNo());
        ArgumentCaptor<PaymentEntity> captor = ArgumentCaptor.forClass(PaymentEntity.class);
        verify(paymentMapper).insert(captor.capture());
        PaymentEntity saved = captor.getValue();
        assertEquals(2001L, saved.getUserId());
        assertEquals(3001L, saved.getOrderId());
        assertEquals(new BigDecimal("199.80"), saved.getAmount());
        assertEquals("ALIPAY", saved.getChannel());
        assertEquals(1, saved.getStatus());
    }

    @Test
    void getDetailShouldThrowWhenNotFound() {
        when(paymentMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> paymentService.getDetail(2001L, "P0001"));

        assertEquals(ResultCode.NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    void markSuccessShouldCallOrderAndUpdateStatus() {
        PaymentEntity entity = new PaymentEntity();
        entity.setId(1L);
        entity.setPaymentNo("P0001");
        entity.setOrderId(3001L);
        entity.setStatus(1);
        when(paymentMapper.selectOne(any())).thenReturn(entity);
        when(paymentMapper.updateById(any(PaymentEntity.class))).thenReturn(1);

        paymentService.markSuccess("P0001");

        verify(orderClient).markPaid(3001L);
        ArgumentCaptor<PaymentEntity> captor = ArgumentCaptor.forClass(PaymentEntity.class);
        verify(paymentMapper).updateById(captor.capture());
        assertEquals(2, captor.getValue().getStatus());
    }

    @Test
    void markSuccessShouldBeIdempotentWhenAlreadySuccess() {
        PaymentEntity entity = new PaymentEntity();
        entity.setId(1L);
        entity.setPaymentNo("P0001");
        entity.setOrderId(3001L);
        entity.setStatus(2);
        when(paymentMapper.selectOne(any())).thenReturn(entity);

        paymentService.markSuccess("P0001");

        verify(orderClient, never()).markPaid(any());
        verify(paymentMapper, never()).updateById(any(PaymentEntity.class));
    }

    @Test
    void getDetailShouldReturnPaymentInfo() {
        PaymentEntity entity = new PaymentEntity();
        entity.setPaymentNo("P0001");
        entity.setOrderId(3001L);
        entity.setAmount(new BigDecimal("199.80"));
        entity.setChannel("ALIPAY");
        entity.setStatus(1);
        when(paymentMapper.selectOne(any())).thenReturn(entity);

        PaymentDetailResponse response = paymentService.getDetail(2001L, "P0001");

        assertEquals("P0001", response.getPaymentNo());
        assertEquals(3001L, response.getOrderId());
        assertEquals(new BigDecimal("199.80"), response.getAmount());
        assertEquals("ALIPAY", response.getChannel());
        assertEquals(1, response.getStatus());
    }
}
