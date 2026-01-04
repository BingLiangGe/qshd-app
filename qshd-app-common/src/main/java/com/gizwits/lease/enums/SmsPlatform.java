package com.gizwits.lease.enums;

/**
 * @BelongsProject: qshd_prod
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: Micheal.chen
 * @CreateTime: 2018-08-30 19:59
 * @Description: 短信云平台选择
 */
public enum SmsPlatform {

    YUNPIAN("1","云片"),
    HONELIAN("2","鸿联企信通"),
    YUNXIN("3","云信短信高触发"),
    RUOFENG("4","若峰伟业短信"),
    ;

    String code;
    String desc;

    SmsPlatform(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
