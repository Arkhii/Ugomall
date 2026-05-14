package com.ugomall.payment.controller;

import com.ugomall.common.constant.CommonConstants;
import com.ugomall.common.result.Result;
import com.ugomall.payment.dto.PaymentCreateRequest;
import com.ugomall.payment.dto.PaymentCreateResponse;
import com.ugomall.payment.dto.PaymentDetailResponse;
import com.ugomall.payment.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public Result<PaymentCreateResponse> create(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @Valid @RequestBody PaymentCreateRequest request) {
        return Result.success(paymentService.create(userId, request));
    }

    @GetMapping("/{paymentNo}")
    public Result<PaymentDetailResponse> detail(
            @RequestHeader(CommonConstants.HEADER_USER_ID) Long userId,
            @PathVariable("paymentNo") @NotBlank String paymentNo) {
        return Result.success(paymentService.getDetail(userId, paymentNo));
    }

    @PostMapping("/{paymentNo}/success")
    public Result<Void> markSuccess(@PathVariable("paymentNo") @NotBlank String paymentNo) {
        paymentService.markSuccess(paymentNo);
        return Result.success();
    }
}
