package com.gizwits.lease.dustomfieldsoptions.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.io.Serializable;

/**
 * @Title: CustomFieldsOptions
 * @Description: 自定义字段选项值
 * @Auther:
 * @Version: 1.0
 * @create 2020/7/14 10:22
 */
@TableName("udesk_custom_fields_options")
public class CustomFieldsOptions implements Serializable {

    /**
     * 主键ID
     */
    @TableId(value="id", type= IdType.AUTO)
    private  Integer id;

    /**
     * Udesk自定义字段id
     */
    @TableField(value = "custom_file_id")
    private  Integer customFileId;

    /**
     * 字段显示名称
     */
    @TableField(value = "field_label")
    private  String fieldLabel;

    /**
     * 字段标识名
     */
    @TableField(value = "field_name")
    private  String fieldName;

    /**
     * 选项文字描述
     */
    @TableField(value = "title")
    private String title;

    /**
     * 选项值
     */
    @TableField(value = "value")
    private String value;

    /**
     * 是否删除
     */
    @TableField(value = "is_deleted")
    private Integer isDeleted;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCustomFileId() {
        return customFileId;
    }

    public void setCustomFileId(Integer customFileId) {
        this.customFileId = customFileId;
    }

    public String getFieldLabel() {
        return fieldLabel;
    }

    public void setFieldLabel(String fieldLabel) {
        this.fieldLabel = fieldLabel;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "CustomFieldsOptions{" +
                "id=" + id +
                ", customFileId=" + customFileId +
                ", fieldLabel='" + fieldLabel + '\'' +
                ", fieldName='" + fieldName + '\'' +
                ", title='" + title + '\'' +
                ", value='" + value + '\'' +
                ", isDeleted=" + isDeleted +
                '}';
    }
}
