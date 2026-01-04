package com.gizwits.lease.constant;

import org.apache.commons.collections.map.HashedMap;

import java.util.Map;

public enum RecordType {
    ENABLE(0,"启用"),
    DISABLE(1,"禁用")
    ;
    Integer code;
    String name;

    RecordType(Integer code, String name){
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
        RecordType[] deviceStatuses = RecordType.class.getEnumConstants();
        Map deviceMap = new HashedMap();
        for (RecordType recordType: deviceStatuses){
            deviceMap.put(recordType.getCode(),recordType.getName());
        }
        return deviceMap;
    }
}
