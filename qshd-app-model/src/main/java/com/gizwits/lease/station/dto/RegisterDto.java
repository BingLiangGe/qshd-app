package com.gizwits.lease.station.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableName;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 注册
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public class RegisterDto {


    /**
     * 用户姓名
     */
	private String name;

    /**
     * 手机号
     */
	private String mobile;

	/**
	 * 验证码
	 */
	private String code;
    /**
     * 身份证号码
     */
	private String  cardNo;
    /**
     * 站点名称
     */
	private String stationName;
    /**
     * 站点id
     */
	private String stationId;

	/** base64图片 */
	private String imageBase;

	/** 图片后缀 如: jpg */
	private String suffix;

	/** 微信用户的openId */
	private String openid;

	/** 微信图像url */
	private String imageUrl;

	/** 城市 */
	private String city;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}

	public String getStationName() {
		return stationName;
	}

	public void setStationName(String stationName) {
		this.stationName = stationName;
	}

	public String getStationId() {
		return stationId;
	}

	public void setStationId(String stationId) {
		this.stationId = stationId;
	}

	public String getImageBase() {
		return imageBase;
	}

	public void setImageBase(String imageBase) {
		this.imageBase = imageBase;
	}

	public String getSuffix() {
		return suffix;
	}

	public void setSuffix(String suffix) {
		this.suffix = suffix;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getOpenId() {
		return openid;
	}

	public void setOpenId(String openId) {
		this.openid = openId;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
}
