package com.gizwits.lease.dingding.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.dingding.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-04 17:08
 * @Description: 钉钉推送结果返回
 */
@Data
public class DingDingPushResponse {
//    {"errcode":0,"errmsg":"ok"}/
    private Integer errcode;
    private String errmsg;
}
