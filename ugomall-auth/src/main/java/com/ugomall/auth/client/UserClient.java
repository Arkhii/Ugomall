package com.ugomall.auth.client;

import com.ugomall.auth.dto.UserAuthInfoDTO;
import com.ugomall.auth.dto.UserRegisterRequestDTO;
import com.ugomall.auth.dto.UserRegisterResponseDTO;
import com.ugomall.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ugomall-user", path = "/internal/users")
public interface UserClient {

    @GetMapping("/by-username")
    Result<UserAuthInfoDTO> getByUsername(@RequestParam("username") String username);

    @PostMapping("/register")
    Result<UserRegisterResponseDTO> register(@RequestBody UserRegisterRequestDTO request);
}
