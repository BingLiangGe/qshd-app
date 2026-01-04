package com.gizwits.lease.questionrecord.entity.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Title: QuestionRecordDto
 * @Description: 客服服务类型Dto
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/6 17:28
 */
public class QuestionRecordDto implements Serializable {

    /**
     * 用户id
     */
    private Integer id;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date ctime;
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date utime;

    /**
     * 类型名称
     */
    private String typeName;

    /**
     * 类型内容
     */
    private String typeContent;

    /**
     * 是否置顶  0 未置顶  1 置顶
     */
    @TableField("is_top")
    private Integer isTop;

    /**
     * 置顶时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date topTime;

    /**
     * 用户ID
     */
    private Integer userId;
    /**
     * 系统管理账户id
     */
    private Integer sysUserId;
    /**
     * 系统管理账户名称
     */
    private String sysUserName;

    /**
     * 是否删除：0,否；1,是
     */
    private Integer isDeleted;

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

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeContent() {
        return typeContent;
    }

    public void setTypeContent(String typeContent) {
        this.typeContent = typeContent;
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

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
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

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "QuestionRecordDto{" +
                "id=" + id +
                ", ctime=" + ctime +
                ", utime=" + utime +
                ", typeName='" + typeName + '\'' +
                ", typeContent='" + typeContent + '\'' +
                ", isTop=" + isTop +
                ", topTime=" + topTime +
                ", userId=" + userId +
                ", sysUserId=" + sysUserId +
                ", sysUserName='" + sysUserName + '\'' +
                ", isDeleted=" + isDeleted +
                '}';
    }
}
