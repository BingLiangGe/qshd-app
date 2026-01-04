package com.gizwits.lease.cabinet2.log.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 记录柜子和netty server 的通讯日志，此日志保存三天
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-04-03
 */
@TableName("cabinet2_log")
public class Cabinet2Log extends Model<Cabinet2Log> {

    private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;
    /**
     * 柜子的mac 地址
     */
	@TableField("cabinet_mac")
	private String cabinetMac;
    /**
     * 消息内容
     */
	private String ctx;
    /**
     * 时间
     */
	private Date ctime;
    /**
     * 消息类型：0心跳1.订单2离线3在线4其它
     */
	private Integer type;
    /**
     * 消息来源0.柜子1业务后台
     */
    @TableField("from_type")
	private Integer fromType;


	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getId() {
		return id;
	}

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public String getCtx() {
		return ctx;
	}

	public void setCtx(String ctx) {
		this.ctx = ctx;
	}

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public void setFromType(Integer fromType) {
		this.fromType = fromType;
	}

	public Integer getFromType() {
		return fromType;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
