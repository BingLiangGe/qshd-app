package com.gizwits.lease.leasecar.dto;

import org.hibernate.validator.constraints.NotBlank;

/**
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/08/11 16:00
 */
public class BindCarDTO {

    @NotBlank(message = "访问密码不能为空")
    private String pwd;

    @NotBlank(message = "用户ID不能为空")
    private String userId;

    @NotBlank(message = "车架号不能为空")
    private String carNo;

    //车牌
    private String carLicense;

    //合同附件URL（多个以“,”隔开）
    private String contractFiles;


    public String getPwd() {
        return pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCarNo() {
        return carNo;
    }

    public void setCarNo(String carNo) {
        this.carNo = carNo;
    }

    public String getCarLicense() {
        return carLicense;
    }

    public void setCarLicense(String carLicense) {
        this.carLicense = carLicense;
    }

    public String getContractFiles() {
        return contractFiles;
    }

    public void setContractFiles(String contractFiles) {
        this.contractFiles = contractFiles;
    }
}
