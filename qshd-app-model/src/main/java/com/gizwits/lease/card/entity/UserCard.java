package com.gizwits.lease.card.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 用户的卡券
 * </p>
 *
 * @author ${author}
 * @since 2018-01-24
 */
@TableName("user_card")
public class UserCard extends Model<UserCard> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 用户ID
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 卡券ID
     */
	@TableField("card_id")
	private String cardId;
    /**
     * 卡券code
     */
	private String code;
    /**
     * 领取渠道 1:微信 2:app
     */
	@TableField("receive_channel")
	private Integer receiveChannel;
    /**
     * 卡券状态 1:正常 2:已使用 3:已失效
     */
	private Integer status;
    /**
     * 卡券领取时间
     */
	@TableField("received_time")
	private Date receivedTime;
    /**
     * 卡券使用时间
     */
	@TableField("consumed_time")
	private Date consumedTime;
    /**
     * 卡券生效时间
     */
	@TableField("begin_time")
	private Date beginTime;
    /**
     * 卡券过期时间
     */
	@TableField("end_time")
	private Date endTime;
    /**
     * 数据创建时间
     */
	private Date ctime;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getCardId() {
		return cardId;
	}

	public void setCardId(String cardId) {
		this.cardId = cardId;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public Integer getReceiveChannel() {
		return receiveChannel;
	}

	public void setReceiveChannel(Integer receiveChannel) {
		this.receiveChannel = receiveChannel;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Date getReceivedTime() {
		return receivedTime;
	}

	public void setReceivedTime(Date receivedTime) {
		this.receivedTime = receivedTime;
	}

	public Date getConsumedTime() {
		return consumedTime;
	}

	public void setConsumedTime(Date consumedTime) {
		this.consumedTime = consumedTime;
	}

	public Date getBeginTime() {
		return beginTime;
	}

	public void setBeginTime(Date beginTime) {
		this.beginTime = beginTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
