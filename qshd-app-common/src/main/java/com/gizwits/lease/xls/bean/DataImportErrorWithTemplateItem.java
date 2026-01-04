package com.gizwits.lease.xls.bean;

import org.apache.commons.lang.StringUtils;

/**
 * Created by yuqing on 2016/11/2.
 */
public class DataImportErrorWithTemplateItem {

    /** 空值错误 */
    public static final int NULL_VALUE_ERROR = 1;
    /** 值类型错误 */
    public static final int VALUE_TYPE_ERROR = 2;
    /** 重复导入 */
    public static final int DUPLICATE_ERROR = 4;
    /** 未知错误 */
    public static final int UNKNOWN_ERROR = 8;
    /** 自定义错误 */
    public static final int CUSTOM_ERROR= 0x10;

    private int errorType;

    private String errorText;

    private DataImportTemplateItem item;

    public DataImportErrorWithTemplateItem() {}

    public DataImportErrorWithTemplateItem(DataImportTemplateItem item) {
        this.item = item;
    }

    public DataImportErrorWithTemplateItem(DataImportTemplateItem item, int errorType) {
        this.item = item;
        this.errorType = errorType;
    }

    public DataImportErrorWithTemplateItem(DataImportTemplateItem item, int errorType, String errorText) {
        this.item = item;
        this.errorType = errorType;
        this.errorText = errorText;
    }

    public int getErrorType() {
        return errorType;
    }

    public void setErrorType(int errorType) {
        this.errorType = errorType;
    }

    public String getErrorText() {
        if (StringUtils.isNotBlank(errorText)) return errorText;
        switch (errorType) {
            case NULL_VALUE_ERROR:
                return "空值";
            case VALUE_TYPE_ERROR:
                return "内容错误";
            case DUPLICATE_ERROR:
                return "内容重复";
            case UNKNOWN_ERROR:
                return "未知错误";
        }
        return errorText;
    }

    public void setErrorText(String errorText) {
        this.errorText = errorText;
    }

    public DataImportTemplateItem getItem() {
        return item;
    }

    public void setItem(DataImportTemplateItem item) {
        this.item = item;
    }
}
