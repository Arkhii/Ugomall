package com.ugomall.user.controller;

import com.ugomall.common.result.Result;
import com.ugomall.user.dto.UserAuthInfoResponse;
import com.ugomall.user.dto.UserRegisterRequest;
import com.ugomall.user.dto.UserRegisterResponse;
import com.ugomall.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class InternalUserController {

    private final UserService userService;

    @GetMapping("/by-username")
    public Result<UserAuthInfoResponse> getByUsername(@RequestParam("username") @NotBlank String username) {
        return Result.success(userService.getAuthInfoByUsername(username));
    }

    @PostMapping("/register")
    public Result<UserRegisterResponse> register(@Valid @RequestBody UserRegisterRequest request) {
        Long userId = userService.register(request);
        return Result.success(new UserRegisterResponse(userId));
    }
}
