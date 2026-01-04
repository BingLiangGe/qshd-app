package com.gizwits.lease.work.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.annotation.Query;

import java.util.Date;
import java.util.List;

public class WorkOrderQueryDto {

	@JsonIgnore
	@Query(field = "creator_id", operator = Query.Operator.eq)
	private Integer creatorId;
	@JsonIgnore
	@Query(field = "handler_id", operator = Query.Operator.in)
	private List<Integer> handlerIds;
	@JsonIgnore
	@Query(field = "maintainer_id", operator = Query.Operator.eq)
	private Integer maintainerId;
	@Query(field = "id", operator = Query.Operator.like)
	private String id;
	@Query(field = "mac", operator = Query.Operator.like)
	private String mac;
	@Query(field = "status", operator = Query.Operator.eq)
	private Integer status;
	@Query(field = "type", operator = Query.Operator.eq)
	private Integer type;
	@Query(field = "user_name", operator = Query.Operator.like)
	private String userName;
	@Query(field = "maintainer_name", operator = Query.Operator.like)
	private String maintainerName;
	@Query(field = "user_mobile", operator = Query.Operator.like)
	private String userMobile;
	@Query(field = "ctime", operator = Query.Operator.ge)
	private Date ctimeStart;
	@Query(field = "ctime", operator = Query.Operator.le)
	private Date ctimeEnd;
	@Query(field = "complete_time", operator = Query.Operator.ge)
	private Date completeTimeStart;
	@Query(field = "complete_time", operator = Query.Operator.le)
	private Date completeTimeEnd;

	@Query(field = "id",operator = Query.Operator.in)
	private List<String> ids;

	public List<Integer> getHandlerIds() {
		return handlerIds;
	}

	public void setHandlerIds(List<Integer> handlerIds) {
		this.handlerIds = handlerIds;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUserMobile() {
		return userMobile;
	}

	public void setUserMobile(String userMobile) {
		this.userMobile = userMobile;
	}

	public Date getCtimeStart() {
		return ctimeStart;
	}

	public void setCtimeStart(Date ctimeStart) {
		this.ctimeStart = ctimeStart;
	}

	public Date getCtimeEnd() {
		return ctimeEnd;
	}

	public void setCtimeEnd(Date ctimeEnd) {
		this.ctimeEnd = ctimeEnd;
	}

	public Date getCompleteTimeStart() {
		return completeTimeStart;
	}

	public void setCompleteTimeStart(Date completeTimeStart) {
		this.completeTimeStart = completeTimeStart;
	}

	public Date getCompleteTimeEnd() {
		return completeTimeEnd;
	}

	public void setCompleteTimeEnd(Date completeTimeEnd) {
		this.completeTimeEnd = completeTimeEnd;
	}

	public Integer getCreatorId() {
		return creatorId;
	}

	public void setCreatorId(Integer creatorId) {
		this.creatorId = creatorId;
	}

	public Integer getMaintainerId() {
		return maintainerId;
	}

	public void setMaintainerId(Integer maintainerId) {
		this.maintainerId = maintainerId;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getMaintainerName() {
		return maintainerName;
	}

	public void setMaintainerName(String maintainerName) {
		this.maintainerName = maintainerName;
	}

	public List<String> getIds() { return ids; }

	public void setIds(List<String> ids) { this.ids = ids; }
}
