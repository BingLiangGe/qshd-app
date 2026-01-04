package com.gizwits.lease.course.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author jw
 * @since 2020-05-06
 */
@TableName("course_record")
public class CourseRecord extends Model<CourseRecord> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 创建时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	private Date ctime;
    /**
     * 更新时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	private Date utime;
    /**
     * 标题
     */
	private String title;
    /**
     * 内容
     */
	private String content;
    /**
     * 浏览量
     */
	private Integer count;
    /**
     * 类型 1 常见问题  2 新手指引  3 骑手交规  4 锂电知识
     */
	private Integer type;
    /**
     * 已解决
     */
	private Integer settled;
    /**
     * 未解决
     */
	private Integer unsettled;
    /**
     * 是否置顶  0 未置顶  1 置顶
     */
	@TableField("is_top")
	private Integer isTop;
    /**
     * 置顶时间
     */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@TableField("top_time")
	private Date topTime;
    /**
     * 系统管理账户id
     */
	@TableField("sys_user_id")
	private Integer sysUserId;
    /**
     * 系统管理账户名称
     */
	@TableField("sys_user_name")
	private String sysUserName;
    /**
     * 是否删除：0,否；1,是
     */
	@TableField("is_deleted")
	private Integer isDeleted;

	@TableField("traffic_count")
	private  Integer trafficCount;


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

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getSettled() {
		return settled;
	}

	public void setSettled(Integer settled) {
		this.settled = settled;
	}

	public Integer getUnsettled() {
		return unsettled;
	}

	public void setUnsettled(Integer unsettled) {
		this.unsettled = unsettled;
	}

	public Integer getIsTop() {
		return isTop;
	}

	public void setIsTop(Integer isTop) {
		this.isTop = isTop;
	}

	public Date getTopTime() {
		return topTime;
	}

	public void setTopTime(Date topTime) {
		this.topTime = topTime;
	}

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	public String getSysUserName() {
		return sysUserName;
	}

	public void setSysUserName(String sysUserName) {
		this.sysUserName = sysUserName;
	}

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public Integer getTrafficCount() {
		return trafficCount;
	}

	public void setTrafficCount(Integer trafficCount) {
		this.trafficCount = trafficCount;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
