package com.gizwits.lease.user.dto;

/**
 * @Title: ValidateCodeDto
 * @Description:
 * @Auther:
 * @Version: 1.0
 * @create 2020/7/27 19:25
 */
public class ValidateCodeDto {

    /**
     * 电话号码
     */
    private String mobile;

    /**
     * 验证码
     */
    private String code;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return "ValidateCodeDto{" +
                "mobile='" + mobile + '\'' +
                ", code='" + code + '\'' +
                '}';
    }
}
