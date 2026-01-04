package com.gizwits.boot.dingtalk.utils;

import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.DingTalkSignatureUtil;
import com.dingtalk.api.request.OapiRobotSendRequest;
import com.dingtalk.api.response.OapiRobotSendResponse;
import com.taobao.api.ApiException;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: SendDingTalkMsgService
 * Author:   fuzball
 * Date:     2019/12/10 13:40
 * Description: 发送给钉钉的服务
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 * jw        2019/12/16 16:21
 */
public class SendDingTalkMsgService {
    /**
     * 时间：2019-12-10 13:46:35  新版规则  机器人所发送的消息，必须加签，才能发送成功。
     */
    private static final String PUSH_URL = "https://oapi.dingtalk.com/robot/send?access_token=ef5c7d857a34e2375ef5874a4202c3cae45f8f0e24f42adc8b35a5e53a67a869";

    //开发测试环境
    private static final String PUSH_TEST_URL = "https://oapi.dingtalk.com/robot/send?access_token=b3697aca2ad19dce135c32fee4cbba19be2b1e0e63c3d3b863d490e54d3205d0";

	//加签密码----正式环境
    private static final String SIGN="SECd7915e9756ee023afbe78c63ebf6f32ffdf0b383d8ffaf04f5389805aac1c434";
	//加签密码----测试环境
    private static final String SIGN_TEST ="SECe16d8bafeecc7d1532ac1cf308ee09893e096c1904c742a71c35eea6139aee8c";

    public static  void sendSysExceptionToDingTalk(String content,String pushType){
		String pushurl = PUSH_TEST_URL;
		String pushSign = SIGN_TEST;
		if (pushType.equals("prod")) {
			pushurl = PUSH_URL;
			pushSign =SIGN;
		}

    	//签名，加签
    	Long timestamp = System.currentTimeMillis();
    	String stringToSign = DingTalkSignatureUtil.getCanonicalStringForIsv(timestamp, pushSign);
    	String sign = "";
    	try {
    		//注意：computeSignature方法的参数顺序是反的。
			sign = URLEncoder.encode(DingTalkSignatureUtil.computeSignature(pushSign, stringToSign),"UTF-8");
		} catch (UnsupportedEncodingException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

    	//发送
    	DingTalkClient client = new DefaultDingTalkClient(pushurl+"&timestamp="+timestamp+"&sign="+sign);
    	OapiRobotSendRequest request = new OapiRobotSendRequest();
    	request.setMsgtype("text");
    	OapiRobotSendRequest.Text text = new OapiRobotSendRequest.Text();
    	text.setContent(content);
    	request.setText(text);
    	OapiRobotSendRequest.At at = new OapiRobotSendRequest.At();
    	at.setIsAtAll("true");
//    	at.setAtMobiles(Arrays.asList("132xxxxxxxx"));
    	request.setAt(at);
    	try {
			OapiRobotSendResponse response = client.execute(request);
			System.out.println(response.getErrmsg());
		} catch (ApiException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    
//    public static void main(String[] args) {
//    	String environmentDesc="";
//        environmentDesc="【生产环境】=====>"+"\n"
//                +"模块:小程序后台"+"\n"
//                +"时间:2019-12-16 16:17:36"+"\n"
//                +"url:/test/test"+"\n"
//                +"method:POST"+"\n"
//                +"query:"+"\n"
//                +"body:"
//                ;
//		sendSysExceptionToDingTalk(environmentDesc,"test");
//	}
    
}
