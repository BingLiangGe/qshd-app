package com.gizwits.lease.user.dto;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.user.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-10-31 14:51
 * @Description: ${Description}
 */
public class UserForBindCabinetQueryDto {
    private String cabinetSno;
    private int begin;
    private int size;

    public void setCabinetSno(String cabinetSno) {
        this.cabinetSno = cabinetSno;
    }

    public void setBegin(int begin) {
        this.begin = begin;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getCabinetSno() {
        return cabinetSno;
    }

    public int getBegin() {
        return begin;
    }

    public int getSize() {
        return size;
    }
}
