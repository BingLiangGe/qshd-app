package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 月租赠送类型
 */
public enum TimePackOrderGiveType {
    NOT_GIVE(0,"非赠送"),
    GIVE(1,"赠送"),

        ;
        TimePackOrderGiveType(Integer type, String typeName){
            this.type = type;
            this.typeName = typeName;
        }
        Integer type;
        String typeName;

        private static Map<Integer, String> codeToName;

        static {
            codeToName = Arrays.stream(TimePackOrderGiveType.values()).collect(Collectors.toMap(item -> item.type, item -> item.typeName));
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

        public static TimePackOrderGiveType getPayType(int type) {
            for (TimePackOrderGiveType fromType : TimePackOrderGiveType.values()) {
                if (fromType.getType() == type)
                    return fromType;
            }
            return null;
        }

        public static Map enumToMap() {
            TimePackOrderGiveType[] payTypes = TimePackOrderGiveType.class.getEnumConstants();
            Map payMap = new HashedMap();
            for (TimePackOrderGiveType payType: payTypes){
                payMap.put(payType.getType(),payType.getTypeName());
            }
            return payMap;
        }

    }