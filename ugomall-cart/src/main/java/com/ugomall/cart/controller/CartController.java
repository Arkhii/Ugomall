package com.ugomall.cart.controller;

import com.ugomall.cart.dto.CartAddRequest;
import com.ugomall.cart.dto.CartItemResponse;
import com.ugomall.cart.dto.CartUpdateQuantityRequest;
import com.ugomall.cart.service.CartService;
import com.ugomall.common.constant.CommonConstants;
import com.ugomall.common.result.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    public Result<Void> addItem(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @Valid @RequestBody CartAddRequest request) {
        cartService.addItem(userId, request);
        return Result.success();
    }

    @GetMapping("/items")
    public Result<List<CartItemResponse>> listItems(@RequestHeader(CommonConstants.HEADER_USER_ID) Long userId) {
        return Result.success(cartService.listItems(userId));
    }

    @PutMapping("/items/{productId}/quantity")
    public Result<Void> updateQuantity(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @PathVariable("productId") @NotNull @Positive(message = "productId must be greater than 0") Long productId,
            @Valid @RequestBody CartUpdateQuantityRequest request) {
        cartService.updateQuantity(userId, productId, request.getQuantity());
        return Result.success();
    }

    @DeleteMapping("/items/{productId}")
    public Result<Void> removeItem(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @PathVariable("productId") @NotNull @Positive(message = "productId must be greater than 0") Long productId) {
        cartService.removeItem(userId, productId);
        return Result.success();
    }
}
