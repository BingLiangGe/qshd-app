package com.gizwits.lease.dms.dto;

import com.gizwits.lease.user.dto.TokenDto;
import lombok.Data;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.weixin.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-02 16:47
 * @Description: ${Description}
 */
@Data
public class WXOpenidDto {
    private String openid;

    private TokenDto token;
}
