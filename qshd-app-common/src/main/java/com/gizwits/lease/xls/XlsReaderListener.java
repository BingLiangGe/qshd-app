package com.gizwits.lease.xls;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

/**
 * Created by yuqing on 2015/12/14.
 */
public interface XlsReaderListener {

    /**
     *
     * @param sheet
     * @param row
     * @return 返回false将不再读取
     */
    public boolean newLine(Sheet sheet, Row row, int rowIdx);

}
