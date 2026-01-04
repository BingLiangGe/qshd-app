package com.gizwits.lease.device.cabinet2;

import lombok.Data;

import java.io.Serializable;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-25 15:55
 * @Description: 订单参数
 */

public class OrderCtrlData implements Serializable {

    private String order_no;//操作编号，订单号加三位随机数
    private String sn;//电池条码
    private Integer time_out_config;
    private boolean is_return_check=true;//告诉柜子是否需要校验电池
    private boolean if_change_battery_process;//是否是换的还或借
    private Integer user_id; // 用户id


    public String getOrder_no() {
        return order_no;
    }

    public void setOrder_no(String order_no) {
        this.order_no = order_no;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public Integer getTime_out_config() {
        return time_out_config;
    }

    public void setTime_out_config(Integer time_out_config) {
        this.time_out_config = time_out_config;
    }

    public boolean isIs_return_check() {
        return is_return_check;
    }

    public void setIs_return_check(boolean is_return_check) {
        this.is_return_check = is_return_check;
    }

    public boolean isIf_change_battery_process() {
        return if_change_battery_process;
    }

    public void setIf_change_battery_process(boolean if_change_battery_process) {
        this.if_change_battery_process = if_change_battery_process;
    }

    public Integer getUser_id() {
        return user_id;
    }

    public void setUser_id(Integer user_id) {
        this.user_id = user_id;
    }
}
