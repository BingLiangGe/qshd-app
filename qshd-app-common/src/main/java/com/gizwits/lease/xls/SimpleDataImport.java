package com.gizwits.lease.xls;

import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.xls.bean.DataImportErrorItem;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Created by yuqing on 2016/10/28.
 */
public class SimpleDataImport<T> extends AbstractDataImport<T> {

    protected List<DataImportErrorItem> errorItems;

    protected Map<Integer, DataImportErrorItem> errorItemMap;

    protected Map<String, DataImportErrorWithTemplateItem> existItemMap;

    public SimpleDataImport(String templateName, InputStream xlsFile, Class<T> type) throws IOException, InvalidFormatException {
        super(templateName, xlsFile, type);
    }

    public SimpleDataImport(String templateName, File xlsFile, Class<T> type) throws IOException, InvalidFormatException {
        super(templateName, xlsFile, type);
    }

    public SimpleDataImport(String templateName, String xlsFile, Class<T> type) throws IOException, InvalidFormatException {
        super(templateName, xlsFile, type);
    }

    /**
     * 不处理返回null
     * @param item
     * @param type
     * @param content
     * @return
     */
    @Override
    protected Object getValue(DataImportTemplateItem item, Class type, Object content, MutableObject secValue) {
        if (item == null) return null;
        if (type != null && canConvertBoolean(type, content))
            return convertBoolean(content);
        return null;
    }

    protected boolean canConvertBoolean(Class type, Object content) {
        if (!(content instanceof String)) return false;
        if (type == Boolean.class) return true;
        if (type == boolean.class) return true;
        return false;
    }

    protected boolean convertBoolean(Object content) {
        String text = content.toString();
        if (text.equals("是")) return true;
        return false;
    }

    @Override
    protected void verify(T bean, int rowIdx) {

    }

    @Override
    protected void addError(T bean, DataImportErrorWithTemplateItem item, int rowIdx) {
        initErrorItems();
        DataImportErrorItem errorItem = getItemFromMap(rowIdx);
        if (errorItem == null) {
            errorItem = new DataImportErrorItem(bean, new LinkedList<DataImportErrorWithTemplateItem>(), rowIdx);
            errorItemMap.put(rowIdx, errorItem);
            errorItems.add(errorItem);
        }
        errorItem.getErrorFields().add(item);
    }

    private DataImportErrorItem getItemFromMap(int rowIdx) {
        return errorItemMap.get(rowIdx);
    }

    private void initErrorItems() {
        if (errorItems == null)
            errorItems = new LinkedList<>();
        if (errorItemMap == null)
            errorItemMap = new HashMap<>();
        if (existItemMap == null)
            existItemMap = new HashMap<>();
    }

    @Override
    protected boolean hasErrors(int rowIdx) {
        if (errorItems == null) return false; // 错误列表都没有肯定没有错误
        if (errorItemMap == null) return false;
        if (errorItemMap.get(rowIdx) != null) return true;
        return false;
    }

    @Override
    protected void doImport(T bean, int rowIdx) {

    }

}