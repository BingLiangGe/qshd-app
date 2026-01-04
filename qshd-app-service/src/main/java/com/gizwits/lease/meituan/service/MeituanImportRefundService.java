package com.gizwits.lease.meituan.service;

import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : MeituanImportRefundService
 * @date :     2020/3/23 10:46
 * @description : 批量导入美团退款处理结果
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public interface MeituanImportRefundService {
    /**
     * 导入批量退款处理结果
     * @param file
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importMeituanRefund(File file) throws IOException, InvalidFormatException;

    /**
     * 导入批量退款处理结果
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importMeituanRefund(InputStream is) throws IOException, InvalidFormatException;
}
