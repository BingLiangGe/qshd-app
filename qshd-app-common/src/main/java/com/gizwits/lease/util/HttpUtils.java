package com.gizwits.lease.util;


import org.apache.http.HttpEntity;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @BelongsProject: qshd-backend-datashow
 * @BelongsPackage: com.qshd.lease
 * @Author: Micheal.chen
 * @CreateTime: 2018-09-05 13:47
 * @Description: ${Description}
 */
public class HttpUtils {

//    public static String WEBHOOK_TOKEN = "https://oapi.dingtalk.com/robot/send?access_token=50737e0a3252ae6cf4d02ea92d1b499ce68b6f1def3a3f4174673e12b7f59196";
    public static String WEBHOOK_TOKEN_TEST = "https://oapi.dingtalk.com/robot/send?access_token=d485d33d3ffa652b33581420b56c3eabd659b6b838f343fd7c758c7f59935d78";
//    public static String WEBHOOK_TOKEN_OFFLINE_CABINET = "https://oapi.dingtalk.com/robot/send?access_token=1d7ce72ca046adb3f1c60381b3f5913c3838a8f6c4cd8938b06cf689b0a97f81";

    //电池正式推送通知群
//    public static String WEBHOOK_TOKEN_REPORT_BATTERY = "https://oapi.dingtalk.com/robot/send?access_token=a70e969137ec29427c4618a50b813bbf5f5b6f9acf8f34f3cb15c36ab2299d15";


    private static SimpleDateFormat format_ymdhms = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss

    static Logger logger = LoggerFactory.getLogger("test");

    public static String  sendPushMes(String urlStr,String requestData)throws Exception {
        HttpURLConnection httpConn = null;
        BufferedReader in = null;
        PrintWriter out = null;
        try {
            URL url = new URL(urlStr);
            httpConn = (HttpURLConnection) url.openConnection();
            httpConn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            httpConn.setRequestMethod("POST");
            httpConn.setDoInput(true);
            httpConn.setDoOutput(true);
            httpConn.setRequestMethod("POST");
            out = new PrintWriter(httpConn.getOutputStream());

            out.print(requestData);
            out.flush();
            if (httpConn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                StringBuffer content = new StringBuffer();
                String tempStr = "";
                in = new BufferedReader(new InputStreamReader(
                        httpConn.getInputStream()));
                while ((tempStr = in.readLine()) != null) {
                    content.append(tempStr);
                }
                return content.toString();
            } else {
                StringBuffer contentError = new StringBuffer();
                String tempStr = "";
                in = new BufferedReader(new InputStreamReader(
                        httpConn.getInputStream()));
                while ((tempStr = in.readLine()) != null) {
                    contentError.append(tempStr);
                }
                throw new Exception("post http err! errorCode:"+httpConn.getResponseCode()+" getResponseMessage:"+httpConn.getInputStream().toString());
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
        return null;
    }

    public static String sendPostMeituan(String urlStr,Map<String, String> paramMap)throws Exception {
        try {
            CloseableHttpClient client = null;
            CloseableHttpResponse response = null;
            try {
                // 创建一个提交数据的容器
                List<BasicNameValuePair> parames = new ArrayList<>();

                for(String key:paramMap.keySet()){
                    Object value = paramMap.get(key);
                    parames.add(new BasicNameValuePair(key, value + ""));
                }

                HttpPost httpPost = new HttpPost(urlStr);
                httpPost.setEntity(new UrlEncodedFormEntity(parames, "UTF-8"));

                client = HttpClients.createDefault();
                response = client.execute(httpPost);
                HttpEntity entity = response.getEntity();
                String result = EntityUtils.toString(entity);
                System.out.println(result);
                return result;
            } finally {
                if (response != null) {
                    response.close();
                }
                if (client != null) {
                    client.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 针对性转发请求到服务端
     * @param urlStr
     * @param requestData
     * @return
     * @throws Exception
     */
    public static String sendPost(String urlStr,String requestData)throws Exception {
        return sendPost(urlStr,requestData,null);
    }
    public static String sendPost(String urlStr,String requestData,Map<String, String> headers)throws Exception {
        HttpURLConnection httpConn = null;
        BufferedReader in = null;
        PrintWriter out = null;
        try {
            URL url = new URL(urlStr);
            httpConn = (HttpURLConnection) url.openConnection();
            httpConn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            if (headers != null && headers.size() > 0) {
                for (Map.Entry<String,String> entry: headers.entrySet()){
                    httpConn.setRequestProperty(entry.getKey(),entry.getValue());
                }
            }
            httpConn.setRequestMethod("POST");
            httpConn.setDoInput(true);// 允许输入
            httpConn.setDoOutput(true);// 允许输出
            httpConn.setUseCaches(false); // 不允许使用缓存
            out = new PrintWriter(httpConn.getOutputStream());

            out.print(requestData);
            out.flush();
            if (httpConn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                StringBuffer content = new StringBuffer();
                String tempStr = "";
                in = new BufferedReader(new InputStreamReader(
                        httpConn.getInputStream()));
                while ((tempStr = in.readLine()) != null) {
                    content.append(tempStr);
                }
                return content.toString();
            } else {
                StringBuffer contentError = new StringBuffer();
                String tempStr = "";
                in = new BufferedReader(new InputStreamReader(
                        httpConn.getInputStream()));
                while ((tempStr = in.readLine()) != null) {
                    contentError.append(tempStr);
                }
                throw new Exception("post http err! errorCode:"+httpConn.getResponseCode()+" getResponseMessage:"+httpConn.getInputStream().toString());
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
        return null;
    }


    /**
     * get请求
     * @param urlStr
     * @param paramMap
     * @param headMap
     * @return
     *//*
    public static String getParams(String urlStr,Map<String,String> paramMap,Map<String,String> headMap) {

        // 获取连接客户端工具
        CloseableHttpClient httpClient = HttpClients.createDefault();

        String entityStr = null;
        CloseableHttpResponse response = null;

        try {
            *//*
             * 由于GET请求的参数都是拼装在URL地址后方，所以我们要构建一个URL，带参数
             *//*
            URIBuilder uriBuilder = new URIBuilder(urlStr);
            *//** 第一种添加参数的形式 *//*
            *//*uriBuilder.addParameter("name", "root");
            uriBuilder.addParameter("password", "123456");*//*
            *//** 第二种添加参数的形式 *//*
            List<NameValuePair> list = new LinkedList<>();
            for(String key : paramMap.keySet()){
               String value = paramMap.get(key);
                BasicNameValuePair param = new BasicNameValuePair(key, value);
                System.out.println(key+"  "+value);
                list.add(param);
            }
            uriBuilder.setParameters(list);

            // 根据带参数的URI对象构建GET请求对象
            HttpGet httpGet = new HttpGet(uriBuilder.build());
            *//*
             * 添加请求头信息
             *//*
            // 浏览器表示
            httpGet.addHeader("User-Agent", "Mozilla/5.0 (Windows; U; Windows NT 5.1; en-US; rv:1.7.6)");
            // 传输的类型
            httpGet.addHeader("Content-Type", "application/x-www-form-urlencoded");

            //传入值
            if(headMap != null){
                for(String headKye : headMap.keySet()){
                    String value = headMap.get(headKye);
                    httpGet.addHeader(headKye,value);
                }
            }
            // 执行请求
            response = httpClient.execute(httpGet);
            // 获得响应的实体对象
            HttpEntity entity = response.getEntity();
            // 使用Apache提供的工具类进行转换成字符串
            entityStr = EntityUtils.toString(entity, "UTF-8");
        } catch (ClientProtocolException e) {
            System.err.println("Http协议出现问题");
            e.printStackTrace();
        } catch (URISyntaxException e) {
            System.err.println("URI解析异常");
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("IO异常");
            e.printStackTrace();
        } finally {
            // 释放连接
            if (null != response) {
                try {
                    response.close();
                    httpClient.close();
                } catch (IOException e) {
                    System.err.println("释放连接出错");
                    e.printStackTrace();
                }
            }
        }
        // 打印响应内容
//        System.out.println(entityStr);
        return entityStr;
    }*/

    public static void main(String[] args) {
//        Map<String,String> pmap = new HashMap<>();
//        pmap.put("product_key","7245c275e5f445d8beb4d51175828561");
//        pmap.put("dids","FLnYGZhK8kuwKLhfqhQhAg");
//        Map<String,String> hmap = new HashMap<>();
//        String st = getSecondTimestampTwo(new Date());
//        hmap.put("X-Gizwits-ProductKey","7245c275e5f445d8beb4d51175828561");
//
//        hmap.put("X-Gizwits-Timestamp",st);
//        String productSecret ="6f095be0267a477a8db155aa8b965bc4";
//        hmap.put("X-Gizwits-Signature", AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, productSecret+st));
//        hmap.put("X-Gizwits-Signature", MD5Kit.encode(productSecret+st).toLowerCase());
//        String url = "http://enterpriseapi.gizwits.com/dataapi/location/gps/dids/v1";
//        String url = "http://enterpriseapi.gizwits.com/dataapi/location/bs/dids/v1";

//        String rs = getParams(url,pmap,hmap);
//        System.out.println(rs);
//        JSONArray jsonArray = JSON.parseArray(rs.getContent().toString());




        /*String url = "http://enterpriseapi.gizwits.com/dataapi/location/gps/raw/XqwUun3vttski9Cmhn5Xxg";
        Calendar cal=Calendar.getInstance();
        cal.add(Calendar.DATE,-1);
        String st = getSecondTimestampTwo(new Date());
        Date time=cal.getTime();
        Map<String,String> pmap = new HashMap<>();
        pmap.put("start",getSecondTimestampTwo(time));
        pmap.put("end",st);
        pmap.put("skip","0");
        pmap.put("limit","1000");
        pmap.put("product_key","7245c275e5f445d8beb4d51175828561");
        Map<String,String> hmap = new HashMap<>();
        hmap.put("X-Gizwits-ProductKey","7245c275e5f445d8beb4d51175828561");
        hmap.put("X-Gizwits-Timestamp",st);
        String productSecret ="6f095be0267a477a8db155aa8b965bc4";
        hmap.put("X-Gizwits-Signature", MD5Kit.encode(productSecret+st).toLowerCase());
        String rs = getParams(url,pmap,hmap);
        JSONObject jsonObject = JSONObject.parseObject(rs);
        System.out.println(rs);
        Object strJson = jsonObject.get("data");
        JSONArray jsonArray = JSONArray.parseArray(strJson.toString());
        System.out.println(jsonArray);*/
        /*for(int i = 0 ; i<jsonArray.size();i++){
            JSONObject jsonObject1 = (JSONObject) jsonArray.get(i);
            String payload = jsonObject1.getString("payload");
            byte[] decode = Base64Utils.decode(payload.getBytes());
//            System.out.println(decode);
            Position position = GeoUtil.getPositionFromGpsStandardProtocol(decode);
            System.out.println(position.getLongitude());
            System.out.println(position.getLatitude());
        }*/

    }


    /**
     * 获取精确到秒的时间戳
     * @param date
     * @return
     */
    public static String getSecondTimestampTwo(Date date){
        if (null == date) {
            return "";
        }
        String timestamp = String.valueOf(date.getTime()/1000);
        return timestamp;
    }

}
