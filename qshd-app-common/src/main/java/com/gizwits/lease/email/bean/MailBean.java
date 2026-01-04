package com.gizwits.lease.email.bean;

import com.gizwits.lease.email.auth.MailAuthenticator;
import lombok.Data;

import java.util.List;
import java.util.Vector;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: MailBean
 * Author:   fuzball
 * Date:     2019/2/20 18:29
 * Description: ${DESCRIPTION}
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@Data
public class MailBean {
    private String fromAddress; // 邮件发送者的地址
    private String[] toAddress; // 邮件接收者的地址
    private String[] toBlindCarbonCopyAddress;// 邮件密送接收者的地址
    private String[] toCarbonCopyAddress;  // 邮件抄送接收者的地址
    private String host; // SMTP主机
    private String subject; // 邮件主题
    private String username; // 发件人的用户名
    private String password; // 发件人的密码
    private String content; // 邮件正文
    Vector<String> file; // 多个附件
    private String filename; // 附件的文件名


    public void attachFile(String fileName) {
        if (file == null) {
            file = new Vector<String>();
        }
        file.addElement(fileName);
    }

    public MailBean() {
        this.host = "smtphm.qiye.163.com";
        this.username = MailAuthenticator.USERNAME;
        this.password = MailAuthenticator.PASSWORD;
        this.content = "<!DOCTYPE>" +
                "<div bgcolor='#f1fcfa'   style='border:1px solid #d9f4ee; font-size:14px; line-height:22px; color:#005aa0;padding-left:1px;padding-top:5px; padding-bottom:5px;'>"
                /* "<span style='font-weight:bold;'>本邮件由系统自动发出，请勿回复。<br/>感谢您的使用。<br/>东莞骑士换电电子科技有限公司</span>"*/
                + "<div style='width:950px;font-family:arial;'>本邮件由系统自动发出，请勿回复。<br/>感谢您的使用。<br/>深圳易电新动力有限公司</div>"
                + "</div>";
    }

}
