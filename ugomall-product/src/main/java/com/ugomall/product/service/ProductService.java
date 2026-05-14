package com.ugomall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ugomall.common.page.PageResult;
import com.ugomall.product.dto.ProductCreateRequest;
import com.ugomall.product.dto.ProductDetailResponse;
import com.ugomall.product.dto.ProductListItemResponse;
import com.ugomall.product.dto.ProductPageQuery;
import com.ugomall.product.entity.ProductEntity;

public interface ProductService extends IService<ProductEntity> {

    PageResult<ProductListItemResponse> pagePublicProducts(ProductPageQuery query);

    ProductDetailResponse getPublicDetail(Long productId);

    Long create(ProductCreateRequest request);
}
