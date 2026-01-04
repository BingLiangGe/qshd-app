package com.gizwits.lease.enums;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-28 17:52
 * @Description: ${Description}
 */
public enum BoliweiCtrlDoorStateRParamCfgType {

    SET_DOOR("set_door", "禁用启用仓门"),
    GET_PARAM("get_param", "柜子同步业务后台仓门禁用信息"),
    DISABLE_DOOR("disable_door", "柜子上报仓门禁用信息"),
    CHARGE_EN("charge_en", "控制柜子单元仓停止或启动充电"),  // 整柜上报里面为充电控制状态 0 = 关闭充电 1 = 开启充电
    CHARGE("charge", "控制柜子单元仓停止或启动充电"),  // 0 = 关闭充电 1 = 开启充电  整柜上报里面，为柜子单元仓充电的状态 0 = 正在充电 1 = 停止充电
    SET_CABINET_BR_ELE("set_br_ele", "控制柜子借出电池电量的阀值"),  //0 = 关闭充电 1 = 开启充电

    ;
    String type;
    String desc;

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    BoliweiCtrlDoorStateRParamCfgType(String type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static BoliweiCtrlDoorStateRParamCfgType get(String type) {
        for (BoliweiCtrlDoorStateRParamCfgType doorStateRParamCfgType : values()) {
            if (doorStateRParamCfgType.type.equals(type)) {
                return doorStateRParamCfgType;
            }
        }
        return null;
    }
}
