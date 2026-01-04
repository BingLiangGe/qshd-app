package com.gizwits.lease.device.cabinet2.ota.dto;

import com.gizwits.lease.device.cabinet2.*;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.order.entity.OrderBase;
import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.ota.dto
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-13 14:37
 * @Description: ${Description}
 */
@Data
public class RemoteControllerAndrCabinetDto {

    private OrderBase orderBase ; //订单号
    private int cabinetAndrProtocolType; //cabinetAndrProtocolType  枚举柜子控制类型
    private Integer cabinetAndrProtocolFrom;
    private boolean isReturnCheck; //订单归还电池是否进行校验
    private  boolean isEx; //是否是换电池的操作的流程
    private CabinetDoorConfig cabinetDoorConfig; //柜门配置相关类，包括柜门编号，柜子的禁用启用与否
    private OtaPackageUpgradeNoticeDto otaPackageUpgradeNoticeDto;
    private RebootTypeDto rebootTypeDto;
    private CabinetSyncDto sync;
    private CabinetExistDto cabinetExistDto;
    private OperationAssistantOpenDoorDto operationAssistantOpenDoorDto;
    private DmsBatteryLifeRecord batteryLifeRecord;
    private CabinetInfoConfig cabinetInfoConfig;//柜子出电池电量的阀值和柜子的密码的设置
    private CabinetWifiSwitchDto wifiSwitchDto;  // wifi开关

}
