package com.gizwits.lease.protocol.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *  增加/修改 协议实体
 * </p>
 *
 * @author zsy
 * @since 2019-03-26
 */
public class UserProtocolDto {

	/** 协议id */
	private Integer id;
    /**
     * 协议名称
     */
	private String protocolName;

	/**
	 * 协议文本内容
	 */
	private String protocolInfo;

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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}
}
