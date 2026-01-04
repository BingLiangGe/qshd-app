package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 柜子电量
 * </p>
 *
 * @author micheal
 * @since 2018-09-20
 */
@TableName("stat_cabinet_energy")
public class CabinetEnergy extends Model<CabinetEnergy> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 柜子的sno
     */
	private String sno;
	private String mac;
    /**
     * 当前的的电量
     */
	@TableField("electricity")
	private BigDecimal electricity;



    /**
     * 1天所使用的电量，和上一天的电量做差值得到
     */
	private BigDecimal dayuse;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;




	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public String getSno() {
		return sno;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}


	public BigDecimal getDayuse() {
		return dayuse;
	}

	public void setDayuse(BigDecimal dayuse) {
		this.dayuse = dayuse;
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

	@Override
	protected Serializable pkVal() {
		return this.id;
	}


	public void setElectricity(BigDecimal electricity) {
		this.electricity = electricity;
	}

	public BigDecimal getElectricity() {
		return electricity;
	}
}
