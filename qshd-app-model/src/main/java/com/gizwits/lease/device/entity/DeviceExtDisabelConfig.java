package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 后台配置自动禁仓条码列表
 * </p>
 *
 * @author fuzball
 * @since 2020-05-26
 */
@TableName("device_ext_disabel_config")
public class DeviceExtDisabelConfig extends Model<DeviceExtDisabelConfig> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
	private Date ctime;
    /**
     * 电池条码
     */
	@TableField("bar_code")
	private String barCode;
    /**
     * 添加人
     */
	@TableField("sys_user_id")
	private Integer sysUserId;
    /**
     * 添加人名称
     */
	@TableField("sys_user_name")
	private String sysUserName;
    /**
     * 是否删除  1 已删除  0 未删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;
    /**
     * 是否已禁用   1 已禁用成功   0 未触发禁用
     */
	@TableField("is_disable")
	private Integer isDisable;
    /**
     * 禁仓原因
     */
	private String reason;
    /**
     * 城市
     */
	private String city;
    /**
     * 区域
     */
	private String area;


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

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	public String getSysUserName() {
		return sysUserName;
	}

	public void setSysUserName(String sysUserName) {
		this.sysUserName = sysUserName;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getIsDisable() {
		return isDisable;
	}

	public void setIsDisable(Integer isDisable) {
		this.isDisable = isDisable;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
