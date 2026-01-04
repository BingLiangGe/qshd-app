package com.gizwits.lease.dms.user.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-04
 */
@TableName("dms_user")
public class DmsUser extends Model<DmsUser> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键,
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 用户名
     */
    private String username;
    /**
     * 添加时间
     */
    private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;

    /**
     * 密码
     */
    private String password;
    /**
     * 手机,绑定时程序上控制唯一
     */
    private String mobile;


    /**
     * 国家
     */
    private String country;

    /**
     * 省
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 备注
     */
    private String remark;
    /**
     * 验证码
     */
    private String code;
    /**
     * 最后一次登录时间
     */
    @TableField("last_login_time")
    private Date lastLoginTime;
    /**
     * 是否删除：0未删除 1已删除
     */
    @TableField("is_deleted")
    private Integer isDeleted;

    /**
     * 0:通用
     * 1:微信小程序
     * 2.分仓管理员
     * 3.总仓管理员
     * 4.供应链(采购)
     * 5.财务
     */
    @TableField("terminal")
    private Integer terminal;

    /**
     * 仓库id
     */
    @TableField("depot_id")
    private Integer depotId;
    /** 微信openid */
    private String openid;

    /** 运营商id/代理商id */
    @TableField("agent_or_operator_id")
    private Integer agentOrOperatorId;

    /** 所属商家类型  0 代理商 1 运营商   */
    private Integer type;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }


    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setTerminal(Integer terminal) {
        this.terminal = terminal;
    }

    public Integer getTerminal() {
        return terminal;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCountry() {
        return country;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getProvince() {
        return province;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCity() {
        return city;
    }

    public Integer getDepotId() {
        return depotId;
    }

    public void setDepotId(Integer depotId) {
        this.depotId = depotId;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public Integer getAgentOrOperatorId() {
        return agentOrOperatorId;
    }

    public void setAgentOrOperatorId(Integer agentOrOperatorId) {
        this.agentOrOperatorId = agentOrOperatorId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "DmsUserSys{" +
        "id=" + id +
        ", username=" + username +
        ", ctime=" + ctime +
        ", utime=" + utime +
        ", password=" + password +
        ", mobile=" + mobile +
        ", country=" + country +
        ", province=" + province +
         ", city=" + city +
        ", remark=" + remark +
        ", code=" + code +
        ", lastLoginTime=" + lastLoginTime +
        ", isDeleted=" + isDeleted +
        ", terminal=" + terminal +

        "}";
    }
}
