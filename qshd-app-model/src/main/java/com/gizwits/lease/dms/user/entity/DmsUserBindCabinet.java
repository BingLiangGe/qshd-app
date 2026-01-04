package com.gizwits.lease.dms.user.entity;

import com.baomidou.mybatisplus.enums.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableName;
import java.io.Serializable;

/**
 * <p>
 *  站点运营人员绑定表
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-19
 */
@TableName("dms_user_bind_cabinet")
public class DmsUserBindCabinet extends Model<DmsUserBindCabinet> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 换电柜sno
     */
    @TableField("cabinet_sno")
    private String cabinetSno;

    /**
     * 换电柜mac
     */
    @TableField("cabinet_mac")
    private String cabinetMac;

    /**
     * 换电柜省份
     */
    @TableField("cabinet_province")
    private String cabinetProvince;
    /**
     * 换电柜mac
     */
    @TableField("cabinet_city")
    private String cabinetCity;
    /**
     * 站点名字
     */
    @TableField("cabinet_name")
    private String cabinetName;
    /**
     * 用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 用户名称
     */
    @TableField("user_name")
    private String userName;


    /**
     * 创建时间
     */
    private Date ctime;
    /**
     * 更新时间
     */
    private Date utime;
    /**
     * 0未删除1已注销2解绑
     */
    @TableField("is_deleted")
    private Integer isDeleted;

    /** 区 */
    private String area;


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

    public String getCabinetName() {
        return cabinetName;
    }

    public void setCabinetName(String cabinetName) {
        this.cabinetName = cabinetName;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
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

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public void setCabinetCity(String cabinetCity) {
        this.cabinetCity = cabinetCity;
    }

    public void setCabinetProvince(String cabinetProvince) {
        this.cabinetProvince = cabinetProvince;
    }

    public String getCabinetProvince() {
        return cabinetProvince;
    }

    public String getCabinetCity() {
        return cabinetCity;
    }

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    @Override
    public String toString() {
        return "DmsUserBindCabinet{" +
                "id=" + id +
                ", cabinetSno='" + cabinetSno + '\'' +
                ", cabinetMac='" + cabinetMac + '\'' +
                ", cabinetProvince='" + cabinetProvince + '\'' +
                ", cabinetCity='" + cabinetCity + '\'' +
                ", cabinetName='" + cabinetName + '\'' +
                ", userId=" + userId +
                ", userName='" + userName + '\'' +
                ", ctime=" + ctime +
                ", utime=" + utime +
                ", isDeleted=" + isDeleted +
                ", area='" + area + '\'' +
                '}';
    }
}
