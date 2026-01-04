package com.gizwits.lease.device.entity;


import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.enums.FieldStrategy;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 设备表
 * </p>
 *
 * @author zhl
 * @since 2017-07-11
 */
public class Device extends Model<Device> {

    private static final long serialVersionUID = 1L;

    /**
     * 设备序列号
     */
    @TableId("sno")
    private String sno;
    /**
     * 添加时间
     */
    private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;
    /**
     * 位置更新时间
     */
    @TableField("location_utime")
    private Date locationUtime;
    /**
     * 设备名称
     */
    private String name;
    /**
     * MAC地址,通讯用
     */
    private String mac;
    /**
     * 设备工作状态,0:离线,1:空闲 2:使用中 3:故障中 4:禁用
     */
    @TableField("work_status")
    private Integer workStatus;

    /**
     * 设备在线状态
     */
    @TableField("online_status")
    private Integer onlineStatus;

    /**
     * 设备故障状态
     */
    @TableField("fault_status")
    private Integer faultStatus;

    /**
     * 设备状态,0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废
     */
    private Integer status;
    /**
     * 经度
     */
    private BigDecimal longitude;
    /**
     * 纬度
     */
    private BigDecimal latitude;
    /**
     * 最后上线时间
     */
    @TableField("last_online_time")
    private Date lastOnlineTime;

    /**
     * 离线时间
     */
    @TableField("expiration_time")
    private Date offlineTime;
    /**
     * 运营商绑定的系统账号
     */
    @TableField("operator_id")
    private Integer operatorId;
    /**
     * 运营商绑定的系统账号名称
     */
    @TableField("operator_name")
    private String operatorName;
    /**
     * 投放点ID
     */
    @TableField("launch_area_id")
    private Integer launchAreaId;
    /**
     * 投放点名称
     */
    @TableField("launch_area_name")
    private String launchAreaName;
    /**
     * 所属产品
     */
    @TableField("product_id")
    private Integer productId;
    /**
     * 所属产品名称
     */
    @TableField("product_name")
    private String productName;

    /**
     * 收费模式ID
     */
    @TableField("service_id")
    private Integer serviceId;

    /**
     * 收费模式名称
     */
    @TableField("service_name")
    private String serviceName;
    /**
     * 删除标识，0：未删除，1：已删除
     */
    @TableField("is_deleted")
    private Integer isDeleted;
    /**
     * 代理商ID
     */
    @TableField("agent_id")
    private Integer agentId;
    /**
     * 创建人
     */
    @TableField("sys_user_id")
    private Integer sysUserId;
    /**
     * 机智云设备did
     */
    @TableField("giz_did")
    private String gizDid;
    /**
     * 机智云设备passcode
     */

	@TableField("giz_pass_code")
	private String gizPassCode;
	/**
	 * 机智云websockt端口
	 */
	@TableField("giz_ws_port")
	private String gizWsPort;

	/**
	 * 拥有者
	 */
	@TableField("owner_id")
	private Integer ownerId;

    @TableField("owner_name")
    private String ownerName;

	@TableField("giz_wss_port")
	private String gizWssPort;

	@TableField("giz_host")
	private String gizHost;

    /**
     * 微信ticket(为生成二维码所用)，当生成二维码方式为微信生成时，该字段不为空
     */
    @TableField("wx_ticket")
    private String wxTicket;
    /**
     * 微信绑定设备的id，用于找到该设备
     */
    @TableField("wx_did")
    private String wxDid;
    /**
     * 二维码路径，当生成二维码方式为WEB生成时，该字段不为空
     */
    @TableField("content_url")
    private String contentUrl;

    /**

     * 设备组id
     */
    @TableField("group_id")
    private Integer groupId;

    /*
     * 入库时间
     */
    @TableField("entry_time")
    private Date entryTime;

    /**
     * 出库时间
     */
    @TableField("shift_out_time")
    private Date shiftOutTime;

    /**
     * 安装用户姓名
     */
    @TableField("install_user_name")
    private String installUserName;

    /**
     * 安装用户所在省
     */
    @TableField("install_user_province")
    private String installUserProvince;

    /**
     * 安装用户所在市
     */
    @TableField("install_user_city")
    private String installUserCity;

    /**
     * 安装用户所在区
     */
    @TableField("install_user_area")
    private String installUserArea;

    /**
     * 安装用户详细地址
     */
    @TableField("install_user_address")
    private String installUserAddress;

    /**
     * 安装用户手机号
     */
    @TableField("install_user_mobile")
    private String installUserMobile;
    /**
     * 激活状态：1未激活 2激活 3 丢失
     */
    @TableField("activate_status")
    private Integer activateStatus;

    /**
     * 激活时间
     */
    @TableField("activated_time")
    private Date activatedTime;

    /**
     * 丢失时间
     */
    @TableField("lose_time")
    private Date loseTime;

    /**
     * 数据来源
     */
    private Integer origin;

    /**
     * 连续下单异常的次数
     */
    @TableField("abnormal_times")
    private Integer abnormalTimes;

    /**
     * 多次异常后锁定设备
     */
    @TableField("lock")
    private Boolean lock;

    /**
     * 国家
     */
    private String country;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 设备类型
     */
    @TableField("type")
    private Integer type;

    /**
     * 博力威门数量
     */
    private Integer doors;

    /**
     * 是否在客户端显示
     */
    @TableField("show_in_client")
    private Boolean showInClient;





    /**
     *电池柜结算日
     */
    @TableField("settlement_day")
    private Integer settlementDay;


    /**
     * 电柜固件版本
     */
    @TableField("version")
    private String version;

    /**
     * 硬件版本
     */
    @TableField("hw_ver")
    private String hwVer;

    /**
     * 消防版固件版本
     */
    @TableField("fire_dev_ver")
    private Integer fireDeviceVer;

    /**
     * 水泵版固件版本
     */
    @TableField("pump_dev_ver")
    private Integer pumpDeviceVersion;

    /**
     * 电柜固件版本
     */
    @TableField("new_order")
    private Integer newOrder;

    @TableField("sim_iccid")
    private String simIccid;

    /**
     * 备注
     */
    @TableField("remarks")
    private String remarks;

    /**
     * 柜子责任人姓名
     */
    @TableField("person_liable")
    private String personLable;

    /**
     * 柜子出电池电量的阀值
     */
    @TableField("borrow_bar_value")
    private Integer borrowBarValue;

    /** 专属企业id，多个用","隔开 */
    private String exclusive;

    /**
     * 柜子热点状态 0 关；1 开
     */
    @TableField("wifi_status")
    private Integer wifiStatus;

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Date getLocationUtime() {
        return locationUtime;
    }

    public void setLocationUtime(Date locationUtime) {
        this.locationUtime = locationUtime;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Integer getDoors() {
        return doors;
    }

    public void setDoors(Integer doors) {
        this.doors = doors;
    }

    public Boolean getShowInClient() {
        return showInClient;
    }

    public void setShowInClient(Boolean showInClient) {
        this.showInClient = showInClient;
    }

    public Integer getAbnormalTimes() {
        return abnormalTimes;
    }

    public void setAbnormalTimes(Integer abnormalTimes) {
        this.abnormalTimes = abnormalTimes;
    }

    public Boolean getLock() {
        return lock;
    }

    public void setLock(Boolean lock) {
        this.lock = lock;
    }

    public String getInstallUserProvince() {
        return installUserProvince;
    }

    public void setInstallUserProvince(String installUserProvince) {
        this.installUserProvince = installUserProvince;
    }

    public String getInstallUserCity() {
        return installUserCity;
    }

    public void setInstallUserCity(String installUserCity) {
        this.installUserCity = installUserCity;
    }

    public String getInstallUserArea() {
        return installUserArea;
    }

    public void setInstallUserArea(String installUserArea) {
        this.installUserArea = installUserArea;
    }

    public String getInstallUserName() {
        return installUserName;
    }

    public void setInstallUserName(String installUserName) {
        this.installUserName = installUserName;
    }

    public String getInstallUserAddress() {
        return installUserAddress;
    }

    public void setInstallUserAddress(String installUserAddress) {
        this.installUserAddress = installUserAddress;
    }

    public String getInstallUserMobile() {
        return installUserMobile;
    }

    public void setInstallUserMobile(String installUserMobile) {
        this.installUserMobile = installUserMobile;
    }

	public String getGizWsPort() {
		return gizWsPort;
	}

	public void setGizWsPort(String gizWsPort) {
		this.gizWsPort = gizWsPort;
	}

	public String getGizWssPort() {
		return gizWssPort;
	}

	public void setGizWssPort(String gizWssPort) {
		this.gizWssPort = gizWssPort;
	}

	public String getGizHost() {
		return gizHost;
	}

	public void setGizHost(String gizHost) {
		this.gizHost = gizHost;
	}


    public String getWxDid() {
        return wxDid;
    }

    public void setWxDid(String wxDid) {
        this.wxDid = wxDid;
    }

    public String getWxTicket() {
        return wxTicket;
    }

    public void setWxTicket(String wxTicket) {
        this.wxTicket = wxTicket;
    }

    public String getContentUrl() {
        return contentUrl;
    }

    public void setContentUrl(String contentUrl) {
        this.contentUrl = contentUrl;
    }


    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public Integer getFaultStatus() {
        return faultStatus;
    }

    public void setFaultStatus(Integer faultStatus) {
        this.faultStatus = faultStatus;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Integer getWorkStatus() {
        return workStatus;
    }

    public void setWorkStatus(Integer workStatus) {
        this.workStatus = workStatus;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public Date getLastOnlineTime() {
        return lastOnlineTime;
    }

    public void setLastOnlineTime(Date lastOnlineTime) {
        this.lastOnlineTime = lastOnlineTime;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public Integer getLaunchAreaId() {
        return launchAreaId;
    }

	public Integer getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Integer ownerId) {
		this.ownerId = ownerId;
	}

    public void setLaunchAreaId(Integer launchAreaId) {
        this.launchAreaId = launchAreaId;
    }

    public String getLaunchAreaName() {
        return launchAreaName;
    }

    public void setLaunchAreaName(String launchAreaName) {
        this.launchAreaName = launchAreaName;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getAgentId() {
        return agentId;
    }

    public void setAgentId(Integer agentId) {
        this.agentId = agentId;
    }

    public Integer getSysUserId() {
        return sysUserId;
    }

    public void setSysUserId(Integer sysUserId) {
        this.sysUserId = sysUserId;
    }

    public String getGizDid() {
        return gizDid;
    }

    public void setGizDid(String gizDid) {
        this.gizDid = gizDid;
    }

    public String getGizPassCode() {
        return gizPassCode;
    }

    public void setGizPassCode(String gizPassCode) {
        this.gizPassCode = gizPassCode;
    }


    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public Date getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Date entryTime) {
        this.entryTime = entryTime;
    }

    public Date getShiftOutTime() {
        return shiftOutTime;
    }

    public void setShiftOutTime(Date shiftOutTime) {
        this.shiftOutTime = shiftOutTime;

    }

    public Integer getActivateStatus() { return activateStatus; }

    public void setActivateStatus(Integer activateStatus) { this.activateStatus = activateStatus; }

    public Integer getOrigin() {
        return origin;
    }

    public void setOrigin(Integer origin) {
        this.origin = origin;
    }

    public Date getActivatedTime() {
        return activatedTime;
    }

    public void setActivatedTime(Date activatedTime) {
        this.activatedTime = activatedTime;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public void setOfflineTime(Date offlineTime) {
        this.offlineTime = offlineTime;
    }

    public Date getOfflineTime() {
        return offlineTime;
    }

    @Override
    protected Serializable pkVal() {
        return this.sno;
    }


    public Date getLoseTime() {
        return loseTime;
    }

    public void setLoseTime(Date loseTime) {
        this.loseTime = loseTime;
    }

    public Integer getSettlementDay() {
        return settlementDay;
    }

    public void setSettlementDay(Integer settlementDay) {
        this.settlementDay = settlementDay;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getVersion() {
        return version;
    }

    public void setNewOrder(Integer newOrder) {
        this.newOrder = newOrder;
    }

    public Integer getNewOrder() {
        return newOrder;
    }

    public void setSimIccid(String simIccid) {
        this.simIccid = simIccid;
    }

    public String getSimIccid() {
        return simIccid;
    }

    public String getPersonLable() {
        return personLable;
    }

    public void setPersonLable(String personLable) {
        this.personLable = personLable;
    }

    public void setBorrowBarValue(Integer borrowBarValue) {
        this.borrowBarValue = borrowBarValue;
    }

    public Integer getBorrowBarValue() {
        return borrowBarValue;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }


    public void setFireDeviceVer(Integer fireDeviceVer) {
        this.fireDeviceVer = fireDeviceVer;
    }

    public Integer getFireDeviceVer() {
        return fireDeviceVer;
    }

    public void setHwVer(String hwVer) {
        this.hwVer = hwVer;
    }

    public String getHwVer() {
        return hwVer;
    }

    public void setPumpDeviceVersion(Integer pumpDeviceVersion) {
        this.pumpDeviceVersion = pumpDeviceVersion;
    }

    public Integer getPumpDeviceVersion() {
        return pumpDeviceVersion;
    }

    public String getExclusive() {
        return exclusive;
    }

    public void setExclusive(String exclusive) {
        this.exclusive = exclusive;
    }

    public Integer getWifiStatus() {
        return wifiStatus;
    }

    public void setWifiStatus(Integer wifiStatus) {
        this.wifiStatus = wifiStatus;
    }
}
