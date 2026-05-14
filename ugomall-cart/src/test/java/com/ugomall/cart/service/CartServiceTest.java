package com.ugomall.cart.service;

import com.ugomall.cart.dto.CartAddRequest;
import com.ugomall.cart.dto.CartItemResponse;
import com.ugomall.cart.entity.CartItemEntity;
import com.ugomall.cart.mapper.CartItemMapper;
import com.ugomall.cart.service.impl.CartServiceImpl;
import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemMapper cartItemMapper;

    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl();
        ReflectionTestUtils.setField(cartService, "baseMapper", cartItemMapper);
    }

    @Test
    void addItemShouldInsertWhenCartItemNotExists() {
        when(cartItemMapper.selectOne(any())).thenReturn(null);
        when(cartItemMapper.insert(any(CartItemEntity.class))).thenReturn(1);

        CartAddRequest request = new CartAddRequest();
        request.setProductId(1001L);
        request.setQuantity(2);
        cartService.addItem(2001L, request);

        ArgumentCaptor<CartItemEntity> entityCaptor = ArgumentCaptor.forClass(CartItemEntity.class);
        verify(cartItemMapper).insert(entityCaptor.capture());
        CartItemEntity saved = entityCaptor.getValue();
        assertEquals(2001L, saved.getUserId());
        assertEquals(1001L, saved.getProductId());
        assertEquals(2, saved.getQuantity());
        verify(cartItemMapper, never()).updateById(any());
    }

    @Test
    void addItemShouldIncreaseQuantityWhenCartItemExists() {
        CartItemEntity existing = new CartItemEntity();
        existing.setId(1L);
        existing.setUserId(2001L);
        existing.setProductId(1001L);
        existing.setQuantity(3);
        when(cartItemMapper.selectOne(any())).thenReturn(existing);
        when(cartItemMapper.updateById(any(CartItemEntity.class))).thenReturn(1);

        CartAddRequest request = new CartAddRequest();
        request.setProductId(1001L);
        request.setQuantity(2);
        cartService.addItem(2001L, request);

        ArgumentCaptor<CartItemEntity> entityCaptor = ArgumentCaptor.forClass(CartItemEntity.class);
        verify(cartItemMapper).updateById(entityCaptor.capture());
        assertEquals(5, entityCaptor.getValue().getQuantity());
    }

    @Test
    void listItemsShouldReturnMappedResponse() {
        CartItemEntity item1 = new CartItemEntity();
        item1.setUserId(2001L);
        item1.setProductId(1002L);
        item1.setQuantity(1);
        CartItemEntity item2 = new CartItemEntity();
        item2.setUserId(2001L);
        item2.setProductId(1001L);
        item2.setQuantity(3);
        when(cartItemMapper.selectList(any())).thenReturn(List.of(item1, item2));

        List<CartItemResponse> result = cartService.listItems(2001L);

        assertEquals(2, result.size());
        assertEquals(1002L, result.get(0).getProductId());
        assertEquals(1, result.get(0).getQuantity());
        assertEquals(1001L, result.get(1).getProductId());
        assertEquals(3, result.get(1).getQuantity());
    }

    @Test
    void updateQuantityShouldThrowWhenCartItemNotFound() {
        when(cartItemMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> cartService.updateQuantity(2001L, 1001L, 5));

        assertEquals(ResultCode.NOT_FOUND.getCode(), exception.getCode());
    }
}
