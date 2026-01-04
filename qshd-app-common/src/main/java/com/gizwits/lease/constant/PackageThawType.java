package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;


public enum PackageThawType {

        MANUAL_THAW(0,"手动解冻"),
        AUTOMATIC_THAW(1,"自动解冻"),
        UNTHAWED(2,"未解冻");

        Integer code;
        String msg;

        PackageThawType(int key , String msg) {
            this.code = key;
            this.msg = msg;
        }
        private static Map<Integer, String> codeToMsg;

        static {
            codeToMsg = Arrays.stream(PackageThawType.values()).collect(Collectors.toMap(item -> item.code, item -> item.msg));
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

        public static PackageThawType getOrderStatus(int key) {
            for (PackageThawType status : PackageThawType.values()) {
                if (status.getCode() == key)
                    return status;
            }
            return null;
        }

        public static Map enumToMap() {
            PackageThawType[] orderStatuses = PackageThawType.class.getEnumConstants();
            Map deviceMap = new HashedMap();
            for (PackageThawType orderStatus: orderStatuses){
                deviceMap.put(orderStatus.getCode(),orderStatus.getMsg());
            }
            return deviceMap;
        }
        public static String getMsg(Integer code) {
            return codeToMsg.get(code);
        }
    }
