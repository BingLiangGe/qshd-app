package com.gizwits.lease.dms.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author zsy
 * @since 2019-10-17
 */
@TableName("dms_battery_statistic")
public class DmsBatteryStatistic extends Model<DmsBatteryStatistic> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
	private Date ctime;
	private Date utime;
    /**
     * 电池总数
     */
	private Integer total;
    /**
     * 故障
     */
	@TableField("fault_count")
	private Integer faultCount;
    /**
     * 新增
     */
	@TableField("new_add")
	private Integer newAdd;
    /**
     * 丢失
     */
	@TableField("lose_count")
	private Integer loseCount;
    /**
     * 故障电池比率
     */
	@TableField("fault_ratio")
	private Double faultRatio;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Integer getTotal() {
		return total;
	}

	public void setTotal(Integer total) {
		this.total = total;
	}

	public Integer getFaultCount() {
		return faultCount;
	}

	public void setFaultCount(Integer faultCount) {
		this.faultCount = faultCount;
	}

	public Integer getNewAdd() {
		return newAdd;
	}

	public void setNewAdd(Integer newAdd) {
		this.newAdd = newAdd;
	}

	public Integer getLoseCount() {
		return loseCount;
	}

	public void setLoseCount(Integer loseCount) {
		this.loseCount = loseCount;
	}

	public Double getFaultRatio() {
		return faultRatio;
	}

	public void setFaultRatio(Double faultRatio) {
		this.faultRatio = faultRatio;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}


}
