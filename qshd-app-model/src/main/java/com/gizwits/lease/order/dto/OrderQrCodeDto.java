package com.gizwits.lease.order.dto;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.order.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-05 16:20
 * @Description: 小程序端生成的二维码
 */
@Data
public class OrderQrCodeDto {

    private int type;
    private long ts;
    private boolean is_return_check=true;
    private String returnOrderNo;
    private String borrowOrderNo;
    private String returnBarCode;


}
