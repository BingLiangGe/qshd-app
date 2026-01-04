package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 开城活动类型    区分自费月卡是否是开城活动所得
 */
public enum OpenCityType {
    NOT_OPEN_CITY(0,"非开城活动"),
    IS_OPEN_CITY(1,"开城活动"),


        ;
        OpenCityType(Integer type, String typeName){
            this.type = type;
            this.typeName = typeName;
        }
        Integer type;
        String typeName;

        private static Map<Integer, String> codeToName;

        static {
            codeToName = Arrays.stream(OpenCityType.values()).collect(Collectors.toMap(item -> item.type, item -> item.typeName));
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

        public static OpenCityType getPayType(int type) {
            for (OpenCityType fromType : OpenCityType.values()) {
                if (fromType.getType() == type)
                    return fromType;
            }
            return null;
        }

        public static Map enumToMap() {
            OpenCityType[] payTypes = OpenCityType.class.getEnumConstants();
            Map payMap = new HashedMap();
            for (OpenCityType payType: payTypes){
                payMap.put(payType.getType(),payType.getTypeName());
            }
            return payMap;
        }

    }