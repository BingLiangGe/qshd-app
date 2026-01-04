package com.gizwits.lease.dms.enums;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-10 16:20
 * @Description: ${Description}
 */
public enum TerminalEnums {

    ALL(0, "通用客服"),
    WX_APP(1, "BD运维"),
    WEB(2,"分仓管理员"),
    WEB_ADMIN(3,"总仓管理员"),
    PURCHASER(4,"供应链(采购)"),
    FINANCE(5,"财务")
    ;

    private Integer code;
    private String desc;

    public static TerminalEnums get(Integer code) {
        for (TerminalEnums terminalEnums : values()) {
            if (terminalEnums.code.equals(code)) {
                return terminalEnums;
            }
        }
        return null;
    }

    TerminalEnums(Integer code, String desc) {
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
