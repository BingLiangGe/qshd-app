package com.gizwits.lease.device.service;

import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public interface DeviceImportService {

    /**
     * 导入电池柜（充电站）
     * @param file
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importCabinet(File file) throws IOException, InvalidFormatException;

    /**
     * 导入电池柜（充电站）
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importCabinet(InputStream is) throws IOException, InvalidFormatException;

    /**
     * 导入电池
     * @param file
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importBattery(File file) throws IOException, InvalidFormatException;

    /**
     * 导入电池
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importBattery(InputStream is) throws IOException, InvalidFormatException;
}
