package com.gizwits.lease.enums;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: CommandLogType
 * Author:   fuzball
 * Date:     2019/5/6 11:06
 * Description: ${DESCRIPTION}
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public enum CommandLogType {
    //上报 or 下发 类型 借/还 操作   1 借出电池  2 还电池  3 PIN码 借出电池  4 PIN码 归还电池   5 PIN码校验
    SCAN_BORROW("borrow", "下发借出电池"),
    SCAN_REMAND("remand", "下发归还电池"),
    SCAN_REMAND_EX("remand_ex", "下发换电过程，归还电池"),
    SCAN_REMAND_EX_UNCHECK("remand_ex_uncheck", "下发换电过程，归还不校验"),

    SCAN_BORROW_OK("borrow_ok", "上报借电成功"),
    SCAN_BORROW_FAILURE("borrow_failure", "上报借出失败"),
    SCAN_REMAND_OK("remand_ok", "上报归还成功"),
    SCAN_REMAND_FAILURE("remand_failure", "上报归还失败"),
    SCAN_REMAND_EX_OK("remand_ex_ok", "上报换电过程，归还成功"),
    SCAN_REMAND_EX_FAILURE("remand_ex_failure", "上报换电过程，归还失败"),
    SCAN_REMAND_EX_UNCHECK_OK("remand_ex_uncheck_ok", "上报换电过程，不校验电池归还成功"),
    SCAN_REMAND_EX_UNCHECK_FAILURE("remand_ex_uncheck_failure", "上报换电过程，不校验电池归还失败"),

    SCAN_OFFLINE_BORROW_RESULT("6", "离线借订单结果上报"),
    SCAN_OFFLINE_REMAND_RESULT("7", "离线归还订单结果上报"),

    SYS_USER_LOSS_ORDER("9", "管理员丢失订单"),
    SYS_USER_CLOSE_ORDER("10", "管理员结束订单"),
    SYS_AUTO_CLOSE_ORDER("11", "系统自动结束"),

    SYS_USER_RESTORE_ORDER("12", "管理员恢复订单"),

    PIN_BORROW("3", "PIN码借出电池"),
    PIN_REMAND("4", "PIN码归还电池"),
    PIN_CHECKING("5", "PIN码校验"),

    SCAN_BORROW_ORDER_REPORT("scan_borrow_order_report", "扫码借电结果上报"),
    SCAN_RETURN_ORDER_REPORT("scan_return_order_report", "扫码还电结果上报"),
    QRCODE_BORROW_ORDER_REPORT("qrcode_borrow_order_report", "二维码借电结果上报"),
    QRCODE_RETURN_ORDER_REPORT("qrcode_return_order_report", "二维码还电结果上报"),
    PIN_BORROW_ORDER_REPORT("pin_borrow_order_report", "pin码借电结果上报"),
    PIN_RETURN_ORDER_REPORT("pin_return_order_report", "pin码还电结果上报"),
    SCAN_BORROW_ORDER_REPORT_OFFLINE("scan_borrow_order_report_offline", "扫码借电结果缓存上报"),
    SCAN_RETURN_ORDER_REPORT_OFFLINE("scan_return_order_report_offline", "扫码还电结果缓存上报"),




    ;

    private String type;
    private String desc;

    public static CommandLogType get(String type) {
        for (CommandLogType logType : values()) {
            if (logType.type.equals(type)) {
                return logType;
            }
        }
        return null;
    }

    CommandLogType(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
