package com.gizwits.lease.boliwei.qshd;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.boliwei
 * @Author: Micheal.chen
 * @CreateTime: 2018-11-16 09:55
 * @Description: 柜子设备上报借电或者还电的成功或失败的结果
 */
@Data
public class BoliweiCtrlResponseParam {


    public static final String RESULT_BORROW_OK = "borrow_ok";
    public static final String RESULT_BORROW_FAILURE = "borrow_failure";
    public static final String RESULT_REMAND_OK = "remand_ok";
    public static final String RESULT_REMAND_FAILURE = "remand_failure";
    public static final String RESULT_REMAND_EX_OK = "remand_ex_ok";
    public static final String RESULT_REMAND_EX_FAILURE = "remand_ex_failure";
    public static final String RESULT_REMAND_EX_UNCKECK_OK = "remand_ex_uncheck_ok";
    public static final String RESULT_REMAND_EX_UNCKECK_FAILURE = "remand_ex_uncheck_failure";
    public static final String RESULT_PROCESS = "process";


    // 执行结果
    private String result;
    // 执行过程类型
    private String type;
    // 执行过程相关的门编号
    private Integer index;
    // 执行过程相关的电池条码
    private String sn;
    //执行过程中柜子上报当前读取到的电池条码，柜子本地与下发的sn校验使用的
    private String cursn;
    //电池电量的百分比
    private String batSoc;

    private Object errs;  //无电池出来的时候上报--- 有电池出来的时候上报：List<BoliweiCtrlResponseParamErrs>


}