package com.gizwits.lease.protocol.entity;


import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * <p>
 *  增加/修改 协议实体
 * </p>
 *
 * @author zsy
 * @since 2019-03-26
 */
public class addOrUpdateUserProtocolDto {

	/**
	 * 主键,自增长
	 */
	private Integer id;
	/**
	 * 协议编号
	 */
	private String protocolNumber;
	/**
	 * 协议名称
	 */
	private String protocolName;
	/**
	 * 协议类型
	 */
	private Integer protocolType;
	/**
	 * 创建/更新日期
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
	private Date utime;

	/**
	 * 协议文本内容
	 */
	private String protocolInfo;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getProtocolNumber() {
		return protocolNumber;
	}

	public void setProtocolNumber(String protocolNumber) {
		this.protocolNumber = protocolNumber;
	}

	public Integer getProtocolType() {
		return protocolType;
	}

	public void setProtocolType(Integer protocolType) {
		this.protocolType = protocolType;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public String getProtocolInfo() {
		return protocolInfo;
	}

	public void setProtocolInfo(String protocolInfo) {
		this.protocolInfo = protocolInfo;
	}

	public String getProtocolName() {
		return protocolName;
	}

	public void setProtocolName(String protocolName) {
		this.protocolName = protocolName;
	}

}
