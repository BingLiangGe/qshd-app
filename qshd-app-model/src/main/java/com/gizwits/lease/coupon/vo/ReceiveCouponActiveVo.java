package com.gizwits.lease.coupon.vo;

import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;

/**
 * @Author fuzball
 * @Description 活动页面数据统计
 * @Date 2020/5/20 15:54
 * @Param
 * @return
 **/
public class ReceiveCouponActiveVo implements Serializable {

    /**
     * 活动类型匹配ID
     */
    private Integer activeId=null;

    /**
     * 购买活动ID
     */
    private Integer buyActiveId=null;

    private String activeName=null;
    /**
     * 适用城市
     */
    private String city=null;
    /**
     * 省份
     */
    private String province=null;
    /**
     * 1 点击  2 分享
     */
    private Integer type=null;
    /**
     * 动作
     */
    private String action=null;
    /**
     * 当前页面url
     */
    private String url=null;

    private Integer userId = 0;
    private String mobile=null;

    public Integer getActiveId() {
        return activeId;
    }

    public void setActiveId(Integer activeId) {
        this.activeId = activeId;
    }

    public Integer getBuyActiveId() {
        return buyActiveId;
    }

    public void setBuyActiveId(Integer buyActiveId) {
        this.buyActiveId = buyActiveId;
    }

    public String getActiveName() {
        return activeName;
    }

    public void setActiveName(String activeName) {
        this.activeName = activeName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
}
