package com.gizwits.lease.packages.dto;

import java.util.Date;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.packages.dto
 * @Author:
 * @CreateTime: 2018-12-21
 * @Description: 统计使用
 */

public class ContinuityUserPackageDto {

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 用户的有效月卡数
     */
    private Integer packageCountUse;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Integer getPackageCountUse() {
        return packageCountUse;
    }

    public void setPackageCountUse(Integer packageCountUse) {
        this.packageCountUse = packageCountUse;
    }
}
