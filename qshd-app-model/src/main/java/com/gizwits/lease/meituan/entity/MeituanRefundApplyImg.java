package com.gizwits.lease.meituan.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 美团线下退款审核，财务上传的操作图片
 * </p>
 *
 * @author fuzball
 * @since 2020-01-11
 */
@TableName("meituan_refund_apply_img")
public class MeituanRefundApplyImg extends Model<MeituanRefundApplyImg> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 图片地址
     */
	private String path;
    /**
     * 对应的丢失操作记录ID
     */
	@TableField("mt_refund_id")
	private Integer mtRefundId;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 是否删除 0 未删除 1已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;
    /**
     * 0 申请
     */
	private Integer type;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public Integer getMtRefundId() {
		return mtRefundId;
	}

	public void setMtRefundId(Integer mtRefundId) {
		this.mtRefundId = mtRefundId;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
