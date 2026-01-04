package com.gizwits.lease.enums;

public enum UserProtocolType {
    ORDIBARY(1, "普通协议"),
    MASTER_AGREEMENT(2, "用户主协议"),
    TIME_PACKAGE(3, "租金协议"),
    DEPOSIT(4, "押金协议"),


    ;
    private Integer code;
    private String message;

    UserProtocolType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
