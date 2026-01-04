package com.gizwits.lease.init;

import com.gizwits.lease.intercepter.AppCorsIntercepter;
import com.gizwits.lease.intercepter.AppUserAuthIntercepter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by zhl on 2017/10/30.
 */
@Configuration
public class LeaseIntercepterConfig  extends WebMvcConfigurerAdapter{

    @Bean
    AppUserAuthIntercepter getAppUserAuthIntercepter(){
        return new AppUserAuthIntercepter();
    }

    @Bean
    AppCorsIntercepter getAppCorsInterceper(){
        return new AppCorsIntercepter();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> whiteAuthUri = new ArrayList<>();
        whiteAuthUri.add("/app/user/login");
        whiteAuthUri.add("/app/user/register");
        whiteAuthUri.add("/app/user/message");
        whiteAuthUri.add("/app/user/messageCode");
        whiteAuthUri.add("/app/user/loginforMessageCode");
        whiteAuthUri.add("/app/user/thirdRegister");
        whiteAuthUri.add("/app/user/thirdLogin");
        whiteAuthUri.add("/app/user/picture");
        whiteAuthUri.add("/app/user/forgetPassword");
        whiteAuthUri.add("/app/user/messageCodeForAdmin");
        whiteAuthUri.add("/app/user/forgetPassword");
	    whiteAuthUri.add("/app/user/bindUser");
        whiteAuthUri.add("/app/wx/init");
        whiteAuthUri.add("/app/aliPay/verify");
        whiteAuthUri.add("/app/aliPay/notify");
        whiteAuthUri.add("/app/wx/weixin");
        whiteAuthUri.add("/app/wxPay/wxPayNotify");
        whiteAuthUri.add("/app/scan/search");
        // whiteAuthUri.add("/app/manage/messageAuthenticationCode");
        // whiteAuthUri.add("/app/manage/forgetPassword");
        // whiteAuthUri.add("/app/manage/resetPwd");
        // whiteAuthUri.add("/app/manage/login");
        whiteAuthUri.add("/app/wxPay/prePay");
        whiteAuthUri.add("/app/aliPay/sign");
        whiteAuthUri.add("/app/aliPay/pay");
        whiteAuthUri.add("/app/user/bindMessageCode");
        whiteAuthUri.add("/app/user/judge");
        whiteAuthUri.add("/app/user/thirdBindByMobile");
        whiteAuthUri.add("/app/user/messageCodeBind");
        whiteAuthUri.add("/app/chinaArea/area");
        whiteAuthUri.add("/app/manage/user/login");
        whiteAuthUri.add("/app/manage/user/messageAuthenticationCode");
        whiteAuthUri.add("/app/manage/user/forgetPwd");
        whiteAuthUri.add("/app/message/advertisementDisplay/detail");
        whiteAuthUri.add("/meituan/message/advertisementDisplay/detail");
        whiteAuthUri.add("/app/wx/getOpenid");
        whiteAuthUri.add("/app/device/cabinetPosition");
        whiteAuthUri.add("/app/device/");


        //站长纳新
        whiteAuthUri.add("/app/station/user/register");
        whiteAuthUri.add("/app/station/user/login");
        whiteAuthUri.add("/app/station/user/messageCodeBind");
        whiteAuthUri.add("/app/station/user/login/auto");
        whiteAuthUri.add("/app/station/user/getStationDropdownBoxe");

        //优惠券
        whiteAuthUri.add("/app/coupon/exchange");
        whiteAuthUri.add("/app/coupon/list");
        whiteAuthUri.add("/app/coupon/used");

        //归还电池上报
        whiteAuthUri.add("/app/resport/remandBattery");
        //借出电池上报
        whiteAuthUri.add("/app/resport/borrowBattery");
        whiteAuthUri.add("/app/resport/timingCabinet");
        whiteAuthUri.add("/app/resport/OfflineOperationBar");
        //柜门日志上报
        whiteAuthUri.add("/app/resport/doorLog");
        //错误条码上报
        whiteAuthUri.add("/app/resport/errorBarcode");

        //柜子同步服务器时间戳
        whiteAuthUri.add("/app/device/cabinet/getUtc");
        //柜子上报pin码换电结果
        whiteAuthUri.add("/app/device/cabinet/PinOrderList");
        //请求业务后台换电pin码
        whiteAuthUri.add("/app/device/cabinet/getPinList");
        whiteAuthUri.add("/app/device/cabinet/getUserBarSn");
        //APP电池测试使用
        whiteAuthUri.add("/app/device/cabinet/getBattery");

        //PIN换电
        whiteAuthUri.add("/app/device/cabinet/resCtrlRpnA");
        whiteAuthUri.add("/app/device/cabinet/handle");
        whiteAuthUri.add("/app/device/cabinet/syncPinCodeOrder");
        whiteAuthUri.add("/app/device/cabinet/syncOffLineQrCodeOrder");
        whiteAuthUri.add("/app/device/cabinet/syncCabinetPassword");
        whiteAuthUri.add("/app/device/cabinet/syncCabinetGoOnline");

        //柜子上报离线的订单结果/app/device/cabinet
        whiteAuthUri.add("/app/order/cabinet/list");

        //dms
        whiteAuthUri.add("/dms/device/cabinet/reportBatResult");
        whiteAuthUri.add("//get");
        whiteAuthUri.add("/dms/app/user/login");
       // whiteAuthUri.add("/dms/app/user/login/auto");

        whiteAuthUri.add("/dms/backend/user/login");
        whiteAuthUri.add("/dms/app/dmsBattery/update");
        whiteAuthUri.add("/dms/device/cabinet/getCabinetLoginPassword");
        whiteAuthUri.add("/dms/device/cabinet/getCabinetLoginPasswordFinish");


        //2.0 的柜子请求白名单
        whiteAuthUri.add("/app/android/remoteCtrl");
        whiteAuthUri.add("/app/android/nettyInfo");

	   //dms 电池预警
        whiteAuthUri.add("/dms/batteryWarning/warningInfoMsgBattery");
        whiteAuthUri.add("/dms/batteryWarning/warningInfoMsgCabinet");
        whiteAuthUri.add("/dms/batteryWarning/warningInfoMsgAdd");


        //测试白名单
        whiteAuthUri.add("/order/orderBase/jobFunction");
        whiteAuthUri.add("/order/orderBase/jobLostBttery");

        whiteAuthUri.add("/device/cabinet/ctrldevice");//临时测试使用
        whiteAuthUri.add("/app/websocket/**");

        //美团api接口---获取附近柜子信息
        whiteAuthUri.add("/meituan/cabinet/cabinetPosition");
        whiteAuthUri.add("/meituan/cabinet/cabinetDoorList");
        whiteAuthUri.add("/meituan/cabinet/cabinetCoutn");
        whiteAuthUri.add("/meituan/cabinet/list");
        whiteAuthUri.add("/meituan/user/paymentpackageinfo");
        whiteAuthUri.add("/meituan/cabinet/doorsinfobatchquery");


        whiteAuthUri.add("/meituan/user/usersync");
        whiteAuthUri.add("/meituan/user/leaveNotify");
        whiteAuthUri.add("/meituan/user/mtRealNameAuthentication");
        whiteAuthUri.add("/meituan/order/paymentinfosync");
        whiteAuthUri.add("/meituan/order/paymentinfosyncresultquery");
        whiteAuthUri.add("/meituan/order/queryTradeOrderList");

        whiteAuthUri.add("/meituan/user/message");
        whiteAuthUri.add("/meituan/user/messageCode");
        whiteAuthUri.add("/meituan/user/messageCodeChange");

        whiteAuthUri.add("/meituan/user/loginforMessageCode");
        whiteAuthUri.add("/meituan/aliPay/notify");
        //内部同步接口
        whiteAuthUri.add("/meituan/user/mtlogin");
        whiteAuthUri.add("/meituan/user/mtAuthentication");

        //红包分享详情
        whiteAuthUri.add("/app/coupon/givedetail");
        whiteAuthUri.add("/app/coupon/givemoney");

        //APP密码登录相关
        whiteAuthUri.add("/meituan/user/checkUserByMobile");
        whiteAuthUri.add("/meituan/user/loginForPassword");
        whiteAuthUri.add("/meituan/user/forgetPassword");
        whiteAuthUri.add("/meituan/user/registerForPassword");
        whiteAuthUri.add("/meituan/user/checkUserByOpenId");
        whiteAuthUri.add("/meituan/user/wxRegister");

        //教程问题相关
        whiteAuthUri.add("/app/courseRecord/getTopCourseRecord");
        whiteAuthUri.add("/app/courseRecord/list");
        whiteAuthUri.add("/app/courseRecord/getCourseRecordDetail");
        whiteAuthUri.add("/meituan/courseEnter/getCourseEnter");

        //客服问题相关
         whiteAuthUri.add("/app/question/questionRecord/listType");
         whiteAuthUri.add("/app/question/questionRecord/getContentByQuestionId");
         //whiteAuthUri.add("/app/courseRecord/updateCourseRecordStatus");
         whiteAuthUri.add("/app/question/questionRecord/getUdeskCustomInfoByUserId");

        // 开城活动
        whiteAuthUri.add("/app/opencityactivity/getOpenCityMessage");
        whiteAuthUri.add("/app/opencityactivity/getOpenCityCoupon");
        whiteAuthUri.add("/app/opencityactivity/getopencityconfig");
        whiteAuthUri.add("/app/opencityactivity/login");
        whiteAuthUri.add("/app/opencityactivity/weixinconfig");
        whiteAuthUri.add("/app/wxPay/wxPayNotifyOfficial");

        //优惠活动
        whiteAuthUri.add("/app/opencityactivity/receiveCoupon");
        whiteAuthUri.add("/app/opencityactivity/getreceiveCouponMessage");
        whiteAuthUri.add("/app/opencityactivity/verifySignReceiveMessage");
        whiteAuthUri.add("/app/opencityactivity/activelogin");
        whiteAuthUri.add("/app/opencityactivity/cnzz");
        whiteAuthUri.add("/app/opencityactivity/getbuyonefreeonecf");

        //优惠券购买活动
        whiteAuthUri.add("/app/couponBuyActivity/getActivityCountdown");
        whiteAuthUri.add("/app/couponBuyActivity/sendSmsVerify");
        whiteAuthUri.add("/app/couponBuyActivity/login");


        //车电租赁
        whiteAuthUri.add("/app/leasecar/bindCar");


        // h5协议
        whiteAuthUri.add("/app/protocol/userProtocol/protocoldetail");

        // 广告
        whiteAuthUri.add("/app/message/advertisementDisplay/startupdetail");

        String[] strings = new String[whiteAuthUri.size()];
        whiteAuthUri.toArray(strings);

        // 解决跨域
        registry.addInterceptor(getAppCorsInterceper())
                .addPathPatterns("/app/**","/dms/**","/meituan/**");

        registry.addInterceptor(getAppUserAuthIntercepter())
                .addPathPatterns("/app/**","/dms/**","/meituan/**")
                .excludePathPatterns(strings);
    }
}
