package com.gizwits.lease.pinorder.entity.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.pinorder.entity.dto
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-18 17:24
 * @Description: ${Description}
 */
@Data
public class UtcDto {
    String utc; //当前utc 时间
    Integer defaultSendTimeOut;//默认请求超时时长设置
    Integer syncUtcInterval;//同步utc 的时间间隔小时为单位
    Integer remainderPinKey;//剩余的pinkey 数量
}
