package com.gizwits.lease.dms.dto;

import lombok.Data;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.model.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-10 17:29
 * @Description: ${Description}
 */
@Data
public class WebTokenDto {
    public static final String EDITION = "1.4.4.0.000";     //dms版本号

    private String  token;
    boolean isAdmin;
    private Integer terminal;

    private String edition;

    private String depotName;

}
