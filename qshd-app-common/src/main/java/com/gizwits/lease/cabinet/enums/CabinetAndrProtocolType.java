package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.netty.protocol
 * @Author: Micheal.chen
 * @CreateTime: 2019-02-22 18:24
 * @Description: ${Description}
 */
public enum CabinetAndrProtocolType {


    HEART_BEAT(1, "心跳"),
    REQUEST_QR_CODE(2, "请求生成二维码使用"),
    REPORT_ALL_STATUS(3, "整柜的状态"),
    SEND_BORROW(4, "下发借指令"),
    REPORT_BORROW(5, "上报借订单结果"),
    SEND_RETURN(6, "下发还指令"),
    REPORT_RETURN(7, "上报订单归还结果"),
    REPORT_ORDER_PROGRESS(8, "订单过程中仓门变化过程状态"),
    SEND_DOOR_DISABLE_ENABLE(9, "禁用,启用仓门"),
    SEND_DOOR_OPEN(10, "开仓门"),
    SEND_DEVICE_REBOOT(11, "重启柜子"),
    SEND_CABINET_SYNC(12, "同步utc 或者pin 码"),
    REPORT_ORDER_QRCODE(13, "二维码订单结果上报"),
    PUSH_OTA(14, "OTA 升级"),
    REPORT_DOOR_VER(15, "单元仓软件版本上报"),
    CABINET_SIMCARD_ICCID(16, "查询柜子流量卡的iccid 信息"),
    SYNC_CABINET_DOOR_DISABLELIST(17, "柜子同步业仓门禁用列表"),
    CABINET_WARNING(18, "柜子预警"),
    CABINET_EXIST_BACKEND(19, "柜子是否存在或者显示到业务后台"),
    CABINET_REPORT_EXCEPTION(20, "柜子上报数据处理异常"),
    MANAGER_OPEN_DOOR(21, "下发柜子开仓门运营人员取或放电池"),
    OUT_BATTERY_THRESHOLD(22, "出电池电量的阀值"),
    CABINET_DOOR_CAPTURE_SHOT(23, "柜门快照"),
    WIFI_SWITCH(27, "开启/关闭wifi"),



    ;

    Integer type;
    String desc;

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    CabinetAndrProtocolType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static CabinetAndrProtocolType get(Integer code) {
        for (CabinetAndrProtocolType cabinetProtocolType : values()) {
            if (cabinetProtocolType.type.equals(code)) {
                return cabinetProtocolType;
            }
        }
        return null;
    }

}
