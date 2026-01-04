package com.gizwits.lease.email;


import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.sun.mail.util.MailSSLSocketFactory;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.*;
import java.io.File;
import java.util.*;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: MailOperation
 * Author:   fuzball
 * Date:     2019/2/20 13:48
 * Description: 邮件发送操作类
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
public class MailOperation {
    protected static Logger log = LoggerFactory.getLogger(MailOperation.class);
    private String fromAddress; // 邮件发送者的地址
    private String[] toAddress; // 邮件接收者的地址
    private String[] toBlindCarbonCopyAddress;// 邮件密送接收者的地址
    private String[] toCarbonCopyAddress;  // 邮件抄送接收者的地址
    private String host; // SMTP主机
    private String subject; // 邮件主题
    private String content; // 邮件正文
    Vector<String> file; // 多个附件
    private String fileName; // 附件的文件名
    // 发送邮件的服务器的端口
    private String mailServerPort = "465";
    final String SSL_FACTORY = "javax.net.ssl.SSLSocketFactory";
    /**
     * 发送邮件
     *
     * @param mb
     * @return success 发送成功 failure 发送失败
     * @throws Exception
     */
    public String sendMail(MailBean mb) throws Exception {
        System.setProperty("mail.mime.splitlongparameters", "false");
        host = mb.getHost();
        fromAddress = toChinese("骑士换电系统推送") + "<" + mb.getFromAddress() + ">";//发件人
        toAddress = mb.getToAddress();//收件人
        toCarbonCopyAddress = mb.getToCarbonCopyAddress();//抄送人
        toBlindCarbonCopyAddress = mb.getToBlindCarbonCopyAddress();//密送人
        subject = mb.getSubject();
        content = mb.getContent();
        file = mb.getFile();
        if (toAddress != null) {
            MailSSLSocketFactory sf = new MailSSLSocketFactory();
            sf.setTrustAllHosts(true);
            Properties props = System.getProperties();
            props.put("mail.smtp.host", host);
            props.put("mail.smtp.starttls.enable", "true");// 使用 STARTTLS安全连接  SSL 默认是465  非SSL 是25
            props.put("mail.smtp.socketFactory.class", SSL_FACTORY);
            props.put("mail.smtp.socketFactory.port", mailServerPort);
            props.put("mail.smtp.port", mailServerPort); //163使用25或465端口
            props.put("mail.smtp.auth", "true");
            MailAuthenticator auth = new MailAuthenticator();
            MailAuthenticator.USERNAME = mb.getUsername();
            MailAuthenticator.PASSWORD = mb.getPassword();
            Session session = Session.getInstance(props, auth);
            session.setDebug(false);
            try {
                MimeMessage message = new MimeMessage(session);
                MimeMessageHelper helper = new MimeMessageHelper(message, true);

                //设置发件人
                message.setFrom(new InternetAddress(fromAddress));
                log.warn("设置发件人：{}", JSONObject.toJSONString(fromAddress));
                //批量添加多个收件人
                if (toAddress != null && toAddress.length != 0) {
                    InternetAddress[] to = new InternetAddress[toAddress.length];
                    // 设置邮件消息的发送者
                    for (int i = 0; i < toAddress.length; i++) {
                        to[i] = new InternetAddress(toAddress[i].trim());
                    }
                    log.warn("设置邮件消息的发送者：{}", JSONObject.toJSONString(to));
                    message.setRecipients(Message.RecipientType.TO, to);
                }
                log.warn("设置抄送人：{}", JSONObject.toJSONString(toCarbonCopyAddress));
                // 设置邮件抄送者地址
                if (toCarbonCopyAddress != null && toCarbonCopyAddress.length != 0) {
                    InternetAddress[] toCC = new InternetAddress[toCarbonCopyAddress.length];
                    // 设置邮件抄送者地址
                    for (int i = 0; i < toCarbonCopyAddress.length; i++) {
                        toCC[i] = new InternetAddress(toCarbonCopyAddress[i].trim());
                    }
                    log.warn("设置邮件抄送者地址：{}", JSONObject.toJSONString(toCC));
                    message.addRecipients(Message.RecipientType.CC, toCC);
                }
                log.warn("设置mi送人：{}", JSONObject.toJSONString(toBlindCarbonCopyAddress));
                // 设置邮件密送者地址
                if (toBlindCarbonCopyAddress != null && toBlindCarbonCopyAddress.length != 0) {
                    InternetAddress[] toBCC = new InternetAddress[toBlindCarbonCopyAddress.length];
                    for (int i = 0; i < toBlindCarbonCopyAddress.length; i++) {
                        toBCC[i] = new InternetAddress(toBlindCarbonCopyAddress[i].trim());
                    }
                    log.warn("设置邮件密送者地址：{}", JSONObject.toJSONString(toBCC));
                    message.addRecipients(Message.RecipientType.BCC, toBCC);
                }

                // 设置邮件主题
                message.setSubject(subject);

                // 整个邮件：正文+附件
                Multipart mp = new MimeMultipart();

                // 邮件文本内容
                if (content != null && !"".equals(content)) {
                    MimeBodyPart mbp1 = new MimeBodyPart(); // 正文
                    mbp1.setContent(content, "text/html;charset=utf-8");//设置邮件文本内容
                    mp.addBodyPart(mbp1);
                }
                /* 往邮件中添加附件 */
                if (file != null) {
                    Enumeration<String> efile = file.elements();
                    while (efile.hasMoreElements()) {
                        MimeBodyPart mbpFile = new MimeBodyPart(); // 附件
                        fileName = efile.nextElement().toString();
                        log.warn("添加附件：{}", fileName);
                        // 根据文件名获取数据源
                        FileDataSource fds = new FileDataSource(fileName);
                        //log.warn("添加附件：{},{},{}", fds.getFile().getName(),MimeUtility.encodeText(fds.getFile().getName()),fds.getName());
                        // 得到附件本身并至入BodyPart
                        mbpFile.setDataHandler(new DataHandler(fds));
                        // 得到文件名同样至入BodyPart
                        mbpFile.setFileName(toChinese(fds.getName()));
                        mp.addBodyPart(mbpFile);
                    }
                    log.warn("添加成功：{}个", file.size());
                }

                message.setContent(mp);
                message.setSentDate(new Date());
                message.saveChanges();
                Transport trans = session.getTransport("smtp");
                trans.send(message);

            } catch (Exception e) {
                e.printStackTrace();
                return "failure";
            }
            return "success";
        } else {
            return "failure";
        }
    }

    public String toChinese(String text) {
        try {
            text = MimeUtility.encodeText(text).replaceAll("\r", "").replaceAll("\n", "");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }
}