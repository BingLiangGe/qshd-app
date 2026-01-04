package com.gizwits.lease.doc.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import java.io.Serializable;

/**
 * <p>
 * 工单表 记录工单相关内容
 * </p>
 *
 * @author jw
 * @since 2020-06-12
 */
public class Doc extends Model<Doc> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value="Id", type= IdType.AUTO)
	private Integer Id;
    /**
     *  标题
     */
	private String title;
    /**
     *  描述
     */
	@TableField("doc_describe")
	private String docDescribe;
    /**
     *  工单类型id
     */
	@TableField("doc_type")
	private Integer docType;
    /**
     *  受理人id 关联 sys_user表 
     */
	@TableField("receiver_id")
	private Integer receiverId;
    /**
     *  抄送人id（可能是多个";"分隔）
     */
	@TableField("copy_give")
	private String copyGive;
    /**
     *  优先级 0 低；1 中；2 高；3 紧急
     */
	private Integer priority;
    /**
     *  期望时效（小时）
     */
	@TableField("expected_time")
	private Integer expectedTime;
    /**
     *  工单状态 0 处理中；1 已解决；2 已关闭
     */
	private Integer status;
    /**
     *  创建时间
     */
	private Date ctime;
    /**
     *  修改时间
     */
	private Date utime;
    /**
     * 是否删除 0 未删除；1 已删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;
    /**
     *  原因
     */
	private String reason;
    /**
     *  改善意见
     */
	private String opinion;
    /**
     * 评价 评价 1标识1颗星，2标识2颗星，以此类推，最高5颗星
     */
	private Integer evaluate;
    /**
     * 关闭状态 默认 0 未关闭； 1 已关闭
     */
	@TableField("close_status")
	private Integer closeStatus;
    /**
     *  受理人名称
     */
	@TableField("receiver_name")
	private String receiverName;
    /**
     *  创建人id
     */
	@TableField("create_people_id")
	private Integer createPeopleId;
    /**
     *  创建人名称
     */
	@TableField("create_people_name")
	private String createPeopleName;
    /**
     * 抄送人名称,多个用“;”分隔
     */
	@TableField("copy_give_name")
	private String copyGiveName;
    /**
     * 已耗时
     */
	@TableField("time_consum")
	private Double timeConsum;
    /**
     * 是否查看  0  未读；1 已读
     */
	@TableField("is_look")
	private Integer isLook;
    /**
     * 部门id
     */
	@TableField("department_id")
	private Integer departmentId;
    /**
     * 工单解决时间
     */
	@TableField("settling_time")
	private Date settlingTime;
    /**
     * 处理结果
     */
	@TableField("proces_result")
	private String procesResult;
    /**
     *  工单状态 0 未解决；1 已解决；（运营后台用户手动操作）
     */
	@TableField("solve_flag")
	private String solveFlag;


	public Integer getId() {
		return Id;
	}

	public void setId(Integer Id) {
		this.Id = Id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDocDescribe() {
		return docDescribe;
	}

	public void setDocDescribe(String docDescribe) {
		this.docDescribe = docDescribe;
	}

	public Integer getDocType() {
		return docType;
	}

	public void setDocType(Integer docType) {
		this.docType = docType;
	}

	public Integer getReceiverId() {
		return receiverId;
	}

	public void setReceiverId(Integer receiverId) {
		this.receiverId = receiverId;
	}

	public String getCopyGive() {
		return copyGive;
	}

	public void setCopyGive(String copyGive) {
		this.copyGive = copyGive;
	}

	public Integer getPriority() {
		return priority;
	}

	public void setPriority(Integer priority) {
		this.priority = priority;
	}

	public Integer getExpectedTime() {
		return expectedTime;
	}

	public void setExpectedTime(Integer expectedTime) {
		this.expectedTime = expectedTime;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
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

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getOpinion() {
		return opinion;
	}

	public void setOpinion(String opinion) {
		this.opinion = opinion;
	}

	public Integer getEvaluate() {
		return evaluate;
	}

	public void setEvaluate(Integer evaluate) {
		this.evaluate = evaluate;
	}

	public Integer getCloseStatus() {
		return closeStatus;
	}

	public void setCloseStatus(Integer closeStatus) {
		this.closeStatus = closeStatus;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public Integer getCreatePeopleId() {
		return createPeopleId;
	}

	public void setCreatePeopleId(Integer createPeopleId) {
		this.createPeopleId = createPeopleId;
	}

	public String getCreatePeopleName() {
		return createPeopleName;
	}

	public void setCreatePeopleName(String createPeopleName) {
		this.createPeopleName = createPeopleName;
	}

	public String getCopyGiveName() {
		return copyGiveName;
	}

	public void setCopyGiveName(String copyGiveName) {
		this.copyGiveName = copyGiveName;
	}

	public Double getTimeConsum() {
		return timeConsum;
	}

	public void setTimeConsum(Double timeConsum) {
		this.timeConsum = timeConsum;
	}

	public Integer getIsLook() {
		return isLook;
	}

	public void setIsLook(Integer isLook) {
		this.isLook = isLook;
	}

	public Integer getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(Integer departmentId) {
		this.departmentId = departmentId;
	}

	public Date getSettlingTime() {
		return settlingTime;
	}

	public void setSettlingTime(Date settlingTime) {
		this.settlingTime = settlingTime;
	}

	public String getProcesResult() {
		return procesResult;
	}

	public void setProcesResult(String procesResult) {
		this.procesResult = procesResult;
	}

	public String getSolveFlag() {
		return solveFlag;
	}

	public void setSolveFlag(String solveFlag) {
		this.solveFlag = solveFlag;
	}

	@Override
	protected Serializable pkVal() {
		return this.Id;
	}

}
