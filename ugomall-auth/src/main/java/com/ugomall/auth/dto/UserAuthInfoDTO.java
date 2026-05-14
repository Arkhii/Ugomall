package com.ugomall.auth.dto;

import lombok.Data;

@Data
public class UserAuthInfoDTO {

    private Long id;

    private String username;

    private String passwordHash;

    private Integer status;
}
