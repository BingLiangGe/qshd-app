package com.gizwits.lease.work.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Description:
 * User: yinhui
 * Date: 2017-10-24
 */
public class WorkOrderUpdateDto implements Serializable{

    @NotNull
    private String id;
    /**状态*/
    private Integer status;

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
