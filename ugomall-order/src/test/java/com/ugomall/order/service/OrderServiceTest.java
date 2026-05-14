package com.ugomall.order.service;

import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import com.ugomall.order.dto.OrderCreateRequest;
import com.ugomall.order.dto.OrderDetailResponse;
import com.ugomall.order.entity.OrderEntity;
import com.ugomall.order.mapper.OrderMapper;
import com.ugomall.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl();
        ReflectionTestUtils.setField(orderService, "baseMapper", orderMapper);
    }

    @Test
    void createOrderShouldPersistAndReturnId() {
        when(orderMapper.insert(any(OrderEntity.class))).thenAnswer(invocation -> {
            OrderEntity entity = invocation.getArgument(0);
            entity.setId(3001L);
            return 1;
        });

        OrderCreateRequest request = new OrderCreateRequest();
        request.setProductId(1L);
        request.setQuantity(2);
        request.setUnitPrice(new BigDecimal("99.90"));

        Long orderId = orderService.createOrder(2001L, request);

        assertEquals(3001L, orderId);
        ArgumentCaptor<OrderEntity> entityCaptor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderMapper).insert(entityCaptor.capture());
        OrderEntity saved = entityCaptor.getValue();
        assertEquals(2001L, saved.getUserId());
        assertEquals(1L, saved.getProductId());
        assertEquals(2, saved.getQuantity());
        assertEquals(new BigDecimal("99.90"), saved.getUnitPrice());
        assertEquals(new BigDecimal("199.80"), saved.getTotalAmount());
        assertEquals(1, saved.getStatus());
    }

    @Test
    void getDetailShouldThrowWhenOrderNotFound() {
        when(orderMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> orderService.getDetail(2001L, 3001L));

        assertEquals(ResultCode.ORDER_NOT_EXIST.getCode(), exception.getCode());
    }

    @Test
    void getDetailShouldReturnOrderDetail() {
        OrderEntity entity = new OrderEntity();
        entity.setId(3001L);
        entity.setUserId(2001L);
        entity.setProductId(1L);
        entity.setQuantity(2);
        entity.setUnitPrice(new BigDecimal("99.90"));
        entity.setTotalAmount(new BigDecimal("199.80"));
        entity.setStatus(1);
        when(orderMapper.selectOne(any())).thenReturn(entity);

        OrderDetailResponse response = orderService.getDetail(2001L, 3001L);

        assertEquals(3001L, response.getId());
        assertEquals(1L, response.getProductId());
        assertEquals(2, response.getQuantity());
        assertEquals(new BigDecimal("99.90"), response.getUnitPrice());
        assertEquals(new BigDecimal("199.80"), response.getTotalAmount());
        assertEquals(1, response.getStatus());
    }

    @Test
    void cancelShouldThrowWhenStatusIsNotCreated() {
        OrderEntity entity = new OrderEntity();
        entity.setId(3001L);
        entity.setUserId(2001L);
        entity.setStatus(2);
        when(orderMapper.selectOne(any())).thenReturn(entity);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> orderService.cancel(2001L, 3001L));

        assertEquals(ResultCode.ORDER_STATUS_ERROR.getCode(), exception.getCode());
    }

    @Test
    void cancelShouldUpdateStatusToCancelled() {
        OrderEntity entity = new OrderEntity();
        entity.setId(3001L);
        entity.setUserId(2001L);
        entity.setStatus(1);
        when(orderMapper.selectOne(any())).thenReturn(entity);
        when(orderMapper.updateById(any(OrderEntity.class))).thenReturn(1);

        orderService.cancel(2001L, 3001L);

        ArgumentCaptor<OrderEntity> entityCaptor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderMapper).updateById(entityCaptor.capture());
        assertEquals(2, entityCaptor.getValue().getStatus());
    }
}
