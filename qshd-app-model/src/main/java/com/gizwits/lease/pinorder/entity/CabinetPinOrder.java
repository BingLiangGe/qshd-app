package com.gizwits.lease.pinorder.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * PIN码同步预生成订单
 * </p>
 *
 * @author fuzball
 * @since 2018-12-15
 */
@TableName("cabinet_pin_order")
public class CabinetPinOrder extends Model<CabinetPinOrder> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
	 * 借出订单号
     */
	@TableField("order_no")
	private String orderNo;
    /**
	 * 在线PIN归还的订单号
	 */
	@TableField("remand_order_no")
	private String remandOrderNo;
	/**
	 * 创建时间
	 */
	private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;
    /**
     * 电柜子mac 
     */
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 站点名称
     */
	@TableField("cabinet_name")
	private String cabinetName;
    /**
     * pin码对应ID
     */
	@TableField("pin_id")
	private Integer pinId;
    /**
     * 6位随机pin码
     */
	private Integer pinkey;


	@TableField("qrcode_type")
	private Integer qrCodeType;//0:借用,1:还电,2:换电，


    /**
     * 1:新生成，2.已领用3.已消费4.过期
     */
	@TableField("pin_status")
	private Integer pinStatus;
    /**
     * 用户的id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户名称
     */
	@TableField("user_nickname")
	private String userNickname;
    /**
     * 归还电池条码
     */
	@TableField("in_bar_sn")
	private String inBarSn;
    /**
     * 借出电池条码
     */
	@TableField("out_bar_sn")
	private String outBarSn;
    /**
     * 归还柜门
     */
	@TableField("in_idx")
	private Integer inIdx;
    /**
     * 借出的柜门
     */
	@TableField("out_idx")
	private Integer outIdx;
    /**
     * 归还的状态
     */
	@TableField("in_order_status")
	private Integer inOrderStatus;
    /**
     * 借出的状态
     */
	@TableField("out_order_status")
	private Integer outOrderStatus;
    /**
     * 异常原因
     */
	private String remark;
    /**
	 *  默认 0  1-在线同步  0-离线同步
     */
	@TableField("is_online")
	private Boolean isOnline;
	/**
	 *  PIN码绑定的要换的订单号，为空则默认时间长的电池
	 */
	@TableField("bind_order_no")
	private String bindOrderNo;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public String getRemandOrderNo() {
		return remandOrderNo;
	}

	public void setRemandOrderNo(String remandOrderNo) {
		this.remandOrderNo = remandOrderNo;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public String getCabinetName() {
		return cabinetName;
	}

	public void setCabinetName(String cabinetName) {
		this.cabinetName = cabinetName;
	}

	public Integer getPinId() {
		return pinId;
	}

	public void setPinId(Integer pinId) {
		this.pinId = pinId;
	}

	public Integer getPinkey() {
		return pinkey;
	}

	public void setPinkey(Integer pinkey) {
		this.pinkey = pinkey;
	}

	public Integer getPinStatus() {
		return pinStatus;
	}

	public void setPinStatus(Integer pinStatus) {
		this.pinStatus = pinStatus;
	}

	public Integer getQrCodeType() {
		return qrCodeType;
	}

	public void setQrCodeType(Integer qrCodeType) {
		this.qrCodeType = qrCodeType;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUserNickname() {
		return userNickname;
	}

	public void setUserNickname(String userNickname) {
		this.userNickname = userNickname;
	}

	public String getInBarSn() {
		return inBarSn;
	}

	public void setInBarSn(String inBarSn) {
		this.inBarSn = inBarSn;
	}

	public String getOutBarSn() {
		return outBarSn;
	}

	public void setOutBarSn(String outBarSn) {
		this.outBarSn = outBarSn;
	}

	public Integer getInIdx() {
		return inIdx;
	}

	public void setInIdx(Integer inIdx) {
		this.inIdx = inIdx;
	}

	public Integer getOutIdx() {
		return outIdx;
	}

	public void setOutIdx(Integer outIdx) {
		this.outIdx = outIdx;
	}

	public Integer getInOrderStatus() {
		return inOrderStatus;
	}

	public void setInOrderStatus(Integer inOrderStatus) {
		this.inOrderStatus = inOrderStatus;
	}

	public Integer getOutOrderStatus() {
		return outOrderStatus;
	}

	public void setOutOrderStatus(Integer outOrderStatus) {
		this.outOrderStatus = outOrderStatus;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	@Override
    protected Serializable pkVal() {
        return this.id;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Boolean getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(Boolean online) {
        isOnline = online;
    }

	public String getBindOrderNo() {
		return bindOrderNo;
	}

	public void setBindOrderNo(String bindOrderNo) {
		this.bindOrderNo = bindOrderNo;
	}
}
