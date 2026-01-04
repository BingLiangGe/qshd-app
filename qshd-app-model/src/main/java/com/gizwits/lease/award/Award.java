package com.gizwits.lease.award;


import com.baomidou.mybatisplus.activerecord.Model;
import com.gizwits.lease.benefit.entity.ShareBenefitRule;

import java.io.Serializable;

public class Award extends Model<ShareBenefitRule> {


    private Integer awardName;
    /**
     * 奖品的开始池值
     */
    private int begin;
    /**
     * 奖品的结束池值
     */
    private int end;


    public int getBegin() {
        return begin;
    }

    public void setBegin(int begin) {
        this.begin = begin;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public Integer getAwardName() {
        return awardName;
    }

    public void setAwardName(Integer awardName) {
        this.awardName = awardName;
    }

    @Override
    protected Serializable pkVal() {
        return null;
    }
}
