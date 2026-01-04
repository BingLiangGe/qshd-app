package com.gizwits.lease.work.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 工单
 * </p>
 *
 * @author yinhui
 * @since 2017-10-31
 */
@TableName("work_order")
public class WorkOrder extends Model<WorkOrder> {

    private static final long serialVersionUID = 1L;

    /**
     * 工单id
     */
	private String id;
    /**
     * 工单状态：1待受理，2受理中，3已完成，4已关闭
     */
	private Integer status;
    /**
     * 设备mac地址
     */
	private String mac;
    /**
     * 投放点id
     */
	@TableField("launch_area_id")
	private Integer launchAreaId;
    /**
     * 投放点名字
     */
	@TableField("launch_area_name")
	private String launchAreaName;
    /**
     * 工单类型：1装机，2维护，3拆换
     */
	private Integer type;
    /**
     * 用户id
     */
	@TableField("user_id")
	private Integer userId;
    /**
     * 用户姓名
     */
	@TableField("user_name")
	private String userName;
    /**
     * 用户手机
     */
	@TableField("user_mobile")
	private String userMobile;
    /**
     * 地址
     */
	private String address;
    /**
     * 维护人员id
     */
	@TableField("maintainer_id")
	private Integer maintainerId;
    /**
     *  维护人员姓名
     */
	@TableField("maintainer_name")
	private String maintainerName;
    /**
     *  维护人员电话
     */
	@TableField("maintainer_mobile")
	private String maintainerMobile;
    /**
     * 工单描述
     */
	private String description;
    /**
     * 用户描述
     */
	@TableField("user_description")
	private String userDescription;
    /**
     * 来源：1手工新建，2转化，3App上报
     */
	private Integer source;
    /**
     * 创建人id
     */
	@TableField("creator_id")
	private Integer creatorId;
    /**
     * 创建人名称
     */
	@TableField("creator_name")
	private String creatorName;
	/**
	 * 处理人id
	 */
	@TableField("handler_id")
	private Integer handlerId;
	/**
	 * 处理人名称
	 */
	@TableField("handler_name")
	private String handlerName;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 完成时间
     */
	@TableField("complete_time")
	private Date completeTime;
    /**
     * 照片url
     */
	@TableField("picture_url")
	private String pictureUrl;
    /**
     * 是否删除
     */
	private Boolean del;

	@TableField("work_date")
	private Date workDate;
	@TableField("work_start_time")
	private Date workStartTime;
	@TableField("work_end_time")
	private Date workEndTime;

	public Date getWorkDate() {
		return workDate;
	}

	public void setWorkDate(Date workDate) {
		this.workDate = workDate;
	}

	public Date getWorkStartTime() {
		return workStartTime;
	}

	public void setWorkStartTime(Date workStartTime) {
		this.workStartTime = workStartTime;
	}

	public Date getWorkEndTime() {
		return workEndTime;
	}

	public void setWorkEndTime(Date workEndTime) {
		this.workEndTime = workEndTime;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}

	public Integer getLaunchAreaId() {
		return launchAreaId;
	}

	public void setLaunchAreaId(Integer launchAreaId) {
		this.launchAreaId = launchAreaId;
	}

	public String getLaunchAreaName() {
		return launchAreaName;
	}

	public void setLaunchAreaName(String launchAreaName) {
		this.launchAreaName = launchAreaName;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getUserMobile() {
		return userMobile;
	}

	public void setUserMobile(String userMobile) {
		this.userMobile = userMobile;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public Integer getMaintainerId() {
		return maintainerId;
	}

	public void setMaintainerId(Integer maintainerId) {
		this.maintainerId = maintainerId;
	}

	public String getMaintainerName() {
		return maintainerName;
	}

	public void setMaintainerName(String maintainerName) {
		this.maintainerName = maintainerName;
	}

	public String getMaintainerMobile() {
		return maintainerMobile;
	}

	public void setMaintainerMobile(String maintainerMobile) {
		this.maintainerMobile = maintainerMobile;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getUserDescription() {
		return userDescription;
	}

	public void setUserDescription(String userDescription) {
		this.userDescription = userDescription;
	}

	public Integer getSource() {
		return source;
	}

	public void setSource(Integer source) {
		this.source = source;
	}

	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public Integer getHandlerId() {
		return handlerId;
	}

	public void setHandlerId(Integer handlerId) {
		this.handlerId = handlerId;
	}

	public String getHandlerName() {
		return handlerName;
	}

	public void setHandlerName(String handlerName) {
		this.handlerName = handlerName;
	}

	public Integer getCreatorId() {
		return creatorId;
	}

	public void setCreatorId(Integer creatorId) {
		this.creatorId = creatorId;
	}

	public String getCreatorName() {
		return creatorName;
	}

	public void setCreatorName(String creatorName) {
		this.creatorName = creatorName;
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

	public Date getCompleteTime() {
		return completeTime;
	}

	public void setCompleteTime(Date completeTime) {
		this.completeTime = completeTime;
	}

	public String getPictureUrl() {
		return pictureUrl;
	}

	public void setPictureUrl(String pictureUrl) {
		this.pictureUrl = pictureUrl;
	}

	public Boolean getDel() {
		return del;
	}

	public void setDel(Boolean del) {
		this.del = del;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
