package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-30 16:28
 * @Description: 消息来源路径:netty或者http
 */
public enum  FromCabinetEventRouter {

    NETTY(1, "netty tcp 协议上报"),
    HTTP_APP(2, "http 协议上报"),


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

    FromCabinetEventRouter(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static FromCabinetEventRouter get(Integer code) {
        for (FromCabinetEventRouter fromCabinetEventRouter : values()) {
            if (fromCabinetEventRouter.type.equals(code)) {
                return fromCabinetEventRouter;
            }
        }
        return null;
    }
}
