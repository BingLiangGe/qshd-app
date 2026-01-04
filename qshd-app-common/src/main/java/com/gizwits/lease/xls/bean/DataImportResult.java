package com.gizwits.lease.xls.bean;

import java.util.List;

/**
 * Created by yuqing on 2016/10/31.
 */
public class DataImportResult {

    private List<DataImportErrorItem> errorItems;

    private int totalItems;

    private int success;

    private int fail;

    private List<Object> beans;

    public DataImportResult(int totalItems, List<DataImportErrorItem> errorItems) {
        this.totalItems = totalItems;
        this.errorItems = errorItems;
        fail = this.errorItems != null ? this.errorItems.size() : 0;
        success = totalItems - fail;
    }

    public List<DataImportErrorItem> getErrorItems() {
        return errorItems;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getSuccess() {
        return success;
    }

    public void setSuccess(int success) {
        this.success = success;
    }

    public int getFail() {
        return fail;
    }

    public void setFail(int fail) {
        this.fail = fail;
    }

    public List<Object> getBeans() {
        return beans;
    }

    public void setBeans(List<Object> beans) {
        this.beans = beans;
    }
}
