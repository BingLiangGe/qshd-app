package com.gizwits.lease.cabinet2warning.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 2.0 柜子预警
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-05-23
 */
@TableName("cabinet2_warning")
public class Cabinet2Warning extends Model<Cabinet2Warning> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 柜子mac 地址
     */
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 1烟感 2温度异常 3外部断电 4水箱有无水5水泵警告6备用电池电压7前门开关状态8充电状态异常
     */
	@TableField("warning_type")
	private Integer warningType;
	@TableField("warning_value")
	private String warningValue;
	private Date ctime;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public Integer getWarningType() {
		return warningType;
	}

	public void setWarningType(Integer warningType) {
		this.warningType = warningType;
	}

	public String getWarningValue() {
		return warningValue;
	}

	public void setWarningValue(String warningValue) {
		this.warningValue = warningValue;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
