package com.gizwits.lease.refund.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 电池丢失找回退款审核，上传的图片
 * </p>
 *
 * @author fuzball
 * @since 2019-07-25
 */
@TableName("refund_loss_apply_img")
public class RefundLossApplyImg extends Model<RefundLossApplyImg> {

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
	@TableField("loss_record_id")
	private Integer lossRecordId;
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

	public Integer getLossRecordId() {
		return lossRecordId;
	}

	public void setLossRecordId(Integer lossRecordId) {
		this.lossRecordId = lossRecordId;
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
