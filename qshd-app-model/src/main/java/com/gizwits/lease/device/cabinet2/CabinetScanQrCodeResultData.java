package com.gizwits.lease.device.cabinet2;

import lombok.Data;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-12 15:52
 * @Description: 柜子二维码订单结果上报
 */
@Data
public class CabinetScanQrCodeResultData {

    private boolean is_online;
    private Integer opt_type;//0代表借电，1还电码，2代表换电
    private boolean validTime;//二维码是否已经失效，柜子那边根据二维码中的时间戳进行判断
    private long order_ts;//订单发生时间 毫秒
    private String returnOrderNo;//归还的订单号
    private Integer returnDoorNo;//归还的仓门
    private String returnBarCode;//归还的电池条码
    private Integer returnType;//归还结果类型 对应OrderAbnormalReason.java
//    private Integer orderResultType;//订单结果类型 对应OrderAbnormalReason.java
    private String borrowOrderNo;//借订单号
    private String borrowBarCode;//借电池条码
    private Integer borrowDoorNo;//借仓门号
    private Integer borrowType;//借订单结果类型 对应OrderAbnormalReason.java


}
