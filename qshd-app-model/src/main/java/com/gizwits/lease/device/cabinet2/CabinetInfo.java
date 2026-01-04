package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-11 10:54
 * @Description: 换电柜基本信息：柜子上的二维码字符串和柜子的站点名称
 */
@Data
public class CabinetInfo {

    private String qr_code_info;
    private String name;



}
