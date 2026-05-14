package com.ugomall.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ugomall.auth.dto.LoginRequest;
import com.ugomall.auth.dto.RefreshTokenRequest;
import com.ugomall.auth.dto.RegisterRequest;
import com.ugomall.auth.dto.RegisterResponse;
import com.ugomall.auth.dto.TokenResponse;
import com.ugomall.auth.service.AuthService;
import com.ugomall.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
class AuthFlowIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    void authFlowShouldReturnSuccessWrappedResponses() throws Exception {
        RegisterResponse registerResponse = new RegisterResponse(1001L);
        TokenResponse loginToken = new TokenResponse("access-token-1", "refresh-token-1", 7200L);
        TokenResponse refreshToken = new TokenResponse("access-token-2", "refresh-token-2", 7200L);
        when(authService.register(any(RegisterRequest.class))).thenReturn(registerResponse);
        when(authService.login(any(LoginRequest.class))).thenReturn(loginToken);
        when(authService.refresh(any(RefreshTokenRequest.class))).thenReturn(refreshToken);

        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("alice");
        registerRequest.setPassword("123456");
        registerRequest.setNickname("Alice");
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.userId").value(1001));

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("alice");
        loginRequest.setPassword("123456");
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.accessToken").value("access-token-1"))
                .andExpect(jsonPath("$.data.refreshToken").value("refresh-token-1"));

        RefreshTokenRequest refreshRequest = new RefreshTokenRequest();
        refreshRequest.setRefreshToken("Bearer refresh-token-1");
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.accessToken").value("access-token-2"))
                .andExpect(jsonPath("$.data.refreshToken").value("refresh-token-2"));

        mockMvc.perform(post("/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer access-token-2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));

        ArgumentCaptor<RegisterRequest> registerCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        ArgumentCaptor<LoginRequest> loginCaptor = ArgumentCaptor.forClass(LoginRequest.class);
        ArgumentCaptor<RefreshTokenRequest> refreshCaptor = ArgumentCaptor.forClass(RefreshTokenRequest.class);
        ArgumentCaptor<String> logoutCaptor = ArgumentCaptor.forClass(String.class);
        verify(authService).register(registerCaptor.capture());
        verify(authService).login(loginCaptor.capture());
        verify(authService).refresh(refreshCaptor.capture());
        verify(authService).logout(logoutCaptor.capture());
        assertEquals("alice", registerCaptor.getValue().getUsername());
        assertEquals("alice", loginCaptor.getValue().getUsername());
        assertEquals("Bearer refresh-token-1", refreshCaptor.getValue().getRefreshToken());
        assertEquals("Bearer access-token-2", logoutCaptor.getValue());
    }

    @Test
    void loginShouldFailWhenRequestValidationFails() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ab\",\"password\":\"123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(10001))
                .andExpect(jsonPath("$.message").exists());
    }
}
