package com.gizwits.lease.user.dto;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

/**
 * Created by GaGi on 2017/8/18.
 */

public class UserUpdateMobileInfoDto {

    /**
     * 设备品牌
     */
    private String mbrand;
    /**
     * 设备型号
     */
    private String mmodel;
    /**
     * 系统版本
     */
    private String msystemVersion;
    /**
     * 微信版本号
     */
    private String mwxVersion;
    /**
     * 设备像素比
     */
    private String mpixelRatio;
    /**
     * 屏幕分辨率
     */
    private String mscreen;
    /**
     * 设备性能等级（仅Android小游戏）。取值为：-2 或 0（该设备无法运行小游戏），-1（性能未知），>=1（设备性能值，该值越高，设备性能越好，目前最高不到50）
     */
    private String mbenchmarkLevel;
    /**
     * 地理位置的系统开关
     */
    private String mlocationEnabled;
    /**
     * 允许微信使用定位的开关
     */
    private String mlocationAuthorized;
    /**
     * 绑定个推设备ID
     */
    private String geTuiClinetID;

    public String getMbrand() {
        return mbrand;
    }

    public void setMbrand(String mbrand) {
        this.mbrand = mbrand;
    }

    public String getMmodel() {
        return mmodel;
    }

    public void setMmodel(String mmodel) {
        this.mmodel = mmodel;
    }

    public String getMsystemVersion() {
        return msystemVersion;
    }

    public void setMsystemVersion(String msystemVersion) {
        this.msystemVersion = msystemVersion;
    }

    public String getMwxVersion() {
        return mwxVersion;
    }

    public void setMwxVersion(String mwxVersion) {
        this.mwxVersion = mwxVersion;
    }

    public String getMpixelRatio() {
        return mpixelRatio;
    }

    public void setMpixelRatio(String mpixelRatio) {
        this.mpixelRatio = mpixelRatio;
    }

    public String getMscreen() {
        return mscreen;
    }

    public void setMscreen(String mscreen) {
        this.mscreen = mscreen;
    }

    public String getMbenchmarkLevel() {
        return mbenchmarkLevel;
    }

    public void setMbenchmarkLevel(String mbenchmarkLevel) {
        this.mbenchmarkLevel = mbenchmarkLevel;
    }

    public String getMlocationEnabled() {
        return mlocationEnabled;
    }

    public void setMlocationEnabled(String mlocationEnabled) {
        this.mlocationEnabled = mlocationEnabled;
    }

    public String getMlocationAuthorized() {
        return mlocationAuthorized;
    }

    public void setMlocationAuthorized(String mlocationAuthorized) {
        this.mlocationAuthorized = mlocationAuthorized;
    }

    public String getGeTuiClinetID() {
        return geTuiClinetID;
    }

    public void setGeTuiClinetID(String geTuiClinetID) {
        this.geTuiClinetID = geTuiClinetID;
    }

    @Override
    public String toString() {
        return "UserUpdateMobileInfoDto{" +
                "mbrand='" + mbrand + '\'' +
                ", mmodel='" + mmodel + '\'' +
                ", msystemVersion='" + msystemVersion + '\'' +
                ", mwxVersion='" + mwxVersion + '\'' +
                ", mpixelRatio='" + mpixelRatio + '\'' +
                ", mscreen='" + mscreen + '\'' +
                ", mbenchmarkLevel='" + mbenchmarkLevel + '\'' +
                ", mlocationEnabled='" + mlocationEnabled + '\'' +
                ", mlocationAuthorized='" + mlocationAuthorized + '\'' +
                ", geTuiClinetID='" + geTuiClinetID + '\'' +
                '}';
    }
}
