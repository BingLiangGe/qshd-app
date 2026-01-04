package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 电池
 * </p>
 *
 * @author yuqing
 * @since 2018-04-18
 */
@TableName("device_ext_battery")
public class DeviceExtBattery extends Model<DeviceExtBattery> {

    private static final long serialVersionUID = 1L;

    /**
     * 电池设备序列号
     */
    @TableId
	private String sno;
    /**
     * 门编号
     */
	@TableField("door_index")
	private Integer doorIndex;
    /**
     * 电池条码
     */
	@TableField("bar_code")
	private String barCode;

	private Date ctime;
	private Date utime;

	@TableField("cabinet_sno")
	private String cabinetSno;

	@TableField("is_deleted")
	private Integer isDeleted;
    private String remark;

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public String getSno() {
		return sno;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public Integer getDoorIndex() {
		return doorIndex;
	}

	public void setDoorIndex(Integer doorIndex) {
		this.doorIndex = doorIndex;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}

	@Override
	protected Serializable pkVal() {
		return this.sno;
	}

	public Date getUtime() {
		return utime;
	}

	public void setUtime(Date utime) {
		this.utime = utime;
	}

	public String getCabinetSno() {
		return cabinetSno;
	}

	public void setCabinetSno(String cabinetSno) {
		this.cabinetSno = cabinetSno;
	}

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
