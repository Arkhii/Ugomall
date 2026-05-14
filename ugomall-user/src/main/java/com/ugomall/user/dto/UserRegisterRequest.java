package com.ugomall.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegisterRequest {

    @NotBlank(message = "username cannot be blank")
    @Size(min = 3, max = 32, message = "username length must be between 3 and 32")
    private String username;

    @NotBlank(message = "password cannot be blank")
    @Size(min = 6, max = 64, message = "password length must be between 6 and 64")
    private String password;

    @NotBlank(message = "nickname cannot be blank")
    @Size(min = 1, max = 64, message = "nickname length must be between 1 and 64")
    private String nickname;
}
