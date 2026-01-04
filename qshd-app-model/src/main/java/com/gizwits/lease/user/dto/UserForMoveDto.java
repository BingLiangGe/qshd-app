package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;

/**
 * Dto - 移入/出黑名单相关
 *
 * @author lilh
 * @date 2017/8/3 11:30
 */
public class UserForMoveDto {

    @NotEmpty
    private List<String> userIds;
    /** 原因 */
    private String reason;

    /**
     * 是否扣除积分
     */
    private boolean laheiIntegral = false;

    public List<String> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<String> userIds) {
        this.userIds = userIds;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isLaheiIntegral() {
        return laheiIntegral;
    }

    public void setLaheiIntegral(boolean laheiIntegral) {
        this.laheiIntegral = laheiIntegral;
    }
}

