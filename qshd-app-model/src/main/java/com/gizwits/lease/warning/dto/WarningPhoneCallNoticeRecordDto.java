package com.gizwits.lease.warning.dto;

import java.util.Date;

/**
 * 预警电话通知记录
 * 
 * @Author 胡剑波（Bruce）
 * @Date  2020/5/7 19:31
 * @Param 
 * @return 
 **/
public class WarningPhoneCallNoticeRecordDto {

    private Integer id;

    /** 预警信息记录表ID（warning_early_info.id） */
    private Integer warningInfoId;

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





    /** 阿里云返回的请求ID */
    private String requestId;

    /** 调用的回执ID */
    private String callId;

    /** 状态码-返回OK代表请求成功,其它错误 */
    private String code;

    /** 状态码的描述 */
    private String message;

    private Date ctime;

    private Date utime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getWarningInfoId() {
        return warningInfoId;
    }

    public void setWarningInfoId(Integer warningInfoId) {
        this.warningInfoId = warningInfoId;
    }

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

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getCallId() {
        return callId;
    }

    public void setCallId(String callId) {
        this.callId = callId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getCtime() {
        return ctime;
    }

    public void setCtime(Date ctime) {
        this.ctime = ctime;
    }

    public Date getUtime() {
        return utime;
    }

    public void setUtime(Date utime) {
        this.utime = utime;
    }
}