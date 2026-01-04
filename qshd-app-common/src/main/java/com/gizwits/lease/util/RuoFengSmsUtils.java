package com.gizwits.lease.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.common.MessageCodeConfig;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.utils.JsonUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.*;

/**
 * @Author: fuzball
 * @CreateTime: 2020-3-30 16:52:47
 * @Description: 若峰伟业短信
 */
public class RuoFengSmsUtils {
	private final static String INF_URL = "http://39.107.242.113:7862/sms";
	private final static String USER_CODE = "109106";
	private final static String USER_PASS = "ysWRbA";
	private final static String USER_EXTNO="10690545042";
	private final static Charset SECURITY_CHARSET = Charset.forName("UTF-8");
	private final static String ENCODING = "UTF-8";
	public static  Logger logger = LoggerFactory.getLogger(SmsUtils.class);
	
	public final static Map<String, String> ERR_MSG_MAP = new HashMap<String, String>() {
        {
			put("0", "发送成功");
            put("1", "消息包格式错误");
            put("2", "IP未授权");
            put("3", "账号密码不正确");
            put("4", "版本号错误");
            put("5", "其它错误");
            put("6", "接入点错误");
            put("7", "账号状态异常");
			put("10", "原发号码错误");
			put("15", "账户余额不足");
			put("17", "签名无效");
            put("100", "短信运营商系统内部错误");

        }
    };
	public final static Map<String, String> ERR_STAT_MAP = new HashMap<String, String>() {
		{
			put("0", "发送成功");
			put("1", "消息包格式错误");
			put("2", "IP未授权");
			put("3", "账号密码不正确");
			put("4", "版本号错误");
			put("5", "其它错误");
			put("6", "接入点错误");
			put("7", "账号状态异常");
			put("21", "连接过多");
			put("100", "短信运营商系统内部错误");
			put("102", "单次提交的号码数过多");
			put("0001","全局黑名单号码");
			put("0023","客户黑名单号码");
			put("0024","内容未报备");
			put("0027","通道黑名单");
			put("0028","全局黑名单号段");
			put("0029","通道黑名单号段");
		}
	};
    /** 
     * 智能匹配模版接口
     * @param text
     * @param mobile
     * @param map
     * @return
     */
    public static String sendSms(String text, String mobile, Map<String, String> map) {
        String value = RandomStringUtils.random(4, false, true);
        map.put("code", value);
        Iterator<String> iterator = map.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            text = text.replaceAll("#"+key+"#",map.get(key));
        }
        String result = sendMsg(mobile, text);
		System.out.println("若峰sendSms="+result);
        JsonObject jsonObject = JsonUtil.getJsonObject(result);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        System.out.println(code+"|"+detail);
        if (!Objects.equals(code, "0")) {
            throw new SystemException(code, detail);
        }else {
        	return result;
        }
    }

    public static String tplSendSms(String mobile, String tplValue, Map<String, String> map) {
		Map<String, String> params = new HashMap();
		String value = RandomStringUtils.random(4, false, true);
		map.put("code", value);
        String tpl_value = getAplValue(value);
        String result = sendMsg(mobile, tpl_value);
        System.out.println("若峰tplSendSms="+result);
        JsonObject jsonObject = JsonUtil.getJsonObject(result);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        System.out.println(code+"   "+detail);
        if (!Objects.equals(code, "0")) {
            throw new SystemException(code, detail);
        }else {
        	return value;
        }
    }

	public static String getAplValue(String tplValue, Map<String, String> paramMap) {
		String value="";
		for (String key : paramMap.keySet()) {
			logger.debug("getAplValue  key :"+key+" value:"+paramMap.get(key));
			tplValue= tplValue.replaceAll("#" + key + "#", (String)paramMap.get(key));
		}
		return tplValue;
	}

	public static String getAplValue(String tplValue) {
    	return "您的验证码是" + tplValue + ",如非本人操作，请忽略此条短信。";
	}
	
	/** 发送短信(加密) **/
	private static String sendMsg(String mob, String msg) {
		Gson gson = new Gson();
        Map<String ,String> map =new HashMap<>();
		logger.warn("发送手机号={}|内容={}",mob,msg);
		Map<String, String> params = new HashMap();
		params.put("action", "send");
		params.put("content", msg);
		params.put("mobile", mob);
		params.put("account", USER_CODE);
		params.put("password", USER_PASS);
		params.put("extno", USER_EXTNO);
		params.put("rt", "json");

		String post =sendPost(INF_URL,params); // post请求

		return post;
	}

	private static String sendPost(String infurl, Map<String, String> pmap) {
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
				JSONObject jsonObject = JSONObject.parseObject(content.toString());
				String detail = "";
				map.put("code",jsonObject.getString("status"));
				String err = ERR_STAT_MAP.get(jsonObject.getInteger("status"));
				if(err!=null){
					detail = err;
				}
				map.put("blance",jsonObject.getString("balance"));
				map.put("list",jsonObject.getString("list"));
				JSONArray jsonArray =jsonObject.getJSONArray("list");
				if(jsonArray!=null){
					for (Object ob : jsonArray){
						JSONObject object = JSON.parseObject(ob.toString());
						err = ERR_MSG_MAP.get(object.getInteger("result"));
						if(err!=null){
							detail += err;
						}
					}
				}
				if(detail == null || detail.length()<2) {
					map.put("detail","无错误详情");
				}else {
					map.put("detail",detail);
				}
			} else {
				map.put("code","-1");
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


	public static void main(String[] args) {
		/*Map<String, String> params = new HashMap<>();
		params.put("pwd","123123");
		String thawText = "尊敬的用户，您上一次使用的KB123124314电池可能归还失败，请及时确认归还电池。" +
				"如不归还会产生高额违约金，若有疑问请联系于专员：18823749993，谢谢！";
		String str =tplSendSms("15874296334", thawText, params);
		System.out.println("返回值：" + str);*/
	}
}
