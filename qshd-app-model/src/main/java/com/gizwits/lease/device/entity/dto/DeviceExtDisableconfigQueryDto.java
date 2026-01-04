package com.gizwits.lease.device.entity.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class DeviceExtDisableconfigQueryDto {

    /**
     * 条码
     */
    private String barCode;
    @JsonIgnore
    /**分页大小*/
    private Integer pagesize;

    @JsonIgnore
    /**分页开始页*/
    private Integer start;

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getPagesize() {
        return pagesize;
    }

    public void setPagesize(Integer pagesize) {
        this.pagesize = pagesize;
    }

    public Integer getStart() {
        return start;
    }

    public void setStart(Integer start) {
        this.start = start;
    }
}
