package com.gizwits.lease.cabinet.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 生产柜子登陆密码的表
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-05-17
 */
@TableName("cabinet_password")
public class CabinetPassword extends Model<CabinetPassword> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 柜子的mac 地址
     */
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 8位的随机码
     */
	private String password;
    /**
     * 1:新生成，2.已领用3.已消费4.过期
     */
	private Integer status;
    /**
     * 工作人员的ID
     */
	@TableField("work_user_id")
	private Integer workUserId;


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

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPassword() {
		return password;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getWorkUserId() {
		return workUserId;
	}

	public void setWorkUserId(Integer workUserId) {
		this.workUserId = workUserId;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
