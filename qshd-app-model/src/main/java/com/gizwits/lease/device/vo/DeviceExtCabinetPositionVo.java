package com.gizwits.lease.device.vo;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.boot.base.Constants;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.StringTokenizer;

/**
 * @author zsy
 * @date 2019-10-22
 */
public class DeviceExtCabinetPositionVo {

    private double distance;

    /**
     * 设备序列号
     */
    private String sno;
    /**
     * 柜门数量
     */
    private Integer doors;
    /**
     * 电池数据
     */
    private Integer batterys;
    /**
     * 可还电池数
     */
    private Object repayAvail;
    /**
     * 可借电池数
     */
    private Object borrowAvail;
    /**
     * 是否可换
     */
    private Boolean exchangeAvail;

    private Boolean showInClient;

    private String province;

    private String city;

    private String area;

    private String address;

    private Integer type;

    @ApiModelProperty("行政区地址")
    private String region;

    private BigDecimal energy;

    private FeeStandardDto feeStandard;

    private Integer agent_id;

    private Integer validUserCount;

    private String version;

    private String remarks;

    private String iccid;

    private String hwVer;

    private Integer fireDeviceVer;

    private Integer pumpDeviceVersion;

    @JsonFormat(pattern = Constants.DEFAULT_DATE_PATTERN, timezone = "GMT+8")
    private Date offlineTime;

    /** 柜子负责人的用户名 */
    private String userName;
    /** 柜子负责人电话 */
    private String mobile;

    private String cabinet2HostAddress;

    /**
     * 柜子出电池电量的阀值
     */
    @TableField("borrow_bar_value")
    private Integer borrowBarValue;

    /**
     * 柜子信号强度
     */
    private String rssi;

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

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
    }

    public Integer getBatterys() {
        return batterys;
    }

    public void setBatterys(Integer batterys) {
        this.batterys = batterys;
    }

    public Object getRepayAvail() {
        return repayAvail;
    }

    public void setRepayAvail(Object repayAvail) {
        this.repayAvail = repayAvail;
    }

    public Object getBorrowAvail() {
        return borrowAvail;
    }

    public void setBorrowAvail(Object borrowAvail) {
        this.borrowAvail = borrowAvail;
    }

    public Boolean getExchangeAvail() {
        return exchangeAvail;
    }

    public void setExchangeAvail(Boolean exchangeAvail) {
        this.exchangeAvail = exchangeAvail;
    }

    public Boolean getShowInClient() {
        return showInClient;
    }

    public void setShowInClient(Boolean showInClient) {
        this.showInClient = showInClient;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public BigDecimal getEnergy() {
        return energy;
    }

    public void setEnergy(BigDecimal energy) {
        this.energy = energy;
    }

    public FeeStandardDto getFeeStandard() {
        return feeStandard;
    }

    public void setFeeStandard(FeeStandardDto feeStandard) {
        this.feeStandard = feeStandard;
    }

    public Integer getAgent_id() {
        return agent_id;
    }

    public void setAgent_id(Integer agent_id) {
        this.agent_id = agent_id;
    }

    public Integer getValidUserCount() {
        return validUserCount;
    }

    public void setValidUserCount(Integer validUserCount) {
        this.validUserCount = validUserCount;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getIccid() {
        return iccid;
    }

    public void setIccid(String iccid) {
        this.iccid = iccid;
    }

    public String getHwVer() {
        return hwVer;
    }

    public void setHwVer(String hwVer) {
        this.hwVer = hwVer;
    }

    public Integer getFireDeviceVer() {
        return fireDeviceVer;
    }

    public void setFireDeviceVer(Integer fireDeviceVer) {
        this.fireDeviceVer = fireDeviceVer;
    }

    public Integer getPumpDeviceVersion() {
        return pumpDeviceVersion;
    }

    public void setPumpDeviceVersion(Integer pumpDeviceVersion) {
        this.pumpDeviceVersion = pumpDeviceVersion;
    }

    public Date getOfflineTime() {
        return offlineTime;
    }

    public void setOfflineTime(Date offlineTime) {
        this.offlineTime = offlineTime;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCabinet2HostAddress() {
        return cabinet2HostAddress;
    }

    public void setCabinet2HostAddress(String cabinet2HostAddress) {
        this.cabinet2HostAddress = cabinet2HostAddress;
    }

    public Integer getBorrowBarValue() {
        return borrowBarValue;
    }

    public void setBorrowBarValue(Integer borrowBarValue) {
        this.borrowBarValue = borrowBarValue;
    }

    public String getRssi() {
        return rssi;
    }

    public void setRssi(String rssi) {
        this.rssi = rssi;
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

    public Date getLocationUtime() {
        return locationUtime;
    }

    public void setLocationUtime(Date locationUtime) {
        this.locationUtime = locationUtime;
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

    public String getGizDid() {
        return gizDid;
    }

    public void setGizDid(String gizDid) {
        this.gizDid = gizDid;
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
