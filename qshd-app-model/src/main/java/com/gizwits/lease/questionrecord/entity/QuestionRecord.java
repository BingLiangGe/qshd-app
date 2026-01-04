package com.gizwits.lease.questionrecord.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Title: QuestionRecord
 * @Description: 问题类型列表
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/6 16:37
 */
@TableName("question_record")
public class QuestionRecord extends Model<QuestionRecord> {


    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * Udesk自定义字段id
     */
    @TableField(value = "custom_file_id")
    private Integer customFileId;

    /**
     * 字段显示名称
     */
    @TableField(value = "field_label")
    private String fieldLabel;

    /**
     * 字段标识名
     */
    @TableField(value = "field_name")
    private String fieldName;

    /**
     * 选项文字描述
     */
    @TableField(value = "title")
    private String title;


    /**
     * 选项值
     */
    @TableField(value = "value")
    private String value;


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
    @TableField(value = "type_name")
    private String typeName;

    /**
     * 类型说明
     */
    @TableField(value = "type_content")
    private String typeContent;

    /**
     * 关联文章数量
     */
    @TableField(value = "articles_count")
    private Integer articlesCount;

    /**
     * 点击量
     */
    private Integer count;

    /**
     * 处理所花费的总时长
     */
    @TableField(value = "total_duration")
    private Double totalDuration;

    /**
     * 处理所花费的平均时长
     */
    @TableField(value = "avg_duration")
    private Double avgDuration;

    /**
     * 接入人数
     */
    @TableField(value = "access_number")
    private Integer accessNumber;

    /**
     * 是否置顶  0 未置顶  1 置顶
     */
    @TableField("is_top")
    private Integer isTop;

    /**
     * 置顶时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("top_time")
    private Date topTime;

    @TableField(value = "user_id")
    private Integer userId;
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

    @TableField(value = "question_type")
    private Integer questionType;
    /**
     * 是否删除：0,否；1,是
     */
    @TableField("is_deleted")
    private Integer isDeleted;

    @Override
    protected Serializable pkVal() {
        return null;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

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

    public Integer getArticlesCount() {
        return articlesCount;
    }

    public void setArticlesCount(Integer articlesCount) {
        this.articlesCount = articlesCount;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Double getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(Double totalDuration) {
        this.totalDuration = totalDuration;
    }

    public Double getAvgDuration() {
        return avgDuration;
    }

    public void setAvgDuration(Double avgDuration) {
        this.avgDuration = avgDuration;
    }

    public Integer getAccessNumber() {
        return accessNumber;
    }

    public void setAccessNumber(Integer accessNumber) {
        this.accessNumber = accessNumber;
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

    public Integer getQuestionType() {
        return questionType;
    }

    public void setQuestionType(Integer questionType) {
        this.questionType = questionType;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getCustomFileId() {
        return customFileId;
    }

    public void setCustomFileId(Integer customFileId) {
        this.customFileId = customFileId;
    }

    public String getFieldLabel() {
        return fieldLabel;
    }

    public void setFieldLabel(String fieldLabel) {
        this.fieldLabel = fieldLabel;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "QuestionRecord{" +
                "id=" + id +
                ", ctime=" + ctime +
                ", utime=" + utime +
                ", typeName='" + typeName + '\'' +
                ", typeContent='" + typeContent + '\'' +
                ", articlesCount=" + articlesCount +
                ", count=" + count +
                ", totalDuration=" + totalDuration +
                ", avgDuration=" + avgDuration +
                ", accessNumber=" + accessNumber +
                ", isTop=" + isTop +
                ", topTime=" + topTime +
                ", userId=" + userId +
                ", sysUserId=" + sysUserId +
                ", sysUserName='" + sysUserName + '\'' +
                ", questionType=" + questionType +
                ", isDeleted=" + isDeleted +
                '}';
    }
}
