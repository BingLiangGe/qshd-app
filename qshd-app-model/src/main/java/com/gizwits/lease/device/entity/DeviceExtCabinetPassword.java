package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 电池柜扩展信息-上报最近修改过的密码
 * </p>
 *
 * @author fuzball
 * @since 2018-08-29
 */
@TableName("device_ext_cabinet_password")
public class DeviceExtCabinetPassword extends Model<DeviceExtCabinetPassword> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 柜子设备序列号
     */
	@TableField("cabinet_sno")
	private String cabinetSno;
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 上报时间
     */
	private Date ctime;
    /**
     * 上报返回的最近一条密码
     */
	@TableField("return_cabinet_password")
	private String returnCabinetPassword;
    /**
     * 日志类型，1下发，2 上报数据
     */
	private Integer type;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getCabinetSno() {
		return cabinetSno;
	}

	public void setCabinetSno(String cabinetSno) {
		this.cabinetSno = cabinetSno;
	}

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getReturnCabinetPassword() {
		return returnCabinetPassword;
	}

	public void setReturnCabinetPassword(String returnCabinetPassword) {
		this.returnCabinetPassword = returnCabinetPassword;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
