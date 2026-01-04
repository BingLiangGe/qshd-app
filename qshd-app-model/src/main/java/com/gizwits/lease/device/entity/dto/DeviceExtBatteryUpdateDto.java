package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtBatteryUpdateDto {

    @ApiModelProperty("电池sno")
    @NotBlank
    private String sno;

    @ApiModelProperty("电池MAC")
    @NotBlank(message = "MAC不能为空")
    @Pattern(regexp = "[0-9a-zA-Z]{1,16}", message = "MAC必须少于16个字符，并且是字母或数字组合")
    private String mac;

    @ApiModelProperty("电池条码")
    @NotBlank(message = "电池条码不能为空")
    @Pattern(regexp = "[0-9a-zA-Z]{1,20}", message = "电池必须少于20个字符，并且是字母或数字组合")
    private String barCode;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }
}
