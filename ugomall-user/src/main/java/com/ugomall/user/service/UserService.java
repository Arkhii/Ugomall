package com.ugomall.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ugomall.user.dto.UserAuthInfoResponse;
import com.ugomall.user.dto.UserRegisterRequest;
import com.ugomall.user.entity.UserEntity;

public interface UserService extends IService<UserEntity> {

    UserAuthInfoResponse getAuthInfoByUsername(String username);

    Long register(UserRegisterRequest request);
}
