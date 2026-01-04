package com.gizwits.lease.cabinet.enums;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-16 17:24
 * @Description: 柜子快照上报类型更新
 */

//1 整柜当前状态  2 单个仓门状态 3 其他待
public enum CaptureShotTransformatioinType {

    all_cabinet_door_status(1, "整柜当前状态"),
    single_cabient_door_status(2, "单个仓门状态"),
    other(3, "未定义"),


    ;

    Integer type;
    String desc;

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    CaptureShotTransformatioinType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static CaptureShotTransformatioinType get(Integer code) {
        for (CaptureShotTransformatioinType captureShotTransformatioinType : values()) {
            if (captureShotTransformatioinType.type.equals(code)) {
                return captureShotTransformatioinType;
            }
        }
        return null;
    }
}
