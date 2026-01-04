package com.gizwits.lease.pinkey.entity;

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
 * @author micheal
 * @since 2018-12-05
 */
@TableName("cabinet_pin_key")
public class CabinetPinKey extends Model<CabinetPinKey> {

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
     * 6位的随机码
     */
	private Integer pinkey;
    /**
     * 1:新生成，2.已领用3.已消费4.过期
     */
	private Integer status;
	/**
	 * 用户id
	 */
	@TableField("user_id")
	private Integer userId;


	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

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

	public String getCabinetMac() {
		return cabinetMac;
	}

	public void setCabinetMac(String cabinetMac) {
		this.cabinetMac = cabinetMac;
	}

	public Integer getPinkey() {
		return pinkey;
	}

	public void setPinkey(Integer pinkey) {
		this.pinkey = pinkey;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}


	@Override
    protected Serializable pkVal() {
        return this.id;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }
}
