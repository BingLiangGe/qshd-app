package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author zhousy
 * @since 2020-07-03
 */
@TableName("cabinet_mac_change")
public class CabinetMacChange extends Model<CabinetMacChange> {

    private static final long serialVersionUID = 1L;

	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 历史mac
     */
	@TableField("old_mac")
	private String oldMac;
	/**
	 * 历史sno
	 */
	@TableField("old_sno")
	private String oldSno;

    /**
     * 新mac
     */
	@TableField("new_mac")
	private String newMac;
	/**
	 * 新sno
	 */
	@TableField("new_sno")
	private String newSno;

    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 修改时间
     */
	private Date utime;
    /**
     * 操作用户id
     */
	@TableField("sys_user_id")
	private Integer sysUserId;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getOldMac() {
		return oldMac;
	}

	public void setOldMac(String oldMac) {
		this.oldMac = oldMac;
	}

	public String getNewMac() {
		return newMac;
	}

	public void setNewMac(String newMac) {
		this.newMac = newMac;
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

	public Integer getSysUserId() {
		return sysUserId;
	}

	public void setSysUserId(Integer sysUserId) {
		this.sysUserId = sysUserId;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

	public String getOldSno() {
		return oldSno;
	}

	public void setOldSno(String oldSno) {
		this.oldSno = oldSno;
	}

	public String getNewSno() {
		return newSno;
	}

	public void setNewSno(String newSno) {
		this.newSno = newSno;
	}
}
