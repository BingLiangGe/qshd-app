package com.gizwits.lease.manager.dto;

import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.manager.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-09-13 15:51
 * @Description: 柜子和代理商做一个绑定
 */
public class AgentForBindCabinetDto {

    /**
     * 柜子的mac 地址
     */
    @NotBlank
    private String mac;

    /**
     * 代理商的id
     */
    @NotNull
    private Integer agent_id;

    public void setAgent_id(Integer agent_id) {
        this.agent_id = agent_id;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Integer getAgent_id() {
        return agent_id;
    }

    public String getMac() {
        return mac;
    }
}
