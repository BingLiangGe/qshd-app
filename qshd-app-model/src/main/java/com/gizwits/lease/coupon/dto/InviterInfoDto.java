package com.gizwits.lease.coupon.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-04-03
 */
public class InviterInfoDto {

    private static final long serialVersionUID = 1L;

    /**
     * 邀请人id
     */
	private Integer inviterId;
    /**
     * 被邀请人id
     */
	private Integer inviteeId;

	public Integer getInviterId() {
		return inviterId;
	}

	public void setInviterId(Integer inviterId) {
		this.inviterId = inviterId;
	}

	public Integer getInviteeId() {
		return inviteeId;
	}

	public void setInviteeId(Integer inviteeId) {
		this.inviteeId = inviteeId;
	}
}
