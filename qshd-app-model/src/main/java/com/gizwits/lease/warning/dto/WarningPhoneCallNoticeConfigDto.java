package com.gizwits.lease.warning.dto;

/**
 * 预警 电话通知人员名单
 * 
 * @Author 胡剑波（Bruce）
 * @Date  2020/5/6 16:21
 * @Param 
 * @return 
 **/
public class WarningPhoneCallNoticeConfigDto {

    /**
     * 手机号码
     **/
    private String mobileNo;

    /**
     * 姓名
     **/
    private String name;

    /**
     * 支持的地区，多个以“|”隔开，A代表支持所有地区，其它使用地区名称、如：深圳市
     **/
    private String citys;

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCitys() {
        return citys;
    }

    public void setCitys(String citys) {
        this.citys = citys;
    }
}