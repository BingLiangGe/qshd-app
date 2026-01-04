package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 月租支付来源
 */
public enum TimePackOrderFromType {
    SELFPAY(0,"自费"),
    COUPON(1,"优惠券"),
    COMPANYPAY(2,"企业代缴"),
    COUPON_MONEY(3, "抵扣券"),
    BLOCKED(5,"冻结月卡返卷"),

        ;
        TimePackOrderFromType(Integer type, String typeName){
            this.type = type;
            this.typeName = typeName;
        }
        Integer type;
        String typeName;

        private static Map<Integer, String> codeToName;

        static {
            codeToName = Arrays.stream(TimePackOrderFromType.values()).collect(Collectors.toMap(item -> item.type, item -> item.typeName));
        }
        public static String getName(Integer code) {
            return codeToName.get(code);
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public String getTypeName() {
            return typeName;
        }

        public void setTypeName(String typeName) {
            this.typeName = typeName;
        }

        public static TimePackOrderFromType getPayType(int type) {
            for (TimePackOrderFromType fromType : TimePackOrderFromType.values()) {
                if (fromType.getType() == type)
                    return fromType;
            }
            return null;
        }

        public static Map enumToMap() {
            TimePackOrderFromType[] payTypes = TimePackOrderFromType.class.getEnumConstants();
            Map payMap = new HashedMap();
            for (TimePackOrderFromType payType: payTypes){
                payMap.put(payType.getType(),payType.getTypeName());
            }
            return payMap;
        }

    }