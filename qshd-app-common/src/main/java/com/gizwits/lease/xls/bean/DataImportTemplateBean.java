package com.gizwits.lease.xls.bean;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang.StringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by yuqing on 2016/10/28.
 */
public class DataImportTemplateBean {

    public static final String DEFAULT_CHARSET = "utf-8";

    private List<DataImportTemplateItem> items = null;

    private Map<String, DataImportTemplateItem> enItemMap = null;

    private Map<String, DataImportTemplateItem> cnItemMap = null;

    private boolean hasEnItemMap;

    private boolean hasCnItemMap;

    private Object createEnItemMapLocker = new Object();

    private Object createCnItemMapLocker = new Object();

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static DataImportTemplateBean create(String templateName) throws IOException {
        String content = getTemplateContent(templateName);
        if (StringUtils.isBlank(content))
            throw new IllegalArgumentException(templateName + " has not contains any content.");
        List<DataImportTemplateItem> items = Arrays.asList(objectMapper.readValue(content, DataImportTemplateItem[].class));
        if (items == null)
            throw new IllegalArgumentException(templateName + "'s content can't be read as specific bean");
        DataImportTemplateBean bean = new DataImportTemplateBean();
        bean.items = items;
        return bean;
    }

    private static String getTemplateContent(String templateName) throws IOException {
        String fileName = "/import_template/" + templateName + ".json";
        InputStream is = null;
        InputStreamReader reader = null;
        BufferedReader bufReader = null;
        StringBuilder sb = new StringBuilder();
        try {
            is = DataImportTemplateBean.class.getResourceAsStream(fileName);
            reader = new InputStreamReader(is, DEFAULT_CHARSET);
            bufReader = new BufferedReader(reader);
            String line = null;
            do {
                line = bufReader.readLine();
                sb.append(line);
            } while (line != null);
        } finally {
            if (is != null) {
                is.close();
            }
            if (reader != null)
                reader.close();
            if (bufReader != null)
                bufReader.close();
        }
        return sb.toString();
    }

    public List<DataImportTemplateItem> getItems() {
        return items;
    }

    public DataImportTemplateItem getItemByCnName(String cn) {
        createCnItemMap();
        return cnItemMap.get(cn);
    }

    private void createCnItemMap() {
        if (hasCnItemMap) return;
        synchronized (createCnItemMapLocker) {
            if (hasCnItemMap) return;
            cnItemMap = new HashMap<>();
            initDataImportTemplateItemMap(cnItemMap, false);
            hasCnItemMap = true;
        }
    }

    public DataImportTemplateItem getItemByEnName(String en) {
        createEnItemMap();
        return enItemMap.get(en);
    }

    private void createEnItemMap() {
        if (hasEnItemMap) return;
        synchronized (createEnItemMapLocker) {
            if (hasEnItemMap) return;
            enItemMap = new HashMap<>();
            initDataImportTemplateItemMap(enItemMap, true);
            hasEnItemMap = true;
        }
    }

    private void initDataImportTemplateItemMap(Map<String, DataImportTemplateItem> itemMap, boolean en) {
        for (DataImportTemplateItem item : items) {
            if (en) {
                itemMap.put(item.getEn(), item);
            } else
                itemMap.put(item.getCn(), item);
        }
    }

}
