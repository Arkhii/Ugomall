package com.ugomall.order.controller;

import com.ugomall.common.constant.CommonConstants;
import com.ugomall.common.result.Result;
import com.ugomall.order.dto.OrderCreateRequest;
import com.ugomall.order.dto.OrderDetailResponse;
import com.ugomall.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<Long> create(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.createOrder(userId, request));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailResponse> detail(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @PathVariable("id") @NotNull @Positive(message = "id must be greater than 0") Long id) {
        return Result.success(orderService.getDetail(userId, id));
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @PathVariable("id") @NotNull @Positive(message = "id must be greater than 0") Long id) {
        orderService.cancel(userId, id);
        return Result.success();
    }
}
