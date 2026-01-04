package com.gizwits.lease.dms.device.dto;


import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.lease.dms.device.entity.DmsBattery;

import java.io.Serializable;


/**
 * 我的电池返回dto
 */

public class MyBatteryDto implements Serializable {

    /** 返修数 */
    private Integer repairNumber;

    /** 补充数 */
    private Integer receiveNumber;

    /** 总数 */
    private Integer total;

    private Page<DmsBattery> page;

    public Integer getRepairNumber() {
        return repairNumber;
    }

    public void setRepairNumber(Integer repairNumber) {
        this.repairNumber = repairNumber;
    }

    public Integer getReceiveNumber() {
        return receiveNumber;
    }

    public void setReceiveNumber(Integer receiveNumber) {
        this.receiveNumber = receiveNumber;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Page<DmsBattery> getPage() {
        return page;
    }

    public void setPage(Page<DmsBattery> page) {
        this.page = page;
    }
}
