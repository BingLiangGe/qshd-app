package com.gizwits.lease.dms.enums;


/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.common.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-04 14:42
 * @Description: ${Description}
 */
public enum TypeEnums  {

    FAILURE_BORROW_OPEN_D_LOCK(7100, "门锁打开失败"),//取电池过程：开门锁中出错
    FAILURE_BORROW_OPEN_B_LOCK(7101, "电池锁打开失败"),//取电池过程：开电池锁中出错
    FAILURE_BORROW_BATTERY_OUT(7102, "超时未取走电池"),//取电池过程：没有取出电池
    ERROR_BORROW_NOT_CLOSE_DOOR(7103, "仓门没有关闭"),//取电池过程：最后没有关门
    SUCCESS_BORROW(1104, "取出电池成功"),//取电池成功
    SUCCESS_REMAND(2105, "放入电池成功"),//投放电池成功
    FAILURE_REMAND_OPEN_D_LOCK(6100, "门锁打开失败"),//投放电池过程：开门锁中出错
    FAILURE_REMAND_OPEN_B_LOCK(6101, "电池锁打开失败"),//投放电池过程：开电池锁中出错
    FAILURE_REMAND_BATTERY_IN(6102, "超时未放入电池"),//投放电池过程：没有插入电池
    FAILURE_REMAND_BATTERY_CHECK(6103, "插入的电池无效"),//投放电池过程：识别电池出错
    ERROR_REMAND_NOT_CLOSE_DOOR(6104, "仓门没有关闭"),//投放电池过程：最后没有关门
    RROR_REMAND_NOT_BATTERY_LOCK(6105, "电池锁锁电池失败"),//还电池认证过程：电池锁锁电池失败
    COMMAND_TIME_OUT(9001, "指令下发超时"),//借的时候下发的指令的时间和到达柜子的时间超过5s 默认阀值异常，此时柜子不响应借指令，借订单自动结束
    LESS_ONE_EMPTY_WAREHOSE(9002, "少于1个空仓"),
    SYSTEM_BUSY(9003,"系统繁忙"),
    PLEASE_CHOOSE_EMPTY_WAREHOUSE(9004,"请选择空仓"),
    PLEASE_CHOOSE_A_STORAGE_WITH_BATTERIES(9005,"请选择有电池的仓"),
    DISABLED(9006,"仓门已禁用"),
    SNO_EMPTY(9007, "上报结果barCode为空,请补录"),
    ;


    private Integer code;
    private String desc;

    TypeEnums(Integer code, String desc) {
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

    public static TypeEnums getByCode(Integer code) {
        for (TypeEnums typeEnums : values()) {
            if (typeEnums.getCode().equals(code)) return typeEnums;
        }
        return null;
    }

}
