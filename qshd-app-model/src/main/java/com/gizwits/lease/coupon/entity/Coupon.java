package com.gizwits.lease.coupon.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 优惠券模板表
 */
@TableName("coupon")
public class Coupon extends Model<Coupon> {
    @Override
    protected Serializable pkVal() {
        return this.couponId;
    }

    /**
     * 模板券编号
     */
    @TableId(value="coupon_id",type= IdType.AUTO)
    private Integer couponId;

    /**
     * 卷类型
     */
    private Integer type;

    /**
     * 城市
     */
    private String city;

    /**
     * 省份
     */
    private String province;

    /**
     * 创建时间
     */
    private Date ctime;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private Date startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private Date endTime;

    /**
     * 状态   0, 进行中/正常 1, 待审核 2, 已结束 3, 已拒绝 4,待发布
     */
    private Integer status;

    /**
     * 修改时间
     */
    @TableField("utime")
    private Date utime;

    /**
     * 单位
     */
    private String unit;
    /**
     * 数量
     */
    private Double num;

    /**
     * 活动名称
     */
    private String name;

    /** 优惠券数量 */
    private Integer couponNumber;

    /** 发放开始时间 */
    @TableField("grant_start_time")
    private Date grantStartTime;

    /** 发放结束时间 */
    @TableField("grant_end_time")
    private Date grantEndTime;

    /** 说明/备注 */
    private String remarks;

    /** 每人限量数量 */
    private Integer peopleLimitNumber;

    /** 领取后有效时长 -1 为永久有效 */
    private Integer validDay;

    /** 发放条件  1 老带新； 2 客服奖励 */
    private Integer grantCondition;

    /** 满减的额度  满的金额  */
    private Double freeFlag;

    /** 折算单价 */
    private Double unitPrice;

    /** 单日成本 */
    private Double oneDayCost;

    /** 总成本 */
    private Double totalCost;

    /** 财务审核拒绝原因 */
    private String refuseReason;
    /**
     * 能否退款，默认为1 true 可退款，不可退款标识为 0 false
     */
    @TableField("is_refund")
    private Boolean isrefund;

    /** 是否是定制活动：  0 非定制 1 广州定制  */
    private Integer customized;

    /** 邀请有效时间（活动时间内，邀请用户，多长时间内购买月卡有效，定制老带新活动字段）  0 表示活动期间内被邀请人购买月卡有效，其它值表示被邀请人n天内购买月卡有效 */
    @TableField("invitation_valid_day")
    private Integer invitationValidDay;

    /** 返券等待时间（活动时间内，邀请用户购买月卡后，多长时间内生效，定制老带新类型活动专用字段）  0 表示购买月卡后即有效，其它值表示被邀请人购买月卡后n天有效 */
    @TableField("invitation_rebate_day")
    private Integer invitationRebateDay;

    /** 用户类型  0 全部用户；1 新用户；2 活跃用户；3  非活跃用户；4 回流用户 */
    @TableField("user_type")
    private Integer userType;

    /** 产品类型 0 单电；1 双电 */
    @TableField("product_type")
    private Integer productType;

    /** 是否可赠送 0 可赠送；1 不可赠送 */
    @TableField("give_type")
    private Integer giveType;


	/**
	 * 校验字符串，创建活动时候随机生成
	 */
	@TableField("share_hash")
	private String shareHash;

	/**
	 * 支付金额-适用购买优惠券时用户实际支付的金额
	 *
	 * @Author 胡剑波（Bruce）
	 * @Date  2020/05/29 17:02
	 **/
    @TableField("payment_amount")
	private BigDecimal paymentAmount;

	public String getShareHash() {
		return shareHash;
	}

	public void setShareHash(String shareHash) {
		this.shareHash = shareHash;
	}

	public Boolean getIsrefund() {
        return isrefund;
    }

    public void setIsrefund(Boolean isrefund) {
        this.isrefund = isrefund;
    }
    public Double getFreeFlag() {
        return freeFlag;
    }

    public void setFreeFlag(Double freeFlag) {
        this.freeFlag = freeFlag;
    }

    public Integer getValidDay() {
        return validDay;
    }

    public void setValidDay(Integer validDay) {
        this.validDay = validDay;
    }

    public Integer getCouponNumber() {
        return couponNumber;
    }

    public void setCouponNumber(Integer couponNumber) {
        this.couponNumber = couponNumber;
    }

    public Date getGrantStartTime() {
        return grantStartTime;
    }

    public void setGrantStartTime(Date grantStartTime) {
        this.grantStartTime = grantStartTime;
    }

    public Date getGrantEndTime() {
        return grantEndTime;
    }

    public void setGrantEndTime(Date grantEndTime) {
        this.grantEndTime = grantEndTime;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Integer getPeopleLimitNumber() {
        return peopleLimitNumber;
    }

    public void setPeopleLimitNumber(Integer peopleLimitNumber) {
        this.peopleLimitNumber = peopleLimitNumber;
    }

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getNum() {
        return num;
    }

    public void setNum(Double num) {
        this.num = num;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGrantCondition() {
        return grantCondition;
    }

    public void setGrantCondition(Integer grantCondition) {
        this.grantCondition = grantCondition;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getOneDayCost() {
        return oneDayCost;
    }

    public void setOneDayCost(Double oneDayCost) {
        this.oneDayCost = oneDayCost;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public String getRefuseReason() {
        return refuseReason;
    }

    public void setRefuseReason(String refuseReason) {
        this.refuseReason = refuseReason;
    }

    public Integer getCustomized() {
        return customized;
    }

    public void setCustomized(Integer customized) {
        this.customized = customized;
    }

    public Integer getInvitationValidDay() {
        return invitationValidDay;
    }

    public void setInvitationValidDay(Integer invitationValidDay) {
        this.invitationValidDay = invitationValidDay;
    }

    public Integer getInvitationRebateDay() {
        return invitationRebateDay;
    }

    public void setInvitationRebateDay(Integer invitationRebateDay) {
        this.invitationRebateDay = invitationRebateDay;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public Integer getProductType() {
        return productType;
    }

    public void setProductType(Integer productType) {
        this.productType = productType;
    }

    public Integer getGiveType() {
        return giveType;
    }

    public void setGiveType(Integer giveType) {
        this.giveType = giveType;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
    }
}
