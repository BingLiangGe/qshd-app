package com.gizwits.lease.coupon.service;

import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.service.Application;
import com.gizwits.lease.utils.RedeemCodeUtils;
import io.swagger.models.auth.In;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = {Application.class})
public class CouponKeyServiceTest {
    @Autowired
    private CouponKeyService couponKeyService;

    @Test
    @Transactional
    @Rollback(false)
    public void add() {
        try {
            Integer ss = 1;
            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date vaildtime = dateFormat.parse("2019-06-01 00:00:00");
            System.out.println(vaildtime);
            String city = "广州市";
            String province = "广东省";
            Integer num = 5;
            String unit = "天";
            Integer couponID = 56;   //10
            while (true) {
                if (ss > 50) {
                    break;
                }
                String code2 = RedeemCodeUtils.createBigStrOrNumberRadom(10);
                CouponKey couponKey = new CouponKey();
                couponKey.setCity(city);
                couponKey.setProvince(province);
                couponKey.setNum(num);
                couponKey.setUnit(unit);
                couponKey.setValidTime(vaildtime);
                couponKey.setType(1);
                couponKey.setCouponId(couponID);
                couponKey.setCouponKey(code2);
                couponKey.insert();

                //couponKeyService.add(couponKey);

                ss++;
            }
        } catch (Exception e) {

        }


    }
}
