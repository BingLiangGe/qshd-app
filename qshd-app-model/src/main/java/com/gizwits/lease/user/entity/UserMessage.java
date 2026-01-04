package com.gizwits.lease.user.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

public class UserMessage extends Model<UserMessage> {
    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键,
     */
    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 添加时间
     */
    private Date ctime;

    /**
     * 推送状态
     * 0 未推送 1 已推送
     */
    private Integer status;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 推送内容
     */
    private String message;

    /**
     * 消息推送类型
     */
    private Integer type;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
