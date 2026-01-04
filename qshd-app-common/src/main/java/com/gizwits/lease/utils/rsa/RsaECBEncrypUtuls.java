package com.gizwits.lease.utils.rsa;

import org.apache.tomcat.util.codec.binary.Base64;

import javax.crypto.Cipher;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Copyright (C), 2018-2020, 骑士换电
 *
 * @author :   fuzball
 * @fileName : RsaECBEncrypUtuls
 * @date :     2020/4/10 16:37
 * @description : 微信支付企业付款到银行卡RSA标准加密
 * @history: <author>   <time>       <version>    <desc>
 * 作者姓名     修改时间       版本号         描述
 */
public class RsaECBEncrypUtuls {
    //base64 解码
    public static String decode(byte[] bytes) {
        return new String(org.apache.tomcat.util.codec.binary.Base64.decodeBase64(bytes));
    }

    //base64 编码
    public static String encode(byte[] bytes) {
        return new String(org.apache.tomcat.util.codec.binary.Base64.encodeBase64(bytes));
    }

    /**
     * RSA公钥加密
     *
     * @param str       加密字符串
     * @param publicKey 公钥
     * @return 密文
     * @throws Exception 加密过程中的异常信息
     */
    public static String encrypt(String str, String publicKey) throws Exception {
        //base64编码的公钥
        byte[] decoded = Base64.decodeBase64(publicKey);
        RSAPublicKey pubKey = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(decoded));
        //RSA加密
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWITHSHA-1ANDMGF1PADDING");
        cipher.init(Cipher.ENCRYPT_MODE, pubKey);
        String outStr = Base64.encodeBase64String(cipher.doFinal(str.getBytes("UTF-8")));
        return outStr;
    }

    /**
     * 编码格式 utf-8
     *
     * @param parameters
     * @param signKey
     * @return
     */
    public static String creatSign(SortedMap<String, String> parameters, String signKey) {
        StringBuffer sb = new StringBuffer();
        Set es = parameters.entrySet();
        Iterator it = es.iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry) it.next();
            String k = (String) entry.getKey();
            Object v = entry.getValue();
            if (null != v && !"".equals(v) && !"sign".equals(k) && !"key".equals(k)) {
                sb.append(k + "=" + v + "&");
            }
        }
        sb.append("key=" + signKey);
        String sign = MD5Utils.MD5Encode(sb.toString(), "UTF-8").toUpperCase();
        //System.out.println("生成签名：" + sign);
        return sign;
    }

     /**
     * 对银行卡卡号，真实姓名加密
     * @param data      要加密的数据
     * @return
     * @throws Exception
     */
    public static String getRSA(String data,String rsaPemPath) throws Exception {
        /*String publicKeyPKCS8 ="MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAupCJZOhg6KTa3dqXmqRZ" +
                "15NmDQ0M8qLTjdwCjBFD/OYMq8iMBqII3jTEjNdqunRwyO2EG7+97Hmpne2SLsCk" +
                "BE+qH3CAFTNrQAtr20LJIrqPIifEvxjcwSLKtmbVu8CZR5h1TghYyv1jAv+P8urO" +
                "a5vl+Ps6jmZlEIt+sdNN2MBqFJ9ylOKYVs4zyePt32ichU1+0tXHtYLyjWGpmQNr" +
                "HzNMyThsIHL+tLNbMguryfYZ4JolN08zKjM+9O2777qP8lvf2nkt0eotlfGsQfDQ" +
                "LMbGTw2PXgPLS8NRgyohHH89yTGBslM4zHYD8+/fET5ntP+c6D6uDMeVq1dhBnz+" +
                "lwIDAQAB";*/
        InputStream inputStream =new FileInputStream(rsaPemPath);
        String publicKeyPKCS8 = new BufferedReader(new InputStreamReader(inputStream)).lines().collect(Collectors.joining(System.lineSeparator()));
        String cipher = encrypt(data, publicKeyPKCS8);
        return cipher;
    }


    public static void main(String[] args) throws Exception {
        //需要被加密的字符串
       /* String encBankAcctName = "兴业银行"; //加密的银行账户名
        //定义自己公钥的路径
        String keyfile = "D:/data/Files/pkcs8.pem"; //
        String prikeyfile = "D:/data/Files/apiclient_key.pem";
        // 进行加密
        encBankAcctName = getRSA(encBankAcctName,keyfile);//并转为base64格式
        //测试输出
        System.out.println("encBankAcctName[加密]====\n"+encBankAcctName);*/
        /*System.out.println("开始解密");
        byte[] estrDec = decrypt(estr,privateKey,2048,11,rsa);
        System.out.println("estrDec[解密]=====\n"+Arrays.toString(estrDec));
       String decBankAcctName=String.valueOf(estr);
        System.out.println("decBankAcctName[解密]=====\n"+decBankAcctName);*/
        //sign();

        /*String card="66214837694173745";
        String message = "符泽仁";
        String messageEn = getRSA(message);
        String cardEn = getRSA(card);
        System.out.println(cardEn);
        System.out.println("-------------------");
        System.out.println(messageEn);*/

    }

    private static String sign() {

        Integer totalFee = (int) Math.round((0.01 * 100));

        String mch_id = "1528422171";
        String rsaPemPath = "D:/data/Files/pkcs8.pem";
        //商户企业付款单号
        String partner_trade_no = "7015845195354805227";
        String nonce_str = System.currentTimeMillis() + "";
        String bank_code = "1001";
        String enc_bank_no = null;
        try {
            enc_bank_no = getRSA( "66214837694173745",rsaPemPath);

            String enc_true_name = getRSA( "符泽仁",rsaPemPath);

            String desc = "可退金额:0.01.0,剩余有效天数：22";

            SortedMap<String, String> packageParams = new TreeMap<>();
            packageParams.put("mch_id", mch_id);
            packageParams.put("nonce_str", nonce_str);
            packageParams.put("partner_trade_no", partner_trade_no);
            packageParams.put("enc_bank_no", enc_bank_no);//收款方银行卡号
            packageParams.put("enc_true_name", enc_true_name);//收款方用户名
            packageParams.put("bank_code", bank_code);//收款方开户行
            packageParams.put("amount", totalFee.toString());//付款金额
            packageParams.put("desc", desc);//付款说明 企业付款到银行卡付款说明,即订单备注
            System.out.println("签名内容=" + packageParams.toString());
            String sign = creatSign(packageParams, "1528422171");
            //将要提交给API的数据对象转换成XML格式数据Post给API
            String postDataXML = "<xml>" +
                    "<amount>" + totalFee + "</amount>" +
                    "<bank_code>" + bank_code + "</bank_code>" +
                    "<desc>" + desc + "</desc>" +
                    "<enc_bank_no>" + enc_bank_no + "</enc_bank_no>" +
                    "<enc_true_name>" + enc_true_name + "</enc_true_name>" +
                    "<mch_id>" + mch_id + "</mch_id>" +
                    "<nonce_str>" + nonce_str + "</nonce_str>" +
                    "<partner_trade_no>" + partner_trade_no + "</partner_trade_no>" +
                    "<sign>" + sign + "</sign>" +
                    "</xml>";
            System.out.println("xml=>\n" + postDataXML);
            String signdata = creatSign(packageParams, mch_id);
            return signdata;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
