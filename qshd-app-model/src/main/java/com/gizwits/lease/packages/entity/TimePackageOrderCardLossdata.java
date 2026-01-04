package com.gizwits.lease.packages.entity;

import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;

/**
 * <p>
 * 月卡流失数据统计
 * </p>
 *
 * @author fuzball
 * @since 2019-04-26
 */
@TableName("time_package_order_card_lossdata")
public class TimePackageOrderCardLossdata extends Model<TimePackageOrderCardLossdata> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 创建时间
     */
    private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Integer userId;
    /**
     * 月卡订单状态
     */
    @TableField("card_status")
    private Integer cardStatus;
    /**
     * 月卡最后有效期
     * 每次激活都更新该字段
     * 每次退款也更新成当前时间
     * 冻结不进行更新
     */
    @TableField("valid_time")
    private Date validTime;
    /**
     * 省份
     */
    private String province;
    /**
     * 城市
     */
    private String city;
    /**
     * 单位
     */
    private String unit;
    /**
     * 数量
     */
    private Integer num;
    /**
     * 来源类型：0 自费 ，1 优惠券，2 企业代缴,5 冻结月卡返
     */
    @TableField("form_type")
    private Integer formType;
    /**
     * 来源名称，企业则填企业名称，优惠券则填活动名称
     */
    @TableField("from_name")
    private String fromName;
    /**
     * 用户累计购买月卡次数
     */
    @TableField("card_pay_total")
    private Integer cardPayTotal;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getCardStatus() {
        return cardStatus;
    }

    public void setCardStatus(Integer cardStatus) {
        this.cardStatus = cardStatus;
    }

    public Date getValidTime() {
        return validTime;
    }

    public void setValidTime(Date validTime) {
        this.validTime = validTime;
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

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public Integer getFormType() {
        return formType;
    }

    public void setFormType(Integer formType) {
        this.formType = formType;
    }

    public String getFromName() {
        return fromName;
    }

    public void setFromName(String fromName) {
        this.fromName = fromName;
    }

    public Integer getCardPayTotal() {
        return cardPayTotal;
    }

    public void setCardPayTotal(Integer cardPayTotal) {
        this.cardPayTotal = cardPayTotal;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
