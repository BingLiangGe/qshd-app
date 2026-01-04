package com.gizwits.lease.dms.dto;

import java.io.Serializable;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.common.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-02 16:50
 * @Description: ${Description}
 */
public class JwtAuthenticationDto implements Serializable {
    private static final long serialVersionUID = 1250166508152483573L;
    private final String token;

    public JwtAuthenticationDto(String token) {
        this.token = token;
    }

    public String getToken() {
        return this.token;
    }
}
