package com.gizwits.lease.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-29 17:39
 * @Description: ${Description}
 */
public enum TimePackageOrderActiveStatus {

//-1 已失效 0未激活 1激活使用 2冻结
//    5冻结 2激活使用中 1未激活 0无效  -1 已失效
    EXPIRED(-1,"已失效"),
    INACTIVATED(0,"未激活"),
    ACTIVATION(1,"激活"),
    FREEZE(2,"冻结"),

    
    ;

    private Integer code;
    private String desc;

    TimePackageOrderActiveStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
