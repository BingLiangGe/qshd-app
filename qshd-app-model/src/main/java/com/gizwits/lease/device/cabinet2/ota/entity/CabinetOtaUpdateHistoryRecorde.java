package com.gizwits.lease.device.cabinet2.ota.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 柜子升级的历史记录
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-07-25
 */
@TableName("cabinet_ota_update_history_recorde")
public class CabinetOtaUpdateHistoryRecorde extends Model<CabinetOtaUpdateHistoryRecorde> {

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
     * 柜子的mac
     */
	@TableField("cabinet_sno")
	private String cabinetSno;
    /**
     * 柜子的版本号
     */
	@TableField("cabinet_apk_version")
	private String cabinetApkVersion;

	@TableField("ota_package_id")
	private Integer otaPackageId;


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

	public String getCabinetSno() {
		return cabinetSno;
	}

	public void setCabinetSno(String cabinetSno) {
		this.cabinetSno = cabinetSno;
	}

	public String getCabinetApkVersion() {
		return cabinetApkVersion;
	}

	public void setCabinetApkVersion(String cabinetApkVersion) {
		this.cabinetApkVersion = cabinetApkVersion;
	}

	public void setOtaPackageId(Integer otaPackageId) {
		this.otaPackageId = otaPackageId;
	}

	public Integer getOtaPackageId() {
		return otaPackageId;
	}

	@Override
	protected Serializable pkVal() {
		return this.id;
	}

}
