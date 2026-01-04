package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-03 16:00
 * @Description: ${Description}
 */
public enum  Cabinet2LogFrom {


    FROM_CABINET(0, "柜子"),
    FROM_SERVER(1, "服务器"),

     ;
    Integer from;
    String desc;

    public void setFrom(Integer from) {
        this.from = from;
    }

    public Integer getFrom() {
        return from;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    Cabinet2LogFrom(Integer from, String desc) {

        this.from = from;
        this.desc = desc;
    }

    public static Cabinet2LogFrom get(Integer code) {
        for (Cabinet2LogFrom cabinet2LogFrom : values()) {
            if (cabinet2LogFrom.from.equals(code)) {
                return cabinet2LogFrom;
            }
        }
        return null;
    }
}
