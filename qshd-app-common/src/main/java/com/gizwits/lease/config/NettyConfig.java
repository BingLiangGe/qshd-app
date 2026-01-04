package com.gizwits.lease.config;

import com.gizwits.boot.utils.SysConfigUtils;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Configurable;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.netty
 * @Author: Micheal.chen
 * @CreateTime: 2019-03-12 15:42
 * @Description: ${Description}
 */
@Data
@Configurable
public class NettyConfig  {

   static Logger logger = LoggerFactory.getLogger (NettyConfig.class);

    public static boolean isOpenCabinet2Encrype(){
        boolean result = false;
        String cabinet2EncryptStatus = SysConfigUtils.get(CommonSystemConfig.class).getCabinet2EncryptStatus();
        if ("true".equals (cabinet2EncryptStatus)){
            result=true;
        }
        return result;
    }

    /**
     * 1.DelimiterBasedFrameDecoder
     * 2.LineBasedFrameDecoder
     */
    public static int decoderConfig=1;

    public static final String SEPARATOR = "_$";

//    public static String remoteCtrlUrl="http://192.168.1.59:8087/app/android/remoteCtrl";
//    public static String downLoadUrl= "http://192.168.1.59:8080/app/device/cabinet/ota/download";


    public static String remoteCtrlUrl="https://cabinet.qishilidian.com/app/android/remoteCtrl";   //netty 所在服务器域名
    public static String downLoadUrl="https://prodtest.qishiyidian.com/app/device/cabinet/ota/download";    //app 模块下载域名


    //生产环境配置

    public  static boolean isLocalDebug = false;

    public static   String nettyTomcatHostAddress = null;






}
