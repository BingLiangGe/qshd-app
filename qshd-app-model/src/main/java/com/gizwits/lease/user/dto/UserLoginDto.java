package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * @author geliangbin
 * @Classname UserLoginDto
 * @Description BD运营小程序用户短信验证码登录接口
 * @Date 2020/7/27 17:10
 * @Created by gelaingbin
 */

public class UserLoginDto implements Serializable{
    @NotBlank(message ="请输入手机号码!")
    private String mobile ;
    @NotBlank(message ="请输入密码!")
    @Pattern(regexp = "^[0-9a-zA-Z\\-_%`~!@#\\u0024\\u005E&\\u002A\\u0028\\u0029\\u002B=]+$", message = "参数格式错误")
    @Length(min = 6, max = 18)
    private String password ;

    private String openid; //最好不要前端传openid到后台，不安全！后面修改掉
    /** 登录的code，后端取openid */
    private String code;

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getMobile() {return mobile;}

    public void setMobile(String mobile) {this.mobile = mobile;}

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
