package com.gizwits.lease.xls.bean;

import java.util.List;

/**
 * Created by yuqing on 2016/10/31.
 */
public class DataImportErrorItem {

    private Object bean;

    private List<DataImportErrorWithTemplateItem> errorFields;

    private int rowIndex;

    public DataImportErrorItem(Object bean,
                            List<DataImportErrorWithTemplateItem> items,
                            int rowIndex) {
        this.bean = bean;
        this.errorFields = items;
        this.rowIndex = rowIndex;
    }

    public Object getBean() {
        return bean;
    }

    public List<DataImportErrorWithTemplateItem> getErrorFields() {
        return errorFields;
    }

    public int getRowIndex() {
        return rowIndex;
    }

}
