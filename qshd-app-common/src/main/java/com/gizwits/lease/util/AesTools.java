package com.gizwits.lease.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

/**
 * @describe:    aes加密
 * @Author: zhousy
 * @Date: 2020-03-27
 **/
public class AesTools {

    private static  byte[] AES_KEY = new byte[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15};

    /**
     * 获取AES加密秘钥
     */
    public static byte[] getAESKey(String password) throws Exception {

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(128, new SecureRandom(password.getBytes()));
        SecretKey secretKey = keyGenerator.generateKey();
        byte[] aesKey = secretKey.getEncoded();

        return aesKey;
    }

//    static {
//        try {
//            AES_KEY = getAESKey("123456");
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

//    public static void main(String[] args) {
//        try {
//            byte[] aesKey = getAESKey("12323");
//
//            byte[] encrypt = encrypt("1233".getBytes(), aesKey);
//            String s = bytes2Hex(encrypt);
//            System.out.println(s);
//
//
//            byte[] encrypt1 = decrypt(hexStringToBytes(s), aesKey);
//            String s2 = new String(encrypt1, "UTF-8");
//            System.out.println(s2);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    /***
     * 加密   返回字符串
     * @param str
     * @return
     */
    public static String encrypt(String str){
        try {
            byte[] encrypt = encrypt(str.getBytes(), AES_KEY);
            String s2 = bytes2Hex(encrypt);
            return s2;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;

    }

    /***
     * 解密   返回字符串
     * @param str
     * @return
     */
    public static String decrypt(String str){
        try {
            byte[] encrypt = decrypt(hexStringToBytes(str), AES_KEY);
            String s2 = new String(encrypt, "UTF-8");
            return s2;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;

    }

    public static void main(String[] args) {
        System.out.println(decrypt("5660E558CE69D395CA6E8FA8213D6911"));
    }

    /**
     * 加密数据
     */
    public static byte[] encrypt(byte[] source, byte[] aesKey) throws Exception {

        SecretKeySpec secretKeySpec = new SecretKeySpec(aesKey, "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        byte[] secretData = cipher.doFinal(source);

        return secretData;
    }

    /**
     * 解密数据
     */
    public static byte[] decrypt(byte[] secretData, byte[] aesKey) throws Exception {

        SecretKeySpec secretKeySpec = new SecretKeySpec(aesKey, "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        byte[] source = cipher.doFinal(secretData);

        return source;
    }

    /**
     * 字节数组转换为16进制数
     */
    public static String bytes2Hex(byte[] buffer) {

        String result = "";
        String tmp = null;

        if (buffer == null) {
            return result;
        }

        for (int i = 0; i < buffer.length; i++) {
            tmp = (Integer.toHexString(buffer[i] & 0xFF));
            if (tmp.length() == 1) {
                result += "0";
            }
            result += tmp;
        }

        return result.toUpperCase();
    }

    /**
     * 16进制数转换为字节数组
     */
    public static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.trim().equals("")) {
            return new byte[0];
        }

        hexString = hexString.toUpperCase();
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]));
        }
        return d;
    }

    private static byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }


}
