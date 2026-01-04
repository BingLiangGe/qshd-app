package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-03 15:59
 * @Description: ${Description}
 */
public enum  Cabinet2LogType {

//    消息类型：0心跳1.订单2离线3在线4其它
    HEART_BEAT_LOG(0, "心跳"),
    ORDER_LOG(1, "订单"),
    OFFLINE_LOG(2, "离线"),
    ONLINE_LOG(3, "在线"),
    OTHER_LOG(4, "其它"),
    EXCEPTION_LOG(5, "异常"),

            ;

    Integer type;
    String desc;

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    Cabinet2LogType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static Cabinet2LogType get(Integer code) {
        for (Cabinet2LogType cabinet2LogType : values()) {
            if (cabinet2LogType.type.equals(code)) {
                return cabinet2LogType;
            }
        }
        return null;
    }
}
