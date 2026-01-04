package com.gizwits.lease.coupon.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author jw
 * @since 2020-02-19
 */
@TableName("inviter_rule")
public class InviterRule extends Model<InviterRule> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;

	/**
	 *  创建时间
	 */
	@TableField("ctime")
	private Date ctime;

	/**
	 *  更新时间
	 */
	@TableField("utime")
	private Date utime;

	/**
	 *  分享邀请规则
	 */
	@TableField("rule")
	private String rule;

	/**
	 * 显示序列
	 */
	@TableField("sort")
	private Integer sort;

	/**
	 * 是否删除：0,否；1,是
	 */
	@TableField("is_deleted")
	private BigDecimal isDeleted;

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

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public String getRule() {
		return rule;
	}

	public void setRule(String rule) {
		this.rule = rule;
	}

	public Integer getSort() {
		return sort;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}

	public BigDecimal getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(BigDecimal isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	public String toString() {
		return "InviterRule{" +
				"id=" + id +
				", ctime=" + ctime +
				", utime=" + utime +
				", rule='" + rule + '\'' +
				", sort=" + sort +
				", isDeleted=" + isDeleted +
				'}';
	}

	@Override
	protected Serializable pkVal() {
		return null;
	}
}
