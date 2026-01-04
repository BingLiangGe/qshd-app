package com.gizwits.lease.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.utils.*;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.utils.http.HttpClientUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Created by zhl on 2017/2/8.
 */
@Component
public class BaiDuApiUtil {

    public static final Logger logger = LoggerFactory.getLogger(BaiDuApiUtil.class);

    /** 百度获取凭证接口 url */
    private static String GetAccessTokenUrl = "https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials&client_id=APPKEY&client_secret=APPSECRET";

    /** 百度实名认证 url */
    private static final String BAI_DU_AUTHENTICATION= "https://aip.baidubce.com/rest/2.0/face/v3/person/idmatch";

    /**
     * 获取访问凭证  accessToken
     *
     */
    public static String getAccessToken() {
        String resultContent = HttpUtil.executeGet(GetAccessTokenUrl.replace("APPKEY",
                SysConfigUtils.get(CommonSystemConfig.class).getBaiDuAPPKey()).replace("APPSECRET",
                SysConfigUtils.get(CommonSystemConfig.class).getBaiDuAppSecret()));
        JSONObject jsonObject = JSON.parseObject(resultContent);
        logger.info("百度获取Access Token返回:{}",resultContent);
        if(Objects.isNull(jsonObject)){
            LeaseException.throwSystemException(LeaseExceEnums.REAL_NAME_INTERFACE_ERROR);
        }
        if(jsonObject.containsKey("error")){
            Object errorDescription = jsonObject.get("error_description");
            String ed = (String) errorDescription;
            if("unknown client id".equals(ed)){
                LeaseException.throwSystemException(LeaseExceEnums.ERROR_BAIDU_API_KEY);
            } else if ("Client authentication failed".equals(ed)){
                LeaseException.throwSystemException(LeaseExceEnums.ERROR_BAIDU_SECRET_KEY);
            }
            LeaseException.throwSystemException(LeaseExceEnums.REAL_NAME_INTERFACE_ERROR);
        }
        String accessToken = (String)jsonObject.get("access_token");
        Integer expiresIn = (Integer)jsonObject.get("expires_in");  //有效时间,没吃请求，不缓存有效时间
        return accessToken;
    }


    /**
     * 百度实名认证
     */
    public static boolean baiDuAuthentication(String cardNo,String name) {

        Map<String, String> querys = new HashMap<String, String>();
        querys.put("access_token",getAccessToken());
        querys.put("id_card_number", cardNo);
        querys.put("name", name);
        String response = HttpClientUtil.httpRequest(BAI_DU_AUTHENTICATION, null, querys, HttpClientUtil.MethodType.METHOD_POST);
        logger.info("百度实名querys={}|返回={}",querys.toString(),response);
        JSONObject jsonObject = JSON.parseObject(response);
        int icode = -1;
        if(jsonObject.containsKey("error_code")){
            icode = jsonObject.getInteger("error_code");
        }
        if(icode == -1){
            LeaseException.throwSystemException(LeaseExceEnums.BAIDU_SERVER_ERROR);
        }
        if(icode == 0){
            return true;
        }
        if(icode == 222351 || icode == 216601 || icode==216600){
            LeaseException.throwSystemException(LeaseExceEnums.ERROR_NAME_OR_ID);
        } else if(icode == 222354 || icode==222355){
            LeaseException.throwSystemException(LeaseExceEnums.USER_REAL_NAME_ERROR);
        }else if(icode == 222361|| icode==222360){
            LeaseException.throwSystemException(LeaseExceEnums.ERROR_LINK_FAILURE);
        }else if(icode == 19){
            LeaseException.throwSystemException(LeaseExceEnums.REAL_NAME_COUNT_ERROR);
        }else{
            logger.error("实名认证失败：{}",jsonObject.toJSONString());
            LeaseException.throwSystemException(LeaseExceEnums.BAIDU_ERROR_CARD_OR_NAME_ERROR);
        }
        return false;
    }




}