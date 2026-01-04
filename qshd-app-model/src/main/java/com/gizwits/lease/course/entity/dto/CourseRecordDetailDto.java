package com.gizwits.lease.course.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author gelianbing
 * @date 2020/7/9 14:47
 * @description 文章内容详情Dto
 */
public class CourseRecordDetailDto implements Serializable {

    /**
     * 用户ID
     */
    private  Integer  userId;

    /**
     * id
     */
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
     * 类型 1 常见问题  2 新手指引  3 骑手交规  4 锂电知识
     */
    private Integer type;
    /**
     * 是否置顶  0 未置顶  1 置顶
     */
    private Integer isTop;
    /**
     * 状态  0 未配置  1 未解决  2 已解决
     */
    private Integer status;

    /**
     * 点击量
     */
    private Integer trafficCount;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    public Integer getTrafficCount() {
        return trafficCount;
    }

    public void setTrafficCount(Integer trafficCount) {
        this.trafficCount = trafficCount;
    }

    @Override
    public String toString() {
        return "CourseRecordDetailDto{" +
                "userId=" + userId +
                ", id=" + id +
                ", ctime=" + ctime +
                ", utime=" + utime +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", type=" + type +
                ", isTop=" + isTop +
                ", status=" + status +
                ", trafficCount=" + trafficCount +
                '}';
    }
}
