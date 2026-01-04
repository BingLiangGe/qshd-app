package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 返卷类型
 */
public enum InvalidType {

    REWIND(1,"过期"),
    NO_REWIND(2, "退款"),
    INVALID(3, "顶替"),
    NO_ACTIVICTY(4, "地区无活动"),
    ACTIVICTY_AREA(5, "非活动地区"),  // 站长拉的人和自己不再一个地区
    NO_PACKAGE(6, "邀请人无月卡"),  //老带新，要有月卡才返券
    COMPANY_PAY(7, "企业代缴"),  //站长拉新  企业代缴
    TEAM_FAILURE(8, "组队失败"),   // 广州定制 满 6 人返，如果活动结束，后有余数，标识该状态
    ;
    Integer code;
    String desc;
    static Map<Integer,String> map;

    static {
        map = Arrays.stream(InvalidType.values()).collect(Collectors.toMap(item->item.code, item->item.desc));
    }

    public static String getName(Integer code){
        return map.get(code);
    }
    InvalidType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static Map<Integer, String> getMap() {
        return map;
    }

    public static void setMap(Map<Integer, String> map) {
        DeviceActiveStatusType.map = map;
    }
}
