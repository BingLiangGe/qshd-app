package com.gizwits.lease.warning.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

import java.util.Date;

/**
 * 预警电话通知记录
 * 
 * @Author 胡剑波（Bruce）
 * @Date  2020/5/7 19:31
 * @Param 
 * @return 
 **/
@TableName("warning_phone_call_notice_record")
public class WarningPhoneCallNoticeRecord {

    @TableId(value="id", type= IdType.AUTO)
    private Integer id;

    /** 预警信息记录表ID（warning_early_info.id） */
    @TableField("warning_info_id")
    private Integer warningInfoId;

    /** 主叫号码 */
    @TableField("called_show_number")
    private String calledShowNumber;

    /** 被叫号码 */
    @TableField("called_number")
    private String calledNumber;

    /** 文本模板Code */
    @TableField("tts_code")
    private String ttsCode;

    /** 可选：模板中变量的JSON串 */
    @TableField("tts_param")
    private String ttsParam;

    /** 可选：音量（0-200） */
    @TableField("volume")
    private Integer volume;

    /** 可选：播放次数（最多3次） */
    @TableField("play_times")
    private Integer playTimes;

    /** 可选：回执消息ID */
    @TableField("out_id")
    private String outId;




    /** 阿里云返回的请求ID */
    @TableField("request_id")
    private String requestId;

    /** 调用的回执ID */
    @TableField("call_id")
    private String callId;

    /** 状态码-返回OK代表请求成功,其它错误 */
    @TableField("code")
    private String code;

    /** 状态码的描述 */
    @TableField("message")
    private String message;

    @TableField("ctime")
    private Date ctime;

    @TableField("utime")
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
        this.calledShowNumber = calledShowNumber == null ? null : calledShowNumber.trim();
    }

    public String getCalledNumber() {
        return calledNumber;
    }

    public void setCalledNumber(String calledNumber) {
        this.calledNumber = calledNumber == null ? null : calledNumber.trim();
    }

    public String getTtsCode() {
        return ttsCode;
    }

    public void setTtsCode(String ttsCode) {
        this.ttsCode = ttsCode == null ? null : ttsCode.trim();
    }

    public String getTtsParam() {
        return ttsParam;
    }

    public void setTtsParam(String ttsParam) {
        this.ttsParam = ttsParam == null ? null : ttsParam.trim();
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
        this.outId = outId == null ? null : outId.trim();
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId == null ? null : requestId.trim();
    }

    public String getCallId() {
        return callId;
    }

    public void setCallId(String callId) {
        this.callId = callId == null ? null : callId.trim();
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code == null ? null : code.trim();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message == null ? null : message.trim();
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