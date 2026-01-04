package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet2.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-05 17:40
 * @Description: ${Description}
 */
public enum  CabinetAndrProtocolFrom {


    CABINET(0, "柜子"),
    SERVER(1, "服务器"),
    WX_APP(2, "小程序"),
    BACKEND_JS(3, "运营管理后台"),
    OPERATION_ASSISTANT(4, "运营助手"),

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

    CabinetAndrProtocolFrom(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static CabinetAndrProtocolFrom get(Integer code) {
        for (CabinetAndrProtocolFrom cabinetAndrProtocolFrom : values()) {
            if (cabinetAndrProtocolFrom.type.equals(code)) {
                return cabinetAndrProtocolFrom;
            }
        }
        return null;
    }

}
