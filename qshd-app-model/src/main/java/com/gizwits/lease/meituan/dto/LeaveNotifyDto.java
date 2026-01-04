package com.gizwits.lease.meituan.dto;

/**
 * @author jw
 * @date 2019/12/23 15:34
 * @description
 */
public class LeaveNotifyDto {
    /**
     * 美团骑⼠标识
     */
    private String mtDriverId;
    /**
     * 离职时间戳 单位秒
     */
    private Long leaveTime;
    /**
     * 日志标识
     */
    private String tid;

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public Long getLeaveTime() {
        return leaveTime;
    }

    public void setLeaveTime(Long leaveTime) {
        this.leaveTime = leaveTime;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    @Override
    public String toString() {
        return "LeaveNotifyDto{" +
                "mtDriverId='" + mtDriverId + '\'' +
                ", leaveTime=" + leaveTime +
                '}';
    }
}
