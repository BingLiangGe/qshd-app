package com.gizwits.lease.cabinet.enums;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.cabinet.enums
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-22 16:54
 * @Description: ${Description}
 */
public enum OtapackageType {
//0.柜子apk  1.单元仓固件2.消防固件3.系统固件4.柜子水泵板固件
    CABINET_APK(0, "柜子APK"),
    DOOR_FIRMWARE(1, "单元仓固件"),
    FIRE_SYS_FIRMWARE(2, "消防固件"),
    CABINET_FIRMWARE(3, "系统固件"),
    CABINET_PUMP_FIRMWARE(4, "柜子水泵板固件"),
    TWO_BATTERT_2G_MODULE(5, "2代电池2g模块"),
    TWO_BATTERT_BMS(6, "2代电池BMS"),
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

    OtapackageType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OtapackageType get(Integer code) {
        for (OtapackageType otapackageType : values()) {
            if (otapackageType.type.equals(code)) {
                return otapackageType;
            }
        }
        return null;
    }

}
