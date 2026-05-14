package com.ugomall.payment.config;

import com.ugomall.common.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(GlobalExceptionHandler.class)
public class WebConfig {
}
