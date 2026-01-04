package com.gizwits.lease.util;

import com.gizwits.boot.common.MessageCodeConfig;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.utils.JsonUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.*;

/**
 * @BelongsProject: qshd_prod
 * @BelongsPackage: com.gizwits.lease.util
 * @Author: Micheal.chen
 * @CreateTime: 2018-08-29 08:46
 * @Description: 封装鸿联95-短信 的api 平台接口
 */
public class SmsUtils {

    private final static String INF_URL = "http://q.hl95.com:8061";
    private final static String username = "dgbl";
    private final static String password = "Lsdk569455";
    private final static String epid = "123790";
    private static String ENCODING = "UTF-8";

    public SmsUtils() {
    }


   public static  Logger logger = LoggerFactory.getLogger(SmsUtils.class);


    public static String sendSms(String apikey, String text, String mobile, Map<String, String> map) {
        String hl_messageCodeTemplateId = SysConfigUtils.get(CommonSystemConfig.class).getHL_MessageCodeTemplateId();
        Map<String, String> params = new HashMap();
        String value = RandomStringUtils.random(4, false, true);
        map.put("code", value);

        String key = "";
        for(Iterator iterator = map.keySet().iterator(); iterator.hasNext(); text = text.replaceAll("#" + key + "#", (String)map.get(key))) {
            key = (String)iterator.next();
        }

        params.put("message", text);
        params.put("phone", mobile);
        params.put("epid", epid);
        params.put("username", username);
        params.put("password", password);
        params.put("linkid", "");
        params.put("subcode", "");
        params.put("mid", hl_messageCodeTemplateId);

        try {
            key = sendPost(INF_URL, params);
        } catch (Exception e) {
            e.printStackTrace();
        }
        JsonObject jsonObject = JsonUtil.getJsonObject(key);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        if (!Objects.equals(code, "00")) {
            throw new SystemException(code, detail);
        } else {
            return code;
        }
    }


    /**
     *
     * @param tplValue
     * @param paramMap
     * @return
     */
    public static String getAplValue(String tplValue, Map<String, String> paramMap) {

        String value="";
        for (String key : paramMap.keySet()) {
            logger.debug("getAplValue  key :"+key+" value:"+paramMap.get(key));
            value = paramMap.get(key);
        }

        return "您的验证码是"+value+",如非本人操作，请忽略此条短信。";
//
//        try {
//            String key;
//            for(Iterator iterator = paramMap.keySet().iterator(); iterator.hasNext(); tplValue = tplValue + URLEncoder.encode("#" + key + "#", ENCODING) + "=" + URLEncoder.encode((String)paramMap.get(key), ENCODING) + "&") {
//                key = (String)iterator.next();
//
//            }
//        } catch (Exception var4) {
//            throw new SystemException(SysExceptionEnum.ILLEGAL_PARAM.getCode(), SysExceptionEnum.ILLEGAL_PARAM.getMessage());
//        }
//
//            return StringUtils.isNotBlank(tplValue) ? tplValue.substring(0, tplValue.length() - 1) : tplValue;
    }

    public static String getAplValue(String code) {
        String tplValue = ((MessageCodeConfig) SysConfigUtils.get(MessageCodeConfig.class)).getTemplateValue();

        try {
            tplValue = URLEncoder.encode("#code#", ENCODING) + "=" + URLEncoder.encode(code, ENCODING);
            return tplValue;
        } catch (Exception var3) {
            throw new SystemException(SysExceptionEnum.ILLEGAL_PARAM.getCode(), SysExceptionEnum.ILLEGAL_PARAM.getMessage());
        }
    }

    public static String tplSendSms(String apiKey, String tplId, String mobile, String tplValue, Map<String, String> map) {
        Map<String, String> params = new HashMap();
        String value = RandomStringUtils.random(4, false, true);
        map.put("code", value);
        String tpl_value = getAplValue(tplValue, map);
//        params.put("apikey", apiKey);
//        params.put("tpl_id", tplId);
//        params.put("tpl_value", tpl_value);
//        params.put("mobile", mobile);
        params.put("message", tpl_value);
        params.put("phone", mobile);
        params.put("epid", epid);
        params.put("username", username);
        params.put("password", password);
        params.put("linkid", "");
        params.put("subcode", "");
        params.put("mid", tplId);
        String result = sendPost(INF_URL, params);
        JsonObject jsonObject = JsonUtil.getJsonObject(result);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        if (!Objects.equals(code, "00")) {
            throw new SystemException(code, detail);
        } else {
            return value;
        }
    }

    public static String tplSendSms(String mobile) {
        String hl_messageCodeTemplateId = SysConfigUtils.get(CommonSystemConfig.class).getHL_MessageCodeTemplateId();
//        String tplId = ((MessageCodeConfig)SysConfigUtils.get(MessageCodeConfig.class)).getTemplateId();
        String apiKey = ((MessageCodeConfig)SysConfigUtils.get(MessageCodeConfig.class)).getApiKey();
        Map<String, String> params = new HashMap();
        String value = RandomStringUtils.random(4, false, true);
        String tpl_value = getAplValue(value);
//        params.put("apikey", apiKey);
//        params.put("tpl_id", tplId);
//        params.put("tpl_value", tpl_value);
//        params.put("mobile", mobile);
        params.put("message", tpl_value);
        params.put("phone", mobile);
        params.put("epid", epid);
        params.put("username", username);
        params.put("password", password);
        params.put("linkid", "");
        params.put("subcode", "");
        params.put("mid", hl_messageCodeTemplateId);
        String result = sendPost(INF_URL, params);
        JsonObject jsonObject = JsonUtil.getJsonObject(result);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        if (!Objects.equals(code, "00")) {
            throw new SystemException(code, detail);
        } else {
            return value;
        }
    }

    public static String sendAlarmMessage(String sno, String name, String date, String mobile, String tplId, String tplValue, String apikey) {
        Map<String, String> params = new HashMap();
        String tpl_value = getAlarmAplValue(tplValue, sno, name, date);
//        params.put("apikey", apikey);
//        params.put("tpl_id", tplId);
//        params.put("tpl_value", tpl_value);
//        params.put("mobile", mobile);
        params.put("message", tpl_value);
        params.put("phone", mobile);
        params.put("epid", epid);
        params.put("username", username);
        params.put("password", password);
        params.put("linkid", "");
        params.put("subcode", "");
        params.put("mid", tplId);
        return sendPost(INF_URL, params);
    }

    public static String sendAlarmMessage(String sno, String name, String date, String mobile) {
        Map<String, String> params = new HashMap();
        String hl_messageCodeTemplateId = SysConfigUtils.get(CommonSystemConfig.class).getHL_MessageCodeTemplateId();
        String apiKey = ((MessageCodeConfig)SysConfigUtils.get(MessageCodeConfig.class)).getApiKey();
        String tpl_value = getAlarmAplValue(sno, name, date);
//        params.put("apikey", apiKey);
//        params.put("tpl_id", tplId);
//        params.put("tpl_value", tpl_value);
//        params.put("mobile", mobile);
        params.put("message", tpl_value);
        params.put("phone", mobile);
        params.put("epid", epid);
        params.put("username", username);
        params.put("password", password);
        params.put("linkid", "");
        params.put("subcode", "");
        params.put("mid", hl_messageCodeTemplateId);
        return sendPost(INF_URL, params);
    }

    public static String getAlarmAplValue(String tplValue, String sno, String name, String date) {
        try {
            tplValue = URLEncoder.encode("#device#", ENCODING) + "=" + URLEncoder.encode(sno, ENCODING) + "&" + URLEncoder.encode("#symptom#", ENCODING) + "=" + URLEncoder.encode(name, ENCODING) + "&" + URLEncoder.encode("#time#", ENCODING) + "=" + URLEncoder.encode(date, ENCODING);
            return tplValue;
        } catch (Exception var5) {
            throw new SystemException(SysExceptionEnum.ILLEGAL_PARAM.getCode(), SysExceptionEnum.ILLEGAL_PARAM.getMessage());
        }
    }

    public static String getAlarmAplValue(String sno, String name, String date) {
        String tplValue = ((MessageCodeConfig)SysConfigUtils.get(MessageCodeConfig.class)).getAlarmTemplateValue();

        try {
            tplValue = URLEncoder.encode("#device#", ENCODING) + "=" + URLEncoder.encode(sno, ENCODING) + "&" + URLEncoder.encode("#symptom#", ENCODING) + "=" + URLEncoder.encode(name, ENCODING) + "&" + URLEncoder.encode("#time#", ENCODING) + "=" + URLEncoder.encode(date, ENCODING);
            return tplValue;
        } catch (Exception var5) {
            throw new SystemException(SysExceptionEnum.ILLEGAL_PARAM.getCode(), SysExceptionEnum.ILLEGAL_PARAM.getMessage());
        }
    }



    public static String sendPost(String infurl, Map<String, String> pmap) {



        HttpURLConnection httpConn = null;
        BufferedReader in = null;
        PrintWriter out = null;

        Gson gson = new Gson();
        Map<String ,String> map =new HashMap<>();


        try {
            URL url = new URL(infurl);
            httpConn = (HttpURLConnection) url.openConnection();
            httpConn.setRequestProperty("accept", "*/*");
            httpConn.setRequestProperty("connection", "Keep-Alive");
            httpConn.setRequestProperty("user-agent",
                    "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            httpConn.setRequestMethod("POST");
            httpConn.setDoInput(true);
            httpConn.setDoOutput(true);
            out = new PrintWriter(httpConn.getOutputStream());
            String pstr = "";
            if (pmap != null && pmap.size() > 0) {
                for (Map.Entry<String, String> entry : pmap.entrySet()) {
                    pstr += "&" + entry.getKey() + "=" + entry.getValue();
                }
                pstr = pstr.substring(1);
            }
            out.print(pstr);
            out.flush();
            if (httpConn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                StringBuffer content = new StringBuffer();
                String tempStr = "";
                in = new BufferedReader(new InputStreamReader(
                        httpConn.getInputStream()));
                while ((tempStr = in.readLine()) != null) {
                    content.append(tempStr);
                }
//                return content.toString();
                map.put("code",content.toString());
                map.put("detail",content.toString());
            } else {
//                throw new Exception("post http err!");
                map.put("code","0");
                map.put("detail","post http err!");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            httpConn.disconnect();
        }

        String  responseText = gson.toJson(map);
        return responseText;
    }


}
