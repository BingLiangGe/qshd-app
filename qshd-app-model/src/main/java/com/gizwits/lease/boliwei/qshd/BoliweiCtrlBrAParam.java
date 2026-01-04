package com.gizwits.lease.boliwei.qshd;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei.qshd
 * @Author: Micheal.chen
 * @CreateTime: 2018-11-24 12:05
 * @Description: ${Description}
 */
@Data
public class BoliweiCtrlBrAParam {
    public static final String CTRL_TYPE_BORROW = "borrow";
    public static final String CTRL_TYPE_REMAND = "remand";
    public static final String CTRL_TYPE_REMAND_EX = "remand_ex";
    public static final String CTRL_TYPE_REMAND_EX_UNCHECK = "remand_ex_uncheck";



    private String ctrl_type;
    private Long utc;
    private String sn;


    public BoliweiCtrlBrAParam(String ctrl_type) {
        this.ctrl_type = ctrl_type;
    }




}
