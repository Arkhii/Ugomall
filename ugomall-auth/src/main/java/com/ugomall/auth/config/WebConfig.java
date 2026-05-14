package com.ugomall.auth.config;

import com.ugomall.common.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * 显式引入 common 包中的全局异常处理器。
 * 因为 GlobalExceptionHandler 不在本服务的 ComponentScan 默认扫描路径下。
 */
@Configuration(proxyBeanMethods = false)
@Import(GlobalExceptionHandler.class)
public class WebConfig {
}
