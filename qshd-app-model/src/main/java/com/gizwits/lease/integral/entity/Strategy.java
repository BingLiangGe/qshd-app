package com.gizwits.lease.integral.entity;


import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * 积分策略
 */
@TableName("integral_strategy")
public class Strategy extends Model<Strategy> {

    private static final long serialVersionUID = 1L;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 策略名称
     */
    private String name;

    /**
     * 周期
     * Cycle
     */
    private Integer cycle;

    /**
     * 奖励次数
     */
    private Integer frequency;

    /**
     * 分值
     */
    private Integer score;

    /**
     * StrategyKey
     * 键
     */
    @TableField("strategy_key")
    private Integer key;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCycle() {
        return cycle;
    }

    public void setCycle(Integer cycle) {
        this.cycle = cycle;
    }

    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getKey() {
        return key;
    }

    public void setKey(Integer key) {
        this.key = key;
    }
}
