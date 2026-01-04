package com.gizwits.lease.enums;

/**
 * @author : doctor.yang
 * @describe : 奖品信息
 * @date : 2019-11-02 15:20:08
 */
public enum PrizeEnum {

    ONE(1, 1, "手机"),
    TWO(2, 2, "电动车"),
    THREE(50, 3, "蓝牙耳机"),
    FOUR(400, 4, "大容量充电宝"),
    FIVE(100, 5, "骑士雨衣"),
    SIX(2000,6,"充电宝"),

    ;


    private int num;

    private int level;

    private String describe;

    PrizeEnum(int num, int level, String describe) {

        this.num = num;
        this.level = level;
        this.describe = describe;
    }

    public int getNum() {

        return num;
    }

    public int getLevel() {

        return level;
    }

    public String getDescribe() {

        return describe;
    }
}
