package com.gizwits.lease.enums;

/**
 * @author zsy
 * @date 2019/01/28
 */
public enum NoticeType {

    UNPUBISHED(3, "待发布"),
    RELEASED(1,"发布中"),
    FAILURE(2,"已失效"),
    EXCEED(4,"已过期"),
    UNDERCARRIAGE(5,"已下架")


    ;

    private Integer code;

    private String desc;

    NoticeType(Integer code, String desc) {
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
