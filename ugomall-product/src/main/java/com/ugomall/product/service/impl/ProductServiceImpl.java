package com.ugomall.product.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.page.PageResult;
import com.ugomall.common.result.ResultCode;
import com.ugomall.product.dto.ProductCreateRequest;
import com.ugomall.product.dto.ProductDetailResponse;
import com.ugomall.product.dto.ProductListItemResponse;
import com.ugomall.product.dto.ProductPageQuery;
import com.ugomall.product.entity.ProductEntity;
import com.ugomall.product.mapper.ProductMapper;
import com.ugomall.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductEntity> implements ProductService {

    @Override
    public PageResult<ProductListItemResponse> pagePublicProducts(ProductPageQuery query) {
        long pageNum = query.getPageNum();
        long pageSize = query.getPageSize();
        Page<ProductEntity> page = lambdaQuery()
                .eq(ProductEntity::getStatus, 1)
                .orderByDesc(ProductEntity::getId)
                .page(new Page<>(pageNum, pageSize));

        if (page.getRecords().isEmpty()) {
            return PageResult.empty(pageNum, pageSize);
        }

        List<ProductListItemResponse> records = page.getRecords().stream().map(this::toListItem).toList();
        return new PageResult<>(pageNum, pageSize, page.getTotal(), records);
    }

    @Override
    public ProductDetailResponse getPublicDetail(Long productId) {
        ProductEntity entity = getById(productId);
        if (entity == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        if (entity.getStatus() == null || entity.getStatus() != 1) {
            throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF);
        }
        return toDetail(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProductCreateRequest request) {
        ProductEntity entity = new ProductEntity();
        entity.setName(request.getName());
        entity.setPrice(request.getPrice());
        entity.setStock(request.getStock());
        entity.setStatus(1);
        save(entity);
        return entity.getId();
    }

    private ProductListItemResponse toListItem(ProductEntity entity) {
        ProductListItemResponse response = new ProductListItemResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setPrice(entity.getPrice());
        response.setStock(entity.getStock());
        return response;
    }

    private ProductDetailResponse toDetail(ProductEntity entity) {
        ProductDetailResponse response = new ProductDetailResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setPrice(entity.getPrice());
        response.setStock(entity.getStock());
        response.setStatus(entity.getStatus());
        return response;
    }
}
