package com.gizwits.lease.device.entity;

import com.baomidou.mybatisplus.activerecord.Model;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * <p>
 * 设备投放点表
 * </p>
 *
 * @author chwang
 * @since 2019-12-13
 */
@TableName("device_image")
public class DeviceImage extends Model<DeviceImage> {

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 主键,自增长
     */
    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /**
     * 图片名称
     */
    @TableField("img_name")
    private String imgName;

    /**
     * 图片url
     */
    private String url;

    /**
     * 描述
     */
    private String describe;

    /**
     * 柜子sno
     */
    private String sno;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getImgName() {
        return imgName;
    }

    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }
}
