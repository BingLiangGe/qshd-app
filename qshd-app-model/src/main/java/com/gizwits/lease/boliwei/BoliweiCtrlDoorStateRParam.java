package com.gizwits.lease.boliwei;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei
 * @Author: Micheal.chen
 * @CreateTime: 2018-10-24 10:59
 * @Description: ${Description}
 */
@Data
public class BoliweiCtrlDoorStateRParam {

//    0=启用，1=禁用，2=整柜禁用, 3=整柜启用,当ctrl_type为2和3时可不发doors内容
    public static final String CFG_TYPE = "set_door";
    public static final Integer CTRL_TYPE_ENABLE = 0;
    public static final Integer CTRL_TYPE_DISABLE = 1;
    public static final Integer CTRL_TYPE_ALL_DISABLE = 2;
    public static final Integer CTRL_TYPE_ALL_ENABLE = 3;

    /**
     *     柜子类型，，2=充电柜，3=换和充电一体，柜子出厂默认换电
     */
    public static final Integer MACHINE_TYPE_EXCHAGE = 1;//
    public static final Integer MACHINE_TYPE_CHARGING = 2;
    public static final Integer MACHINE_TYPE_EXCHAGE_CHARGING = 3;


    private String cfg_type;
    private String ts;
    private Integer ctrl_type;
    private Integer machine_type;




    private List<Doors> doors;

    @Data
    public static class Doors{
        private int  idx;
        private int stat;
    }



}
