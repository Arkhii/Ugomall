package com.ugomall.cart.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ugomall.cart.dto.CartAddRequest;
import com.ugomall.cart.dto.CartItemResponse;
import com.ugomall.cart.entity.CartItemEntity;
import com.ugomall.cart.mapper.CartItemMapper;
import com.ugomall.cart.service.CartService;
import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartItemMapper, CartItemEntity> implements CartService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addItem(Long userId, CartAddRequest request) {
        CartItemEntity existing = lambdaQuery()
                .eq(CartItemEntity::getUserId, userId)
                .eq(CartItemEntity::getProductId, request.getProductId())
                .one();
        if (existing == null) {
            CartItemEntity entity = new CartItemEntity();
            entity.setUserId(userId);
            entity.setProductId(request.getProductId());
            entity.setQuantity(request.getQuantity());
            save(entity);
            return;
        }

        existing.setQuantity(existing.getQuantity() + request.getQuantity());
        updateById(existing);
    }

    @Override
    public List<CartItemResponse> listItems(Long userId) {
        return lambdaQuery()
                .eq(CartItemEntity::getUserId, userId)
                .orderByDesc(CartItemEntity::getId)
                .list()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuantity(Long userId, Long productId, Integer quantity) {
        CartItemEntity existing = getByUserIdAndProductId(userId, productId);
        existing.setQuantity(quantity);
        updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeItem(Long userId, Long productId) {
        CartItemEntity existing = getByUserIdAndProductId(userId, productId);
        removeById(existing.getId());
    }

    private CartItemEntity getByUserIdAndProductId(Long userId, Long productId) {
        CartItemEntity existing = lambdaQuery()
                .eq(CartItemEntity::getUserId, userId)
                .eq(CartItemEntity::getProductId, productId)
                .one();
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "cart item not found");
        }
        return existing;
    }

    private CartItemResponse toResponse(CartItemEntity entity) {
        CartItemResponse response = new CartItemResponse();
        response.setProductId(entity.getProductId());
        response.setQuantity(entity.getQuantity());
        return response;
    }
}
