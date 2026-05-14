package com.ugomall.order.controller;

import com.ugomall.common.result.Result;
import com.ugomall.order.service.OrderService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/internal/orders")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrderService orderService;

    @PostMapping("/{id}/paid")
    public Result<Void> markPaid(@PathVariable("id") @NotNull @Positive(message = "id must be greater than 0") Long id) {
        orderService.markPaid(id);
        return Result.success();
    }
}
