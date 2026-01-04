package com.gizwits.lease.device.cabinet2;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-07-11 14:53
 * @Description: 2.0柜子的出电池阀值和密码设置
 */

public class CabinetInfoConfig {
    private Integer out_battery_threshold;  //柜子出电池电量的阀值范围（75-95）
    private String cabinet_login_password;   //柜子的登陆密码
    private boolean is_config_out_bar_value;
    private boolean opt_result_ok;  //true 代表柜子设置成功，false 代表柜子设置失败


    public Integer getOut_battery_threshold() {
        return out_battery_threshold;
    }

    public void setOut_battery_threshold(Integer out_battery_threshold) {
        this.out_battery_threshold = out_battery_threshold;
    }

    public String getCabinet_login_password() {
        return cabinet_login_password;
    }

    public void setCabinet_login_password(String cabinet_login_password) {
        this.cabinet_login_password = cabinet_login_password;
    }

    public boolean isIs_config_out_bar_value() {
        return is_config_out_bar_value;
    }

    public void setIs_config_out_bar_value(boolean is_config_out_bar_value) {
        this.is_config_out_bar_value = is_config_out_bar_value;
    }

    public boolean isOpt_result_ok() {
        return opt_result_ok;
    }

    public void setOpt_result_ok(boolean opt_result_ok) {
        this.opt_result_ok = opt_result_ok;
    }
}
