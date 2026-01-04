package com.gizwits.lease.warning.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

/**
 * 预警 电话通知人员名单
 * 
 * @Author 胡剑波（Bruce）
 * @Date  2020/5/6 16:21
 * @Param 
 * @return 
 **/
@TableName("warning_phone_call_notice_config")
public class WarningPhoneCallNoticeConfig {

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 手机号码
     **/
    @TableField("mobile_no")
    private String mobileNo;

    /**
     * 姓名
     **/
    @TableField("name")
    private String name;

    /**
     * 支持的地区，多个以“|”隔开，A代表支持所有地区，其它使用地区名称、如：深圳市
     **/
    @TableField("citys")
    private String citys;

    /**
     * 状态：0=有效、1=无效
     **/
    @TableField("status")
    private Integer status;

    @TableField("ctime")
    private Date ctime;

    @TableField("utime")
    private Date utime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo == null ? null : mobileNo.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getCitys() {
        return citys;
    }

    public void setCitys(String citys) {
        this.citys = citys == null ? null : citys.trim();
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }
}