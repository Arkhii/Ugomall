package com.ugomall.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ugomall.order.dto.OrderCreateRequest;
import com.ugomall.order.dto.OrderDetailResponse;
import com.ugomall.order.entity.OrderEntity;

public interface OrderService extends IService<OrderEntity> {

    Long createOrder(Long userId, OrderCreateRequest request);

    OrderDetailResponse getDetail(Long userId, Long orderId);

    void cancel(Long userId, Long orderId);

    void markPaid(Long orderId);
}
