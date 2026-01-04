package com.gizwits.lease.dustomfieldsoptions.dto;
import java.io.Serializable;

/**
 * @Title: CustomFieldsOptionsDto
 * @Description: 自定义选项字段Dto
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/14 15:03
 */
public class CustomFieldsOptionsDto implements Serializable {
    /**
     * 主键ID
     */
    private  Integer id;

    /**
     * Udesk自定义字段id
     */
    private  Integer customFileId;

    /**
     * 字段显示名称
     */
    private  String fieldLabel;

    /**
     * 字段标识名
     */
    private  String fieldName;

    /**
     * 选项文字描述
     */
    private String title;

    /**
     * 选项值
     */
    private String value;

    /**
     * 是否删除
     */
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

}
