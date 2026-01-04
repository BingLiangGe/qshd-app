package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author zhousy
 * @date 2020-05-22
 */
public class DeviceWifiUpdateDto {

    @NotNull
    @NotBlank
    @ApiModelProperty("设备mac不能为空")
    private String mac;

    private Boolean type;

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Boolean getType() {
        return type;
    }

    public void setType(Boolean type) {
        this.type = type;
    }
}
