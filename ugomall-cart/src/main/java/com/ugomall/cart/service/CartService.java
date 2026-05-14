package com.ugomall.cart.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ugomall.cart.dto.CartAddRequest;
import com.ugomall.cart.dto.CartItemResponse;
import com.ugomall.cart.entity.CartItemEntity;

import java.util.List;

public interface CartService extends IService<CartItemEntity> {

    void addItem(Long userId, CartAddRequest request);

    List<CartItemResponse> listItems(Long userId);

    void updateQuantity(Long userId, Long productId, Integer quantity);

    void removeItem(Long userId, Long productId);
}
