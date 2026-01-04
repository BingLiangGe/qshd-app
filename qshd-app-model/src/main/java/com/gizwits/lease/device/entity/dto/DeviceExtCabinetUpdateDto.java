package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public class DeviceExtCabinetUpdateDto {

    @NotNull
    @NotBlank
    @ApiModelProperty("设备序列号")
    private String sno;

    @NotNull
    @NotBlank
    @Size(max = 20)
    @ApiModelProperty("站点名称")
    private String name;

    @NotNull(message = "请填写完整的行政区")
    @NotBlank(message = "请填写完整的行政区")
    @ApiModelProperty("行政区-省")
    private String province;

    @NotNull(message = "请填写完整的行政区")
    @ApiModelProperty("行政区-市")
    private String city;

    @NotNull(message = "请填写完整的行政区")
    @ApiModelProperty("行政区-区")
    private String area;

    @ApiModelProperty("详细地址")
    private String address;

    @ApiModelProperty("是否展示在客户端")
    private Boolean showInClient;

    @ApiModelProperty("经度")
    private String longitude;

    @ApiModelProperty("纬度")
    private String latitude;


    /**
     * 是否是激活保存
     */
    private boolean activationSave;

    /** 备注 */
    private String remarks;

    /** 专属企业id，多个用","隔开 */
    private String exclusive;

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProvince() { return province; }

    public void setProvince(String province) { this.province = province; }

    public String getCity() { return city; }

    public void setCity(String city) { this.city = city; }

    public String getArea() { return area; }

    public void setArea(String area) { this.area = area; }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getShowInClient() {
        return showInClient;
    }

    public void setShowInClient(Boolean showInClient) {
        this.showInClient = showInClient;
    }

    public String getLongitude() { return longitude; }

    public void setLongitude(String longitude) { this.longitude = longitude; }

    public String getLatitude() { return latitude; }

    public void setLatitude(String latitude) { this.latitude = latitude; }

    public void setActivationSave(boolean activationSave) {
        this.activationSave = activationSave;
    }

    public boolean isActivationSave() {
        return activationSave;
    }

    public String getExclusive() {
        return exclusive;
    }

    public void setExclusive(String exclusive) {
        this.exclusive = exclusive;
    }
}
