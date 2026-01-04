package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;


public enum ActivityType {

        WAIT_FOR_THE_START(3,"待开始"),
        ALREADY_BEGUN(1,"已结束"),
        HAVE_IN_HAND(2,"进行中");

        Integer code;
        String msg;

        ActivityType(int key , String msg) {
            this.code = key;
            this.msg = msg;
        }
        private static Map<Integer, String> codeToMsg;

        static {
            codeToMsg = Arrays.stream(ActivityType.values()).collect(Collectors.toMap(item -> item.code, item -> item.msg));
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

        public static ActivityType getOrderStatus(int key) {
            for (ActivityType status : ActivityType.values()) {
                if (status.getCode() == key)
                    return status;
            }
            return null;
        }

        public static Map enumToMap() {
            ActivityType[] orderStatuses = ActivityType.class.getEnumConstants();
            Map deviceMap = new HashedMap();
            for (ActivityType orderStatus: orderStatuses){
                deviceMap.put(orderStatus.getCode(),orderStatus.getMsg());
            }
            return deviceMap;
        }
        public static String getMsg(Integer code) {
            return codeToMsg.get(code);
        }
    }
