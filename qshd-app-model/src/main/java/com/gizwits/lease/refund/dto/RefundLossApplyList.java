package com.gizwits.lease.refund.dto;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.gizwits.lease.refund.entity.RefundLossApplyImg;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 电池丢失找回退款审核
 * </p>
 *
 * @author fuzball
 * @since 2019-07-24
 */
@Data
public class RefundLossApplyList {

    private static final long serialVersionUID = 1L;

	private Integer id;
    /**
     * 退款单id
     */
	private String refundNo;
    /**
     * 电池条码
     */
	private String barCode;
    /**
     * 状态：1待审核，2审核通过，3审核不通过，4已退款
     */
	private Integer status;
    /**
     * 对应的丢失记录表ID
     */
	private Integer lossRecordId;
    /**
     * 退款金额，押金或者保证金
     */
	private BigDecimal amount;
    /**
     * 退回企业余额，则不生成券。
     */
	private BigDecimal companyFee;
    /**
     * 退款月卡天数，自动生成对应的券给用户，默认0则不生成
     */
	private Integer cardDay;
    /**
     * 用户id
     */
	private Integer userId;
    /**
     * 用户手机号
     */
	private String userMobile;
    /**
     * 用户昵称
     */
	private String userNickname;
    /**
     * 用户真实姓名
     */
	private String userRealName;
    /**
     * 退款原因
     */
	private String refundReason;
    /**
     * 审核原因
     */
	private String auditReason;
    /**
     * 审核人id
     */
	private Integer auditorSysId;
    /**
     * 审核人账户
     */
	private String auditorSysName;
    /**
     * 审核时间
     */
	private Date auditTime;
    /**
     * 退款人id
     */
	private Integer refunderSysId;
    /**
     * 操作人账户
     */
	private String refunderSysName;
    /**
     * 退款时间
     */
	private Date refundTime;
    /**
     * 申请人id
     */
	private Integer sysUserId;
    /**
     * 申请人账户
     */
	private String sysUserName;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 扣除的个人押金订单号
     */
	private String depositOrderNos;
    /**
     * 扣除的企业保证金流水号
     */
	private String depositCompanyOrderNos;
    /**
     * 扣除租金卡号的orderNo
     */
	private String orderNos;
    /**
     * 订单id
     */
	private String orderNo;
    /**
     * 企业ID
     */
	private Integer companyId;
    /**
     * 企业名称
     */
	private String companyName;

	private List<RefundLossApplyImg> applyImgList;

}
