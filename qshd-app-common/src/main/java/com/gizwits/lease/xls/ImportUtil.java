package com.gizwits.lease.xls;

import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.xls.bean.DataImportErrorItem;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public class ImportUtil {
    public static void downloadTemplate(HttpServletResponse response, String template, String name) throws IOException {
        String fn = name + ".xls";
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
        //对导出的文件名进行编码,防止出现乱码问题
        response.setHeader("Content-Disposition", "attachment;filename=" + new String(fn.getBytes("UTF-8"),"ISO-8859-1"));
        InputStream fis = null;
        try {
            fis = ImportUtil.class.getResourceAsStream("/import_template/" + template + ".xlsx");
            OutputStream outputStream = response.getOutputStream();
            byte data[] = new byte[1024];
            int len = 0;
            while ((len = fis.read(data)) > 0) {
                outputStream.write(data, 0, len);
            }
            outputStream.flush();
        } finally {
            if (fis != null) fis.close();
        }
    }

    public static void checkSuffix(String filename){
        String suffix = filename.substring(filename.lastIndexOf("."), filename.length());
        if (!suffix.equals(".xls") && !suffix.equals(".xlsx")) {
            LeaseException.throwSystemException(LeaseExceEnums.FILE_SUFFIX_ERROT);
        }
    }

    public static ResponseObject transformResult(DataImportResult dataImportResult){
        StringBuilder sb = new StringBuilder();
        for (DataImportErrorItem dataImportErrorItem : dataImportResult.getErrorItems()) {
            sb.append("第").append(dataImportErrorItem.getRowIndex()+1).append("行导入失败：");
            for (DataImportErrorWithTemplateItem dataImportErrorWithTemplateItem : dataImportErrorItem.getErrorFields()) {
                DataImportTemplateItem item = dataImportErrorWithTemplateItem.getItem();
                sb.append(item.getCn()).append(dataImportErrorWithTemplateItem.getErrorText());
            }
            sb.append("\n");
        }
	    ResponseObject responseObject = new ResponseObject();
	    responseObject.setCode("-1");
	    responseObject.setMessage(sb.toString());
	    return responseObject;
    }
}
