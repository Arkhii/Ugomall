package com.ugomall.common.result;

/**
 * 全局错误码枚举。
 * 编码规则:5 位数字
 *   1xxxx 通用,2xxxx 用户,3xxxx 商品,4xxxx 订单,5xxxx 支付,6xxxx 库存,7xxxx 营销
 */
public enum ResultCode {

    // ============ 通用 ============
    SUCCESS(0, "成功"),
    FAIL(10000, "操作失败"),
    PARAM_ERROR(10001, "参数错误"),
    UNAUTHORIZED(10002, "未登录或登录已过期"),
    FORBIDDEN(10003, "无访问权限"),
    NOT_FOUND(10004, "资源不存在"),
    SYSTEM_ERROR(10005, "系统繁忙,请稍后重试"),

    // ============ 用户 ============
    USER_NOT_EXIST(20001, "用户不存在"),
    USER_PASSWORD_ERROR(20002, "用户名或密码错误"),
    USER_ALREADY_EXIST(20003, "用户已存在"),

    // ============ 商品 ============
    PRODUCT_NOT_EXIST(30001, "商品不存在"),
    PRODUCT_OFF_SHELF(30002, "商品已下架"),

    // ============ 订单 ============
    ORDER_NOT_EXIST(40001, "订单不存在"),
    ORDER_STATUS_ERROR(40002, "订单状态异常"),

    // ============ 支付 ============
    PAY_FAIL(50001, "支付失败"),

    // ============ 库存 ============
    STOCK_NOT_ENOUGH(60001, "库存不足");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
