package com.gizwits.lease.fee.entity;

import com.baomidou.mybatisplus.enums.IdType;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 满赠优惠
 * </p>
 *
 * @author Joke
 * @since 2018-07-04
 */
@TableName("fee_standard_give")
public class FeeStandardGive extends Model<FeeStandardGive> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
	@TableField("fee_standard_id")
	private Integer feeStandardId;
    /**
     * 满多少
     */
	@TableField("full_num")
	@NotNull
	private Integer fullNum;
    /**
     * 送多少
     */
	@TableField("give_num")
	@NotNull
	private Integer giveNum;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getFeeStandardId() {
		return feeStandardId;
	}

	public void setFeeStandardId(Integer feeStandardId) {
		this.feeStandardId = feeStandardId;
	}

	public Integer getFullNum() {
		return fullNum;
	}

	public void setFullNum(Integer fullNum) {
		this.fullNum = fullNum;
	}

	public Integer getGiveNum() {
		return giveNum;
	}

	public void setGiveNum(Integer giveNum) {
		this.giveNum = giveNum;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
