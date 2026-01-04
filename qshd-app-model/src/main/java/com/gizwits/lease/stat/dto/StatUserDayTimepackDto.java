package com.gizwits.lease.stat.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 每日用户租金收入统计 城市分账
 * </p>
 *
 * @author fuzball
 * @since 2019-01-29
 */
public class StatUserDayTimepackDto {
    /**
     * 用户ID
     */
    private Integer userId;
    /**
     * 用户昵称
     */
    private String userName;
    /**
     * 合计收入金额
     */
    private BigDecimal money;
    /**
     * 创建时间
     */
    private Date ctime;
    /**
     * 省份
     */
    private String province;
    /**
     * 城市
     */
    private String city;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public BigDecimal getMoney() {
        return money;
    }

    public void setMoney(BigDecimal money) {
        this.money = money;
    }
}
