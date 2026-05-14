package com.ugomall.user.initializer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ugomall.user.entity.UserEntity;
import com.ugomall.user.mapper.UserMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DefaultUserInitializer {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        ensureUser("admin", "管理员", "123456");
        ensureUser("demo", "演示用户", "123456");
    }

    private void ensureUser(String username, String nickname, String rawPassword) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, username));
        if (count != null && count > 0) {
            return;
        }

        UserEntity entity = new UserEntity();
        entity.setUsername(username);
        entity.setNickname(nickname);
        entity.setPasswordHash(passwordEncoder.encode(rawPassword));
        entity.setStatus(1);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        userMapper.insert(entity);
    }
}
