package com.gizwits.lease.email.auth;

import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;

import javax.mail.Authenticator;
import javax.mail.PasswordAuthentication;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: MailAuthenticator
 * Author:   fuzball
 * Date:     2019/2/20 13:52
 * Description:  发件人账号密码
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class MailAuthenticator extends Authenticator {
    public static String USERNAME = SysConfigUtils.get(CommonSystemConfig.class).getAuthEmailUserAddres();
    public static String PASSWORD = SysConfigUtils.get(CommonSystemConfig.class).getAuthEmailUserPassword();

    public MailAuthenticator() {
    }

    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(USERNAME, PASSWORD);
    }

}
