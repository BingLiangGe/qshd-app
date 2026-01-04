package com.gizwits.lease.device.cabinet2;

import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-25 15:19
 * @Description: 整柜查询使用
 */
@Data
public class FullCabinetData {

    Integer remand_avail;//可归还的电池数
    Integer borrow_avail;//可借的数量
    long  status_time;//当前更新时间
    double  energy;//电表度数
    Integer status; //
    List<FullCabinetDoorData> doors;


}
