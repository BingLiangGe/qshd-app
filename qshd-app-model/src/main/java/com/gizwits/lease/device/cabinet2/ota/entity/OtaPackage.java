package com.gizwits.lease.device.cabinet2.ota.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 * 2.0 柜子ota 升级包记录表
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-03-19
 */
@TableName("ota_package")
public class OtaPackage extends Model<OtaPackage> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value="id", type= IdType.AUTO)
	private Integer id;
    /**
     * 升级包的软件版本号
     */
	@TableField("version")
	private String version;

	/**
	 * type //0：柜子apk  1单元仓固件 2.柜子的固件
	 */
	private Integer type;

	/**
	 * 0:未验证1:已验证
	 */
	private Integer status;

	private String name;

	@TableField("download_url")
	private String downLoadUrl;
    /**
     * 软件存放路径
     */
	private String path;
    /**
     * 修改版本记录
     */
	private String content;
    /**
     * 创建时间
     */
	private Date ctime;
    /**
     * 更新时间
     */
	private Date utime;
    /**
     * 0:未删除1：删除
     */
	@TableField("is_deleted")
	private Integer isDeleted;

	@TableField("check_sum")
	private String checkSum;


	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getVersion() {
		return version;
	}

	public void setDownLoadUrl(String downLoadUrl) {
		this.downLoadUrl = downLoadUrl;
	}

	public String getDownLoadUrl() {
		return downLoadUrl;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getPath() {
		return path;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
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

	public Integer getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Integer isDeleted) {
		this.isDeleted = isDeleted;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getType() {
		return type;
	}

	public void setCheckSum(String checkSum) {
		this.checkSum = checkSum;
	}

	public String getCheckSum() {
		return checkSum;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getStatus() {
		return status;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
