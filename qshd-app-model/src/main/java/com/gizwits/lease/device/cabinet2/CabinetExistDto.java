package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-06-03 10:56
 * @Description: 柜子是否被导入到后台环境（在运营管理后台柜子上线的时候需要通过backend ：设备管理-->换电柜列表导入）
 */
@Data
public class CabinetExistDto {

    private  boolean exist_backend;
    private  boolean show_in_client;



}
