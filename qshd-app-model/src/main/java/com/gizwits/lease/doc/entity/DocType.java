package com.gizwits.lease.doc.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

/**
 * <p>
 * 工单类型 工单类型
 * </p>
 *
 * @author jw
 * @since 2020-06-12
 */
@TableName("doc_type")
public class DocType {

    private static final long serialVersionUID = 1L;

    /**
     * 编号
     */
	@TableId(value="Id", type= IdType.AUTO)
	private Integer Id;
    /**
     * 工单名称 工单名称
     */
	private String name;
    /**
     * 启用状态 启用状态 1 启用 0 未启用
     */
	private Integer status;
    /**
     * 是否删除 是否删除 0 未删除 1 已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;
    /**
     * 创建时间 创建时间
     */
	private Date ctime;
    /**
     * 修改时间 修改时间
     */
	private Date utime;
    /**
     * 产品类型，暂时写死（0 柜子；1 电池；2 订单）
     */
	@TableField("product_type")
	private Integer productType;


	public Integer getId() {
		return Id;
	}

	public void setId(Integer Id) {
		this.Id = Id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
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

	public Integer getProductType() {
		return productType;
	}

	public void setProductType(Integer productType) {
		this.productType = productType;
	}

}
