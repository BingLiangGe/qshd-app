package com.gizwits.lease.integral.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

@TableName("integral_title")
public class Title extends Model<Title> {
    @Override
    protected Serializable pkVal() {
        return id;
    }

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 积分头衔
     */
    private String title;

    /**
     * 最小积分
     */
    @TableField("minimum_integral")
    private Integer minimum;

    /**
     * 最大积分
     */
    @TableField("maximum_integral")
    private Integer maximum;

    /**
     * 等级
     */
    private Integer level;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getMinimum() {
        return minimum;
    }

    public void setMinimum(Integer minimum) {
        this.minimum = minimum;
    }

    public Integer getMaximum() {
        return maximum;
    }

    public void setMaximum(Integer maximum) {
        this.maximum = maximum;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }
}
