package com.gizwits.lease.enums;

/**
 * 站长拉新活动状态
 * User: zsy
 * Date: 2019-05-24
 */
public enum StationActivateStatus {
//    1待审核  2 待上线 3 已上线 4 已结束 5 已拒绝
    UNAUDITED(1,"待审核"),
    WAIT_ONLINE(2,"待上线"),
    ONLINEiNG(3,"已上线"),
    END(4,"已结束"),
    REFUSE(5,"已拒绝"),
    ;
    Integer code;
    String desc;

    StationActivateStatus(Integer code, String desc) {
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
}
