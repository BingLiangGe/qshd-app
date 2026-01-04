package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;


public enum UserWalletChargeOrderType {
    ABNORMAL(-2, "异常"),
    EXPIRE(-1, "过期"),
    INIT(0, "创建"),
    PAYING(1, "支付中"),
    PAYED(2, "支付完成"),
    FAIL(3, "支付失败"),
    USING(4, "使用中"),
    FINISH(5, "订单完成"),
    REFUNDING(6, "退款中"),
    REFUNDED(7, "已退款"),
    REFUND_FAIL(8, "退款失败");
    Integer code;
    String name;

    UserWalletChargeOrderType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static UserWalletChargeOrderType get(Integer code) {
        for (UserWalletChargeOrderType status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    public static Map enumToMap() {
        UserWalletChargeOrderType[] deviceStatuses = UserWalletChargeOrderType.class.getEnumConstants();
        Map deviceMap = new HashedMap();
        for (UserWalletChargeOrderType deviceStatus : deviceStatuses) {
            deviceMap.put(deviceStatus.getCode(), deviceStatus.getName());
        }
        return deviceMap;
    }
}