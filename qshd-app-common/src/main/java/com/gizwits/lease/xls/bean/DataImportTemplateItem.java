package com.gizwits.lease.xls.bean;

/**
 * Created by yuqing on 2016/10/28.
 */
public class DataImportTemplateItem {

    private String en;

    private String cn;

    private String secEn;

    private boolean required;

    private Integer maxLength;

    private Integer minLength;

    private Double maxValue;

    private Double minValue;

    /**
     * @see DataImportErrorWithTemplateItem#errorType
     */
    private int errorType;

    /**
     * @see DataImportErrorWithTemplateItem#errorText
     */
    private String errorText;

    private String format;

    public String getEn() {
        return en;
    }

    public void setEn(String en) {
        this.en = en;
    }

    public String getCn() {
        return cn;
    }

    public void setCn(String cn) {
        this.cn = cn;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public String getSecEn() {
        return secEn;
    }

    public void setSecEn(String secEn) {
        this.secEn = secEn;
    }

    public int getErrorType() {
        return errorType;
    }

    public void setErrorType(int errorType) {
        this.errorType = errorType;
    }

    public String getErrorText() {
        return errorText;
    }

    public void setErrorText(String errorText) {
        this.errorText = errorText;
    }

    public Integer getMaxLength() {
        return maxLength;
    }

    public void setMaxLength(Integer maxLength) {
        this.maxLength = maxLength;
    }

    public Integer getMinLength() {
        return minLength;
    }

    public void setMinLength(Integer minLength) {
        this.minLength = minLength;
    }

    public Double getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(Double maxValue) {
        this.maxValue = maxValue;
    }

    public Double getMinValue() {
        return minValue;
    }

    public void setMinValue(Double minValue) {
        this.minValue = minValue;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
}
