package com.gizwits.lease.warning.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 预警信息记录
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@TableName("warning_early_info")
public class WarningEarlyInfo extends Model<WarningEarlyInfo> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 预警名称
     */
    @TableField("warning_name")
    private String warningName;
    /**
     * 预警配置ID
     */
    @TableField("warning_id")
    private Integer warningId;
    /**
     * 预警类型，内置：1.硬件故障、2.软件故障
     */
    @TableField("warning_type")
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
    @TableField("report_number")
    private Double reportNumber;
    /**
     * 告警数值  -- 弃用
     */
    @TableField("warning_number")
    private Double warningNumber;


    /**
     * 上报数值 -- new
     */
    @TableField("report_value")
    private String reportValue;
    /**
     * 告警阀值组  -- new
     */
    @TableField("warning_value")
    private String warningValue;


    /**
     * 参数名称
     */
    private String parameter;
    /**
     * 预警级别，内置：1.紧急、2.常规
     */
    private Integer level;
    /**
     * 电池设备条码
     */
    private String sn;
    /**
     * 订单号，如果故障时候设备在订单中时候，记录下来
     */
    @TableField("order_no")
    private String orderNo;
    /**
     * 电池Mac地址
     */
    @TableField("battery_mac")
    private String batteryMac;
    /**
     * 柜子Mac
     */
    @TableField("cabinet_mac")
    private String cabinetMac;
    /**
     * 柜子单元仓
     */
    @TableField("cabinet_idx")
    private String cabinetIdx;
    /**
     * 站点名称
     */
    @TableField("cabinet_name")
    private String cabinetName;
    /**
     * 站点负责人
     */
    @TableField("cabinet_responsible")
    private String cabinetResponsible;
    /**
     * 站点负责人联系方式
     */
    @TableField("cabinet_responsible_mobile")
    private String cabinetResponsibleMobile;
    /**
     * DMS站点负责人UID
     */
    @TableField("dms_user_id")
    private Integer dmsUserId;
    /**
     * 额外通知人
     */
    @TableField("inform_user")
    private String informUser;
    /**
     * 额外处理人联系方式
     */
    @TableField("inform_user_mobile")
    private String informUserMobile;
    /**
     * 消息通知方式 0 全部  1  短信   2 钉钉   3电话
     */
    @TableField("msg_form")
    private String msgForm;
    /**
     * 消息通知结果
     */
    @TableField("msg_result")
    private String msgResult;
    /**
     * 确认接受时间
     */
    @TableField("confirm_ctime")
    private Date confirmCtime;
    /**
     * 确认完成时间
     */
    @TableField("confirm_endtime")
    private Date confirmEndtime;
    /**
     * 处理所花费的时长
     */
    @TableField("msg_duration")
    private Double msgDuration;
    /**
     * 消息处理状态  0 通知（未处理）  1 已接受(处理中)  2 处理完成
     */
    @TableField("msg_status")
    private Integer msgStatus;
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
    @TableField("is_msg")
    private Integer isMsg;
    /**
     * 通知发送时间
     */
    @TableField("msg_time")
    private Date msgTime;

    /**
     * 是否查看  0 未读；1 已读
     */
    @TableField("is_look")
    private Integer isLook;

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

    @Override
    protected Serializable pkVal() {
        return this.id;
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

    public Integer getIsLook() {
        return isLook;
    }

    public void setIsLook(Integer isLook) {
        this.isLook = isLook;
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
