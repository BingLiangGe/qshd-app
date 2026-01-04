package com.gizwits.lease.enums;

/**
 * @author zsy
 * @date 2019/01/28
 */
public enum NoticeDisplayType {

    DISPLAY(0, "显示"),
    NOT_DISPLAY(1,"不显示")


    ;

    private Integer code;

    private String desc;

    NoticeDisplayType(Integer code, String desc) {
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
