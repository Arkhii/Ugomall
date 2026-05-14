package com.ugomall.product.service;

import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import com.ugomall.product.dto.ProductCreateRequest;
import com.ugomall.product.dto.ProductDetailResponse;
import com.ugomall.product.entity.ProductEntity;
import com.ugomall.product.mapper.ProductMapper;
import com.ugomall.product.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductMapper productMapper;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl();
        ReflectionTestUtils.setField(productService, "baseMapper", productMapper);
    }

    @Test
    void createShouldPersistAndReturnId() {
        when(productMapper.insert(any(ProductEntity.class))).thenAnswer(invocation -> {
            ProductEntity entity = invocation.getArgument(0);
            entity.setId(2001L);
            return 1;
        });

        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("test-product");
        request.setPrice(new BigDecimal("99.90"));
        request.setStock(20);

        Long productId = productService.create(request);

        assertEquals(2001L, productId);
        ArgumentCaptor<ProductEntity> entityCaptor = ArgumentCaptor.forClass(ProductEntity.class);
        verify(productMapper).insert(entityCaptor.capture());
        ProductEntity savedEntity = entityCaptor.getValue();
        assertEquals("test-product", savedEntity.getName());
        assertEquals(new BigDecimal("99.90"), savedEntity.getPrice());
        assertEquals(20, savedEntity.getStock());
        assertEquals(1, savedEntity.getStatus());
    }

    @Test
    void getPublicDetailShouldThrowWhenProductOffShelf() {
        ProductEntity entity = new ProductEntity();
        entity.setId(2001L);
        entity.setName("off-shelf-product");
        entity.setStatus(0);
        when(productMapper.selectById(2001L)).thenReturn(entity);

        BusinessException exception = assertThrows(BusinessException.class, () -> productService.getPublicDetail(2001L));

        assertEquals(ResultCode.PRODUCT_OFF_SHELF.getCode(), exception.getCode());
    }

    @Test
    void getPublicDetailShouldReturnWhenProductOnShelf() {
        ProductEntity entity = new ProductEntity();
        entity.setId(2001L);
        entity.setName("on-shelf-product");
        entity.setPrice(new BigDecimal("19.90"));
        entity.setStock(3);
        entity.setStatus(1);
        when(productMapper.selectById(2001L)).thenReturn(entity);

        ProductDetailResponse response = productService.getPublicDetail(2001L);

        assertEquals(2001L, response.getId());
        assertEquals("on-shelf-product", response.getName());
        assertEquals(new BigDecimal("19.90"), response.getPrice());
        assertEquals(3, response.getStock());
        assertEquals(1, response.getStatus());
    }
}
