package com.ugomall.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import com.ugomall.order.dto.OrderCreateRequest;
import com.ugomall.order.dto.OrderDetailResponse;
import com.ugomall.order.entity.OrderEntity;
import com.ugomall.order.mapper.OrderMapper;
import com.ugomall.order.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements OrderService {

    private static final int ORDER_STATUS_CREATED = 1;
    private static final int ORDER_STATUS_CANCELLED = 2;
    private static final int ORDER_STATUS_PAID = 3;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, OrderCreateRequest request) {
        OrderEntity entity = new OrderEntity();
        entity.setUserId(userId);
        entity.setProductId(request.getProductId());
        entity.setQuantity(request.getQuantity());
        entity.setUnitPrice(request.getUnitPrice());
        entity.setTotalAmount(request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        entity.setStatus(ORDER_STATUS_CREATED);
        save(entity);
        return entity.getId();
    }

    @Override
    public OrderDetailResponse getDetail(Long userId, Long orderId) {
        OrderEntity entity = getByUserIdAndOrderId(userId, orderId);
        return toDetail(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long userId, Long orderId) {
        OrderEntity entity = getByUserIdAndOrderId(userId, orderId);
        if (entity.getStatus() == null || entity.getStatus() != ORDER_STATUS_CREATED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        entity.setStatus(ORDER_STATUS_CANCELLED);
        updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markPaid(Long orderId) {
        OrderEntity entity = getById(orderId);
        if (entity == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        if (entity.getStatus() == null) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        if (entity.getStatus() == ORDER_STATUS_PAID) {
            return;
        }
        if (entity.getStatus() != ORDER_STATUS_CREATED) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        entity.setStatus(ORDER_STATUS_PAID);
        updateById(entity);
    }

    private OrderEntity getByUserIdAndOrderId(Long userId, Long orderId) {
        OrderEntity entity = lambdaQuery()
                .eq(OrderEntity::getId, orderId)
                .eq(OrderEntity::getUserId, userId)
                .one();
        if (entity == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        return entity;
    }

    private OrderDetailResponse toDetail(OrderEntity entity) {
        OrderDetailResponse response = new OrderDetailResponse();
        response.setId(entity.getId());
        response.setProductId(entity.getProductId());
        response.setQuantity(entity.getQuantity());
        response.setUnitPrice(entity.getUnitPrice());
        response.setTotalAmount(entity.getTotalAmount());
        response.setStatus(entity.getStatus());
        return response;
    }
}
