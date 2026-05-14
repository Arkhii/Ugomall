package com.ugomall.user.service;

import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import com.ugomall.user.dto.UserRegisterRequest;
import com.ugomall.user.entity.UserEntity;
import com.ugomall.user.mapper.UserMapper;
import com.ugomall.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(passwordEncoder);
        ReflectionTestUtils.setField(userService, "baseMapper", userMapper);
    }

    @Test
    void registerShouldEncodePasswordAndReturnUserId() {
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(passwordEncoder.encode("123456")).thenReturn("encoded-password");
        when(userMapper.insert(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            entity.setId(1001L);
            return 1;
        });

        UserRegisterRequest request = new UserRegisterRequest();
        request.setUsername("new-user");
        request.setPassword("123456");
        request.setNickname("new-user-nickname");

        Long userId = userService.register(request);

        assertEquals(1001L, userId);
        ArgumentCaptor<UserEntity> entityCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userMapper).insert(entityCaptor.capture());
        UserEntity savedEntity = entityCaptor.getValue();
        assertEquals("new-user", savedEntity.getUsername());
        assertEquals("encoded-password", savedEntity.getPasswordHash());
        assertEquals("new-user-nickname", savedEntity.getNickname());
        assertEquals(1, savedEntity.getStatus());
    }

    @Test
    void registerShouldThrowWhenUsernameExists() {
        when(userMapper.selectCount(any())).thenReturn(1L);
        UserRegisterRequest request = new UserRegisterRequest();
        request.setUsername("existing-user");
        request.setPassword("123456");
        request.setNickname("nickname");

        BusinessException exception = assertThrows(BusinessException.class, () -> userService.register(request));

        assertEquals(ResultCode.USER_ALREADY_EXIST.getCode(), exception.getCode());
        verify(userMapper, never()).insert(any(UserEntity.class));
    }
}
