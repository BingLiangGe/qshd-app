package com.gizwits.lease.packages.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 包时套餐订单返回
 * </p>
 *
 * @author zsy
 * @since 2019-02-15
 */
public class TimePackageOrderList implements Serializable{

    private static final long serialVersionUID = 1L;

	private String orderNo;
    /**
     * 有效期
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date validTime;

	/**来源类型：0 自费 ，1 优惠券，2 企业代缴*/
	private Integer formType;
	/**
	 * 月卡激活状态    -1 已失效,0 未激活,1激活,2冻结  已退款 7  已使用  状态 3 （丢失电池）已清零 9
	 */
	private Integer activeStatus;

	/** 月卡标题   num + unit + 换电服务 */
	private String title;
	/** 月卡状态 */
	private Integer status;

	/** 退款按钮状态 true 显示   false 不显示 */
	private boolean refundStatus;

	/** 天数 */
	private Integer num;
	/** 能否退款，默认为1 true 可退款，不可退款标识为 0 false */
	private boolean isrefund;

	/**
	 * 月卡金额
	 */
	private BigDecimal fee;

	/**
	 * 来源名称
	 */
	private String formName;

	/**
	 * 活动赠送标识  0 非活动赠送 1 活动赠送
	 */
	private Integer giveType;

	public boolean isIsrefund() {
		return isrefund;
	}

	public void setIsrefund(boolean isrefund) {
		this.isrefund = isrefund;
	}

	public Integer getNum() {
		return num;
	}

	public void setNum(Integer num) {
		this.num = num;
	}

	public boolean isRefundStatus() {
		return refundStatus;
	}

	public void setRefundStatus(boolean refundStatus) {
		this.refundStatus = refundStatus;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Date getValidTime() {
		return validTime;
	}

	public void setValidTime(Date validTime) {
		this.validTime = validTime;
	}

    public Integer getFormType() {
        return formType;
    }

    public void setFormType(Integer formType) {
        this.formType = formType;
    }

	public Integer getActiveStatus() {
		return activeStatus;
	}

	public void setActiveStatus(Integer activeStatus) {
		this.activeStatus = activeStatus;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public String getFormName() {
		return formName;
	}

	public void setFormName(String formName) {
		this.formName = formName;
	}

	public Integer getGiveType() {
		return giveType;
	}

	public void setGiveType(Integer giveType) {
		this.giveType = giveType;
	}
}
