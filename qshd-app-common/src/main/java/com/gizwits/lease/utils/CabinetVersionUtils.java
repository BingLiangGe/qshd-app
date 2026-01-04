package com.gizwits.lease.utils;

import com.gizwits.lease.device.entity.Device;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.utils
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-09 16:44
 * @Description: ${Description}
 */
public class CabinetVersionUtils {

  static   Logger logger = LoggerFactory.getLogger (CabinetVersionUtils.class);

    public static boolean isAndroidCabinet(Device device) {
        boolean isAndroidDev = false;
        String cabinetVersion = device.getVersion();
        try {

            if (StringUtils.isNotEmpty (cabinetVersion)){
                isAndroidDev=   cabinetVersion.contains ("android");
            }
            if(device.getHwVer().equals("v2")){
                return true;
            }
        }catch (Exception exception){
            logger.error ("版本判定异常:cabinetVersion="+cabinetVersion);
        }

        return  isAndroidDev;
    }

    public static int getAndroidDevCodeVer(String androidVerisonName){
        Integer verCode=-1;
        String versionArrayStr[] =  androidVerisonName.split ("-");
        androidVerisonName = versionArrayStr[1];
        androidVerisonName= androidVerisonName.split ("_")[0];
        verCode = Integer.valueOf (androidVerisonName);
        return verCode;

    }

}
