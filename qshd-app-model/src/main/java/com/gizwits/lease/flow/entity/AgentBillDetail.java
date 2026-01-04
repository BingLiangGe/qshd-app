package com.gizwits.lease.flow.entity;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-09-19
 */
@TableName("agent_bill_detail")
public class AgentBillDetail extends Model<AgentBillDetail> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 创建时间
     */
	@JsonFormat(pattern = "yyyy年MM月",timezone="GMT+8")
	private Date ctime;
    /**
     * 修改时间
     */
	@JsonFormat(pattern = "yyyy年MM月dd号",timezone="GMT+8")
	private Date utime;
    /**
     * 市
     */
	private String city;
    /**
     * 省
     */
	private String province;
    /**
     * 存储的类型 1 每月数据 2 每天数据 3 个人数据
     */
	private Integer type;
    /**
     * 总收入(月卡)
     */
	private BigDecimal income;
    /**
     * 退款（月卡）
     */
	private BigDecimal refund;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户昵称
     */
	@TableField("user_name")
	private String userName;

	/**
	 * 净收入
	 */
	@TableField("net_income")
	private BigDecimal netIncome;

	/**
	 * 用户订单状态（月租）
	 */
	private Integer status;

	/**
	 * 订单号
	 */
	@TableField("order_no")
	private String orderNo;

	/**
	 * 代理商id
	 */
	@TableField("agent_id")
	private Integer agentId;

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

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public BigDecimal getIncome() {
		return income;
	}

	public void setIncome(BigDecimal income) {
		this.income = income;
	}

	public BigDecimal getRefund() {
		return refund;
	}

	public void setRefund(BigDecimal refund) {
		this.refund = refund;
	}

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

	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public BigDecimal getNetIncome() {
		return netIncome;
	}

	public void setNetIncome(BigDecimal netIncome) {
		this.netIncome = netIncome;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public Integer getAgentId() {
		return agentId;
	}

	public void setAgentId(Integer agentId) {
		this.agentId = agentId;
	}
}
