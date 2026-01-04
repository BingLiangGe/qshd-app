package com.gizwits.lease.util;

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
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.util.*;

/**
 * @Author: jw
 * @CreateTime: 2019-12-17 10:00
 * @Description: 云信短信-高速触发接口
 */
public class YunXinSmsUtils {
	private final static String INF_URL = "http://120.55.197.77:1210/Services/MsgSend.asmx/";
	private final static String USER_CODE = "szydcf";
	private final static String USER_PASS = "!9ZZ2GT6g@";
	private final static Charset SECURITY_CHARSET = Charset.forName("GB2312");
	private final static String ENCODING = "UTF-8";
	public static  Logger logger = LoggerFactory.getLogger(SmsUtils.class);
	
	public final static Map<String, String> ERR_MSG_MAP = new HashMap<String, String>() {
        {
            put("-1", "应用程序异常");
            put("-3", "用户名密码错误或者用户无效");
            put("-4", "短信内容和备案的模板不一样");
            put("-5", "签名不正确");
            put("-7", "余额不足");
            put("-9", "无效号码");
            put("-12", "手机号在运营商黑名单");
            put("-20", "号码错误或者黑名单");
            put("-23", "解密失败");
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
        String result = sendMsgByEncrypt(mobile, text);
        logger.info("###sendSms  短信发送结果  result = "+ JSONObject.toJSONString(result));
        
        JsonObject jsonObject = JsonUtil.getJsonObject(result);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        if (!Objects.equals(code, "0")) {
            throw new SystemException(code, detail);
        }else {
        	return code;
        }
    }
    
    public static String tplSendSms( String mobile, String tplValue, Map<String, String> map) {
        String value = RandomStringUtils.random(4, false, true);
        map.put("code", value);
        String tpl_value = getAplValue(tplValue, map);
        String result = sendMsgByEncrypt(mobile, tpl_value);
        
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
    
    public static String tplSendSms(String mobile) {
    	String value = RandomStringUtils.random(4, false, true);
        String tpl_value = getAplValue(value);
        String result = sendMsgByEncrypt(mobile, tpl_value);
        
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
    
    public static String sendAlarmMessage(String sno, String name, String date, String mobile, String tplValue) {
        String tpl_value = getAlarmAplValue(tplValue, sno, name, date);
        String result = sendMsgByEncrypt(mobile, tpl_value);
        
        JsonObject jsonObject = JsonUtil.getJsonObject(result);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        System.out.println(code+"   "+detail);
        if (!Objects.equals(code, "0")) {
            throw new SystemException(code, detail);
        }
        return result;
    }
    
    public static String sendAlarmMessage(String sno, String name, String date, String mobile) {
        String tpl_value = getAlarmAplValue(sno, name, date);
        String result = sendMsgByEncrypt(mobile, tpl_value);
        
        JsonObject jsonObject = JsonUtil.getJsonObject(result);
        String code = JsonUtil.getString(jsonObject, "code");
        String detail = JsonUtil.getString(jsonObject, "detail");
        System.out.println(code+"   "+detail);
        if (!Objects.equals(code, "0")) {
            throw new SystemException(code, detail);
        }
        return result;
    }
    
	public static String getAplValue(String tplValue, Map<String, String> paramMap) {
		String value = "";
		for (String key : paramMap.keySet()) {
			logger.debug("getAplValue  key :" + key + " value:" + paramMap.get(key));
			value = paramMap.get(key);
		}
		return "您的验证码是" + value + ",如非本人操作，请忽略此条短信。";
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

	/** 查询余额 **/
	public static String getBalance() {
		List<NameValuePair> nvps = new ArrayList<NameValuePair>();
		nvps.add(new BasicNameValuePair("userCode", USER_CODE));
		nvps.add(new BasicNameValuePair("userPass", USER_PASS));
		nvps.add(new BasicNameValuePair("Channel", "0"));
		String post = httpPost(INF_URL + "GetBalance", nvps); // post请求
		return post;
	}
	
	/** 发送短信 **/
	public static String sendMsg(String mob, String msg) {
		List<NameValuePair> nvps = new ArrayList<NameValuePair>();
		nvps.add(new BasicNameValuePair("userCode", USER_CODE));
		nvps.add(new BasicNameValuePair("userPass", USER_PASS));
		nvps.add(new BasicNameValuePair("DesNo", mob));
		nvps.add(new BasicNameValuePair("Msg", msg));
		nvps.add(new BasicNameValuePair("Channel", "0"));
		String post = httpPost(INF_URL + "SendMsg", nvps); // post请求
		return post;
	}
	
	/** 发送短信(加密) **/
	private static String sendMsgByEncrypt(String mob, String msg) {
		Gson gson = new Gson();
        Map<String ,String> map =new HashMap<>();
		logger.warn("发送手机号={}|内容={}",mob,msg);
		String encryptStr=desEncrypt("userPass="+USER_PASS+"&DesNo="+mob+"&Msg="+msg+"&Channel=0",SHA1(USER_PASS).substring(0, 8).toUpperCase());
		
		List<NameValuePair> nvps = new ArrayList<NameValuePair>();
		nvps.add(new BasicNameValuePair("userCode", USER_CODE));
		nvps.add(new BasicNameValuePair("submitInfo", encryptStr));
		String post = httpPost(INF_URL + "sendMsgByEncrypt", nvps); // post请求
		String code = getXMLValue(post);
		if(code.length()>=9) {
        	map.put("code","0");
        	map.put("detail",code);
        }else {
        	int codeInt = Integer.parseInt(code);
            if(codeInt>=0) {
            	map.put("code","0");
            	map.put("detail",code);
            }else {
            	map.put("code",code);
            	String detail = ERR_MSG_MAP.get(code);
            	if(detail==null) {
                	map.put("detail","无错误详情");
            	}else {
            		map.put("detail",detail);
            	}
            }
        }
		return gson.toJson(map);
	}

	private static String httpPost(String url, List<NameValuePair> params) {
		 CloseableHttpClient httpclient = HttpClients.createDefault();
		String result = "";
		CloseableHttpResponse response = null;
		try {
			HttpPost httpPost = new HttpPost(url);
			httpPost.setEntity(new UrlEncodedFormEntity(params, ENCODING));
			response = httpclient.execute(httpPost);
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				result = EntityUtils.toString(entity, ENCODING) + "";
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
            try {
                response.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
		return result.replace("\\", "");
	}
	
	private static String getXMLValue(String str) {
		Document doc = null;
		try {
			doc = DocumentHelper.parseText(str);
		} catch (DocumentException e) {
			e.printStackTrace();
		}
		if (doc == null) {
			return "";
		}
		Element rootElt = doc.getRootElement(); // 获取根节点
		if (rootElt == null) {
			return "";
		}
		return rootElt.getText(); // 拿到根节点的名称
	}

	private static String SHA1(String key) {
		StringBuffer sb = new StringBuffer();
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-1");
			md.update(key.getBytes(SECURITY_CHARSET));
			byte[] resultsha = md.digest();
			for (byte b : resultsha) {
				int i = b & 0xff;
				if (i < 0xf) {
					sb.append(0);
				}
				sb.append(Integer.toHexString(i));
			}
		} catch (Exception e) {
		}
		return sb.toString();
	}
	
	/**
	 * Des加密
	 * 
	 * @param srcStr  加密内容
	 * @param sKey    加密key
	 * @return
	 */
	private static String desEncrypt(String srcStr, String sKey) {
		byte[] src = srcStr.getBytes(SECURITY_CHARSET);
		byte[] buf = encrypt(src, sKey);
		return parseByte2HexStr(buf);
	}

	/**
	 * Des解密
	 *
	 * @param hexStr  解密内容
	 * @param sKey    解密key
	 * @return
	 * @throws Exception
	 */
	private static String desDecrypt(String hexStr, String sKey) throws Exception {
		byte[] src = parseHexStr2Byte(hexStr);
		byte[] buf = decrypt(src, sKey);
		return new String(buf, SECURITY_CHARSET);
	}

	private static byte[] encrypt(byte[] data, String sKey) {
		try {
			byte[] key = sKey.getBytes(SECURITY_CHARSET);
			// 初始化向量
			IvParameterSpec iv = new IvParameterSpec(sKey.getBytes(SECURITY_CHARSET));
			DESKeySpec desKey = new DESKeySpec(key);
			// 创建一个密匙工厂，然后用它把DESKeySpec转换成securekey
			SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
			SecretKey securekey = keyFactory.generateSecret(desKey);
			// Cipher对象实际完成加密操作
			Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
			// 用密匙初始化Cipher对象
			cipher.init(Cipher.ENCRYPT_MODE, securekey, iv);
			// 现在，获取数据并加密
			// 正式执行加密操作
			return cipher.doFinal(data);
		} catch (Throwable e) {
			e.printStackTrace();
		}
		return null;
	}

	private static byte[] decrypt(byte[] src, String sKey) throws Exception {
		byte[] key = sKey.getBytes(SECURITY_CHARSET);
		// 初始化向量
		IvParameterSpec iv = new IvParameterSpec(sKey.getBytes(SECURITY_CHARSET));
		// 创建一个DESKeySpec对象
		DESKeySpec desKey = new DESKeySpec(key);
		// 创建一个密匙工厂
		SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
		// 将DESKeySpec对象转换成SecretKey对象
		SecretKey securekey = keyFactory.generateSecret(desKey);
		// Cipher对象实际完成解密操作
		Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
		// 用密匙初始化Cipher对象
		cipher.init(Cipher.DECRYPT_MODE, securekey, iv);
		// 真正开始解密操作
		return cipher.doFinal(src);
	}

	/**
	 * 将二进制转换成16进制
	 *
	 * @param buf
	 * @return
	 */
	private static String parseByte2HexStr(byte buf[]) {
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < buf.length; i++) {
			String hex = Integer.toHexString(buf[i] & 0xFF);
			if (hex.length() == 1) {
				hex = '0' + hex;
			}
			sb.append(hex.toUpperCase());
		}
		return sb.toString();
	}

	/**
	 * 将16进制转换为二进制
	 *
	 * @param hexStr
	 * @return
	 */
	private static byte[] parseHexStr2Byte(String hexStr) {
		if (hexStr.length() < 1)
			return null;
		byte[] result = new byte[hexStr.length() / 2];
		for (int i = 0; i < hexStr.length() / 2; i++) {
			int high = Integer.parseInt(hexStr.substring(i * 2, i * 2 + 1), 16);
			int low = Integer.parseInt(hexStr.substring(i * 2 + 1, i * 2 + 2), 16);
			result[i] = (byte) (high * 16 + low);
		}
		return result;
	}

	public static void main(String[] args) {
//		String str = getBalance();
//		String str = SmsUtils.sendMsg("18670029793", "您的验证码是654321如非本人操作，请忽略此条短信。【骑士换电】");
//		String str = SmsUtils.sendMsgByEncrypt("18670029793", "您的验证码是123456如非本人操作，请忽略此条短信。【骑士换电】");
//		String result = getXMLValue(str);
//		System.out.println("返回值：" + result);
//		Map<String, String> params = new HashMap<>();
//		params.put("pwd","123123");
//		sendSms("您的验证码是#code#，如非本人操作，请忽略此条短信。【骑士换电】", "18670029793", params);
	}
}
