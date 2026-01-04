package com.gizwits.lease.dms.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.List;

/**
 * dms首页数据 电池状态分布折线图数据
 */
@Data
public class BatteryStateVo {

    /**
     * 标题名  故障 回收 活跃
     * @return
     */
    private String titleName;

    private List<BatteryStateDto> list;

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public List<BatteryStateDto> getList() {
        return list;
    }

    public void setList(List<BatteryStateDto> list) {
        this.list = list;
    }
}
