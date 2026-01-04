package com.gizwits.lease.device.cabinet2;

import com.gizwits.lease.device.cabinet2.pin.dto.PinOrderListDto;
import lombok.Data;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-14 15:01
 * @Description: ${Description}
 */
@Data
public class OfflineQrCodeOrderListDto {
    private String cabinetMac;
    List<CabinetScanQrCodeResultData> QrCodeOrderList;

}
