package com.gizwits.lease.dms.device.entity;

import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.FieldStrategy;

import java.io.Serializable;

/**
 * <p>
 * dms电池设备表
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
@TableName("dms_battery")
public class DmsBattery extends Model<DmsBattery> {

    private static final long serialVersionUID = 1L;

    /**
     * 设备序列号
     */
    @TableId("sno")
    private String sno;
    /**
     * 电池条码
     */
    @TableField("bar_code")
    private String barCode;
    /**
     * 添加时间
     */
    private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;
    /**
     * 电柜mac 地址，换电柜查询使用
     */
    @TableField("cabinet_mac")
    private String cabinetMac;

    @TableField("cabinet_door")
    private Integer cabinetDoor;

    @TableField("order_no")
    private String orderNo;

    /**
     * BatteryStatus.
     * 设设备状态,0:入库 1:出库 2:服务中-换电柜中 3:服务中-订单中 4:服务中-订单中-运营结束5:报修6:运营人手中7:已返厂8:丢失9,"未知"
     */
    private Integer status;

    @TableField("online_status")
    private Integer onlineStatus;
    /**
     * 删除标识，0：未删除，1：已删除
     */
    @TableField("is_deleted")
    private Integer isDeleted;
    /**
     * 拥有者
     */
    @TableField(value = "user_id",validate=FieldStrategy.IGNORED)
    private Integer userId;
    /**
     * 入库时间
     */
    @TableField("entry_time")
    private Date entryTime;
    /**
     * 出库时间
     */
    @TableField("out_time")
    private Date outTime;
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
     * 电池丢失时间
     */
    @TableField("lose_time")
    private Date loseTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * mac
     */
    private String mac;

    /**
     * 是否注销
     */
    @TableField("is_cancellation")
    private Boolean isCancellation = true;

    /**
     * 注销原因
     */
    @TableField("reasons")
    private String reasons;

    /**
     * 首次入库时间
     */
    @TableField("initial_time")
    private Date initialTime;

    /**
     * 来源
     */
    @TableField("source")
    private Integer source;

    /**
     * 首次服务时间
     */
    @TableField("first_service_time")
    private Date firstServiceTime;

    /**
     * 机智云设备did
     */
    @TableField("giz_did")
    private String gizDid;

    /**
     * 经度
     */
    private BigDecimal longitude;
    /**
     * 维度
     */
    private BigDecimal latitude;

    /**
     * 注销时间
     */
    @TableField("cancellation_time")
    private Date cancellationTime;

    /**
     * 是否发送短信标识
     * 0未发,1已发
     */
    @TableField("short_status")
    private Integer shortStatus;

    /**
     * 是否发送邮件
     */
    @TableField("mail_status")
    private Integer mailStatus;

    /**
     * 邮件发送时间
     */
    @TableField("mail_time")
    private Date mailTime;

    /**
     * 仓库id
     */
    @TableField("depot_id")
    private Integer depotId;

    /**
     * 批次
     */
    private String batch;

    /**
     * 供应商名称
     */
    @TableField("supplier_name")
    private String supplierName;

    /**
     * 供应商id
     */
    @TableField("supplier_id")
    private Integer supplierId;

    /**
     * 电池健康百分比
     */
    @TableField("battery_soh")
    private Integer batterySoh;

    /**
     * 电池循环次数
     */
    @TableField("cycle_counter")
    private Integer cycleCounter;

    /**
     * 寿命
     */
    private Integer life;

    /**
     * 电池温度
     */
    @TableField("bat_temp")
    private Integer batTemp;

    /**
     * 电池剩余百分比
     */
    @TableField("battery_soc")
    private Integer batterySoc;

    /**
     * 租赁商id
     */
    @TableField("leaseholder_id")
    private Integer leaseholderId;

    /**
     * 租赁商Name
     */
    @TableField("leaseholder_name")
    private String leaseholderName;

    /**
     * 运营商id
     */
    @TableField("operator_id")
    private Integer operatorId;

    /**
     * 运营商name
     */
    @TableField("operator_name")
    private String operatorName;


    /**
     * 初始化批次
     */
    @TableField("initi_batch")
    private String initiBatch;

    /**
     * 电池类型 1 一代，2 二代
     */
    @TableField("second_type")
    private Integer secondType;

    /**
     * 二代电池在线状态
     */
    @TableField("two_online")
    private Integer twoOnline;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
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

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Date entryTime) {
        this.entryTime = entryTime;
    }

    public Date getOutTime() {
        return outTime;
    }

    public void setOutTime(Date outTime) {
        this.outTime = outTime;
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

    public Date getLoseTime() {
        return loseTime;
    }

    public void setLoseTime(Date loseTime) {
        this.loseTime = loseTime;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRemark() {
        return remark;
    }

    public void setCabinetDoor(Integer cabinetDoor) {
        this.cabinetDoor = cabinetDoor;
    }

    public Integer getCabinetDoor() {
        return cabinetDoor;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public Boolean getCancellation() {
        return isCancellation;
    }

    public void setCancellation(Boolean cancellation) {
        isCancellation = cancellation;
    }

    public String getReasons() {
        return reasons;
    }

    public void setReasons(String reasons) {
        this.reasons = reasons;
    }

    public Date getInitialTime() {
        return initialTime;
    }

    public void setInitialTime(Date initialTime) {
        this.initialTime = initialTime;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public Date getFirstServiceTime() {
        return firstServiceTime;
    }

    public void setFirstServiceTime(Date firstServiceTime) {
        this.firstServiceTime = firstServiceTime;
    }

    public String getGizDid() {
        return gizDid;
    }

    public void setGizDid(String gizDid) {
        this.gizDid = gizDid;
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

    public Date getCancellationTime() {
        return cancellationTime;
    }

    public void setCancellationTime(Date cancellationTime) {
        this.cancellationTime = cancellationTime;
    }

    public Integer getShortStatus() {
        return shortStatus;
    }

    public void setShortStatus(Integer shortStatus) {
        this.shortStatus = shortStatus;
    }

    public Integer getMailStatus() {
        return mailStatus;
    }

    public void setMailStatus(Integer mailStatus) {
        this.mailStatus = mailStatus;
    }

    public Date getMailTime() {
        return mailTime;
    }

    public void setMailTime(Date mailTime) {
        this.mailTime = mailTime;
    }

    public Integer getDepotId() {
        return depotId;
    }

    public void setDepotId(Integer depotId) {
        this.depotId = depotId;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public Integer getBatterySoh() {
        return batterySoh;
    }

    public void setBatterySoh(Integer batterySoh) {
        this.batterySoh = batterySoh;
    }

    public Integer getCycleCounter() {
        return cycleCounter;
    }

    public void setCycleCounter(Integer cycleCounter) {
        this.cycleCounter = cycleCounter;
    }

    public Integer getLife() {
        return life;
    }

    public void setLife(Integer life) {
        this.life = life;
    }

    public Integer getBatTemp() {
        return batTemp;
    }

    public Integer getBatterySoc() {
        return batterySoc;
    }

    public void setBatterySoc(Integer batterySoc) {
        this.batterySoc = batterySoc;
    }

    public void setBatTemp(Integer batTemp) {
        this.batTemp = batTemp;
    }

    public Integer getLeaseholderId() {
        return leaseholderId;
    }

    public void setLeaseholderId(Integer leaseholderId) {
        this.leaseholderId = leaseholderId;
    }

    public String getLeaseholderName() {
        return leaseholderName;
    }

    public void setLeaseholderName(String leaseholderName) {
        this.leaseholderName = leaseholderName;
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

    public String getInitiBatch() {
        return initiBatch;
    }

    public void setInitiBatch(String initiBatch) {
        this.initiBatch = initiBatch;
    }

    public Integer getSecondType() {
        return secondType;
    }

    public void setSecondType(Integer secondType) {
        this.secondType = secondType;
    }

    public Integer getTwoOnline() {
        return twoOnline;
    }

    public void setTwoOnline(Integer twoOnline) {
        this.twoOnline = twoOnline;
    }

    @Override
    protected Serializable pkVal() {
        return this.sno;
    }

    @Override
    public String toString() {
        return "DmsBattery{" +
                "sno='" + sno + '\'' +
                ", barCode='" + barCode + '\'' +
                ", ctime=" + ctime +
                ", utime=" + utime +
                ", cabinetMac='" + cabinetMac + '\'' +
                ", cabinetDoor=" + cabinetDoor +
                ", orderNo='" + orderNo + '\'' +
                ", status=" + status +
                ", onlineStatus=" + onlineStatus +
                ", isDeleted=" + isDeleted +
                ", userId=" + userId +
                ", entryTime=" + entryTime +
                ", outTime=" + outTime +
                ", country='" + country + '\'' +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                ", loseTime=" + loseTime +
                ", remark='" + remark + '\'' +
                ", mac='" + mac + '\'' +
                ", isCancellation=" + isCancellation +
                ", reasons='" + reasons + '\'' +
                ", initialTime=" + initialTime +
                ", source=" + source +
                ", firstServiceTime=" + firstServiceTime +
                ", gizDid='" + gizDid + '\'' +
                ", longitude=" + longitude +
                ", latitude=" + latitude +
                ", cancellationTime=" + cancellationTime +
                ", shortStatus=" + shortStatus +
                ", mailStatus=" + mailStatus +
                ", mailTime=" + mailTime +
                ", depotId=" + depotId +
                ", batch='" + batch + '\'' +
                ", supplierName='" + supplierName + '\'' +
                ", supplierId=" + supplierId +
                ", batterySoh=" + batterySoh +
                ", cycleCounter=" + cycleCounter +
                ", life=" + life +
                ", batTemp=" + batTemp +
                ", batterySoc=" + batterySoc +
                ", leaseholderId=" + leaseholderId +
                ", leaseholderName='" + leaseholderName + '\'' +
                ", operatorId=" + operatorId +
                ", operatorName='" + operatorName + '\'' +
                ", initiBatch='" + initiBatch + '\'' +
                ", secondType=" + secondType +
                ", twoOnline=" + twoOnline +
                '}';
    }
}
