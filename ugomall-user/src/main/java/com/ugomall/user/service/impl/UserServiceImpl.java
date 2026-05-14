package com.ugomall.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ugomall.common.exception.BusinessException;
import com.ugomall.common.result.ResultCode;
import com.ugomall.user.dto.UserAuthInfoResponse;
import com.ugomall.user.dto.UserRegisterRequest;
import com.ugomall.user.entity.UserEntity;
import com.ugomall.user.mapper.UserMapper;
import com.ugomall.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserEntity> implements UserService {

    private final PasswordEncoder passwordEncoder;

    @Override
    public UserAuthInfoResponse getAuthInfoByUsername(String username) {
        UserEntity user = lambdaQuery()
                .eq(UserEntity::getUsername, username)
                .one();
        if (user == null) {
            return null;
        }
        return new UserAuthInfoResponse(user.getId(), user.getUsername(), user.getPasswordHash(), user.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(UserRegisterRequest request) {
        Long existsCount = baseMapper.selectCount(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, request.getUsername()));
        if (existsCount != null && existsCount > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }

        UserEntity entity = new UserEntity();
        entity.setUsername(request.getUsername());
        entity.setNickname(request.getNickname());
        entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        entity.setStatus(1);
        save(entity);
        return entity.getId();
    }
}
