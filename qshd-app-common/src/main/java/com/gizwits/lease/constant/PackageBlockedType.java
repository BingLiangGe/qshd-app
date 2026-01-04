package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;


public enum PackageBlockedType {

        NORMAL(0,"月卡解冻/正常"),
        BLOCKED(1,"月卡冻结");

        Integer code;
        String msg;

        PackageBlockedType(int key , String msg) {
            this.code = key;
            this.msg = msg;
        }
        private static Map<Integer, String> codeToMsg;

        static {
            codeToMsg = Arrays.stream(PackageBlockedType.values()).collect(Collectors.toMap(item -> item.code, item -> item.msg));
        }

        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }

        public static PackageBlockedType getOrderStatus(int key) {
            for (PackageBlockedType status : PackageBlockedType.values()) {
                if (status.getCode() == key)
                    return status;
            }
            return null;
        }

        public static Map enumToMap() {
            PackageBlockedType[] orderStatuses = PackageBlockedType.class.getEnumConstants();
            Map deviceMap = new HashedMap();
            for (PackageBlockedType orderStatus: orderStatuses){
                deviceMap.put(orderStatus.getCode(),orderStatus.getMsg());
            }
            return deviceMap;
        }
        public static String getMsg(Integer code) {
            return codeToMsg.get(code);
        }
    }
