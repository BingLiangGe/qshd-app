package com.gizwits.lease.common.aliyun;

import com.aliyuncs.dyvmsapi.model.v20170525.SingleCallByTtsResponse;

/**
 *
 * 阿里云 语音服务 响应数据包装类
 *
 *
 * @title: AliyunPhoneCallNoticeResponse
 * @author 胡剑波（Bruce）
 * @date 2020/5/89:33
 */
public class AliyunPhoneCallNoticeResponse extends SingleCallByTtsResponse {

    /** 主叫号码 */
    private String calledShowNumber;

    /** 被叫号码 */
    private String calledNumber;

    /** 文本模板Code */
    private String ttsCode;

    /** 可选：模板中变量的JSON串 */
    private String ttsParam;

    /** 可选：音量（0-200） */
    private Integer volume;

    /** 可选：播放次数（最多3次） */
    private Integer playTimes;

    /** 可选：回执消息ID */
    private String outId;

    public String getCalledShowNumber() {
        return calledShowNumber;
    }

    public void setCalledShowNumber(String calledShowNumber) {
        this.calledShowNumber = calledShowNumber;
    }

    public String getCalledNumber() {
        return calledNumber;
    }

    public void setCalledNumber(String calledNumber) {
        this.calledNumber = calledNumber;
    }

    public String getTtsCode() {
        return ttsCode;
    }

    public void setTtsCode(String ttsCode) {
        this.ttsCode = ttsCode;
    }

    public String getTtsParam() {
        return ttsParam;
    }

    public void setTtsParam(String ttsParam) {
        this.ttsParam = ttsParam;
    }

    public Integer getVolume() {
        return volume;
    }

    public void setVolume(Integer volume) {
        this.volume = volume;
    }

    public Integer getPlayTimes() {
        return playTimes;
    }

    public void setPlayTimes(Integer playTimes) {
        this.playTimes = playTimes;
    }

    public String getOutId() {
        return outId;
    }

    public void setOutId(String outId) {
        this.outId = outId;
    }
}
