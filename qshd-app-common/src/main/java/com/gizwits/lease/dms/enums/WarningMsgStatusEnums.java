package com.gizwits.lease.dms.enums;

public enum WarningMsgStatusEnums {
    //消息处理状态  0 通知（未处理）  1 已接受(处理中)  2 处理完成
    PROCESSING_WAIT(0, "未处理"),
    PROCESSING_IN(1, "处理中"),
    PROCESSING_COMPLETED(2, "已处理"),;

    private Integer code;
    private String desc;

    public static WarningMsgStatusEnums get(Integer code) {
        for (WarningMsgStatusEnums msgStatusEnums : values()) {
            if (msgStatusEnums.code.equals(code)) {
                return msgStatusEnums;
            }
        }
        return null;
    }

    WarningMsgStatusEnums(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
