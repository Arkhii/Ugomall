package com.ugomall.product.controller;

import com.ugomall.common.page.PageResult;
import com.ugomall.common.result.Result;
import com.ugomall.product.dto.ProductCreateRequest;
import com.ugomall.product.dto.ProductDetailResponse;
import com.ugomall.product.dto.ProductListItemResponse;
import com.ugomall.product.dto.ProductPageQuery;
import com.ugomall.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/public/list")
    public Result<PageResult<ProductListItemResponse>> listPublic(@Valid ProductPageQuery query) {
        return Result.success(productService.pagePublicProducts(query));
    }

    @GetMapping("/public/{id}")
    public Result<ProductDetailResponse> detail(
            @PathVariable("id") @NotNull @Positive(message = "id must be greater than 0") Long id) {
        return Result.success(productService.getPublicDetail(id));
    }

    @PostMapping("/admin")
    public Result<Long> create(@Valid @RequestBody ProductCreateRequest request) {
        return Result.success(productService.create(request));
    }
}
