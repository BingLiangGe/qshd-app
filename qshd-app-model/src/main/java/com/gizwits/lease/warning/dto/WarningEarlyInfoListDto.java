package com.gizwits.lease.warning.dto;

import java.util.Date;

/**
 * <p>
 * 预警信息记录
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
public class WarningEarlyInfoListDto {

    private Integer id;
    /**
     * 预警名称
     */
    private String warningName;
    /**
     * 预警配置ID
     */
    private Integer warningId;
    /**
     * 预警类型，内置：1.硬件故障、2.软件故障
     */
    private Integer warningType;
    /**
     * 创建时间，预警时间
     */
    private Date ctime;
    /**
     * 更新预警信息
     */
    private Date utime;
    /**
     * 上报数值 -- 弃用
     */
    private Double reportNumber;
    /**
     * 告警数值  -- 弃用
     */
    private Double warningNumber;
    /**
     * 上报数值 -- new
     */
    private String reportValue;
    /**
     * 告警阀值组  -- new
     */
    private String warningValue;
    /**
     * 参数名称
     */
    private String parameter;
    /**
     * 预警级别，内置：1.紧急、2.常规
     */
    private Integer level;
    private String levelName;
    /**
     * 电池设备条码
     */
    private String sn;
    /**
     * 订单号，如果故障时候设备在订单中时候，记录下来
     */
    private String orderNo;
    /**
     * 电池Mac地址
     */
    private String batteryMac;
    /**
     * 柜子Mac
     */
    private String cabinetMac;
    /**
     * 柜子单元仓
     */
    private String cabinetIdx;
    /**
     * 站点名称
     */
    private String cabinetName;
    /**
     * 站点负责人
     */
    private String cabinetResponsible;
    /**
     * 站点负责人联系方式
     */
    private String cabinetResponsibleMobile;
    /**
     * DMS站点负责人UID
     */
    private Integer dmsUserId;
    /**
     * 额外通知人
     */
    private String informUser;
    /**
     * 额外处理人联系方式
     */
    private String informUserMobile;
    /**
     * 消息通知方式 0 全部  1  短信   2 钉钉
     */
    private String msgForm;
    /**
     * 消息通知结果
     */
    private String msgResult;
    /**
     * 确认接受时间
     */
    private Date confirmCtime;
    /**
     * 确认完成时间
     */
    private Date confirmEndtime;
    /**
     * 处理所花费的时长
     */
    private Double msgDuration;
    /**
     * 消息处理状态  0 通知  1 已接受  2处理完成
     */
    private Integer msgStatus;

    private String msgStatusName;
    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 详细地址
     */
    private String address;
    /**
     * 故障原因
     */
    private String causes;
    /**
     * 处理结果
     */
    private String result;
    /**
     * 建议
     */
    private String proposal;
    /**
     * 是否发送通知    0  未通知   1 已通知
     */
    private Integer isMsg;
    /**
     * 通知发送时间
     */
    private Date msgTime;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getWarningName() {
        return warningName;
    }

    public void setWarningName(String warningName) {
        this.warningName = warningName;
    }

    public Integer getWarningId() {
        return warningId;
    }

    public void setWarningId(Integer warningId) {
        this.warningId = warningId;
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

    public Double getReportNumber() {
        return reportNumber;
    }

    public void setReportNumber(Double reportNumber) {
        this.reportNumber = reportNumber;
    }

    public Double getWarningNumber() {
        return warningNumber;
    }

    public void setWarningNumber(Double warningNumber) {
        this.warningNumber = warningNumber;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getBatteryMac() {
        return batteryMac;
    }

    public void setBatteryMac(String batteryMac) {
        this.batteryMac = batteryMac;
    }

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public String getCabinetIdx() {
        return cabinetIdx;
    }

    public void setCabinetIdx(String cabinetIdx) {
        this.cabinetIdx = cabinetIdx;
    }

    public String getCabinetName() {
        return cabinetName;
    }

    public void setCabinetName(String cabinetName) {
        this.cabinetName = cabinetName;
    }

    public String getCabinetResponsible() {
        return cabinetResponsible;
    }

    public void setCabinetResponsible(String cabinetResponsible) {
        this.cabinetResponsible = cabinetResponsible;
    }

    public String getCabinetResponsibleMobile() {
        return cabinetResponsibleMobile;
    }

    public void setCabinetResponsibleMobile(String cabinetResponsibleMobile) {
        this.cabinetResponsibleMobile = cabinetResponsibleMobile;
    }

    public String getInformUser() {
        return informUser;
    }

    public void setInformUser(String informUser) {
        this.informUser = informUser;
    }

    public String getInformUserMobile() {
        return informUserMobile;
    }

    public void setInformUserMobile(String informUserMobile) {
        this.informUserMobile = informUserMobile;
    }

    public String getMsgForm() {
        return msgForm;
    }

    public void setMsgForm(String msgForm) {
        this.msgForm = msgForm;
    }

    public String getMsgResult() {
        return msgResult;
    }

    public void setMsgResult(String msgResult) {
        this.msgResult = msgResult;
    }

    public Date getConfirmCtime() {
        return confirmCtime;
    }

    public void setConfirmCtime(Date confirmCtime) {
        this.confirmCtime = confirmCtime;
    }

    public Date getConfirmEndtime() {
        return confirmEndtime;
    }

    public void setConfirmEndtime(Date confirmEndtime) {
        this.confirmEndtime = confirmEndtime;
    }

    public Double getMsgDuration() {
        return msgDuration;
    }

    public void setMsgDuration(Double msgDuration) {
        this.msgDuration = msgDuration;
    }

    public Integer getMsgStatus() {
        return msgStatus;
    }

    public void setMsgStatus(Integer msgStatus) {
        this.msgStatus = msgStatus;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCauses() {
        return causes;
    }

    public void setCauses(String causes) {
        this.causes = causes;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getProposal() {
        return proposal;
    }

    public void setProposal(String proposal) {
        this.proposal = proposal;
    }

    public Integer getIsMsg() {
        return isMsg;
    }

    public void setIsMsg(Integer isMsg) {
        this.isMsg = isMsg;
    }

    public Date getMsgTime() {
        return msgTime;
    }

    public void setMsgTime(Date msgTime) {
        this.msgTime = msgTime;
    }

    public Integer getWarningType() {
        return warningType;
    }

    public void setWarningType(Integer warningType) {
        this.warningType = warningType;
    }

    public Integer getDmsUserId() {
        return dmsUserId;
    }

    public void setDmsUserId(Integer dmsUserId) {
        this.dmsUserId = dmsUserId;
    }

    public String getParameter() {
        return parameter;
    }

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    public String getMsgStatusName() {
        return msgStatusName;
    }

    public void setMsgStatusName(String msgStatusName) {
        this.msgStatusName = msgStatusName;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public String getReportValue() {
        return reportValue;
    }

    public void setReportValue(String reportValue) {
        this.reportValue = reportValue;
    }

    public String getWarningValue() {
        return warningValue;
    }

    public void setWarningValue(String warningValue) {
        this.warningValue = warningValue;
    }
}
