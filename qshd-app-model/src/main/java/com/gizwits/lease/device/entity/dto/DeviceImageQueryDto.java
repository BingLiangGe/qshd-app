package com.gizwits.lease.device.entity.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gizwits.boot.annotation.Query;
import com.gizwits.boot.enums.DeleteStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


/**
 * 设备图片分页查询dto
 * Created by chwang on 2019-12-13
 */
public class DeviceImageQueryDto {

    private String sno;

    private Integer id;

    private MultipartFile file;

    /**
     * 图片名称
     */
    private String imgName;


    /**
     * 描述
     */
    private String describe;

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public String getImgName() {
        return imgName;
    }

    public void setImgName(String imgName) {
        this.imgName = imgName;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }
}
