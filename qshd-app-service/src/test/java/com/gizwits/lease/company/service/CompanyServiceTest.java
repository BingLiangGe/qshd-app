package com.gizwits.lease.company.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.sys.service.SysConfigService;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.award.Award;
import com.gizwits.lease.company.dto.CompanyDetailDto;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.entity.BatteryLossRecord;
import com.gizwits.lease.device.service.BatteryLossRecordService;
import com.gizwits.lease.email.MailOperation;
import com.gizwits.lease.email.auth.MailAuthenticator;
import com.gizwits.lease.email.bean.MailBean;
import com.gizwits.lease.order.entity.OrderExtCabinet;
import com.gizwits.lease.order.service.OrderExtCabinetService;
import com.gizwits.lease.service.Application;
import com.gizwits.lease.util.AwardUtils;
import com.gizwits.lease.util.BatteryLogUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.text.ParseException;
import java.util.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
public class CompanyServiceTest {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private BatteryLossRecordService batteryLossRecordService;

    @Autowired
    private OrderExtCabinetService orderExtCabinetService;
    @Test
    public void detail() {
        CompanyDetailDto map = companyService.detail(1);
        System.out.println(JSONObject.toJSONString(map));
    }

    @Test
    public void faemail() {
        MailBean mb = new MailBean();
        MailOperation send = new MailOperation();
        /*String user = MailAuthenticator.USERNAME ; //"你的邮箱地址";
        String password =MailAuthenticator.PASSWORD;// "你的邮箱授权码";
        String host = "smtphm.qiye.163.com";*/
        String from = MailAuthenticator.USERNAME; //"你的邮箱地址";
        String[] to = {"web@qishihuandian.com"};//"// 收件人
        String[] toCC = {"fuzball001@sina.com"};//抄送人
        String subject = "测试邮件";//"输入邮件主题";
        String filename = "测试邮件"; // 附件的文件名
        //邮箱内容
        StringBuffer sb = new StringBuffer();

        mb.setFromAddress(from);
        mb.setToAddress(to);
        mb.setToCarbonCopyAddress(toCC);
        mb.setSubject(subject);
        //mb.attachFile(filename);

        try {
            String res = send.sendMail(mb);
            System.out.println(res);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    @Test
    public void updataSno(){
        List<BatteryLossRecord> lossRecords = batteryLossRecordService.selectList(new EntityWrapper<BatteryLossRecord>());
        List<BatteryLossRecord> list = new ArrayList<>();
        for(BatteryLossRecord batteryLossRecord : lossRecords){
            OrderExtCabinet orderExtCabinet = orderExtCabinetService.selectOne(new EntityWrapper<OrderExtCabinet>()
                    .eq("battery_sno",batteryLossRecord.getSno())
//                    .ne("battery_bar_code",null)
//                    .ne("battery_bar_code","")
                    .groupBy("battery_sno").orderBy("order_no",false));
            if(Objects.nonNull(orderExtCabinet)){
                batteryLossRecord.setSno(orderExtCabinet.getBatteryBarCode());
                System.out.println("////////////////////////////////"+batteryLossRecord.getSno());
                list.add(batteryLossRecord);
            }
            System.out.println("----------------------------------"+batteryLossRecord.getSno());
        }
        batteryLossRecordService.updateBatchById(list);
    }

    @Test
    public void test() throws ParseException {
        AwardUtils.Luckdraw(112233,"");
    }



}