package com.gizwits.lease.dms.enums;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-14 11:22
 * @Description: ${Description}
 */
public enum OrderAbnormalReason {


    FAILURE_BORROW_OPEN_D_LOCK(7100, "门锁打开失败"),//借电池过程：开门锁中出错
    FAILURE_BORROW_OPEN_B_LOCK(7101, "电池锁打开失败"),//借电池过程：开电池锁中出错
    FAILURE_BORROW_BATTERY_OUT(7102, "超时未取走电池"),//借电池过程：没有取出电池
    ERROR_BORROW_NOT_CLOSE_DOOR(7103, "仓门没有关闭"),//借电池过程：最后没有关门
    SUCCESS_BORROW(1104, "取出电池成功"),//借成功
    SUCCESS_REMAND(2105, "放入电池成功"),//还成功
    FAILURE_REMAND_OPEN_D_LOCK(6100, "门锁打开失败"),//还电池过程：开门锁中出错
    FAILURE_REMAND_OPEN_B_LOCK(6101, "电池锁打开失败"),//还电池过程：开电池锁中出错
    FAILURE_REMAND_BATTERY_IN(6102, "超时未归还电池"),//还电池过程：没有插入电池
    FAILURE_REMAND_BATTERY_CHECK(6103, "插入的电池无效"),//还电池过程：识别电池出错
    ERROR_REMAND_NOT_CLOSE_DOOR(6104, "仓门没有关闭"),//还电池过程：最后没有关门
    RETURN_BATTERY_FAIL_NOT_CLOSE_DOOR(6108, "仓门没有关闭,归还失败"),

    ERROR_REMAND_CHECK_BATTERY_LOCK_EXCEP(6200, "检测电池锁时通讯异常"),//还电池过程：电柜检测电池锁时通讯异常
    ERROR_REMAND_CHECK_DOOR_EXCEP(6201, "检测仓门是否打开时通讯异常"),//还电池过程：电柜检测仓门是否打开通讯异常
    ERROR_REMAND_CHECK_BATTERY_EXIST_EXCEP(6202, "检测电池是否插入时通讯异常"),//还电池过程：电柜检测电池是否插入时通讯异常
    ERROR_REMAND_CHECK_BATTERY_EXCEP(6203, "检测电池是否识别时通讯异常"),//还电池过程：电柜检测电池是否识别时通讯异常
    ERROR_REMAND_CHECK_CLOSE_BATTERY_EXCEP(6204, "检测仓门是否关闭时通讯异常"),//还电池过程：电柜检测仓门是否关闭时通讯异常
    ERROR_REMAND_CHECK_CLOSE_DOOR_EXCEP(6208, "仓门没有关闭,归还失败,can总线通讯异常"),//还仓门没有关闭,归还失败,can总线通讯异常

    FAILURE_EXCHANGE_RETURN_OPEN_D_LOCK(8300, "退电旧电池弹出失败，仓门开启失败"),//换电池过程中的退电池过程：开门锁中出错
    FAILURE_EXCHANGE_RETURN_OPEN_B_LOCK(8301, "退电旧电池弹出失败,电池锁开失败"),//换电池过程中的退电池过程：开电池锁中出错
    FAILURE_EXCHANGE_RETURN_BATTERY_OUT(8302, "退电超时未取走旧电池"),//换电池过程中的退电池过程：没有取出电池
    FAILURE_EXCHANGE_RETURN_DONE(304, "退电退回成功"),
    ERROR_EXCHANGE_RETURN_NOT_CLOSE_DOOR(8303, "退电没有关闭仓门"),//换电池过程中的退电池过程：最后没有关门
    COMMAND_TIME_OUT(9001, "网络异常"),//借的时候下发的指令的时间和到达柜子的时间超过5s 默认阀值异常，此时柜子不响应借指令，借订单自动结束
    NO_BATTERY(9002, "无可借用的电池"),//无可借用的电池
    CABINET_BUSY(9003,"柜子占用中，稍后再试"),
    NO_BATTERY_RETURN(9004,"无空仓可以归还电池"),
    TIMEOUT(99999, "获取设备状态超时"),
    CABINET_OUTAGE(9005,"柜子断电"),
    ;

    OrderAbnormalReason(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static OrderAbnormalReason get(Integer code) {
        for (OrderAbnormalReason orderAbnormalReason : values()) {
            if (orderAbnormalReason.code.equals(code)) {
                return orderAbnormalReason;
            }
        }
        return null;
    }

    public static String orderAbnormalReasonDescription(Integer code){
        for (OrderAbnormalReason orderAbnormalReason : values()) {
            if (orderAbnormalReason.code.equals(code)) {
                return orderAbnormalReason.getDescription();
            }
        }
        return  "未知的异常状态";
    }


    private Integer code;
    private String description;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
