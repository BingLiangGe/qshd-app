package com.gizwits.lease.warning.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 在线电池上报信息
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@TableName("warning_early_battery_info")
public class WarningEarlyBatteryInfo extends Model<WarningEarlyBatteryInfo> {

    private static final long serialVersionUID = 1L;

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 分表日志id
     */
    private String logid;
    /**
     * 电池条码
     */
    private String sn;
    /**
     * 电池型号
     */
    private String model;
    /**
     * 电芯料号
     */
    @TableField("cell_number")
    private String cellNumber;
    /**
     * 串数
     */
    private Integer chuanshu;
    /**
     * 客户编号
     */
    @TableField("cus_number")
    private String cusNumber;
    /**
     * 客户全称
     */
    @TableField("cus_fullname")
    private String cusFullname;
    /**
     * 容量标准(单位:mAH)
     */
    @TableField("rated_cap")
    private Double ratedCap;
    /**
     * 增加的容量(这里指的是该电池累计增加的容量总和) 航哥计算过的
     */
    @TableField("added_cap")
    private Double addedCap;
    /**
     * 增加的运流量(这里指的是该电池累计增加的运流量总和) 航哥计算过的
     */
    @TableField("added_mwatt")
    private Double addedMwatt;
    /**
     * 剩余寿命(百分比) 航哥计算过的
     */
    @TableField("remaining_life")
    private Integer remainingLife;
    /**
     * 最新上报时间
     */
    private Long ts;
    /**
     * 站点编号
     */
    private String cs;
    /**
     * 舱门编号
     */
    private Integer idx;
    /**
     * 版本(0-骑士换电 1-GPS模块电池)
     */
    @TableField("data_version")
    private Integer dataVersion;
    /**
     * firmware版本
     */
    @TableField("firmware_version")
    private Integer firmwareVersion;
    /**
     * BMS错误码
     */
    @TableField("bms_error_status")
    private Integer bmsErrorStatus;
    /**
     * 电池包电压(单位毫伏)
     */
    @TableField("pack_voltage")
    private Integer packVoltage;
    /**
     * 电池包电流(单位:毫安)
     */
    @TableField("pack_current")
    private Integer packCurrent;
    /**
     * 电量
     */
    private Integer soc;
    /**
     * 健康度
     */
    private Integer soh;
    /**
     * 剩余容量
     */
    @TableField("remaining_capacity")
    private Integer remainingCapacity;
    /**
     * 满充容量
     */
    @TableField("fully_charged_capacity")
    private Integer fullyChargedCapacity;
    /**
     * 循环次数
     */
    @TableField("cycle_count")
    private Integer cycleCount;
    /**
     * 电芯温度#1
     */
    @TableField("cell_temp_1")
    private Integer cellTemp1;
    /**
     * 电芯温度#2
     */
    @TableField("cell_temp_2")
    private Integer cellTemp2;
    /**
     * 电芯温差(#1-#2)  航哥计算过的
     */
    @TableField("cell_temp_diff")
    private Integer cellTempDiff;
    /**
     * MOS管温度
     */
    @TableField("mos_temp")
    private Integer mosTemp;
    /**
     * 预放温度
     */
    @TableField("pre_dsg_temp")
    private Integer preDsgTemp;
    /**
     * 单节电压#1
     */
    @TableField("cell_voltage_1")
    private Integer cellVoltage1;
    /**
     * 单节电压#2
     */
    @TableField("cell_voltage_2")
    private Integer cellVoltage2;
    /**
     * 单节电压#3
     */
    @TableField("cell_voltage_3")
    private Integer cellVoltage3;
    /**
     * 单节电压#4
     */
    @TableField("cell_voltage_4")
    private Integer cellVoltage4;
    /**
     * 单节电压#5
     */
    @TableField("cell_voltage_5")
    private Integer cellVoltage5;
    /**
     * 单节电压#6
     */
    @TableField("cell_voltage_6")
    private Integer cellVoltage6;
    /**
     * 单节电压#7
     */
    @TableField("cell_voltage_7")
    private Integer cellVoltage7;
    /**
     * 单节电压#8
     */
    @TableField("cell_voltage_8")
    private Integer cellVoltage8;
    /**
     * 单节电压#9
     */
    @TableField("cell_voltage_9")
    private Integer cellVoltage9;
    /**
     * 单节电压#10
     */
    @TableField("cell_voltage_10")
    private Integer cellVoltage10;
    /**
     * 单节电压#11
     */
    @TableField("cell_voltage_11")
    private Integer cellVoltage11;
    /**
     * 单节电压#12
     */
    @TableField("cell_voltage_12")
    private Integer cellVoltage12;
    /**
     * 单节电压#13
     */
    @TableField("cell_voltage_13")
    private Integer cellVoltage13;
    /**
     * 单节电压#14
     */
    @TableField("cell_voltage_14")
    private Integer cellVoltage14;
    /**
     * 单节电压#15
     */
    @TableField("cell_voltage_15")
    private Integer cellVoltage15;
    /**
     * 单节电压#16
     */
    @TableField("cell_voltage_16")
    private Integer cellVoltage16;
    /**
     * 单节电压#17
     */
    @TableField("cell_voltage_17")
    private Integer cellVoltage17;
    /**
     * 单节电压#18
     */
    @TableField("cell_voltage_18")
    private Integer cellVoltage18;
    /**
     * 单节电压#19
     */
    @TableField("cell_voltage_19")
    private Integer cellVoltage19;
    /**
     * 单节电压#20
     */
    @TableField("cell_voltage_20")
    private Integer cellVoltage20;
    /**
     * 压差   航哥计算过的
     */
    @TableField("cell_voltage_diff")
    private Integer cellVoltageDiff;
    /**
     * ocv差(百分比)  航哥计算过的
     */
    @TableField("ocv_diff")
    private Integer ocvDiff;
    /**
     * 最大充电电流
     */
    @TableField("maxinum_charge_current")
    private Integer maxinumChargeCurrent;
    /**
     * (废弃)
     */
    @TableField("dis_charge_inf")
    private Integer disChargeInf;
    /**
     * 最大放电电流
     */
    @TableField("max_dsg_current")
    private Integer maxDsgCurrent;
    /**
     * 最大充电电流
     */
    @TableField("max_chg_current")
    private Integer maxChgCurrent;
    /**
     * 最大单节电压
     */
    @TableField("max_cell_voltage")
    private Integer maxCellVoltage;
    /**
     * 最小单节电压
     */
    @TableField("min_cell_voltage")
    private Integer minCellVoltage;
    /**
     * 最大电池包温度
     */
    @TableField("max_pack_temperature")
    private Integer maxPackTemperature;
    /**
     * 最低电池包温度
     */
    @TableField("min_pack_temperature")
    private Integer minPackTemperature;
    /**
     * 满充容量
     */
    @TableField("total_charged_capacity")
    private Integer totalChargedCapacity;
    /**
     * dtm idxx(dtm版本)
     */
    @TableField("dtm_idxx")
    private String dtmIdxx;
    /**
     * dtm温度
     */
    @TableField("dtm_temperature")
    private Integer dtmTemperature;
    /**
     * dtm光照等级
     */
    @TableField("dtm_light_level")
    private Integer dtmLightLevel;
    /**
     * 首次上线时间
     */
    @TableField("created_at")
    private Integer createdAt;
    /**
     * 是否告警  默认为0  告警为1
     */
    private Integer warning;


//    public Long getLogid() {
//        return logid;
//    }
//
//    public void setLogid(Long logid) {
//        this.logid = logid;
//    }


    public String getLogid() {
        return logid;
    }

    public void setLogid(String logid) {
        this.logid = logid;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getCellNumber() {
        return cellNumber;
    }

    public void setCellNumber(String cellNumber) {
        this.cellNumber = cellNumber;
    }

    public Integer getChuanshu() {
        return chuanshu;
    }

    public void setChuanshu(Integer chuanshu) {
        this.chuanshu = chuanshu;
    }

    public String getCusNumber() {
        return cusNumber;
    }

    public void setCusNumber(String cusNumber) {
        this.cusNumber = cusNumber;
    }

    public String getCusFullname() {
        return cusFullname;
    }

    public void setCusFullname(String cusFullname) {
        this.cusFullname = cusFullname;
    }

    public Double getRatedCap() {
        return ratedCap;
    }

    public void setRatedCap(Double ratedCap) {
        this.ratedCap = ratedCap;
    }

    public Double getAddedCap() {
        return addedCap;
    }

    public void setAddedCap(Double addedCap) {
        this.addedCap = addedCap;
    }

    public Double getAddedMwatt() {
        return addedMwatt;
    }

    public void setAddedMwatt(Double addedMwatt) {
        this.addedMwatt = addedMwatt;
    }

    public Integer getRemainingLife() {
        return remainingLife;
    }

    public void setRemainingLife(Integer remainingLife) {
        this.remainingLife = remainingLife;
    }

    public Long getTs() {
        return ts;
    }

    public void setTs(Long ts) {
        this.ts = ts;
    }

    public String getCs() {
        return cs;
    }

    public void setCs(String cs) {
        this.cs = cs;
    }

    public Integer getIdx() {
        return idx;
    }

    public void setIdx(Integer idx) {
        this.idx = idx;
    }

    public Integer getDataVersion() {
        return dataVersion;
    }

    public void setDataVersion(Integer dataVersion) {
        this.dataVersion = dataVersion;
    }

    public Integer getFirmwareVersion() {
        return firmwareVersion;
    }

    public void setFirmwareVersion(Integer firmwareVersion) {
        this.firmwareVersion = firmwareVersion;
    }

    public Integer getBmsErrorStatus() {
        return bmsErrorStatus;
    }

    public void setBmsErrorStatus(Integer bmsErrorStatus) {
        this.bmsErrorStatus = bmsErrorStatus;
    }

    public Integer getPackVoltage() {
        return packVoltage;
    }

    public void setPackVoltage(Integer packVoltage) {
        this.packVoltage = packVoltage;
    }

    public Integer getPackCurrent() {
        return packCurrent;
    }

    public void setPackCurrent(Integer packCurrent) {
        this.packCurrent = packCurrent;
    }

    public Integer getSoc() {
        return soc;
    }

    public void setSoc(Integer soc) {
        this.soc = soc;
    }

    public Integer getSoh() {
        return soh;
    }

    public void setSoh(Integer soh) {
        this.soh = soh;
    }

    public Integer getRemainingCapacity() {
        return remainingCapacity;
    }

    public void setRemainingCapacity(Integer remainingCapacity) {
        this.remainingCapacity = remainingCapacity;
    }

    public Integer getFullyChargedCapacity() {
        return fullyChargedCapacity;
    }

    public void setFullyChargedCapacity(Integer fullyChargedCapacity) {
        this.fullyChargedCapacity = fullyChargedCapacity;
    }

    public Integer getCycleCount() {
        return cycleCount;
    }

    public void setCycleCount(Integer cycleCount) {
        this.cycleCount = cycleCount;
    }

    public Integer getCellTemp1() {
        return cellTemp1;
    }

    public void setCellTemp1(Integer cellTemp1) {
        this.cellTemp1 = cellTemp1;
    }

    public Integer getCellTemp2() {
        return cellTemp2;
    }

    public void setCellTemp2(Integer cellTemp2) {
        this.cellTemp2 = cellTemp2;
    }

    public Integer getCellTempDiff() {
        return cellTempDiff;
    }

    public void setCellTempDiff(Integer cellTempDiff) {
        this.cellTempDiff = cellTempDiff;
    }

    public Integer getMosTemp() {
        return mosTemp;
    }

    public void setMosTemp(Integer mosTemp) {
        this.mosTemp = mosTemp;
    }

    public Integer getPreDsgTemp() {
        return preDsgTemp;
    }

    public void setPreDsgTemp(Integer preDsgTemp) {
        this.preDsgTemp = preDsgTemp;
    }

    public Integer getCellVoltage1() {
        return cellVoltage1;
    }

    public void setCellVoltage1(Integer cellVoltage1) {
        this.cellVoltage1 = cellVoltage1;
    }

    public Integer getCellVoltage2() {
        return cellVoltage2;
    }

    public void setCellVoltage2(Integer cellVoltage2) {
        this.cellVoltage2 = cellVoltage2;
    }

    public Integer getCellVoltage3() {
        return cellVoltage3;
    }

    public void setCellVoltage3(Integer cellVoltage3) {
        this.cellVoltage3 = cellVoltage3;
    }

    public Integer getCellVoltage4() {
        return cellVoltage4;
    }

    public void setCellVoltage4(Integer cellVoltage4) {
        this.cellVoltage4 = cellVoltage4;
    }

    public Integer getCellVoltage5() {
        return cellVoltage5;
    }

    public void setCellVoltage5(Integer cellVoltage5) {
        this.cellVoltage5 = cellVoltage5;
    }

    public Integer getCellVoltage6() {
        return cellVoltage6;
    }

    public void setCellVoltage6(Integer cellVoltage6) {
        this.cellVoltage6 = cellVoltage6;
    }

    public Integer getCellVoltage7() {
        return cellVoltage7;
    }

    public void setCellVoltage7(Integer cellVoltage7) {
        this.cellVoltage7 = cellVoltage7;
    }

    public Integer getCellVoltage8() {
        return cellVoltage8;
    }

    public void setCellVoltage8(Integer cellVoltage8) {
        this.cellVoltage8 = cellVoltage8;
    }

    public Integer getCellVoltage9() {
        return cellVoltage9;
    }

    public void setCellVoltage9(Integer cellVoltage9) {
        this.cellVoltage9 = cellVoltage9;
    }

    public Integer getCellVoltage10() {
        return cellVoltage10;
    }

    public void setCellVoltage10(Integer cellVoltage10) {
        this.cellVoltage10 = cellVoltage10;
    }

    public Integer getCellVoltage11() {
        return cellVoltage11;
    }

    public void setCellVoltage11(Integer cellVoltage11) {
        this.cellVoltage11 = cellVoltage11;
    }

    public Integer getCellVoltage12() {
        return cellVoltage12;
    }

    public void setCellVoltage12(Integer cellVoltage12) {
        this.cellVoltage12 = cellVoltage12;
    }

    public Integer getCellVoltage13() {
        return cellVoltage13;
    }

    public void setCellVoltage13(Integer cellVoltage13) {
        this.cellVoltage13 = cellVoltage13;
    }

    public Integer getCellVoltage14() {
        return cellVoltage14;
    }

    public void setCellVoltage14(Integer cellVoltage14) {
        this.cellVoltage14 = cellVoltage14;
    }

    public Integer getCellVoltage15() {
        return cellVoltage15;
    }

    public void setCellVoltage15(Integer cellVoltage15) {
        this.cellVoltage15 = cellVoltage15;
    }

    public Integer getCellVoltage16() {
        return cellVoltage16;
    }

    public void setCellVoltage16(Integer cellVoltage16) {
        this.cellVoltage16 = cellVoltage16;
    }

    public Integer getCellVoltage17() {
        return cellVoltage17;
    }

    public void setCellVoltage17(Integer cellVoltage17) {
        this.cellVoltage17 = cellVoltage17;
    }

    public Integer getCellVoltage18() {
        return cellVoltage18;
    }

    public void setCellVoltage18(Integer cellVoltage18) {
        this.cellVoltage18 = cellVoltage18;
    }

    public Integer getCellVoltage19() {
        return cellVoltage19;
    }

    public void setCellVoltage19(Integer cellVoltage19) {
        this.cellVoltage19 = cellVoltage19;
    }

    public Integer getCellVoltage20() {
        return cellVoltage20;
    }

    public void setCellVoltage20(Integer cellVoltage20) {
        this.cellVoltage20 = cellVoltage20;
    }

    public Integer getCellVoltageDiff() {
        return cellVoltageDiff;
    }

    public void setCellVoltageDiff(Integer cellVoltageDiff) {
        this.cellVoltageDiff = cellVoltageDiff;
    }

    public Integer getOcvDiff() {
        return ocvDiff;
    }

    public void setOcvDiff(Integer ocvDiff) {
        this.ocvDiff = ocvDiff;
    }

    public Integer getMaxinumChargeCurrent() {
        return maxinumChargeCurrent;
    }

    public void setMaxinumChargeCurrent(Integer maxinumChargeCurrent) {
        this.maxinumChargeCurrent = maxinumChargeCurrent;
    }

    public Integer getDisChargeInf() {
        return disChargeInf;
    }

    public void setDisChargeInf(Integer disChargeInf) {
        this.disChargeInf = disChargeInf;
    }

    public Integer getMaxDsgCurrent() {
        return maxDsgCurrent;
    }

    public void setMaxDsgCurrent(Integer maxDsgCurrent) {
        this.maxDsgCurrent = maxDsgCurrent;
    }

    public Integer getMaxChgCurrent() {
        return maxChgCurrent;
    }

    public void setMaxChgCurrent(Integer maxChgCurrent) {
        this.maxChgCurrent = maxChgCurrent;
    }

    public Integer getMaxCellVoltage() {
        return maxCellVoltage;
    }

    public void setMaxCellVoltage(Integer maxCellVoltage) {
        this.maxCellVoltage = maxCellVoltage;
    }

    public Integer getMinCellVoltage() {
        return minCellVoltage;
    }

    public void setMinCellVoltage(Integer minCellVoltage) {
        this.minCellVoltage = minCellVoltage;
    }

    public Integer getMaxPackTemperature() {
        return maxPackTemperature;
    }

    public void setMaxPackTemperature(Integer maxPackTemperature) {
        this.maxPackTemperature = maxPackTemperature;
    }

    public Integer getMinPackTemperature() {
        return minPackTemperature;
    }

    public void setMinPackTemperature(Integer minPackTemperature) {
        this.minPackTemperature = minPackTemperature;
    }

    public Integer getTotalChargedCapacity() {
        return totalChargedCapacity;
    }

    public void setTotalChargedCapacity(Integer totalChargedCapacity) {
        this.totalChargedCapacity = totalChargedCapacity;
    }

    public String getDtmIdxx() {
        return dtmIdxx;
    }

    public void setDtmIdxx(String dtmIdxx) {
        this.dtmIdxx = dtmIdxx;
    }

    public Integer getDtmTemperature() {
        return dtmTemperature;
    }

    public void setDtmTemperature(Integer dtmTemperature) {
        this.dtmTemperature = dtmTemperature;
    }

    public Integer getDtmLightLevel() {
        return dtmLightLevel;
    }

    public void setDtmLightLevel(Integer dtmLightLevel) {
        this.dtmLightLevel = dtmLightLevel;
    }

    public Integer getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Integer createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getWarning() {
        return warning;
    }

    public void setWarning(Integer warning) {
        this.warning = warning;
    }

    @Override
    protected Serializable pkVal() {
        return this.logid;
    }

}
