package com.gizwits.lease.protocol.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-03-26
 */
@TableName("user_protocol")
public class UserProtocol extends Model<UserProtocol> {

    private static final long serialVersionUID = 1L;

	/**
	 * 主键,自增长
	 */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;
    /**
     * 协议编号
     */
	@TableField("protocol_number")
	private String protocolNumber;
    /**
     * 协议名称
     */
	@TableField("protocol_name")
	private String protocolName;
    /**
     * 协议类型
     */
	@TableField("protocol_type")
	private Integer protocolType;
    /**
     * 创建/更新日期
     */
	private Date utime;

	/**
	 * 协议文本内容
	 */
	@TableField("protocol_info")
	private String protocolInfo;

	/**
	 * 图片名称，多张时以，隔开
	 */
	@TableField("img_name")
	private String imgName;

	public String getProtocolInfo() {
		return protocolInfo;
	}

	public void setProtocolInfo(String protocolInfo) {
		this.protocolInfo = protocolInfo;
	}

	public String getImgName() {
		return imgName;
	}

	public void setImgName(String imgName) {
		this.imgName = imgName;
	}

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

	public String getProtocolName() {
		return protocolName;
	}

	public void setProtocolName(String protocolName) {
		this.protocolName = protocolName;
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
