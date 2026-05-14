package com.ugomall.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAuthInfoResponse {

    private Long id;

    private String username;

    private String passwordHash;

    private Integer status;
}
