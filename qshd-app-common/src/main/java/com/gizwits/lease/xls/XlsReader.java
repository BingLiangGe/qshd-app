package com.gizwits.lease.xls;

import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by yuqing on 2015/12/14.
 */
public class XlsReader {

    private static final Logger LOG = LoggerFactory.getLogger(XlsReader.class);

    private List<XlsReaderListener> listeners = new LinkedList<>();

    protected Workbook workbook;

    private InputStream in;

    public void addListener(XlsReaderListener listener) {
        listeners.add(listener);
    }

    public XlsReader(String filename) throws IOException, InvalidFormatException {
        in = new FileInputStream(filename);
        buildWorkbook(in);
    }

    public XlsReader(InputStream in) throws IOException, InvalidFormatException {
        this.in = in;
        buildWorkbook(this.in);
    }

    public XlsReader(File file) throws IOException, InvalidFormatException {
        in = new FileInputStream(file);
        buildWorkbook(this.in);
    }

    /**
     * 该方法会关闭流
     */
    public void read() {
        try {
            int sheetNum = workbook.getNumberOfSheets();
            for (int i = 0; i < sheetNum; i++) {
                read(i);
            }
        } finally {
            this.close();
        }
    }

    public void read(int sheetIdx) {
        Sheet sheet = workbook.getSheetAt(sheetIdx);
        int rowNum = sheet.getPhysicalNumberOfRows();
        int first = sheet.getFirstRowNum();
        int last = sheet.getLastRowNum();
        if (last == 0 && rowNum == 0) return; // 没有数据
        for (int i = first; i <= last; i++) {
            Row row = sheet.getRow(i);
            if (row != null)
                sendToListener(sheet, row, i);
        }
    }

    private void sendToListener(Sheet sheet, Row row, int rowIndex) {
        Iterator<XlsReaderListener> iterator = listeners.iterator();
        while (iterator.hasNext()) {
            iterator.next().newLine(sheet, row, rowIndex++);
        }
    }

    public void close() {
        if (this.in != null)
            try {
                this.in.close();
            } catch (IOException e) {
                //e.printStackTrace();
                LOG.warn("close xls InputStream", e);
            }
    }

    private void buildWorkbook(InputStream in) throws IOException, InvalidFormatException {
        workbook = WorkbookFactory.create(in);
    }
}
