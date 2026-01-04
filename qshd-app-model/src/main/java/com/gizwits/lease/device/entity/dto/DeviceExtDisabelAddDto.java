package com.gizwits.lease.device.entity.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 后台配置自动禁仓条码列表
 * </p>
 *
 * @author fuzball
 * @since 2020-05-15
 */
public class DeviceExtDisabelAddDto {
	/**
	 * 自增ID
	 */
	private Integer id;

    /**
     * 电池条码
     */
	private String barCode;

    /**
     * 禁仓原因
     */
	private String reason;

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}
}
