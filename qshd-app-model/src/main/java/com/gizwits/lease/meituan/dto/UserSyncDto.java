package com.gizwits.lease.meituan.dto;

import com.gizwits.boot.validators.Mobile;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * @author jw
 * @date 2019/12/23 11:17
 * @description 美团用户信息同步推送
 */
public class UserSyncDto {

    /**
     * 骑手手机号
     */
    @NotEmpty
    private String phone;
    /**
     * 美团骑⼿信息唯⼀标识
     */
    @NotEmpty
    private String mtDriverId;
    /**
     * 1 新增⽤户 2 更新⼿机号
     */
    private Integer type;
    /**
     * 日志标识
     */
    private String tid;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMtDriverId() {
        return mtDriverId;
    }

    public void setMtDriverId(String mtDriverId) {
        this.mtDriverId = mtDriverId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getTid() {
        return tid;
    }

    public void setTid(String tid) {
        this.tid = tid;
    }

    @Override
    public String toString() {
        return "UserSyncDto{" +
                "phone='" + phone + '\'' +
                ", mtDriverId='" + mtDriverId + '\'' +
                ", type=" + type +
                '}';
    }
}
