package com.gizwits.lease.xls;

import com.gizwits.lease.utils.NumberUtil;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportTemplateBean;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by yuqing on 2016/10/28.
 */
public abstract class AbstractDataImport<T> extends XlsReader implements XlsReaderListener {

    private static final Logger logger = LoggerFactory.getLogger(AbstractDataImport.class);

    private static final Pattern DECIMAL_NUMBER_PATTERN = Pattern.compile("^[0-9\\.]+$");

    protected DataImportTemplateBean templateBean;

    private boolean hasReadTitle = false;

    protected FormulaEvaluator evaluator = null;

    protected String title[];

    protected Class<T> beanClass;

    private Map<String, Field> fieldMap;

    protected int totalItems;

    private static final DataFormatter df = new DataFormatter();

    private List<T> beans;

    public AbstractDataImport(String templateName, InputStream xlsFile, Class<T> type) throws IOException, InvalidFormatException {
        super(xlsFile);
        init(templateName, type);
    }

    private void init(String templateName, Class<T> type) throws IOException {
        templateBean = DataImportTemplateBean.create(templateName);
        evaluator = this.workbook.getCreationHelper().createFormulaEvaluator();
        beanClass = type;
        addListener(this);
    }

    public AbstractDataImport(String templateName, File xlsFile, Class<T> type) throws IOException, InvalidFormatException {
        super(xlsFile);
        init(templateName, type);
    }

    public AbstractDataImport(String templateName, String xlsFile, Class<T> type) throws IOException, InvalidFormatException {
        super(xlsFile);
        init(templateName, type);
    }

    public void read() {
        super.read();
    }

    @Override
    public boolean newLine(Sheet sheet, Row row, int rowIdx) {
        T bean = null;
        Object contents[] = getCellContents(row);
        if (contents == null || contents.length == 0) return true; // 空行
        if (hasReadTitle) {
            bean = createBean(beanClass);// 已经读取了标题，现在是数据
            if (beans == null) {
                beans = new LinkedList<>();
            }
            beans.add(bean);
        }
        processNewData(contents, bean, rowIdx);
        if (hasReadTitle) {
            totalItems++;
            verify(bean, rowIdx);
            if (!hasErrors(rowIdx))
                doImport(bean, rowIdx);
        }
        if (!hasReadTitle && title != null) {
            hasReadTitle = true;
        }
        return true;
    }

    private Object[] getCellContents(Row row) {
        if (row == null) return null;
        int first = row.getFirstCellNum();
        int last = row.getLastCellNum();
        Object contents[] = new Object[last];
        int filled = 0;
        for (int i = first; i < last; i++) {
            Cell cell = row.getCell(i);
            if (cell != null) {
                contents[i] = getCellValue(cell);
                if (StringUtils.isNotBlank(getContentAsString(contents[i]))) {
                    filled++;
                }
            }
        }
        if (filled == 0) return null;
        return contents;
    }

    private void processNewData(Object contents[], T bean,
                                int rowIdx) {
        Set<String> unreadTitle = null;
        if (hasReadTitle) // 需要记录未读取的标题
            unreadTitle = buildTemplateTitleList();
        for (int i = 0; i < contents.length; i++) {
            Object val = contents[i];
            if (hasReadTitle && i < title.length) { // 已经读了标题，这里表示的是数据
                String t = title[i];
                if (StringUtils.isBlank(t)) continue; // 不是标题列
                decorateBeanProperties(bean, val, t, rowIdx);
                unreadTitle.remove(title[i]);
                continue;
            } else if (val != null) {
                // 当前读取的是标题
                produceTitle(contents.length, val, i);
            }
        }
        if (unreadTitle != null && unreadTitle.size() > 0) // 检查是否存在还未有读取的标题
            processUnreadTitle(bean, unreadTitle, rowIdx);
    }

    private Set<String> buildTemplateTitleList() {
        Set<String> list = new HashSet<>(templateBean.getItems().size());
        for (DataImportTemplateItem item : templateBean.getItems()) {
            list.add(item.getCn());
        }
        return list;
    }

    private void processUnreadTitle(T bean, Set<String> unreadTitle, int rowIdx) {
        for (String title : unreadTitle) {
            decorateBeanProperties(bean, null, title, rowIdx);
        }
    }

    private void produceTitle(int cellNum, Object val, int i) {
        if (title == null)
            title = new String[cellNum];
        if (val == null)
            val = ""; // 无标题，当做空字符串
        title[i] = val.toString();
    }

    private void decorateBeanProperties(T bean, Object val, String cn, int rowIdx) {
        DataImportTemplateItem item = templateBean.getItemByCnName(cn);
        if (item == null) return;
        Field field = getBeanField(item);
        Object tmp = val;
        MutableObject secValue = null;
        if (StringUtils.isNotBlank(item.getSecEn())) {
            secValue = new MutableObject(getBeanSecField(item));
        }

        clearItemErrorInfo(item);

        if (isFormatError(item, field, val)) {
            item.setErrorType(DataImportErrorWithTemplateItem.CUSTOM_ERROR);
        }

        if (item.getErrorType() == 0) {
            val = getValue(item, field != null ? field.getType() : null, val, secValue);
            setBeanFieldValue(item, bean, val, rowIdx);
            if (secValue != null)
                setBeanSecFieldValue(item, bean, secValue.getValue(), rowIdx);
            if (item.getErrorType() == 0) { // 检查是否存在错误的值
                if (isValueTypeError(tmp, val)) { // 值类型错误
                    item.setErrorType(DataImportErrorWithTemplateItem.VALUE_TYPE_ERROR);
                } else if (isNullValueError(item, field, val)) { // 空值错误
                    item.setErrorType(DataImportErrorWithTemplateItem.NULL_VALUE_ERROR);
                } else if (isLengthValueError(item, field, val)) {
                    item.setErrorType(DataImportErrorWithTemplateItem.CUSTOM_ERROR);
                } else if (isValueError(item, field, val)) {
                    item.setErrorType(DataImportErrorWithTemplateItem.CUSTOM_ERROR);
                }
            }
        }
        if (item.getErrorType() != 0) // 存在错误
            addError(bean, new DataImportErrorWithTemplateItem(item, item.getErrorType(), item.getErrorText()), rowIdx);

        clearItemErrorInfo(item);
    }

    private boolean isFormatError(DataImportTemplateItem item, Field field, Object itemValue) {
        if (itemValue == null) return false;
        if (StringUtils.isBlank(item.getFormat())) return false;

        String text = itemValue.toString();
        String formatText = item.getFormat();

        boolean formatError = false;

        if (formatText.startsWith("%")) {
            // %.02f
        } else {
            // yyyy-M-d
            try {
                SimpleDateFormat format = new SimpleDateFormat(formatText);
                format.parse(text);
            } catch (Exception ex) {
                formatError = true;
            }
        }

        if (formatError) {
            item.setErrorText(item.getCn() + "格式不正确");
        }

        return formatError;
    }

    private boolean isLengthValueError(DataImportTemplateItem item, Field field, Object itemValue) {
        if (itemValue == null) return false;
        if (item.getMaxLength() == null && item.getMinLength() == null) return false;
        if (!(itemValue instanceof String)) return false;

        int length = ((String) itemValue).length();
        int max = Integer.MAX_VALUE;
        int min = Integer.MIN_VALUE;

        if (item.getMaxLength() != null)
            max = item.getMaxLength();
        if (item.getMinLength() != null)
            min = item.getMinLength();

        if (length > max || length < min) {
            String msg = null;
            if (max == min) {
                msg = String.format("长度必须是%d个字符，当前长度为%d", min, length);
            } else if (item.getMaxLength() == null) {
                msg = String.format("长度必须大于%d个字符（包含），当前长度为%d", min, length);
            } else if (item.getMinLength() == null) {
                msg = String.format("长度必须小于%d个字符（包含），当前长度为%d",  max, length);
            } else {
                msg = String.format("长度必须在%d至%d个字符之间（包含），当前长度为%d", min, max, length);
            }
            item.setErrorText(msg);
            return true;
        }
        return false;
    }

    private boolean isValueError(DataImportTemplateItem item, Field field, Object itemValue) {
        if (itemValue == null) return false;
        if (item.getMaxValue() == null && item.getMinValue() == null) return false;
        if (itemValue.getClass().isPrimitive() && itemValue.getClass().isAssignableFrom(boolean.class)) return false;

        double max = Double.MAX_VALUE;
        double min = Double.MIN_VALUE;
        double val = 0;

        if (item.getMaxValue() != null)
            max = item.getMaxValue();
        if (item.getMinValue() != null)
            min = item.getMinValue();

        if (itemValue.getClass().isPrimitive() && NumberUtils.isNumber(itemValue.toString())) {
            val = NumberUtils.toDouble(itemValue.toString());
        } else if (itemValue instanceof Number) {
            val = ((Number)itemValue).doubleValue();
        } else if ((itemValue instanceof String) && StringUtils.isNotBlank((String)itemValue) && NumberUtils.isNumber((String)itemValue)) {
            if (!isDecimalNumber((String)itemValue)) { // 十六进制
                item.setErrorText(String.format("%s不是一个数值", (String)itemValue));
                return true;
            } else {
                val = Double.parseDouble((String)itemValue);
            }
        } else
            return false;

        int precision = parsePrecision(itemValue.toString());
        String precisionText = createPrecisionText(precision);

        if (val > max || val < min) {
            String msg = null;
            if (max == min) {
                msg = String.format("大小必须是%s，当前值为%s", min, itemValue.toString());
            } else if (item.getMaxValue() == null) {
                msg = String.format("大小必须大于" + precisionText + "（包含），当前值为%s", min, itemValue.toString());
            } else if (item.getMinValue() == null) {
                msg = String.format("大小必须小于" + precisionText + "（包含），当前值为%s", max, itemValue.toString());
            } else {
                msg = String.format("大小必须在" + precisionText + "至" + precisionText + "之间（包含），当前值为%s", min, max, itemValue.toString());
            }
            item.setErrorText(msg);
            return true;
        }

        return false;
    }

    private String createPrecisionText(int precision) {
        if (precision == 0) return "%.0f";
        return "%.0" + precision + "f";
    }

    private int parsePrecision(String item) {
        int pos = item.indexOf(".");
        if (pos == -1) return 0;
        return item.length() - pos - 1;
    }

    private boolean isDecimalNumber(String value) {
        Matcher matcher = DECIMAL_NUMBER_PATTERN.matcher(value);
        return matcher.matches();
    }

    private void clearItemErrorInfo(DataImportTemplateItem item) {
        // 清除临时设置的错误
        item.setErrorType(0);
        item.setErrorText(null);
    }

    private void setBeanSecFieldValue(DataImportTemplateItem item, Object bean, Object val, int rowIdx) {
        if (val instanceof Field) return;
        if (item == null) return;
        if (val == null) return;
        Field field = getBeanSecField(item);
        if (field == null) return;
        setBeanFieldValueSafely(bean, val, field, rowIdx);
    }

    private void setBeanFieldValueSafely(Object bean, Object val, Field field, int rowIdx) {
        Class fieldType = field.getType();
        Class valueType = val.getClass();
        if (fieldType.isAssignableFrom(valueType)) {
            setBeanFieldValue(field, bean, val);
            return;
        }
        // 不能直接赋值
        String valText = getContentAsString(val);
        int errorType = 0;

        if (fieldType == String.class) {
            setBeanFieldValue(field, bean, val.toString());
            return;
        }
        if (fieldType.isPrimitive()) {
            // 原始类型
            if (isNumber(fieldType) && !NumberUtils.isNumber(valText)) {
                // 类型错误
                errorType = DataImportErrorWithTemplateItem.VALUE_TYPE_ERROR;
            } else if(isNumber(fieldType) && NumberUtils.isNumber(valText)) {
                // 都是数值
                long intNum = 0;
                double floatNum = 0.0;
                if (valText.indexOf(".") == -1)
                    intNum = NumberUtil.safeParseLong(valText, 0);
                else
                    floatNum = Double.parseDouble(valText);
                if (fieldType == byte.class) {
                    setBeanFieldValue(field, bean, (byte)intNum);
                } else if (fieldType == short.class) {
                    setBeanFieldValue(field, bean, (short)intNum);
                } else if (fieldType == int.class) {
                    setBeanFieldValue(field, bean, (int)intNum);
                } else if (fieldType == float.class) {
                    setBeanFieldValue(field, bean, (byte)floatNum);
                } else if (fieldType == double.class) {
                    setBeanFieldValue(field, bean, floatNum);
                } else if (fieldType == long.class) {
                    setBeanFieldValue(field, bean, intNum);
                } else if (fieldType == char.class) {
                    setBeanFieldValue(field, bean, (char)intNum);
                }
                return;
            } else {

            }
        }
        if (Number.class.isAssignableFrom(fieldType) && Number.class.isAssignableFrom(valueType)) {
            // 都是数值
            if (fieldType == Byte.class) {
                setBeanFieldValue(field, bean, ((Number)val).byteValue());
            } else if (fieldType == Short.class) {
                setBeanFieldValue(field, bean, ((Number)val).shortValue());
            } else if (fieldType == Integer.class) {
                setBeanFieldValue(field, bean, ((Number)val).intValue());
            } else if (fieldType == Float.class) {
                setBeanFieldValue(field, bean, ((Number)val).floatValue());
            } else if (fieldType == Double.class) {
                setBeanFieldValue(field, bean, ((Number)val).doubleValue());
            } else if (fieldType == Long.class) {
                setBeanFieldValue(field, bean, ((Number)val).longValue());
            } else if (fieldType == Character.class) {
                setBeanFieldValue(field, bean, new Character((char)((Number)val).intValue()));
            } else if (fieldType == BigDecimal.class) {
                setBeanFieldValue(field, bean, new BigDecimal(valText));
            }
            return;
        }
        if (valText != null && NumberUtils.isNumber(valText) && isNumber(fieldType)) {
            // 值是字符串类型，但是内容是数值，且字段是数值类型
            Object tempVal = safeParse(fieldType, valText);
            setBeanFieldValue(field, bean, tempVal);
            if (tempVal != null) return;
        }

        if (StringUtils.isNotBlank(valText) && Number.class.isAssignableFrom(fieldType) && !NumberUtils.isNumber(valText)) {
            // 类型错误
            errorType = DataImportErrorWithTemplateItem.VALUE_TYPE_ERROR;
        }

        if (errorType != 0) {
            addError((T)bean,
                    new DataImportErrorWithTemplateItem(
                            templateBean.getItemByEnName(field.getName()),
                            errorType,
                            null), rowIdx);
        }
    }

    private Object safeParse(Class fieldType, String valText) {
        try {
            return doSafeParse(fieldType, valText);
        } catch (Exception e) {
            logger.error("", e);
        }
        return null;
    }

    private Object doSafeParse(Class fieldType, String valText) {
        Object tempVal = null;
        if (fieldType == byte.class) tempVal = Byte.parseByte(valText);
        else if (fieldType == short.class) tempVal = Short.parseShort(valText);
        else if (fieldType == int.class) tempVal = Integer.parseInt(valText);
        else if (fieldType == long.class) tempVal = Long.parseLong(valText);
        else if (fieldType == float.class) tempVal = Float.parseFloat(valText);
        else if (fieldType == double.class) tempVal = Double.parseDouble(valText);
        else if (fieldType == Byte.class) tempVal = new Byte(Byte.parseByte(valText));
        else if (fieldType == Short.class) tempVal = new Short(Short.parseShort(valText));
        else if (fieldType == Integer.class) tempVal = new Integer(Integer.parseInt(valText));
        else if (fieldType == Float.class) tempVal = new Float(Float.parseFloat(valText));
        else if (fieldType == Double.class) tempVal = new Double(Double.parseDouble(valText));
        else if (fieldType == Long.class) tempVal = new Long(Long.parseLong(valText));
        else if (fieldType == BigDecimal.class) tempVal = new BigDecimal(valText);
        return tempVal;
    }

    private boolean isNumber(Class type) {
        if (Number.class.isAssignableFrom(type)) return true;
        if (type.isPrimitive() && isPrimitiveNumber(type)) return true;
        return false;
    }

    private boolean isPrimitiveNumber(Class type) {
        if (type == byte.class) return true;
        if (type == short.class) return true;
        if (type == int.class) return true;
        if (type == long.class) return true;
        if (type == float.class) return true;
        if (type == double.class) return true;
        return false;
    }


    protected String getContentAsString(Object content) {
        if (content == null) return null;
        return content.toString();
    }

    private <T> T createBean(Class<T> clazz) {
        try {
            return clazz.newInstance();
        } catch (InstantiationException e) {
            logger.error("", e);
        } catch (IllegalAccessException e) {
            logger.error("", e);
        }
        return null;
    }

    private boolean isValueTypeError(Object cellValue, Object itemValue) {
        if (itemValue != null) return false;
        if (cellValue != null && StringUtils.isNotBlank(cellValue.toString())) return true;
        return false;
    }

    private boolean isNullValueError(DataImportTemplateItem item, Field field, Object itemValue) {
        if (!item.isRequired()) return false;
        if (itemValue == null) return true;
        String text = getContentAsString(itemValue);
        if (StringUtils.isBlank(text)) return true;
        return false;
    }

    protected void setBeanFieldValue(DataImportTemplateItem item, Object bean, Object val, int rowIdx) {
        if (item == null) return;
        if (val == null) return;
        Field field = getBeanField(item);
        if (field == null) return;
        setBeanFieldValueSafely(bean, val, field, rowIdx);
    }

    protected Field getBeanField(DataImportTemplateItem item) {
        if (fieldMap == null)
            fieldMap = new HashMap<>();
        Field field = fieldMap.get(item.getEn());
        if (field == null) {
            field = FieldUtils.getField(beanClass, item.getEn(), true);
            fieldMap.put(item.getEn(), field);
        }
        return field;
    }

    protected Field getBeanSecField(DataImportTemplateItem item) {
        if (fieldMap == null)
            fieldMap = new HashMap<>();
        Field field = fieldMap.get(item.getSecEn());
        if (field == null) {
            field = FieldUtils.getField(beanClass, item.getSecEn(), true);
            fieldMap.put(item.getSecEn(), field);
        }
        return field;
    }

    protected boolean setBeanFieldValue(Field field, Object bean, Object value) {
        try {
            field.set(bean, value);
            return true;
        } catch (IllegalAccessException e) {
            logger.error("", e);
        }
        return false;
    }

    private Object getCellValue(Cell cell) {
        Object val = null;
        if (cell == null) return val;
        switch(cell.getCellType()) {
            case Cell.CELL_TYPE_STRING:
                val = cell.getStringCellValue();
                break;
            case Cell.CELL_TYPE_BLANK:
                val = "";
                break;
            case Cell.CELL_TYPE_BOOLEAN:
                val = cell.getBooleanCellValue();
                break;
            case Cell.CELL_TYPE_ERROR:
                val = cell.getErrorCellValue();
                break;
            case Cell.CELL_TYPE_FORMULA:
                int cellType = evaluator.evaluateFormulaCell(cell);
                cell.setCellType(cellType);
                val = getCellValue(cell);
                break;
            case Cell.CELL_TYPE_NUMERIC:
                val = cell.getNumericCellValue();
                break;
        }
        if (val != null) { // 检查格式化的数据
            String formattedText = df.formatCellValue(cell);
            if (!formattedText.equalsIgnoreCase(val.toString()))
                return formattedText;
        }
        return val;
    }

    protected Object parseDatetime(DataImportTemplateItem item, Class type, Object content, MutableObject secValue) {
        String text = getContentAsString(content);
        if (StringUtils.isBlank(text)) return null;
        int partLen = 6;
        int parts[] = new int[partLen]; // yyyy,mm,dd,hh,mm,ss
        int partLoc[] = new int[partLen]; // the location of yyyy,mm,dd,hh,mm,ss
        int field[] = new int[]{Calendar.YEAR, Calendar.MONTH, Calendar.DATE, Calendar.HOUR, Calendar.MINUTE, Calendar.SECOND};

        int maxLen = parseDateContent(text, parts, partLoc); // 解析

        if (maxLen == -1) return null;

        Calendar calendar = Calendar.getInstance();
        for (int i = 0; i < maxLen; i++) {
            int val = parts[partLoc[i]];
            // 月份从0开始
            if (field[i] == Calendar.MONTH)
                val--;
            calendar.set(field[i], val);
        }
        if (type == Date.class) return calendar.getTime();
        if (type == Calendar.class) return calendar;
        return null;
    }

    private int parseDateContent(String text, int parts[], int partLoc[]) {
        int maxLen = parts.length;
        StringBuilder sb = new StringBuilder();
        text = text.trim();
        int englishFormat[] = new int[]{2,0,1,3,4,5}; // mm/dd/yy hh:mm:ss
        int chineseFormat[] = new int[]{0,1,2,3,4,5}; // yyyy/dd/mm hh:mm:ss
        int format[] = chineseFormat;
        int index = 0;
        boolean onlyDate = true;
        for (int i = 0; i <= text.length(); i++) {
            char c = '-';
            if (i < text.length())
                c = text.charAt(i);
            if (isDigit(c)) {
                sb.append(c);
            } else if (isSeparator(c)) {
                if (c == '/') {
                    // 特殊的日期格式
                    format = englishFormat;
                }
                if (c == ':')
                    onlyDate = false;
                if (index >= parts.length) return -1; // 数据错误
                if (sb.length() == 0) return -1; // 遇到分隔符却没有找到内容是错误的
                parts[index] = NumberUtil.safeParseInteger(sb.toString());
                index++;
                sb.setLength(0); // 清除数据
            } else
                return -1; // 错误的内容
        }
        for (int i = 0; i < partLoc.length; i++) {
            partLoc[i] = format[i];
        }
        // 年份小于100，需要加上2000
        if (parts[partLoc[0]] < 100) {
            parts[partLoc[0]] += 2000;
        }
        if (onlyDate) return 3;
        return maxLen;
    }

    private boolean isSeparator(char c) {
        return c == '/' || c == ':' || c == '-' || c == ' ';
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public boolean isHasReadTitle() {
        return hasReadTitle;
    }

    /**
     * 获取值
     * @param item
     * @param type
     * @param content
     * @param secValue 设置以sec开头的字段的值，调用该方法的时secValue是Field对象，如果需要设置该值，请替换它，即secValue.setValue(...)
     * @return
     */
    protected abstract Object getValue(DataImportTemplateItem item, Class type, Object content, MutableObject secValue);

    /**
     * bean对象的值全部设置完毕，检查数据是否正确
     * @param bean
     * @param rowIdx
     */
    protected abstract void verify(T bean, int rowIdx);

    /**
     * 添加一个错误
     * @param bean
     * @param item 存在错误只的字段名称
     * @param rowIdx
     */
    protected abstract void addError(T bean, DataImportErrorWithTemplateItem item, int rowIdx);

    /**
     * 当前行是否存在错误
     * @param rowIdx
     * @return
     */
    protected abstract boolean hasErrors(int rowIdx);

    /**
     * 执行数据导入操作，如果hasErrors(rowIdx)没有错误才会调用该方法
     * @param bean
     * @param rowIdx
     */
    protected abstract void doImport(T bean, int rowIdx);

    /**
     * 当前字段是否存在错误
     * @param en
     * @return
     */
    protected boolean existErrors(String en) {
        return false;
    }

    /**
     * 清空当前行字段的错误
     */
    protected void clearExistErrors() {

    }

    public List<T> getBeans() {
        return beans;
    }
}
