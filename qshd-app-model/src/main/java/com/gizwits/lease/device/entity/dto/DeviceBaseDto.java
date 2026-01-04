package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;

import javax.xml.crypto.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-20
 */
public class DeviceBaseDto {

    private String sno;

    private String mac;

    private String name;

    private Date ctime;

    private Date utime;

    private Date locationUtime;

    private Integer workStatus;

    private Integer onlineStatus;

    private Integer faultStatus;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private Integer launchAreaId;

    private String gizDid;

    private Integer productId;

//    private Integer settlementDay;

    private List<ProductServiceDetailForDeviceDto> serviceMode;

    private Double sumDayuse;

    private Date loseTime;

    public Date getLocationUtime() {
        return locationUtime;
    }

    public void setLocationUtime(Date locationUtime) {
        this.locationUtime = locationUtime;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public List<ProductServiceDetailForDeviceDto> getServiceMode() {
        return serviceMode;
    }

    public void setServiceMode(List<ProductServiceDetailForDeviceDto> serviceMode) {
        this.serviceMode = serviceMode;
    }

    public String getGizDid() {
        return gizDid;
    }

    public void setGizDid(String gizDid) {
        this.gizDid = gizDid;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }

    public Integer getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(Integer workStatus) {
        this.workStatus = workStatus;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public Integer getFaultStatus() {
        return faultStatus;
    }

    public void setFaultStatus(Integer faultStatus) {
        this.faultStatus = faultStatus;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public Integer getLaunchAreaId() {
        return launchAreaId;
    }

    public void setLaunchAreaId(Integer launchAreaId) {
        this.launchAreaId = launchAreaId;
    }

//    public Integer getSettlementDay() {
//        return settlementDay;
//    }
//
//    public void setSettlementDay(Integer settlementDay) {
//        this.settlementDay = settlementDay;
//    }

    public Double getSumDayuse() {
        return sumDayuse;
    }

    public void setSumDayuse(Double sumDayuse) {
        this.sumDayuse = sumDayuse;
    }

    public Date getLoseTime() {
        return loseTime;
    }

    public void setLoseTime(Date loseTime) {
        this.loseTime = loseTime;
    }
}
