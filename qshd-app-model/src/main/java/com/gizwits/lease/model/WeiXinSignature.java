/**
 * God bless all goes well!
 * <p/>
 * Author   JimLao
 * E-mail   developer.lao@gmail.com
 * Created  on Apr 10, 2015 3:04:16 PM
 */
package com.gizwits.lease.model;



import java.io.Serializable;

public class WeiXinSignature implements Serializable {
    private static final long serialVersionUID = 1L;

    private String appId;      // appid
    private String nonceStr;   // 生产签名的随机串
    private String signature;  // 签名
    private long timestamp;    // 签名生成时间

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getNonceStr() {
        return nonceStr;
    }

    public void setNonceStr(String nonceStr) {
        this.nonceStr = nonceStr;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
