package com.gizwits.lease.order.dto;

import lombok.Data;

/**
 * @Auther: Micheal.chen
 * @Date: 2019-09-18 17:17
 * @Description:
 */
@Data
public class MeituanOrderQueryDto {
    private String user_token;

    private Integer status = 0;

    private String tid;
}


