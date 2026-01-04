package com.gizwits.lease.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.enums.MutexType;
import com.gizwits.lease.user.entity.User;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.user.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-10-31 14:00
 * @Description: ${Description}
 */
@Data
public class UserForBindCabinet {
    private static final String DEFAULT_REGION = "未知";

    private Integer id;


    /**
     * 注册时间
     */
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date ctime;

    /**
     * 头像地址
     */
    private String avatar;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * openid
     */
    private String openid;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * province + city
     */
    private String region;

    /**
     * 性别
     */
    private Integer gender;

    /**
     * 性别描述
     */
    private String genderDesc;

    /**
     * 手机号
     */
    private String mobile;
    /**
     * 账号
     */
    private String account;

    /**
     * 是否绑定手机
     */
    private String bindMobile;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date authorizationTime;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date moveInBlackTime;

    @ApiModelProperty("最后一次登录时间")
    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date lastLoginTime;

    private Date timePackageOrderValidDate;

    private boolean isValid;

    public UserForBindCabinet(){

    }

    public UserForBindCabinet(UserForBindCabinet user) {
        BeanUtils.copyProperties(user, this);
        this.bindMobile = Objects.isNull(this.mobile) ? MutexType.NO.getDesc() : MutexType.YES.getDesc();
        if (StringUtils.isBlank(this.getProvince()) && StringUtils.isBlank(this.getCity())) {
            this.region = DEFAULT_REGION;
        } else {
            if (StringUtils.isBlank(this.getCity())) {
                this.region = this.getProvince();
            } else {
                this.region = this.getProvince() + "/" + this.getCity();
            }
        }
        this.isValid=new Date().before(timePackageOrderValidDate)?true:false;
    }


    @Override
    public String toString() {
        return "UserForBindCabinet{" +
                "id=" + id +
                ", ctime=" + ctime +
                ", avatar='" + avatar + '\'' +
                ", nickname='" + nickname + '\'' +
                ", openid='" + openid + '\'' +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                ", region='" + region + '\'' +
                ", gender=" + gender +
                ", genderDesc='" + genderDesc + '\'' +
                ", mobile='" + mobile + '\'' +
                ", account='" + account + '\'' +
                ", bindMobile='" + bindMobile + '\'' +
                ", authorizationTime=" + authorizationTime +
                ", moveInBlackTime=" + moveInBlackTime +
                ", lastLoginTime=" + lastLoginTime +
                ", timePackageOrderValidDate=" + timePackageOrderValidDate +
                ", isValid=" + isValid +
                '}';
    }
}
