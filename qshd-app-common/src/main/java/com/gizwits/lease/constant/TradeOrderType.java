package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Map;


public enum TradeOrderType {
    CONSUME(1, "用户消费订单"),
    SHARE(2, "分润订单"),
    CHARGE(3, "充值订单"),
    CARD(4, "充值卡订单"),
    REFUND(5, "退款单（非原路退回）"),
//    INSTALL_FEE(6, "初装费订单"),
    INSTALL_FEE(6, "开城活动"),
    TIME_PACKAGE(7, "包时套餐"),
    REFUND_LOSS(8,"退款单（电池丢失找回）"),


    EXPAND(9,"扩展订单标识-不要再用在订单中、该类型只作为扩展订单类型标识用"),
    COUPON(9001,"优惠券"),//20200529之前的优惠券活动
    BUY_COUPON(9002,"购买优惠券活动订单"),
    LEASE_CAR(9003,"车电租赁订单"),

    OVERDUE(10,"逾期扣费补缴订单"),
    DELAY_DEPOSIT_SERVICE(11,"延缴押金服务费订单")
    ;
    Integer code;
    String name;

    TradeOrderType(Integer code, String name) {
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

    public static Map enumToMap() {
        TradeOrderType[] deviceStatuses = TradeOrderType.class.getEnumConstants();
        Map deviceMap = new HashedMap();
        for (TradeOrderType deviceStatus : deviceStatuses) {
            deviceMap.put(deviceStatus.getCode(), deviceStatus.getName());
        }
        return deviceMap;
    }
}
