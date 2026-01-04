package com.gizwits.lease.packages.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.packages.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-10-30 16:03
 * @Description: 统计使用
 */

public class TimePackageOrderStatDto {

    /**
     * 柜子sno
     */
    private String cabinetSno;

    /**
     * 有效的用户数
     */
    private Integer userValidCount;

    /**
     * 用户数
     */
    private Integer userCount;

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public void setUserValidCount(Integer userValidCount) {
        this.userValidCount = userValidCount;
    }

    public void setUserCount(Integer userCount) {
        this.userCount = userCount;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public Integer getUserValidCount() {
        return userValidCount;
    }

    public Integer getUserCount() {
        return userCount;
    }
}
