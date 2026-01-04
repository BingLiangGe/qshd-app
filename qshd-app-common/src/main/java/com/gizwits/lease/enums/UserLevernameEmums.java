package com.gizwits.lease.enums;

public enum UserLevernameEmums {
    // 用户身份级别信息
    USER(1, "自费"),
    COMPANY(3, "企业"),
    ;
    private Integer level;
    private String name;

    UserLevernameEmums(Integer level, String name) {
        this.level = level;
        this.name = name;
    }

    public Integer getLevel() {return level;}

    public String getName() { return name;}

}
