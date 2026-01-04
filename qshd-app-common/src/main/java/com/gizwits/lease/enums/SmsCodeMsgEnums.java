package com.gizwits.lease.enums;

/**
 * @Author fuzball
 * @Description
 * @Date 2019/6/10 15:22
 * @Param
 * @return 短信发送返回的状态码说明
 **/
public enum SmsCodeMsgEnums {

    CODE_0("0", "提交成功"),
    CODE_00("00", "提交成功"),
    CODE_1("1", "参数不完整，请检查所带的参数名是否都正确"),
    CODE_2("2", "鉴权失败，一般是用户名密码不对"),
    CODE_3("3", "号码数量超出 50 条"),
    CODE_4("4", "发送失败"),
    CODE_5("5", "余额不足"),
    CODE_6("6", "发送内容含屏蔽词"),
    CODE_7("7", "短信内容超出 350 个字"),
    CODE_72("72", "内容被审核员屏蔽"),
    CODE_8("8", "号码列表中没有合法的手机号码或手机号为黑名单或验证码类每小时超过限制条数"),
    CODE_9("9", "夜间管理，不允许一次提交超过 20 个号码"),
    CODE_02("02", "手机号码为黑名单"),
    CODE_81("81", "手机号码错误，请检查手机号是否正确"),;

    private String code;
    private String desc;

    public static SmsCodeMsgEnums get(String code) {
        for (SmsCodeMsgEnums msgStatusEnums : values()) {
            if (msgStatusEnums.code.equals(code)) {
                return msgStatusEnums;
            }
        }
        return null;
    }

    SmsCodeMsgEnums(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return this.desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
