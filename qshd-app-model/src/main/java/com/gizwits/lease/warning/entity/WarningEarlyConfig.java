package com.gizwits.lease.warning.entity;

import com.baomidou.mybatisplus.enums.IdType;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 预警信息的配置
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@TableName("warning_early_config")
public class WarningEarlyConfig extends Model<WarningEarlyConfig> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private Date ctime;
    private Date utime;
    @TableField("is_deleted")
    private Integer isDeleted;
    /**
     * 预警名称
     */
    @TableField("warning_name")
    private String warningName;
    /**
     * 预警类型，内置：1.硬件故障、2.软件故障
     */
    private Integer type;
    /**
     * 预警级别，内置：1.紧急、2.常规
     */
    private Integer level;
    /**
     * 预警的阈值 -- 弃用
     */
    private Double number;

    /**
     * 预警的阈值 -- new
     * 
     * @Author 胡剑波（Bruce）
     * @Date  2020/5/8 19:26
     * @Param 
     * @return 
     **/
    @TableField("value")
    private String value;

    /**
     * 参数名称
     */
    private String parameter;

    /**
     * 参数  大于  为 true  小于 false   --  弃用
     */
    private boolean req;

    /**
     * 是否锁仓断电   0  不下发锁仓和断电   1 下发锁仓且断电
     */
    private Integer lockout;
    /**
     * 额外处理人
     */
    @TableField("inform_user")
    private String informUser;
    /**
     * 额外处理人联系方式
     */
    @TableField("inform_user_mobile")
    private String informUserMobile;
    /**
     * 消息通知方式 0 全部  1  短信   2 钉钉  3电话
     */
    @TableField("msg_form")
    private String msgForm;
    /**
     * 消息通知地址
     */
    @TableField("msg_url")
    private String msgUrl;
    /**
     * 消息预警次数
     */
    @TableField("msg_count")
    private Integer msgCount;
    /**
     * 已处理预警次数
     */
    @TableField("msg_is_complet")
    private Integer msgIsComplet;
    /**
     * 未处理次数
     */
    @TableField("msg_untreated")
    private Integer msgUntreated;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getWarningName() {
        return warningName;
    }

    public void setWarningName(String warningName) {
        this.warningName = warningName;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Double getNumber() {
        return number;
    }

    public void setNumber(Double number) {
        this.number = number;
    }

    public String getInformUser() {
        return informUser;
    }

    public void setInformUser(String informUser) {
        this.informUser = informUser;
    }

    public String getInformUserMobile() {
        return informUserMobile;
    }

    public void setInformUserMobile(String informUserMobile) {
        this.informUserMobile = informUserMobile;
    }

    public String getMsgForm() {
        return msgForm;
    }

    public void setMsgForm(String msgForm) {
        this.msgForm = msgForm;
    }

    public String getMsgUrl() {
        return msgUrl;
    }

    public void setMsgUrl(String msgUrl) {
        this.msgUrl = msgUrl;
    }

    public Integer getMsgCount() {
        return msgCount;
    }

    public void setMsgCount(Integer msgCount) {
        this.msgCount = msgCount;
    }

    public Integer getMsgIsComplet() {
        return msgIsComplet;
    }

    public void setMsgIsComplet(Integer msgIsComplet) {
        this.msgIsComplet = msgIsComplet;
    }

    public Integer getMsgUntreated() {
        return msgUntreated;
    }

    public void setMsgUntreated(Integer msgUntreated) {
        this.msgUntreated = msgUntreated;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public String getParameter() {
        return parameter;
    }

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    public boolean isReq() {
        return req;
    }

    public void setReq(boolean req) {
        this.req = req;
    }

    public Integer getLockout() {
        return lockout;
    }

    public void setLockout(Integer lockout) {
        this.lockout = lockout;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
