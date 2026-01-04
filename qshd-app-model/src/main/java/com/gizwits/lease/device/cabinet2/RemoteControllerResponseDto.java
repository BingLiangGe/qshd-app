package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-29 15:58
 * @Description: 远程控制柜子请求返回结果
 */
@Data
public class RemoteControllerResponseDto {
    private boolean success;
    private Integer code;
    private String message;
}
