package com.gizwits.lease.trade.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.utils.HttpUtil;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SignUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.ContextUtil;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.coupon.dao.CouponActiveBuyOneFreeOneDao;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.coupon.entity.CouponData;
import com.gizwits.lease.coupon.service.CouponBuyActivityService;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardDeposit;
import com.gizwits.lease.fee.service.FeeStandardDepositService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.flow.service.AgentBillDetailService;
import com.gizwits.lease.install.entity.InstallFeeOrder;
import com.gizwits.lease.install.service.InstallFeeOrderService;
import com.gizwits.lease.leasecar.service.LeaseCarService;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrderLog;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.gizwits.lease.model.OauthCode;
import com.gizwits.lease.model.WxMpPayCallback;
import com.gizwits.lease.model.WxMpPrepayIdResult;
import com.gizwits.lease.model.WxMpQueryResult;
import com.gizwits.lease.order.dto.PrePayDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.service.OrderPayRecordService;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.trade.dao.TradeWeixinDao;
import com.gizwits.lease.trade.entity.TradeBase;
import com.gizwits.lease.trade.entity.TradeWeixin;
import com.gizwits.lease.trade.service.TradeAlipayService;
import com.gizwits.lease.trade.service.TradeBaseService;
import com.gizwits.lease.trade.service.TradeWeixinService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCardOrder;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.UserChargeCardOrderService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.utils.rsa.RsaECBEncrypUtuls;
import com.gizwits.lease.wallet.entity.*;
import com.gizwits.lease.wallet.service.*;
import com.thoughtworks.xstream.XStream;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * Created by zhl on 2017/6/30.
 */
@Service
public class TradeWeixinServiceImpl extends ServiceImpl<TradeWeixinDao, TradeWeixin> implements TradeWeixinService {

    private static Logger logger = LoggerFactory.getLogger("WEIXIN_LOGGER");
    private static Logger loggerOrder = LoggerFactory.getLogger("ORDER_LOGGER");

    @Autowired
    private UserService userService;
    @Autowired
    private UserWxExtService userWxExtService;
    @Autowired
    private DeviceService deviceService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private OrderPayRecordService orderPayRecordService;

    @Autowired
    private TradeBaseService tradeBaseService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private TradeWeixinDao tradeWeixinDao;

    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private UserChargeCardOrderService userChargeCardOrderService;
    @Autowired
    private InstallFeeOrderService installFeeOrderService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private MeituanRefundChargeOrderService meituanRefundChargeOrderService;
	@Autowired
	private EventUtil eventUtil;

	@Autowired
    private UserWalletUseRecordService userWalletUseRecordService;

	@Autowired
    private TimePackageOrderBlockedService timePackageOrderBlockedService;

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private AgentBillDetailService agentBillDetailService;

    @Autowired
    private TradeAlipayService tradeAlipayService;

    @Autowired
    private UrlConfig urlConfig;

    @Autowired
    private UserWalletIgnoreService userWalletIgnoreService;

    /** 购买优惠券活动 */
    @Autowired
    private CouponBuyActivityService couponBuyActivityService;

    @Autowired
    CouponActiveBuyOneFreeOneDao couponActiveBuyOneFreeOneDao;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private FeeStandardDepositService feeStandardDepositService;

    @Autowired
    private UserDelayDepositRecordService userDelayDepositRecordService;

    /** 车电租赁业务 */
    @Autowired
    private LeaseCarService leaseCarService;


    /**
     * 生成JSAPI支付所需参数
     *
     * @param orderNo
     * @param fee
     * @param user
     * @param sysUserExt
     * @param tradeBase  @return
     */
    public ResponseObject getWxJsapipayInfo(String orderNo, Double fee, User user, SysUserExt sysUserExt, TradeBase tradeBase) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);
        String ip = WxUtil.getIpAddr(request);
        //获取预支付Id,返回前端使用
        Map<String, String> map = getPrepayId(tradeBase, user, sysUserExt, callbackUrl, ip, "JSAPI");
        if (map == null || !map.containsKey("prepayId")) {
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_PREPAYID_ERROR);
        }
        String prepayId = map.get("prepayId");
        Map<String, String> payInfo = new HashMap();
        payInfo.put("appId", sysUserExt.getWxAppid());
        payInfo.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        payInfo.put("nonceStr", System.currentTimeMillis() + "");
        payInfo.put("package", "prepay_id=" + prepayId);
        payInfo.put("signType", "MD5");

        String finalSign = SignUtils.createSign(payInfo, sysUserExt.getWxPartnerSecret());
        payInfo.put("paySign", finalSign);
        payInfo.put("outTradeNo", tradeBase.getOrderNo());
        payInfo.put("orderId", orderNo);
        BigDecimal money = new BigDecimal(fee);
        payInfo.put("money", money.setScale(2, BigDecimal.ROUND_HALF_UP).toString());
        //支付时需要支付的信息
        orderPayRecordService.saveOne(orderNo, PayType.WX_JSAPI.getCode(), payInfo.toString());
        return ResponseObject.ok(payInfo);
    }

    public ResponseObject getWxH5Payinfo(String orderNo, Double fee, User user, SysUserExt sysUserExt, TradeBase tradeBase) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);
        String ip = WxUtil.getIpAddr(request);
        //获取预支付Id,返回前端使用
        Map<String, String> map = getPrepayId(tradeBase, user, sysUserExt, callbackUrl, ip, "MWEB");
        if (map == null || !map.containsKey("mwebUrl")) {
            if (map.containsKey("errorMessage") && map.get("errorMessage").equals("appid and openid not match")) {
                // TODO: 2017/8/19 浏览器支付时无法确定用户的微信openid,只能一个一个循环试
            }
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_PREPAYID_ERROR);

        }
        orderPayRecordService.saveOne(orderNo, PayType.WX_H5.getCode(), map.get("mwebUrl"));
        return ResponseObject.ok(map.get("mwebUrl"));
    }

    public ResponseObject getWxAppPayInfo(String orderNo, Double fee, User user, SysUserExt sysUserExt, TradeBase tradeBase) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);
        String ip = WxUtil.getIpAddr(request);
        //获取预支付Id,返回前端使用
        Map<String, String> map = getPrepayId(tradeBase, user, sysUserExt, callbackUrl, ip, "APP");
        if (map == null || !map.containsKey("prepayId")) {
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_PREPAYID_ERROR);
        }

        String appId = "";
        String mchId = "";
        String partnerSecret = "";

        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        appId = commonSystemConfig.getAppId2();
        mchId = commonSystemConfig.getPartnerId2();
        partnerSecret = commonSystemConfig.getPartnerSecret2();
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
//            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
//            sysUserExt.setWxParenterId(mchId);
//            sysUserExt.setWxPartnerSecret(partnerSecret);
//            sysUserExt.setWxCertPath(wxCertPath);
        }

        //微信获取prepayId后再次签名, 注意参数的字母为小写, 新的sign放在finalSign中
        String prepayId = map.get("prepayId");
        Map<String, String> payInfo = new HashMap();
        payInfo.put("appid", appId);
        payInfo.put("partnerid", mchId);
        payInfo.put("prepayid", prepayId);
        payInfo.put("package", "Sign=WXPay");
        payInfo.put("noncestr", System.currentTimeMillis() + "");
        payInfo.put("timestamp", String.valueOf(System.currentTimeMillis() / 1000));

        String finalSign = SignUtils.createSign(payInfo, partnerSecret);
        payInfo.put("paySign", finalSign);
        payInfo.put("outTradeNo", tradeBase.getOrderNo());
        payInfo.put("orderId", orderNo);
        BigDecimal money = new BigDecimal(fee);
        payInfo.put("money", money.setScale(2, BigDecimal.ROUND_HALF_UP).toString());
        //支付时需要支付的信息
        orderPayRecordService.saveOne(orderNo, PayType.WX_APP.getCode(), payInfo.toString());
        return ResponseObject.ok(payInfo);
    }

    /**
     * 微信统一下单
     *
     * @param tradeBase
     * @param callbackUrl
     * @param ip
     * @return
     */
    private Map<String, String> getPrepayId(TradeBase tradeBase, User user, SysUserExt sysUserExt, String callbackUrl, String ip, String payType) {

        String nonce_str = System.currentTimeMillis() + "";
        String appId = "";
        String mchId = "";
        String partnerSecret = "";
        if (payType.equals("APP")) {
            CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
            appId = commonSystemConfig.getAppId2();
            mchId = commonSystemConfig.getPartnerId2();
            partnerSecret = commonSystemConfig.getPartnerSecret2();
        } else if (payType.equals("JSAPI")) {
            appId = sysUserExt.getWxAppid();
            mchId = sysUserExt.getWxParenterId();
            partnerSecret = sysUserExt.getWxPartnerSecret();
        }
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        JSONObject attach = new JSONObject();
        attach.put("user_id", user.getId());

        SortedMap<String, String> packageParams = new TreeMap();
        packageParams.put("appid", appId);
        packageParams.put("attach", attach.toJSONString());
        packageParams.put("body", sysUserExt.getWxPayBody());
        packageParams.put("mch_id", mchId);
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("notify_url", callbackUrl);
        // packageParams.put("out_trade_no", tradeBase.getTradeNo());
        packageParams.put("out_trade_no", tradeBase.getOrderNo());
        UserWxExt wxExt = userWxExtService.getByOpenidAndWxId(user.getOpenid(), sysUserExt.getWxId());
        if (!payType.equals("APP")) {
            packageParams.put("openid", wxExt.getOpenid());
        }
        packageParams.put("spbill_create_ip", ip);
        packageParams.put("total_fee", String.valueOf((int) (tradeBase.getTotalFee() * 100)));
        packageParams.put("trade_type", payType);
        if (payType.equals("MWEB")) {
            packageParams.put("scene_info", "{\"h5_info\":{\"type\":\"Wap\",\"wap_url\":\"https://charge.gizwits.com\",\"wap_name\":\"租赁消费\"}}");
        }

        String sign = SignUtils.createSign(packageParams, partnerSecret);

        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<appid>" + appId + "</appid>" +
                "<attach>" + attach.toJSONString() + "</attach>" +
                "<mch_id>" + mchId + "</mch_id>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<sign>" + sign + "</sign>" +
                "<body><![CDATA[" + sysUserExt.getWxPayBody() + "]]></body>" +
                "<out_trade_no>" + tradeBase.getOrderNo() + "</out_trade_no>" +
                "<total_fee>" + packageParams.get("total_fee") + "</total_fee>" +
                "<spbill_create_ip>" + ip + "</spbill_create_ip>" +
                "<notify_url>" + callbackUrl + "</notify_url>" +
                "<trade_type>" + payType + "</trade_type>";
        if (!payType.equals("APP")) {
            postDataXML += "<openid>" + wxExt.getOpenid() + "</openid>";
        }
        if (payType.equals("MWEB")) {
            postDataXML += "<scene_info><![CDATA[{\"h5_info\":{\"type\":\"Wap\",\"wap_url\":\"https://charge.gizwits.com\",\"wap_name\":\"租赁消费\"}}]]></scene_info></xml>";
        } else {
            postDataXML += "</xml>";
        }
        logger.info("postDataXML====>>>" + postDataXML);

        HttpPost httpPost = new HttpPost("https://api.mch.weixin.qq.com/pay/unifiedorder");
        CloseableHttpClient httpClient = HttpClients.createDefault();


        //得指明使用UTF-8编码，否则到API服务器XML的中文不能被成功识别
        StringEntity postEntity = new StringEntity(postDataXML, "UTF-8");
        httpPost.addHeader("Content-Type", "text/xml");
        httpPost.setEntity(postEntity);

        try {
            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();

            String responseContent = EntityUtils.toString(entity, "UTF-8");

            logger.info(responseContent);

            //将从API返回的XML数据映射到Java对象 getObjectFromXML(String xml, Class tClass)
            XStream xStreamForResponseData = new XStream();
            xStreamForResponseData.ignoreUnknownElements();//暂时忽略掉一些新增的字段
            xStreamForResponseData.alias("xml", WxMpPrepayIdResult.class);
            WxMpPrepayIdResult wxMpPrepayIdResult = (WxMpPrepayIdResult) xStreamForResponseData.fromXML(responseContent);
            Map<String, String> resultMap = new HashedMap();
            if (wxMpPrepayIdResult != null) {
                if (wxMpPrepayIdResult.getReturn_code().equals("FAIL")) {
                    resultMap.put("errorMessage", wxMpPrepayIdResult.getReturn_msg());
                    return resultMap;
                }

                if (payType.equals("JSAPI") || payType.equals("APP")) {
                    resultMap.put("prepayId", wxMpPrepayIdResult.getPrepay_id());
                    return resultMap;
                } else if (payType.equals("MWEB")) {
                    resultMap.put("mwebUrl", wxMpPrepayIdResult.getMweb_url());
                    return resultMap;
                }
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("get wxprepayId io error!", e);
        } catch (Exception e) {
            logger.error("get wxprepayId error! ", e);
        }

        return null;
    }


    /**
     * 生成回调地址
     *
     * @param request
     * @return
     */
    private String getPayCallbackUrl(HttpServletRequest request) {
        String callbackUrl = ContextUtil.getHostWithContextPath(request);
        if (StringUtils.isBlank(SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath())) {
            callbackUrl += "/app/wxPay/wxPayNotify";
            logger.warn("===> 系统未配置微信支付回调URI,采用默认wxPayNotify=" + callbackUrl);
        } else {
            if (SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath().startsWith("/")) {
                callbackUrl += SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath().substring(1, SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath().length());
            }
        }
        return callbackUrl;
    }

    /**
     * 处理微信支付回调
     *
     * @param request
     * @param response
     */
    public void handleWxPayCallback(HttpServletRequest request, HttpServletResponse response) {
        try {
            //回调时间
            Date notifyTime = new Date();
            StringBuffer sb = new StringBuffer();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            String xmlData = sb.toString();
            logger.info("======>>> 获取微信支付回调内容: " + xmlData);

            WxMpPayCallback wxMpPayCallback = WxUtil.getJSSDKCallbackData(xmlData);
            if ("FAIL".equals(wxMpPayCallback.getResult_code())) {
                logger.error("===wxPayNotify error, callback message is:===>>>" + xmlData);
                WxUtil.responseToWx(response, "FAIL", "fail");
                return;
            }

            if (!"APP".equals(wxMpPayCallback.getTrade_type())) {
                //检查微信用户是否在系统中存在
                User user = userService.getUserByIdOrOpenidOrMobile(wxMpPayCallback.getOpenid());
                if (user == null) {
                    logger.error("===>> 微信支付回调openid[" + wxMpPayCallback.getOpenid() + "]在系统中不存在");
                    WxUtil.responseToWx(response, "FAIL", "fail");
                    return;
                }
            }

            Map<String, String> callbackDataMap = WxUtil.parseXmlToMap(xmlData);
            //根据回调
            if (!verfy(wxMpPayCallback, callbackDataMap)) {
                logger.error("===wxPayNotify error,verify not pass====>>>");
                WxUtil.responseToWx(response, "FAIL", "fail");
                return;
            } else {
                if (wxPayCallbackInnerLogic(wxMpPayCallback.getOut_trade_no(), wxMpPayCallback.getTransaction_id(), wxMpPayCallback.getTotal_fee(), wxMpPayCallback.getTime_end(), notifyTime)) {
                    logger.info("支付完成的回调：本次交易成功，交易单号:" + wxMpPayCallback.getOut_trade_no() + "交易金额为:" + wxMpPayCallback.getTotal_fee() + "交易完成时间:" + wxMpPayCallback.getTime_end());
                }
                WxUtil.responseToWx(response, "SUCCESS", "OK");
            }
        } catch (Exception ex) {
            logger.error("===> 处理微信支付回调失败，ex===>" + ex);
            ex.printStackTrace();
        }
    }

    public boolean verfy(WxMpPayCallback wxMpPayCallback, Map<String, String> callbackDataMap) {
        List<SysUserExt> list = sysUserExtService.selectList(new EntityWrapper<>());
        if (list == null || list.size() <= 0) {
            return false;
        }

        String partnerSecret = "";
        if ("APP".equals(wxMpPayCallback.getTrade_type())) {
            partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getPartnerSecret();
        }
        if (wxMpPayCallback.getSign().equals(SignUtils.createSign(callbackDataMap, partnerSecret))) {
            return true;
        }

        try {
            TradeBase tradeBase = tradeBaseService.selectOne(new EntityWrapper<TradeBase>().eq("order_no", wxMpPayCallback.getOut_trade_no()).orderBy("ctime", false).last("limit 1"));
            if (Objects.isNull(tradeBase)) {
                logger.error("====>>>>> 校验交易单orderNo[" + wxMpPayCallback.getOut_trade_no() + "]在系统中未找到");
                return false;
            }
            //判断订单时间在配置之后，就使用新配置
            Date nowTime = tradeBase.getCtime();
            Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
            //由于微信验证的回调无法确定是哪个公众号,因此需要一个一个的循环验证,只要有一个验证通过就可以
            for (SysUserExt sysUserExt : list) {

                if(nowTime.after(newTime)){
                    String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
                    partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
                    String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
                    sysUserExt.setWxParenterId(mchId);
                    sysUserExt.setWxPartnerSecret(partnerSecret);
                    sysUserExt.setWxCertPath(wxCertPath);
                }
                if (wxMpPayCallback.getSign().equals(SignUtils.createSign(callbackDataMap, sysUserExt.getWxPartnerSecret()))) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("===> 微信验证Token失败");
            return false;
        }
        return false;
    }

    /**
     * 微信支付回调内部逻辑处理
     *
     * @param orderNo
     * @param transactionId
     * @param totalFee      @return
     * @param timeEnd
     */
    @Transactional
    public boolean wxPayCallbackInnerLogic(String orderNo, String transactionId, String totalFee, String timeEnd, Date nofifyTime) throws IOException {
        //创建tradeWeixin和tradeBase
        TradeBase tradeBase = tradeBaseService.selectOne(new EntityWrapper<TradeBase>().eq("order_no", orderNo).orderBy("ctime", false).last("limit 1"));
        if (Objects.isNull(tradeBase)) {
            logger.error("====>>>>> 交易单orderNo[" + orderNo + "]在系统中未找到");
            return false;
        }
        TradeWeixin tradeWeixin = selectById(tradeBase.getTradeNo());
        if (Objects.isNull(tradeWeixin)) {
            logger.error("====>>>>> 微信交易单orderNo[" + orderNo + "]在系统中未找到");
            return false;
        }
        //如果交易单的状态为SUCCESS则不执行下面的操作
        if (TradeStatus.SUCCESS.getCode().equals(tradeBase.getStatus())) {
            logger.warn("===========>交易单:" + tradeBase.getTradeNo() + "已经交易成功，此次操作不做处理");
            return false;
        }
        //修改交易单状态和回调时间
        tradeBase.setUtime(new Date());
        tradeBase.setNofifyTime(nofifyTime);
        if (!tradeBaseService.updateTradeStatus(tradeBase, TradeStatus.SUCCESS.getCode())) {
            logger.error("===============>修改交易号:" + tradeBase.getTradeNo() + "的状态失败");
        }
        //修改微信交易单的结束时间和微信自己的交易单号
        tradeWeixin.setTimeEnd(timeEnd);
        tradeWeixin.setTransactionId(transactionId);
        updateById(tradeWeixin);

        Integer orderType = tradeBase.getOrderType();
        if (TradeOrderType.CONSUME.getCode().equals(orderType)) {
            if (!orderBaseService.checkAndUpdateConsumeOrder(tradeBase.getOrderNo(), tradeBase.getTotalFee())) {
                return false;
            }
        } else if (TradeOrderType.CHARGE.getCode().equals(orderType)) {
            boolean isTrue = userWalletChargeOrderService.checkAndUpdateChargeOrder(tradeBase.getTotalFee(), tradeBase.getOrderNo(), PayType.WEIXINPAY.getCode(), tradeBase.getTradeNo());
            if (!isTrue) {
                return false;
            }else {
                UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());
                //资金流水添加
                DateForFeeUtil.createFlow(2,1,1,1,
                        new BigDecimal(0),new BigDecimal(tradeBase.getTotalFee()),userWalletChargeOrder.getUserId(),
                        CapitalFlowType.DEPOSIT_EXPENSE.getCode(),false,1);

                //充值押金添加积分
                IntegralUtil.createIntegralRecords(3,userWalletChargeOrder.getUserId(),userWalletChargeOrder.getFee().intValue());
            }

        } else if (TradeOrderType.CARD.getCode().equals(orderType)) {
            if (!userChargeCardOrderService.checkAndUpdateCardOrder(tradeBase.getOrderNo(), tradeBase.getTotalFee(), tradeBase.getTradeNo())) {
                return false;
            }
        } else if (TradeOrderType.INSTALL_FEE.getCode().equals(orderType)) {  // 开城活动

            // 处理开城活动，支付后业务
            UserWalletChargeOrder openCityChargeOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());
            if (openCityChargeOrder == null) LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            UserWalletChargeOrder openCityOrderUpdate = new UserWalletChargeOrder();
            openCityOrderUpdate.setChargeOrderNo(openCityChargeOrder.getChargeOrderNo());
            openCityOrderUpdate.setStatus(UserWalletChargeOrderType.FINISH.getCode());
            openCityOrderUpdate.setPayTime(new Date());
            openCityOrderUpdate.setUtime(new Date());
            boolean flag = userWalletChargeOrderService.updateById(openCityOrderUpdate);
            logger.warn("开城活动UserWalletChargeOrder update：{}", flag);
            //插入 user_wallet_use_record
            UserWalletUseRecord userWalletUseRecord = new UserWalletUseRecord();
            userWalletUseRecord.setCtime(new Date());
            userWalletUseRecord.setUtime(new Date());
            userWalletUseRecord.setUsername(openCityChargeOrder.getUsername());
            userWalletUseRecord.setUserId(openCityChargeOrder.getUserId());
            userWalletUseRecord.setWalletType(WalletEnum.PACKAGE.getCode());
            userWalletUseRecord.setWalletName(WalletEnum.PACKAGE.getName());
            userWalletUseRecord.setOperationType(UserWalletUseEnum.RECHARGE.getCode());
            userWalletUseRecord.setTradeNo(tradeBase.getTradeNo());
            userWalletUseRecord.setFee(openCityChargeOrder.getFee());
            userWalletUseRecord.setBalance(0d);
            boolean uwurBoo = userWalletUseRecordService.insert(userWalletUseRecord);
            logger.info("用户：{}，购买【开城活动】状态：{}", openCityChargeOrder.getUserId(), openCityOrderUpdate.getStatus());
            if (flag && uwurBoo) {
                String timePackageOrderFromName = TimePackOrderFromType.SELFPAY.getTypeName();
                TimePackageOrder newTimePackageCard = timePackageOrderService.createNewTimePackageCard(
                        openCityChargeOrder.getChargeOrderNo(),
                        openCityChargeOrder.getUserId(),
                        openCityChargeOrder.getBindCabinetSno(),
                        new BigDecimal(openCityChargeOrder.getFee()),
                        openCityChargeOrder.getPackageNums(),
                        openCityChargeOrder.getPackageUnit(),
                        openCityChargeOrder.getProvince(),
                        openCityChargeOrder.getCity(),
                        openCityChargeOrder.getPayType(),
                        TimePackOrderFromType.SELFPAY.getType(),
                        timePackageOrderFromName,
                        openCityChargeOrder.getIsrefund(),
                        OpenCityType.IS_OPEN_CITY.getType(),
                        null,
                        TimePackOrderGiveType.NOT_GIVE.getType());
                logger.info("【开城活动】 用户：{}，月卡购买成功：{}", userWalletUseRecord.getUserId(), Objects.nonNull(newTimePackageCard) ? true : false);
                if (Objects.nonNull(newTimePackageCard)) {
                    //添加流水记录
                    BigDecimal fee = new BigDecimal(openCityChargeOrder.getFee());//实际支付的金额
                    if (Objects.nonNull(fee)) {
                        DateForFeeUtil.createFlow(3, 1, 2, 1,
                                fee, new BigDecimal(openCityChargeOrder.getFee()), openCityChargeOrder.getUserId(),
                                CapitalFlowType.OPEN_CITY_ACTIVITIES.getCode(), false, 1, openCityChargeOrder.getCity());
                    } else {
                        DateForFeeUtil.createFlow(2, 1, 1, 1,
                                new BigDecimal(0), new BigDecimal(openCityChargeOrder.getFee()), openCityChargeOrder.getUserId(),
                                CapitalFlowType.OPEN_CITY_ACTIVITIES.getCode(), false, 1, openCityChargeOrder.getCity());
                    }

                    // 赠送月卡
                    timePackageOrderFromName = TimePackOrderFromType.COUPON.getTypeName();

                    TimePackageOrder couponPackage = timePackageOrderService.createNewTimePackageCard(
                            LeaseUtil.generateOrderNo(TradeOrderType.INSTALL_FEE.getCode()),
                            openCityChargeOrder.getUserId(),
                            openCityChargeOrder.getBindCabinetSno(),
                            new BigDecimal(0),
                            openCityChargeOrder.getPackageNums(),
                            openCityChargeOrder.getPackageUnit(),
                            openCityChargeOrder.getProvince(),
                            openCityChargeOrder.getCity(),
                            openCityChargeOrder.getPayType(),
                            TimePackOrderFromType.COUPON.getType(),
                            timePackageOrderFromName,
                            openCityChargeOrder.getIsrefund(),
                            OpenCityType.IS_OPEN_CITY.getType(),
                            null,
                            TimePackOrderGiveType.GIVE.getType());
                    logger.info("【开城活动】 用户：{}，月卡赠送成功：{}", userWalletUseRecord.getUserId(), Objects.nonNull(newTimePackageCard) ? true : false);
                    if (Objects.nonNull(newTimePackageCard)) {
                        //添加流水记录
                        BigDecimal couponFee = new BigDecimal(openCityChargeOrder.getFee());//实际支付的金额

                        DateForFeeUtil.createFlow(1, 1, 1, 1,
                                new BigDecimal(0), new BigDecimal(0), openCityChargeOrder.getUserId(),
                                CapitalFlowType.OPEN_CITY_ACTIVITIES.getCode(), false, 1, openCityChargeOrder.getCity());

                    }

                }

                // 自费租金积分添加
                IntegralUtil.createIntegralRecords(StrategyKey.MONTHLY_CARD_PURCHASE.getCode(), openCityChargeOrder.getUserId(), openCityChargeOrder.getFee().intValue());

            }

        } else if (TradeOrderType.TIME_PACKAGE.getCode().equals(orderType)) {
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());
            if(userWalletChargeOrder == null) LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            UserWalletChargeOrder userWalletChargeOrderUpdate = new UserWalletChargeOrder();
            userWalletChargeOrderUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
            userWalletChargeOrderUpdate.setStatus(UserWalletChargeOrderType.FINISH.getCode());
            userWalletChargeOrderUpdate.setPayTime(new Date());
            userWalletChargeOrderUpdate.setUtime(new Date());
            boolean flag =   userWalletChargeOrderService.updateById(userWalletChargeOrderUpdate);
            String timePackageOrderFromName = TimePackOrderFromType.SELFPAY.getTypeName();

            BigDecimal fee = null;
            //是否使用了抵扣卷
            if(userWalletChargeOrder.getCouponKey() != null){
                CouponData couponData = couponDataService.selectOne(new EntityWrapper<CouponData>()
                        .eq("coupon_key",userWalletChargeOrder.getCouponKey()).eq("user_id",userWalletChargeOrder.getUserId()));
                couponData.setUsed(2);
                couponData.setUtime(new Date());
                couponDataService.updateById(couponData);
                timePackageOrderFromName = timePackageOrderFromName + "+" + TimePackOrderFromType.COUPON_MONEY.getTypeName();

                fee = new BigDecimal(couponData.getFree());
            }

            //插入 user_wallet_use_record
            UserWalletUseRecord userWalletUseRecord = new UserWalletUseRecord();
            userWalletUseRecord.setCtime(new Date());
            userWalletUseRecord.setUtime(new Date());
            userWalletUseRecord.setUsername(userWalletChargeOrder.getUsername());
            userWalletUseRecord.setUserId(userWalletChargeOrder.getUserId());
            userWalletUseRecord.setWalletType(WalletEnum.PACKAGE.getCode());
            userWalletUseRecord.setWalletName(WalletEnum.PACKAGE.getName());
            userWalletUseRecord.setOperationType(UserWalletUseEnum.RECHARGE.getCode());
            userWalletUseRecord.setTradeNo(tradeBase.getTradeNo());
            userWalletUseRecord.setFee(userWalletChargeOrder.getFee());
            userWalletUseRecord.setBalance(0d);
            boolean uwurBoo = userWalletUseRecordService.insert(userWalletUseRecord);
            logger.info("用户：{}，购买月卡记录user_wallet_use_record状态：{}",userWalletChargeOrder.getUserId(),uwurBoo);

            if (flag && uwurBoo){
                timePackageOrderService.createNewTimePackageCard(
                        userWalletChargeOrder.getChargeOrderNo(),
                        userWalletChargeOrder.getUserId(),
                        userWalletChargeOrder.getBindCabinetSno(),
                        new BigDecimal(userWalletChargeOrder.getFee()),
                        userWalletChargeOrder.getPackageNums(),
                        userWalletChargeOrder.getPackageUnit(),
                        userWalletChargeOrder.getProvince(),
                        userWalletChargeOrder.getCity(),
                        PayType.WX_JSAPI.getCode(),
                        TimePackOrderFromType.SELFPAY.getType(),
                        timePackageOrderFromName,
                        userWalletChargeOrder.getIsrefund(),
                        OpenCityType.NOT_OPEN_CITY.getType(),
                        userWalletChargeOrder.getBuyOneActiveId(),
                        TimePackOrderGiveType.NOT_GIVE.getType());
            }

            if(Objects.nonNull(userWalletChargeOrder.getBuyOneActiveId())){
                CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = new CouponActiveBuyOneFreeOne();
                couponActiveBuyOneFreeOne.setId(userWalletChargeOrder.getBuyOneActiveId());
                couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneDao.selectOne(couponActiveBuyOneFreeOne);
                if(Objects.nonNull(couponActiveBuyOneFreeOne)){
                    //有买一送一活动
                    logger.warn("发现订单有买一送一活动|user_id={}|buyOneActiveId={}，开始创建新月卡，付款月卡记录，user_wallte_charge_order={}",userWalletChargeOrder.getUserId(),userWalletChargeOrder.getBuyOneActiveId(),JSONObject.toJSONString(userWalletChargeOrder));
                    String giveChargeOrderNo = userWalletChargeOrder.getGiveChargeOrderNo();
                    TimePackageOrder couponPackage = timePackageOrderService.createNewTimePackageCard(
                            giveChargeOrderNo,
                            userWalletChargeOrder.getUserId(),
                            userWalletChargeOrder.getBindCabinetSno(),
                            new BigDecimal(0),
                            couponActiveBuyOneFreeOne.getNum(),
                            userWalletChargeOrder.getPackageUnit(),
                            userWalletChargeOrder.getProvince(),
                            userWalletChargeOrder.getCity(),
                            PayType.WX_JSAPI.getCode(),
                            TimePackOrderFromType.SELFPAY.getType(),
                            timePackageOrderFromName,
                            false,
                            OpenCityType.NOT_OPEN_CITY.getType(),
                            userWalletChargeOrder.getBuyOneActiveId(),
                            TimePackOrderGiveType.GIVE.getType());

                    logger.warn("发现订单有买一送一活动|user_id={}|buyOneActiveId={}，结束赠送月卡创建|赠送订单号={}|赠送结果={}",userWalletChargeOrder.getUserId(),userWalletChargeOrder.getBuyOneActiveId(),giveChargeOrderNo,Objects.nonNull(couponPackage)? true:false);
                    UserWalletChargeOrder userWalletChargeOrderGive = new UserWalletChargeOrder();
                    userWalletChargeOrderGive.setChargeOrderNo(giveChargeOrderNo);
                    userWalletChargeOrderGive.setStatus(UserWalletChargeOrderType.FINISH.getCode());
                    userWalletChargeOrderGive.setUtime(new Date());
                    userWalletChargeOrderService.updateById(userWalletChargeOrderGive);
                }
            }

            //添加流水记录
            if(Objects.nonNull(fee)){
                DateForFeeUtil.createFlow(3,1,2,1,
                        fee,new BigDecimal(userWalletChargeOrder.getFee()),userWalletChargeOrder.getUserId(),
                        CapitalFlowType.SELF_PAID_MONTHLY_RENT.getCode(),false,1);
            }else{
                DateForFeeUtil.createFlow(2,1,1,1,
                        new BigDecimal(0),new BigDecimal(userWalletChargeOrder.getFee()),userWalletChargeOrder.getUserId(),
                        CapitalFlowType.SELF_PAID_MONTHLY_RENT.getCode(),false,1);
            }

            //如果是代理商用户，添加一条账单记录（月卡购买，退款，都会添加）
            agentBillDetailService.addAgentBill(userWalletChargeOrder);
            try {
                // 自费租金积分添加
                IntegralUtil.createIntegralRecords(StrategyKey.MONTHLY_CARD_PURCHASE.getCode(), userWalletChargeOrder.getUserId(), userWalletChargeOrder.getFee().intValue());
            }catch (Exception ex){

            }
        } else if (TradeOrderType.COUPON.getCode().equals(orderType)) {
            //优惠券
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());
            if (userWalletChargeOrder == null) LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            UserWalletChargeOrder userWalletChargeOrderUpdate = new UserWalletChargeOrder();
            userWalletChargeOrderUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
            userWalletChargeOrderUpdate.setStatus(UserWalletChargeOrderType.FINISH.getCode());
            userWalletChargeOrderUpdate.setPayTime(new Date());
            userWalletChargeOrderUpdate.setUtime(new Date());
            boolean flag = userWalletChargeOrderService.updateById(userWalletChargeOrderUpdate);
            logger.warn("优惠券支付回调：{}", flag);
            //插入 user_wallet_use_record
            UserWalletUseRecord userWalletUseRecord = new UserWalletUseRecord();
            userWalletUseRecord.setCtime(new Date());
            userWalletUseRecord.setUtime(new Date());
            userWalletUseRecord.setUsername(userWalletChargeOrder.getUsername());
            userWalletUseRecord.setUserId(userWalletChargeOrder.getUserId());
            userWalletUseRecord.setWalletType(WalletEnum.COUPON.getCode());
            userWalletUseRecord.setWalletName(WalletEnum.COUPON.getName());
            userWalletUseRecord.setOperationType(UserWalletUseEnum.RECHARGE.getCode());
            userWalletUseRecord.setTradeNo(tradeBase.getTradeNo());
            userWalletUseRecord.setFee(userWalletChargeOrder.getFee());
            userWalletUseRecord.setBalance(0d);
            boolean uwurBoo = userWalletUseRecordService.insert(userWalletUseRecord);
            logger.info("用户：{}，购买优惠券记录状态：{}", userWalletChargeOrder.getUserId(), userWalletChargeOrderUpdate.getStatus());
            if (flag && uwurBoo) {
                boolean couponstatus = timePackageOrderService.generateCouponData(userWalletChargeOrder,"双十一活动");
                logger.info("发放用户{}优惠券：{}", userWalletChargeOrder.getUserId(), couponstatus);
            }
            BigDecimal fee = new BigDecimal(userWalletChargeOrder.getFee());//实际支付的金额
            //添加流水记录
            if (Objects.nonNull(fee)) {
                DateForFeeUtil.createFlow(3, 1, 2, 1,
                        fee, new BigDecimal(userWalletChargeOrder.getFee()), userWalletChargeOrder.getUserId(),
                        CapitalFlowType.DOUBLE_ELEVEN_ACTIVITIES.getCode(), false, 1);
            } else {
                DateForFeeUtil.createFlow(2, 1, 1, 1,
                        new BigDecimal(0), new BigDecimal(userWalletChargeOrder.getFee()), userWalletChargeOrder.getUserId(),
                        CapitalFlowType.DOUBLE_ELEVEN_ACTIVITIES.getCode(), false, 1);
            }
            // 自费租金积分添加
            IntegralUtil.createIntegralRecords(StrategyKey.DOUBLE_ELEVEN_ACTIVITIES.getCode(), userWalletChargeOrder.getUserId(), userWalletChargeOrder.getFee().intValue());


        }else if (TradeOrderType.BUY_COUPON.getCode().equals(orderType)) {
            /** 购买优惠券活动订单 */
            //优惠券
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());
            if (userWalletChargeOrder == null) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            }
            UserWalletChargeOrder userWalletChargeOrderUpdate = new UserWalletChargeOrder();
            userWalletChargeOrderUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
            userWalletChargeOrderUpdate.setStatus(UserWalletChargeOrderType.FINISH.getCode());
            userWalletChargeOrderUpdate.setPayTime(new Date());
            userWalletChargeOrderUpdate.setUtime(new Date());
            boolean flag = userWalletChargeOrderService.updateById(userWalletChargeOrderUpdate);
            logger.info("###购买优惠券活动订单 --> 优惠券支付回调：{}", flag);
            //插入 user_wallet_use_record
            UserWalletUseRecord userWalletUseRecord = new UserWalletUseRecord();
            userWalletUseRecord.setCtime(new Date());
            userWalletUseRecord.setUtime(new Date());
            userWalletUseRecord.setUsername(userWalletChargeOrder.getUsername());
            userWalletUseRecord.setUserId(userWalletChargeOrder.getUserId());
            userWalletUseRecord.setWalletType(WalletEnum.COUPON.getCode());
            userWalletUseRecord.setWalletName(WalletEnum.COUPON.getName());
            userWalletUseRecord.setOperationType(UserWalletUseEnum.RECHARGE.getCode());
            userWalletUseRecord.setTradeNo(tradeBase.getTradeNo());
            userWalletUseRecord.setFee(userWalletChargeOrder.getFee());
            userWalletUseRecord.setBalance(0d);
            boolean uwurBoo = userWalletUseRecordService.insert(userWalletUseRecord);
            logger.info("###购买优惠券活动订单 --> 用户：{}，购买优惠券记录状态：{}", userWalletChargeOrder.getUserId(), userWalletChargeOrderUpdate.getStatus());
            if (flag && uwurBoo) {
                boolean couponstatus = timePackageOrderService.generateCouponData(userWalletChargeOrder, "购买优惠券活动");
                logger.info("###购买优惠券活动订单 --> 发放用户{}优惠券：{}", userWalletChargeOrder.getUserId(), couponstatus);
            }
            BigDecimal fee = new BigDecimal(userWalletChargeOrder.getFee());//实际支付的金额
            //添加流水记录
            if (Objects.nonNull(fee)) {
                DateForFeeUtil.createFlow(3, 1, 2, 1,
                        fee, new BigDecimal(userWalletChargeOrder.getFee()), userWalletChargeOrder.getUserId(),
                        CapitalFlowType.BUY_COUPON_ACTIVITIES.getCode(), false, 1);
            } else {
                DateForFeeUtil.createFlow(2, 1, 1, 1,
                        new BigDecimal(0), new BigDecimal(userWalletChargeOrder.getFee()), userWalletChargeOrder.getUserId(),
                        CapitalFlowType.BUY_COUPON_ACTIVITIES.getCode(), false, 1);
            }
            // 自费租金积分添加
            IntegralUtil.createIntegralRecords(StrategyKey.BUY_COUPON_ACTIVITIES.getCode(), userWalletChargeOrder.getUserId(), userWalletChargeOrder.getFee().intValue());

        }else if(TradeOrderType.OVERDUE.getCode().equals(orderType)){
            UserWalletChargeOrder userWalletOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());
            if (userWalletOrder == null) {
                logger.error("====>>>>> 订单orderNo[" + userWalletOrder.getChargeOrderNo() + "]在系统中未找到");
                return false;
            }

            //检查订单的状态是否是未支付
            if (userWalletOrder.getPayTime() != null || UserWalletChargeOrderType.PAYED.getCode().equals(userWalletOrder.getStatus())) {
                logger.warn("====>>>> 订单orderNo[" + userWalletOrder.getChargeOrderNo() + "]的状态为已支付,本次支付回调不做处理");
                return false;
            }

            //检查订单金额是否一致,注:微信回调中的金额单位是分,需要转换为元
            BigDecimal fee = new BigDecimal(userWalletOrder.getFee().toString());
            fee = fee.multiply(new BigDecimal("100"));
            if (fee.compareTo(new BigDecimal(totalFee))!=0) {
                logger.error("====>>>>> 订单orderNo[" + userWalletOrder.getChargeOrderNo() + "]的金额为[" + fee.intValue() + "]与支付回调的金额[" + totalFee + "]的金额不匹配,本次支付回调不做处理");
                return false;
            }

            Date now = new Date();
            userWalletOrder.setPayTime(now);
            //修改订单状态和修改订单支付时间
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.PAYED.getCode());
            //逾期金额清除
            logger.info("查询逾期钱包：用户id=" + userWalletOrder.getUserId());
            EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("user_id", userWalletOrder.getUserId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode());
            AreaUtil.wrapLike(entityWrapper, userWalletOrder.getProvince(), userWalletOrder.getCity());
            UserWallet userWallet = userWalletService.selectOne(entityWrapper);
            if(Objects.isNull(userWallet)){
                logger.info("查询逾期钱包不存在：用户id=" + userWalletOrder.getUserId());
                return false;
            }
            if(new BigDecimal(userWallet.getOverdueMoney().toString()).compareTo(new BigDecimal(userWalletOrder.getFee().toString()))!=0){
                logger.info("查询逾期钱包金额不正确，逾期金额：" + userWallet.getOverdueMoney()+",支付金额："+userWalletOrder.getFee());
                return false;
            }
            userWallet.setOverdueMoney(0d);
            userWallet.setUtime(new Date());
            userWalletService.updateById(userWallet);
            //修改订单状态和修改订单支付时间
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.USING.getCode());
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.FINISH.getCode());

            DateForFeeUtil.createFlow(2, 1, 1, 1,
                    new BigDecimal(0), new BigDecimal(userWalletOrder.getFee()), userWalletOrder.getUserId(),
                    CapitalFlowType.OVERDUE_MONEY_PAY.getCode(), false, 1, userWalletOrder.getCity());

            return true;
        }else if(TradeOrderType.DELAY_DEPOSIT_SERVICE.getCode().equals(orderType)){
            UserWalletChargeOrder userWalletOrder = userWalletChargeOrderService.selectById(tradeBase.getOrderNo());
            if (userWalletOrder == null) {
                logger.error("====>>>>> 订单orderNo[" + userWalletOrder.getChargeOrderNo() + "]在系统中未找到");
                return false;
            }

            //检查订单的状态是否是未支付
            if (userWalletOrder.getPayTime() != null || UserWalletChargeOrderType.PAYED.getCode().equals(userWalletOrder.getStatus())) {
                logger.warn("====>>>> 订单orderNo[" + userWalletOrder.getChargeOrderNo() + "]的状态为已支付,本次支付回调不做处理");
                return false;
            }

            //检查订单金额是否一致,注:微信回调中的金额单位是分,需要转换为元
            BigDecimal fee = new BigDecimal(userWalletOrder.getFee().toString());
            fee = fee.multiply(new BigDecimal("100"));
            if (fee.compareTo(new BigDecimal(totalFee))!=0) {
                logger.error("====>>>>> 订单orderNo[" + userWalletOrder.getChargeOrderNo() + "]的金额为[" + fee.intValue() + "]与支付回调的金额[" + totalFee + "]的金额不匹配,本次支付回调不做处理");
                return false;
            }

            Date now = new Date();
            userWalletOrder.setPayTime(now);
            //修改订单状态和修改订单支付时间
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.PAYED.getCode());
            //添加延押记录
            logger.info("添加延押记录：用户id=" + userWalletOrder.getUserId());
            FeeStandard feeStandard = feeStandardService.getFeeStandard(userWalletOrder.getCity());
            if(Objects.isNull(feeStandard)){
                logger.error("添加延押记录,查询不到城市："+userWalletOrder.getCity()+"的押金记录");
                return false;
            }
            FeeStandardDeposit feeStandardDeposit = feeStandardDepositService.selectOne(new EntityWrapper<FeeStandardDeposit>()
                    .eq("fee_standard_id", feeStandard.getId())
                    .orderBy("ctime", false)
                    .last("LIMIT 1"));
            if(Objects.isNull(feeStandardDeposit)){
                logger.error("添加延押记录,查询不到套餐ID："+feeStandard.getId()+"的梯度押金记录");
                return false;
            }

            //延押天数
            Integer days = feeStandardDeposit.getDays();
            //计算延押时间
            Date date = new Date();
            Calendar c = Calendar.getInstance();
            c.setTime(TimeUtils.addDate(date,days));
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);

            UserDelayDepositRecord userDelayDepositRecord = new UserDelayDepositRecord();
            userDelayDepositRecord.setUserId(userWalletOrder.getUserId());
            userDelayDepositRecord.setStartTime(date);
            userDelayDepositRecord.setEndTime(c.getTime());
            userDelayDepositRecord.setDelayMoney(new BigDecimal(userWalletOrder.getFee()+""));
            userDelayDepositRecord.setDelayDays(new BigDecimal(days));
            userDelayDepositRecord.setChargeOrderNo(userWalletOrder.getChargeOrderNo());
            userDelayDepositRecord.setCtime(date);
            userDelayDepositRecord.setUtime(date);
            userDelayDepositRecord.setProvince(userWalletOrder.getProvince());
            userDelayDepositRecord.setCity(userWalletOrder.getCity());
            userDelayDepositRecordService.insert(userDelayDepositRecord);

            //修改押金类型
            UserWallet userWallet = userWalletService.selectUserWallet(userWalletOrder.getUserId(), WalletEnum.DEPOSIT.getCode(), userWalletOrder.getProvince(), userWalletOrder.getCity());
            userWallet.setDepositType(2);
            userWalletService.updateById(userWallet);

            //修改订单状态和修改订单支付时间
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.USING.getCode());
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.FINISH.getCode());

            //插入 user_wallet_use_record
            UserWalletUseRecord userWalletUseRecord = new UserWalletUseRecord();
            userWalletUseRecord.setCtime(new Date());
            userWalletUseRecord.setUtime(new Date());
            userWalletUseRecord.setUsername(userWalletOrder.getUsername());
            userWalletUseRecord.setUserId(userWalletOrder.getUserId());
            userWalletUseRecord.setWalletType(WalletEnum.DELAY_DEPOSIT_SERVICE.getCode());
            userWalletUseRecord.setWalletName(WalletEnum.DELAY_DEPOSIT_SERVICE.getName());
            userWalletUseRecord.setOperationType(UserWalletUseEnum.DELAY_DEPOSIT_SERVICE.getCode());
            userWalletUseRecord.setTradeNo(tradeBase.getTradeNo());
            userWalletUseRecord.setFee(userWalletOrder.getFee());
            userWalletUseRecord.setBalance(0d);
            userWalletUseRecordService.insert(userWalletUseRecord);

            DateForFeeUtil.createFlow(2, 1, 1, 1,
                    new BigDecimal(0), new BigDecimal(userWalletOrder.getFee()), userWalletOrder.getUserId(),
                    CapitalFlowType.DELAY_DEPOSIT_SERVICE.getCode(), false, 1, userWalletOrder.getCity());

            return true;
        }else if(TradeOrderType.LEASE_CAR.getCode().equals(orderType)){
            /** 车电业务 */
            return leaseCarService.payNotify(tradeBase.getOrderNo(), tradeBase.getTradeNo(), "wxpay");
        }
        return true;
    }


    /**
     * 微信订单退款
     *
     * @param orderNo
     * @return
     */
    public void handleWxRefund(String orderNo) {
        loggerOrder.info("====>>> 订单:{},执行退款操作", orderNo);
        if (ParamUtil.isNullOrEmptyOrZero(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        OrderBase order = orderBaseService.selectById(orderNo);
        if (!(OrderStatus.PAYED.getCode().equals(order.getOrderStatus()) || OrderStatus.REFUNDING.getCode().equals(order.getOrderStatus()))) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }

        TradeBase tradeBase = tradeBaseService.selectOne(new EntityWrapper<TradeBase>()
                .eq("order_type", TradeOrderType.CONSUME.getCode())
                .eq("order_no", orderNo));
        if (Objects.isNull(tradeBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_NOT_EXIST);
        }
        TradeWeixin tradeWeiXin = selectById(tradeBase.getTradeNo());
        if (Objects.isNull(tradeWeiXin)) {
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_WEIXIN_NOT_EXIST);
        }
        try {
            String result = executeWxRefund(order, tradeWeiXin);
            loggerOrder.info("====>>> 订单:{},执行退款结果:{}", orderNo, result);
            Map<String, String> resultMap = WxUtil.parseXmlToMap(result);
            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) {
                orderBaseService.updateOrderStatusAndHandle(order, OrderStatus.REFUNDED.getCode());
            } else {
                orderBaseService.updateOrderStatusAndHandle(order, OrderStatus.REFUND_FAIL.getCode());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    @Transactional
    public ResponseObject prePay(PrePayDto prePayDto, Integer userBrowserAgentType) {
        //预支付前端传过来的是order_no
        ////根据前端的得到的openid获取user
        User user = userService.getCurrentUser();
        // TODO 一个用户对多个公众号时无法唯一确定user_wx_ext是哪一个，所以下面这样取是错的
        // UserWxExt userWxExt = userWxExtService.getByOpenid(user.getOpenid());
        // if (userWxExt != null) {
        //     user.setWxId(userWxExt.getWxId());
        //     user.setOpenid(userWxExt.getOpenid());
        // }

        String orderNo;
        Double fee;
        SysUserExt sysUserExt;
        Map<String, Object> map = null;
        //根据订单号获取订单类型
        Integer orderType = LeaseUtil.getOrderType(prePayDto.getOrderNo());
        //先判断订单类型
        if (orderType.equals(TradeOrderType.CONSUME.getCode())) {//消费订单
            OrderBase orderBase = orderBaseService.selectById(prePayDto.getOrderNo());
            if (ParamUtil.isNullOrEmptyOrZero(orderBase)) {
                LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
            }
            Map<String, Object> result = orderBaseService.checkBeforeOrder(orderBase.getSno(), userBrowserAgentType);
            Boolean canRenew = (Boolean) result.get("canRenew");
            map = prePayForConsumeOrder(prePayDto.getSno(), user.getId(), prePayDto.getPayType(), prePayDto.getOrderNo(), canRenew);
        } else if (orderType.equals(TradeOrderType.CHARGE.getCode())) {//充值订单
            //支付加锁，防止同时多次支付 2020-04-13
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(prePayDto.getOrderNo());
            if (Objects.isNull(userWalletChargeOrder)) {
                LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
            }
            Integer userId = userWalletChargeOrder.getUserId();
            String city = userWalletChargeOrder.getCity();
            Double feeMoney = userWalletChargeOrder.getFee();

            UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("user_id", userId)
                    .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                    .like("city", city)
                    .gt("money", 0)
                    .orderBy("utime", false)
                    .last("LIMIT 1"));
            if(Objects.nonNull(userWallet)){
                loggerOrder.error("订单号{}，用户{}，城市{}，金额{}，押金重复支付", prePayDto.getOrderNo(), userId, city, feeMoney);
                LeaseException.throwSystemException(LeaseExceEnums.PAY_FAILUR);
            }

            String resId = redisService.generateLockId(TradeWeixinServiceImpl.class, userId+"_"+city+"_"+feeMoney.toString());
            boolean isLock = redisService.lock(resId, true, 2, 1);
            if(!isLock){
                loggerOrder.error("订单号{}，用户{}，城市{}，金额{}，获取锁失败重复支付", prePayDto.getOrderNo(), userId, city, feeMoney);
                LeaseException.throwSystemException(LeaseExceEnums.PAY_FAILUR);
            }

            if (!ParamUtil.isNullOrEmptyOrZero(prePayDto.getSno())) {
                map = prePayForChargeOrder(user, prePayDto.getOrderNo(), prePayDto.getSno());
            } else {
                map = prePayForChargeOrder(user, prePayDto.getOrderNo());
            }
        } else if (orderType.equals(TradeOrderType.INSTALL_FEE.getCode())) {   //开城活动
//            map = prePayForInstallFeeOrder(prePayDto.getSno(), prePayDto.getOrderNo(), prePayDto.getPayType());
            loggerOrder.error("用户" + user.getId() + "订单号：" + prePayDto.getOrderNo() + "开城活动订单," + prePayDto.getPayType());
            map = timePackageOrderService.prePayActivity(prePayDto.getOrderNo(), prePayDto.getPayType());
        } else if (orderType.equals(TradeOrderType.TIME_PACKAGE.getCode())) {//包时套餐订单
            //支付加锁，防止同时多次支付 2020-04-13
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(prePayDto.getOrderNo());
            if (Objects.isNull(userWalletChargeOrder)) {
                LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
            }
            Integer userId = userWalletChargeOrder.getUserId();
            String city = userWalletChargeOrder.getCity();
            Double feeMoney = userWalletChargeOrder.getFee();
            String resId = redisService.generateLockId(TradeWeixinServiceImpl.class, userId+"_"+city+"_"+feeMoney.toString());
            boolean isLock = redisService.lock(resId, true, 2, 1);
            if(!isLock){
                loggerOrder.error("订单号{}，用户{}，城市{}，金额{}，获取锁失败重复支付", prePayDto.getOrderNo(), userId, city, feeMoney);
                LeaseException.throwSystemException(LeaseExceEnums.PAY_FAILUR);
            }

            if (!ParamUtil.isNullOrEmptyOrZero(prePayDto.getSno())) {
                map = timePackageOrderService.prePay(prePayDto.getOrderNo(), prePayDto.getPayType(),prePayDto.getSno(),prePayDto.getCouponKey());
            }else{
                EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
                timePackageOrderEntityWrapper.eq("user_id",user.getId()).isNotNull("cabinet_sno").orderBy("utime",false).last("limit 1");
                TimePackageOrder lastTimePackageOrder = timePackageOrderService.selectOne(timePackageOrderEntityWrapper);
                String cabinetSno = null;
                if (Objects.isNull(lastTimePackageOrder)){
                    cabinetSno="10516020398981591568";
                }else{
                    cabinetSno=lastTimePackageOrder.getCabinetSno();
                }

                map = timePackageOrderService.prePay(prePayDto.getOrderNo(), prePayDto.getPayType(),cabinetSno,prePayDto.getCouponKey());

            }
        } else if (orderType.equals(TradeOrderType.COUPON.getCode())) {//优惠券订单
            loggerOrder.info("用户" + user.getId() + "订单号：" + prePayDto.getOrderNo() + "的优惠券订单," + prePayDto.getPayType());
            map = timePackageOrderService.prePayCoupon(prePayDto.getOrderNo(), prePayDto.getPayType());


        }else if (orderType.equals(TradeOrderType.BUY_COUPON.getCode())) {
            /** 购买优惠券 活动 */

            loggerOrder.info("###prePay  创建微信预支付订单   用户：" + user.getId() + "，商户订单号：" + prePayDto.getOrderNo() + ", 支付类型：" + prePayDto.getPayType());
            map = couponBuyActivityService.prePay(prePayDto.getOrderNo(), prePayDto.getPayType());


        } else if(orderType.equals(TradeOrderType.LEASE_CAR.getCode())){
            /** 车电租赁 */
            loggerOrder.info("###prePay  车电租赁  创建微信预支付订单   用户：" + user.getId() + "，商户订单号：" + prePayDto.getOrderNo() + ", 支付类型：" + prePayDto.getPayType());
            map = leaseCarService.prePay(prePayDto.getOrderNo(), prePayDto.getPayType());

        }else {
            loggerOrder.info("订单号：" + prePayDto.getOrderNo() + "的订单的订单类型不存在");
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_TYPE_NOT_EXIST);
        }

        orderNo = String.valueOf(map.get("orderNo"));
        fee = Double.valueOf(map.get("fee") + "");
        sysUserExt = (SysUserExt) map.get("sysUserExt");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }


        //获取微信支付的回调
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);

        logger.info("###prePay  微信回调地址 = {}", callbackUrl);

        TradeBase tradeBase = tradeBaseService.createTrade(orderNo, fee, callbackUrl, prePayDto.getPayType(), orderType);
        //如果是APPWX支付 修改WXappid
        if(prePayDto.getPayType().equals(PayType.WX_APP.getCode())){
            CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
            sysUserExt.setWxAppid(commonSystemConfig.getAppId2());
        }
        //创建tradeWeixin
        createTradeWeixin(tradeBase, sysUserExt);
        if (prePayDto.getPayType() == null) {
            logger.info("prePayDto.getPayType()=" + prePayDto.getPayType() + ",设置默认的 PayType.WX_JSAPI");
            prePayDto.setPayType(PayType.WX_JSAPI.getCode());
        }
        //不同支付类型参数获取
        if (prePayDto.getPayType().equals(PayType.WX_JSAPI.getCode())) {

            return getWxJsapipayInfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else if (prePayDto.getPayType().equals(PayType.WX_H5.getCode())) {

            return getWxH5Payinfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else if (prePayDto.getPayType().equals(PayType.WX_APP.getCode())) {

            return getWxAppPayInfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.PAYTYPE_NULL);
            return null;
        }
    }

    @Override
    @Transactional
    public ResponseObject cardRechargePrePay(PrePayDto prePayDto, Integer userBrowserAgentType) {
        // 根据openid获取user
        User user = userService.getCurrentUser();
        // 根据订单号判断订单类型
        Integer orderType = LeaseUtil.getOrderType(prePayDto.getOrderNo());
        Map<String, Object> map = null;
        if (orderType.equals(TradeOrderType.CARD.getCode())) { // 只处理充值卡订单
            map = prePayForCardOrder(user, prePayDto.getOrderNo());
        } else {
            loggerOrder.error("订单号：" + prePayDto.getOrderNo() + "的订单的订单类型不存在");
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_TYPE_NOT_EXIST);
        }

        String orderNo = String.valueOf(map.get("orderNo"));
        Double fee = Double.valueOf(map.get("fee") + "");
        SysUserExt sysUserExt = (SysUserExt) map.get("sysUserExt");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        //获取微信支付的回调
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);

        TradeBase tradeBase = tradeBaseService.createTrade(orderNo, fee, callbackUrl, PayType.WEIXINPAY.getCode(), orderType);
        //创建tradeWeixin
        createTradeWeixin(tradeBase, sysUserExt);

        // 使用 微信公众号
        return getWxJsapipayInfo(orderNo, fee, user, sysUserExt, tradeBase);

//        //不同支付类型参数获取
//        if (prePayDto.getPayType().equals(PayType.WX_JSAPI.getCode())) {
//            return getWxJsapipayInfo(orderNo, fee, user, sysUserExt, tradeBase);
//        } else if (prePayDto.getPayType().equals(PayType.WX_H5.getCode())) {
//            return getWxH5Payinfo(orderNo, fee, user, sysUserExt, tradeBase);
//        } else {
//            LeaseException.throwSystemException(LeaseExceEnums.PAYTYPE_NULL);
//            return null;
//        }
    }

    private Map<String, Object> prePayForCardOrder(User user, String orderNo) {
        SysUserExt sysUserExt = sysUserExtService.selectOne(new EntityWrapper<SysUserExt>().eq("wx_id", user.getWxId()));
        if (Objects.isNull(sysUserExt)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }
        UserChargeCardOrder cardOrder = userChargeCardOrderService.selectById(orderNo);
        if (Objects.isNull(cardOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }

        //将充值卡订单状态修改为支付中
        userChargeCardOrderService.updateCardOrderStatus(orderNo, OrderStatus.PAYING.getCode());

        //保存到map返回到外面使用
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", cardOrder.getOrderNo());
        map.put("fee", cardOrder.getMoney());
        map.put("sysUserExt", sysUserExt);
        return map;
    }

    private Map<String, Object> prePayForConsumeOrder(String sno, Integer userId, Integer payType, String orderNo, boolean canRent) {

        //支付前再次检查订单情况
        orderBaseService.checkBeforeOrder(sno, ThirdPartyUserType.WEIXIN.getCode());

        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(orderNo);
        if (orderBase == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }

        //查看该用户是否有使用中的订单
//        List<OrderBase> unfinishOrderList = orderBaseService.findByUserIdAndStatus(userId, OrderStatus.USING.getCode());
//        if (unfinishOrderList != null && unfinishOrderList.size() > 0) {
//            LeaseException.throwSystemException(LeaseExceEnums.HAS_UNFINISH_ORDER);
//        }

        orderBase.setPayType(payType);
        orderBase.setUtime(new Date());
        orderBaseService.updateById(orderBase);


       /* Device device = deviceService.getDeviceInfoBySno(sno);
        if (Objects.isNull(device) || DeviceStatus.USING.getCode().equals(device.getWorkStatus()) || DeviceStatus.OFFLINE.getCode().equals(device.getOnlineStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_INUSING_FAIL);
        }*/
        //判断设备是否可用被租赁
        deviceService.checkDeviceIsRenting(sno, canRent);
        //获取设备对应的sysUserExt
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(sno);
        if (Objects.isNull(sysUserExt)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        //兼容支付中也可以支付
        if (orderBase.getOrderStatus().equals(OrderStatus.PAYING.getCode())) {
            orderBase.setOrderStatus(OrderStatus.INIT.getCode());
        }
        //修改订单状态为支付中
        orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.PAYING.getCode());
        //保存到map返回到外面使用
        sysUserExt.setWxPayBody("消费");
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", orderBase.getOrderNo());
        map.put("fee", orderBase.getAmount());
        map.put("sysUserExt", sysUserExt);

        //记录固定资产的状态
        eventUtil.publish(orderBase, OrderStatus.PAYING.getCode(), EventDeviceStatusTypeEnum.USER_OPERATION, "支付中");
        return map;
    }

    private Map<String, Object> prePayForInstallFeeOrder(String sno, String orderNo, Integer payType) {
        InstallFeeOrder order = installFeeOrderService.selectById(orderNo);
        if (order == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        InstallFeeOrder forUpdate = new InstallFeeOrder();
        forUpdate.setOrderNo(order.getOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setUtime(new Date());
        installFeeOrderService.updateById(forUpdate);
        installFeeOrderService.changeStatus(order, OrderStatus.PAYING);
        //获取设备对应的sysUserExt
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(sno);
        if (Objects.isNull(sysUserExt)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        //保存到map返回到外面使用
        sysUserExt.setWxPayBody("初装费");
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", order.getOrderNo());
        map.put("fee", order.getFee());
        map.put("sysUserExt", sysUserExt);
        return map;
    }


    @Deprecated
    @Override
    public ResponseObject prePay(PrePayDto prePayDto) {
        Map<String, Object> judgeMap = orderBaseService.checkBeforeOrder(prePayDto.getSno(), ThirdPartyUserType.WEIXIN.getCode());
        Boolean canRenew = (Boolean) judgeMap.get("canRenew");////根据前端的得到的openid获取user
        User user = userService.getCurrentUser();
        String orderNo;
        Double fee;
        SysUserExt sysUserExt;
        Map<String, Object> map = null;
        //根据订单号获取订单类型
        Integer orderType = LeaseUtil.getOrderType(prePayDto.getOrderNo());
        //先判断订单类型
        if (orderType.equals(TradeOrderType.CONSUME.getCode())) {//消费订单
            map = prePayForConsumeOrder(prePayDto.getSno(), user.getId(), prePayDto.getPayType(), prePayDto.getOrderNo(), canRenew);
//            //查看该用户是否有使用中的订单
//            List<OrderBase> unfinishOrderList = orderBaseService.findByUserIdAndStatus(user.getId(), OrderStatus.USING.getCode());
//            if (unfinishOrderList != null && unfinishOrderList.size() > 0) {
//                LeaseException.throwSystemException(LeaseExceEnums.HAS_UNFINISH_ORDER);
//            }
        } else if (orderType.equals(TradeOrderType.CHARGE.getCode())) {//充值订单
            map = prePayForChargeOrder(user, prePayDto.getOrderNo());
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        orderNo = String.valueOf(map.get("orderNo"));
        fee = Double.valueOf(map.get("fee") + "");
        sysUserExt = (SysUserExt) map.get("sysUserExt");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        //程序跑到这里，orderNo和fee都不能为空
        //根据orderBase创建tradeBase,tradeWeixin
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);
        TradeBase tradeBase = tradeBaseService.createTrade(orderNo, fee, callbackUrl, PayType.WEIXINPAY.getCode(), orderType);
        //创建tradeWeixin
        createTradeWeixin(tradeBase, sysUserExt);
        return getWxJsapipayInfo(orderNo, fee, user, sysUserExt, tradeBase);
    }


    /**
     * 不带设备序列的充值下单
     *
     * @param user
     * @param orderNo
     * @return
     */
    private Map<String, Object> prePayForChargeOrder(User user, String orderNo) {
        SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
        if (Objects.isNull(sysUserExt)) {
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_ID_IS_NULL);
        }
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(orderNo);
        if (Objects.isNull(userWalletChargeOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        if (userWalletChargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {
            sysUserExt.setWxPayBody("押金");
        }else if (userWalletChargeOrder.getWalletType().equals(WalletEnum.BALENCE.getCode())) {
            sysUserExt.setWxPayBody("充值");
        }
        //将订单状态修改为支付中
        userWalletChargeOrderService.updateChargeOrderStatus(orderNo, UserWalletChargeOrderType.PAYING.getCode());

        //保存到map返回到外面使用
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());
        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        return map;
    }

    /**
     * 带设备序列号充值下单
     *
     * @param user
     * @param orderNo
     * @param sno
     * @return
     */
    private Map<String, Object> prePayForChargeOrder(User user, String orderNo, String sno) {
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(sno);
        if (Objects.isNull(sysUserExt)) {
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_ID_IS_NULL);
        }
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(orderNo);
        if (Objects.isNull(userWalletChargeOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        if (userWalletChargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {
            sysUserExt.setWxPayBody("押金");
        }else if (userWalletChargeOrder.getWalletType().equals(WalletEnum.BALENCE.getCode())) {
            sysUserExt.setWxPayBody("充值");
        }

        //将订单状态修改为支付中
        userWalletChargeOrderService.updateChargeOrderStatus(orderNo, UserWalletChargeOrderType.PAYING.getCode());

        //保存到map返回到外面使用
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());
        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        return map;
    }
    @Override
    public boolean queryOrderPayStatus(String orderNo) {
        if (ParamUtil.isNullOrEmptyOrZero(orderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(orderNo);
        if (orderBase == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        if (!orderBase.getOrderStatus().equals(OrderStatus.PAYING.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        }
       /* //检查用户是否有使用中的订单
        if (orderBaseService.getUsingOrderByUserIdentify(orderBase.getUserId() + "") != null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT);
        }*/

        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(orderBase.getSno());
        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }

        //订单已支付,修改订单状态为已支付
        if (executeWxOrderQuery(orderBase, sysUserExt)) {
            orderBaseService.updateOrderStatusAndHandle(orderBase, OrderStatus.PAYED.getCode());
            eventUtil.publish(orderBase, EventDeviceStatusTypeEnum.USER_OPERATION, "支付成功");
            return true; //订单未支付,修改为失败状态
        } else {
            orderBase.setOrderStatus(OrderStatus.FAIL.getCode());
            orderBase.setUtime(new Date());
            orderBaseService.updateById(orderBase);
            eventUtil.publish(orderBase, EventDeviceStatusTypeEnum.USER_OPERATION, "支付失败");
            return false;
        }
    }

    @Override
    public boolean queryOrderPayStatus2(String orderNo) {
        TradeBase tradeBase = tradeBaseService.selectOne(new EntityWrapper<TradeBase>().eq("order_no",orderNo));
        if(Objects.isNull(tradeBase)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);

        }
        TradeWeixin tradeWeixin = selectOne(new EntityWrapper<TradeWeixin>().eq("trade_no",tradeBase.getTradeNo())
                .orderBy("trade_no",false).last("limit 1"));
        if(Objects.isNull(tradeWeixin)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        OrderBase orderBase = new OrderBase();
        orderBase.setOrderNo(orderNo);
        orderBase.setPayType(2);
        SysUserExt sysUserExt = new SysUserExt();
        sysUserExt.setWxAppid(tradeWeixin.getAppid());
        sysUserExt.setWxParenterId(tradeWeixin.getMchId());
        sysUserExt.setWxPartnerSecret(SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret());//商户秘钥
        //订单已支付,修改订单状态为已支付
        if (executeWxOrderQuery(orderBase, sysUserExt)) {
            //影响回调修改订单状态，注释掉
//            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(orderNo);
//            userWalletChargeOrder.setStatus(5);
//            userWalletChargeOrderService.updateById(userWalletChargeOrder);
//            tradeBase.setStatus(2);
//            tradeBaseService.updateById(tradeBase);
            return true;
            //订单未支付,修改为失败状态
        } else {
//            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(orderNo);
//            userWalletChargeOrder.setStatus(4);
//            userWalletChargeOrderService.updateById(userWalletChargeOrder);
//            tradeBase.setStatus(3);
//            tradeBaseService.updateById(tradeBase);
            return false;
        }
    }

    public boolean executeWxOrderQuery(OrderBase orderBase, SysUserExt sysUserExt) {

        if (orderBase.getPayType().equals(PayType.WX_H5.getCode())
                || orderBase.getPayType().equals(PayType.WX_JSAPI.getCode())
                || orderBase.getPayType().equals(PayType.WX_APP.getCode())) {
//            TradeWeixin tradeWeixin = tradeWeixinDao.selectLastTrade(orderBase.getOrderNo());

            String nonce_str = System.currentTimeMillis() + "";
            SortedMap<String, String> packageParams = new TreeMap<>();
            packageParams.put("appid", sysUserExt.getWxAppid());
            packageParams.put("mch_id", sysUserExt.getWxParenterId());
            packageParams.put("nonce_str", nonce_str);
            packageParams.put("out_trade_no", orderBase.getOrderNo());

            String sign = SignUtils.createSign(packageParams, sysUserExt.getWxPartnerSecret());
            String postDataXML = "<xml>" +
                    "<appid>" + sysUserExt.getWxAppid() + "</appid>" +
                    "<mch_id>" + sysUserExt.getWxParenterId() + "</mch_id>" +
                    "<nonce_str>" + nonce_str + "</nonce_str>" +
                    "<sign>" + sign + "</sign>" +
                    "<out_trade_no>" + orderBase.getOrderNo() + "</out_trade_no>" +
                    "</xml>";
            logger.info("查询支付状态xml:"+postDataXML);
            HttpPost httpPost = new HttpPost("https://api.mch.weixin.qq.com/pay/orderquery");
            CloseableHttpClient httpClient = HttpClients.createDefault();

            //得指明使用UTF-8编码，否则到API服务器XML的中文不能被成功识别
            StringEntity postEntity = new StringEntity(postDataXML, "UTF-8");
            httpPost.addHeader("Content-Type", "text/xml");
            httpPost.setEntity(postEntity);
            try {
                HttpResponse response = httpClient.execute(httpPost);
                HttpEntity entity = response.getEntity();

                String responseContent = EntityUtils.toString(entity, "UTF-8");

                logger.info(responseContent);

                //将从API返回的XML数据映射到Java对象 getObjectFromXML(String xml, Class tClass)
                XStream xStreamForResponseData = new XStream();
                xStreamForResponseData.ignoreUnknownElements();//暂时忽略掉一些新增的字段
                xStreamForResponseData.alias("xml", WxMpQueryResult.class);
                WxMpQueryResult wxMpQueryResult = (WxMpQueryResult) xStreamForResponseData.fromXML(responseContent);

                if (wxMpQueryResult != null) {
                    if (wxMpQueryResult.getReturn_code().equals("FAIL")) {
                        LeaseException.throwSystemException(LeaseExceEnums.WX_ORDER_QUERY_FAIL);
                    } else {
                        if (wxMpQueryResult.getResult_code().equals("SUCCESS")) {
                            if (wxMpQueryResult.getTrade_state().equals("NOTPAY")) {
                                return false;
                            } else if (wxMpQueryResult.getTrade_state().equals("SUCCESS")) {
                                return true;
                            }
                        }
                    }

                }
                return false;
            } catch (IOException e) {
                e.printStackTrace();
                logger.error("get wxprepayId io error!", e);
            } catch (Exception e) {
                logger.error("get wxprepayId error! ", e);
            }

        }

        return false;
    }

    private String executeWxRefund(OrderBase order, TradeWeixin tradeWeixin) throws Exception {
        if (!redisService.containWxConfig(order.getSysUserId() + "")) {
            return null;
        }
        // SysUserExt sysUserExt = JSONObject.parseObject(redisService.getWxConfig(order.getSysUserId() + ""), SysUserExt.class);
        //redis里面的数据不准，还是从数据库找吧
        SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(order.getSno());

        return executeRefund(order, tradeWeixin, sysUserExt);
    }

    private String executeRefund(OrderBase order, TradeWeixin tradeWeixin, SysUserExt sysUserExt) throws Exception {
        Integer totalFee = (int) Math.round((order.getAmount() * 100));
        //如果有传月卡退款金额，这取退款金额，反之取总额
        Integer refundFee;
        if(Objects.nonNull(order.getRefund())){
            refundFee = (int) Math.round((order.getRefund().doubleValue() * 100));
        } else {
            refundFee = totalFee;
        }
        String outRefundNo = order.getOrderNo() + "00";
        String transaction_id = tradeWeixin.getTransactionId();
        String nonce_str = System.currentTimeMillis() + "";


        SortedMap<String, String> packageParams = new TreeMap<>();
        packageParams.put("appid", sysUserExt.getWxAppid());
        packageParams.put("mch_id", sysUserExt.getWxParenterId());
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("out_refund_no", outRefundNo);
        packageParams.put("transaction_id", transaction_id);

        packageParams.put("total_fee", totalFee.toString());
        packageParams.put("refund_fee", refundFee.toString());

        String sign = SignUtils.createSign(packageParams, sysUserExt.getWxPartnerSecret());
        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<appid>" + sysUserExt.getWxAppid() + "</appid>" +
                "<mch_id>" + sysUserExt.getWxParenterId() + "</mch_id>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<sign>" + sign + "</sign>" +
                "<transaction_id>" + transaction_id + "</transaction_id>" +
                "<out_refund_no>" + outRefundNo + "</out_refund_no>" +
                "<total_fee>" + totalFee + "</total_fee>" +
                "<refund_fee>" + refundFee + "</refund_fee>" +
                "</xml>";

        String wxCertPath = sysUserExt.getWxCertPath();
        if (StringUtils.isBlank(wxCertPath)) {
            wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getWxCertDirectoryPath().trim();
        }
        //micheal add for local debug begin
//        String rootPath = System.getProperty("user.dir");
//        String wxCertPath = rootPath +File.separator+"gizwits-lease-app"+ File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "apiclient_cert.p12";
        //micheal add for local debug end

        String result = HttpUtil.executeBySslPost("https://api.mch.weixin.qq.com/secapi/pay/refund"
                , postDataXML
                , wxCertPath, sysUserExt.getWxParenterId().trim());

        if (ParamUtil.isNullOrEmptyOrZero(result)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
        }
        return result;
    }

    @Override
    public void createTradeWeixin(TradeBase tradeBase, SysUserExt sysUserExt) {
        //创建tradeWeixin
        TradeWeixin tradeWeixin = new TradeWeixin();
        tradeWeixin.setTradeNo(tradeBase.getTradeNo());
        tradeWeixin.setMchId(sysUserExt.getWxParenterId());
        tradeWeixin.setBody(sysUserExt.getWxPayBody());
        tradeWeixin.setAppid(sysUserExt.getWxAppid());
        insertOrUpdate(tradeWeixin);
    }

    @Override
    public void refund(OrderBase orderBase, TradeBase tradeBase) {
        logger.info("[refund].orderNo={},tradeNo={}", orderBase.getOrderNo(), tradeBase.getTradeNo());
        TradeWeixin tradeWeiXin = tradeWeixinDao.selectById(tradeBase.getTradeNo());
        if (Objects.isNull(tradeWeiXin)) {
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_WEIXIN_NOT_EXIST);
        }

        String result = null;
        try {
            result = executeWxRefund(orderBase, tradeWeiXin);
        } catch (Exception e) {
            logger.error("tradeNo=" + tradeBase.getTradeNo(), e);
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_FAIL);
        }
        loggerOrder.info("[refund].orderNo={},tradeNo={},response={}", orderBase.getOrderNo(), tradeBase.getTradeNo(), result);
        Map<String, String> resultMap = WxUtil.parseXmlToMap(result);
        if (!"SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) {
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_FAIL);
        }
    }

    @Override
    public boolean handleChargeRefund(String chargeOrderNo) {
        UserWalletChargeOrder chargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);

        if (Objects.isNull(chargeOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        logger.info("====>>> 押金订单:{},开始执行退款,是否可退：{}", chargeOrderNo,chargeOrder.getIsrefund());
        if (chargeOrder.getStatus().equals(OrderStatus.REFUNDED.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_HAS_REFUND);
        }
        if(!chargeOrder.getIsrefund()){
            //双十一活动
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_METHOD_NOT_SUPPORT);
        }


        OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("user_id",chargeOrder.getUserId()).eq("order_status",OrderStatus.USING.getCode()));
        if (!ParamUtil.isNullOrEmptyOrZero(orderBase)){
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_UNSUPPORT);
        }

        TradeBase tradeBase = tradeBaseService.selectOne(new EntityWrapper<TradeBase>()
                .eq("order_type", TradeOrderType.CHARGE.getCode())
                .eq("order_no", chargeOrder.getChargeOrderNo()));
        if (Objects.isNull(tradeBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_NOT_EXIST);
        }

        //退款金额从订单金额修改成钱包押金金额   jw  2020-02-27
        //判断钱包押金金额是否正常
        UserWallet userWallet = userWalletService.selectUserWallet(chargeOrder.getUserId(),WalletEnum.DEPOSIT.getCode(),chargeOrder.getProvince(),chargeOrder.getCity());
        if(userWallet.getOverdueMoney()>=userWallet.getMoney()){
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }
        Double refundMoney = userWallet.getMoney() - userWallet.getOverdueMoney();
        if(ParamUtil.isNullOrEmptyOrZero(refundMoney)){
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }
        if(refundMoney.compareTo(chargeOrder.getFee()) > 0){
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }

        //申请退款就清掉老数据押金不足额用户ID   2020-05-08
        UserWalletIgnore userWalletIgnore = userWalletIgnoreService.selectOne(new EntityWrapper<UserWalletIgnore>()
                .eq("user_id", chargeOrder.getUserId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.nonNull(userWalletIgnore)){
            userWalletIgnore.setIsDeleted(DeleteStatus.DELETED.getCode());
            userWalletIgnore.setUtime(new Date());
            userWalletIgnoreService.updateById(userWalletIgnore);
        }

        userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUNDING.getCode());
        try {
            OrderBase order = new OrderBase();
            order.setOrderNo(chargeOrder.getChargeOrderNo());
            order.setOrderStatus(chargeOrder.getStatus());
            order.setAmount(chargeOrder.getFee());
            BigDecimal refund = BigDecimal.valueOf(refundMoney);
            order.setRefund(refund);
            SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
            chargeOrder.setRefundFee(refund.doubleValue());
            //判断订单时间在配置之后，就使用新配置
            Date nowTime = chargeOrder.getCtime();
            Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
            if(nowTime.after(newTime)){
                String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
                String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
                String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
                sysUserExt.setWxParenterId(mchId);
                sysUserExt.setWxPartnerSecret(partnerSecret);
                sysUserExt.setWxCertPath(wxCertPath);
            }

            //判断支付类型进行退款   2020-02-24
            Map<String, String> resultMap = new HashMap<String, String>();

            Integer type = tradeBase.getTradeType();
            if(type.equals(PayType.ALIPAY.getCode())){
                resultMap = tradeAlipayService.refund2(order, tradeBase);
                logger.info("====>>> 押金订单:{},执行退款结果:{}", chargeOrder, resultMap.toString());
            }else if(type.equals(PayType.MEITUAN.getCode())){
                logger.info("====>>> 美团押金订单:{}", chargeOrder);
                return false;
            }else{
                TradeWeixin tradeWeiXin = selectById(tradeBase.getTradeNo());
                if (Objects.isNull(tradeWeiXin)) {
                    LeaseException.throwSystemException(LeaseExceEnums.TRADE_WEIXIN_NOT_EXIST);
                }

                String result = executeRefund(order, tradeWeiXin, sysUserExt);
                logger.info("====>>> 押金订单:{},执行退款结果:{}", chargeOrder, result);
                resultMap = WxUtil.parseXmlToMap(result);
            }

            chargeOrder.setResultCode(resultMap.get("result_code"));
            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) {
                logger.info("====>>> 返回结果:{}", resultMap.get("result_code"));
                chargeOrder.setRemake("退押金成功,退款金额：" + refundMoney);
                userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUNDED.getCode());
                //更新押金钱包金额
//                if (!ParamUtil.isNullOrEmptyOrZero(userWallet)&&userWallet.getMoney().compareTo(chargeOrder.getFee())>=0){
//                    userWalletService.updateMoney(userWallet.getUserId(),chargeOrder.getFee(),0d,UserWalletUseEnum.REFUND.getCode(),tradeBase.getTradeNo());
//                    logger.info("更新钱包余额 userWallet：[{}],balance :[{}]",userWallet.getId(),userWallet.getMoney());
//                }
                userWalletService.updateMoney(userWallet.getUserId(),userWallet.getMoney(),0d,UserWalletUseEnum.REFUND.getCode(),tradeBase.getTradeNo());
                logger.info("更新钱包余额 userWallet：[{}],balance :[{}]",userWallet.getId(),userWallet.getMoney());
                eventUtil.publish(order, EventDeviceStatusTypeEnum.USER_OPERATION, "退押金成功");

            } else {
                //TODO 退款结果,只做更新
                if (resultMap.containsKey("err_code_des")) {
                    chargeOrder.setRemake(resultMap.get("err_code_des"));
                }

                userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUND_FAIL.getCode());
                OrderBase failOrder = new OrderBase();
                BeanUtils.copyProperties(order, failOrder);
                failOrder.setOrderStatus(OrderStatus.REFUND_FAIL.getCode());
                eventUtil.publish(failOrder, EventDeviceStatusTypeEnum.USER_OPERATION, "退押金失败");
                //TODO记录失败原因
                logger.info("失败原因 err_code_des：[{}]",resultMap.get("err_code_des"));

                LeaseException.throwSystemException(LeaseExceEnums.REFUND_FAIL);
                return false;
            }

            return true;
        } catch (Exception ex) {
            logger.error("退款失败", ex);
            userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUND_FAIL.getCode());
        }

        return false;
    }

    /**
     * 部分退款
     * @param chargeOrderNo 原商品订单号
     * @param refundFee     退款金额
     * @return
     */
    @Override
    public boolean handleChargeRefundPart(String chargeOrderNo,BigDecimal refundFee,boolean isZhaohui){

        UserWalletChargeOrder chargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);
        Integer status = OrderStatus.REFUNDED.getCode();
        if(isZhaohui){
            status = OrderStatus.LOSE_REMAND.getCode();
        }
        if (Objects.isNull(chargeOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        logger.info("====>>> 押金订单:{},开始执行部分退款,是否可退：{}", chargeOrderNo,chargeOrder.getIsrefund());
        if(!chargeOrder.getIsrefund()){
            //双十一活动
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_METHOD_NOT_SUPPORT);
        }

        if (chargeOrder.getStatus().equals(OrderStatus.REFUNDED.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_HAS_REFUND);
        }
        if(!isZhaohui) {
            OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("user_id", chargeOrder.getUserId()).eq("order_status", OrderStatus.USING.getCode()));
            if (!ParamUtil.isNullOrEmptyOrZero(orderBase)) {
                LeaseException.throwSystemException(LeaseExceEnums.REFUND_UNSUPPORT);
            }
        }
        TradeBase tradeBase = tradeBaseService.selectOne(new EntityWrapper<TradeBase>()
                .eq("order_type", TradeOrderType.CHARGE.getCode())
                .eq("order_no", chargeOrder.getChargeOrderNo()));
        if (Objects.isNull(tradeBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_NOT_EXIST);
        }
        userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUNDING.getCode());
        try {
            if(refundFee.doubleValue()==0){
                chargeOrder.setRemake("退部分押金成功:" + refundFee.doubleValue() + "元");
                userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, status);
                //更新押金钱包金额
                UserWallet userWallet = userWalletService.selectUserWallet(chargeOrder.getUserId(),WalletEnum.DEPOSIT.getCode(),chargeOrder.getProvince(),chargeOrder.getCity());
                if (!ParamUtil.isNullOrEmptyOrZero(userWallet)&&userWallet.getMoney().compareTo(refundFee.doubleValue())>=0){
                    userWalletService.updateMoney(userWallet.getUserId(),refundFee.doubleValue(),0d,UserWalletUseEnum.REFUND.getCode(),tradeBase.getTradeNo());
                    logger.info("更新钱包余额 userWallet：[{}],balance :[{}]",userWallet.getId(),userWallet.getMoney());
                }

                return true;
            }
            OrderBase order = new OrderBase();
            order.setOrderNo(chargeOrder.getChargeOrderNo());
            order.setOrderStatus(chargeOrder.getStatus());
            order.setAmount(chargeOrder.getFee());//设置订单总金额
            order.setRefund(refundFee);///设置退款金额
            SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
            chargeOrder.setRefundFee(refundFee.doubleValue());
            //判断订单时间在配置之后，就使用新配置
            Date nowTime = chargeOrder.getCtime();
            Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
            if(nowTime.after(newTime)){
                String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
                String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
                String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
                sysUserExt.setWxParenterId(mchId);
                sysUserExt.setWxPartnerSecret(partnerSecret);
                sysUserExt.setWxCertPath(wxCertPath);
            }

            //判断支付类型进行退款   2020-02-24
            Map<String, String> resultMap = new HashMap<String, String>();

            Integer type = tradeBase.getTradeType();
            if(type.equals(PayType.ALIPAY.getCode())){
                resultMap = tradeAlipayService.refund2(order, tradeBase);
                logger.info("====>>> 押金订单:{},执行退款结果:{}", chargeOrder, resultMap.toString());
            }else if(type.equals(PayType.MEITUAN.getCode())){
                logger.info("====>>> 美团押金订单:{}", chargeOrder);
                return false;
            }else{
                TradeWeixin tradeWeiXin = selectById(tradeBase.getTradeNo());
                if (Objects.isNull(tradeWeiXin)) {
                    LeaseException.throwSystemException(LeaseExceEnums.TRADE_WEIXIN_NOT_EXIST);
                }

                String result = executeRefund(order, tradeWeiXin, sysUserExt);
                logger.info("====>>> 押金订单:{},执行退款结果:{}", chargeOrder, result);
                resultMap = WxUtil.parseXmlToMap(result);
            }

            chargeOrder.setResultCode(resultMap.get("result_code"));
            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) {
                logger.info("====>>> 返回结果:{}", resultMap.get("result_code"));
                chargeOrder.setRemake("退部分押金成功:" + refundFee.doubleValue() + "元");
                userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, status);
                //更新押金钱包金额
                UserWallet userWallet = userWalletService.selectUserWallet(chargeOrder.getUserId(),WalletEnum.DEPOSIT.getCode(),chargeOrder.getProvince(),chargeOrder.getCity());
                if (!ParamUtil.isNullOrEmptyOrZero(userWallet)&&userWallet.getMoney().compareTo(refundFee.doubleValue())>=0){
                    userWalletService.updateMoney(userWallet.getUserId(),refundFee.doubleValue(),0d,UserWalletUseEnum.REFUND.getCode(),tradeBase.getTradeNo());
                    logger.info("更新钱包余额 userWallet：[{}],balance :[{}]",userWallet.getId(),userWallet.getMoney());
                }
                eventUtil.publish(order, EventDeviceStatusTypeEnum.USER_OPERATION, "退部分押金成功"
                        + refundFee.doubleValue() + "元");

            } else {
                //TODO 退款结果,只做更新
                if (resultMap.containsKey("err_code_des")) {
                    chargeOrder.setRemake(resultMap.get("err_code_des"));
                }
                userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUND_FAIL.getCode());
                OrderBase failOrder = new OrderBase();
                BeanUtils.copyProperties(order, failOrder);
                failOrder.setOrderStatus(OrderStatus.REFUND_FAIL.getCode());
                eventUtil.publish(failOrder, EventDeviceStatusTypeEnum.USER_OPERATION, "退押金失败");
                //TODO记录失败原因
                logger.info("失败原因 err_code_des：[{}]",resultMap.get("err_code_des"));
                return false;
            }

            return true;
        } catch (Exception ex) {
            logger.error("退款失败", ex);
            userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUND_FAIL.getCode());
        }

        return false;
    }
    /**
     * 月卡退款接口
     * @param orderNo 月卡号
     * @return
     */
    @Override
    public boolean retreatTimePackage(String orderNo) {
        User currentUser = userService.getCurrentUser();
        if(Objects.isNull(orderNo)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        TimePackageOrder timePackageOrder = timePackageOrderService.getTimePackageOrder(orderNo);

        //存取月卡原始状态，判断是否激活剩余月卡
        Integer timePackageOrderStutas = timePackageOrder.getActiveStatus();
        logger.info("====>>> 用户:{},月卡号:{},开始执行月租退款,是否可退：{}", timePackageOrder.getUserId(),timePackageOrder.getOrderNo(),timePackageOrder.getIsrefund());
        if(Objects.isNull(timePackageOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.DONT_TIME_PACKAGE_ORDER);
        }
        if(!timePackageOrder.getIsrefund()){
            //双十一活动
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_METHOD_NOT_SUPPORT);
        }
        //企业代缴
        if(TimePackOrderFromType.COMPANYPAY.getType().equals(timePackageOrder.getFormType())){
            LeaseException.throwSystemException(LeaseExceEnums.ENTERPRISE_TIME_PACKAGE_ORDER);
        }
        //优惠券
        if(TimePackOrderFromType.COUPON.getType().equals(timePackageOrder.getFormType())){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_TIME_PACKAGE_ORDER);
        }
        //冻结月卡
        if(TimePackageOrderActiveStatus.FREEZE.getCode().equals(timePackageOrder.getActiveStatus())){
            LeaseException.throwSystemException(LeaseExceEnums.BLOCKED);
        }
        //月卡新规则之后的月卡，判断充值单是否存在     ///////后期加上判断，现在旧月卡没有 UserWalletChargeOrder
        UserWalletChargeOrder chargeOrder = userWalletChargeOrderService.selectById(orderNo);
        /*if (Objects.isNull(chargeOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }*/
        //判断是否重复退款
        if (/*chargeOrder.getStatus().equals(OrderStatus.REFUNDED.getCode()) ||*/ OrderStatus.REFUNDED.getCode().equals(timePackageOrder.getStatus())
             || TimePackageOrderActiveStatus.EXPIRED.getCode().equals(timePackageOrder.getActiveStatus()) ) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_HAS_REFUND);
        }
        //
        TimePackageBlocked timePackageBlocked = timePackageOrderBlockedService.selectOne(new EntityWrapper<TimePackageBlocked>()
                .eq("order_no", timePackageOrder.getOrderNo())
                .last("limit 1"));
        if(Objects.nonNull(timePackageBlocked)){
            LeaseException.throwSystemException(LeaseExceEnums.DISSATISFY);
        }

        //是否有使用中订单
        OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                .eq("user_id", timePackageOrder.getUserId())
                .eq("order_status", OrderStatus.USING.getCode())
        );
        if (!ParamUtil.isNullOrEmptyOrZero(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_UNSUPPORT);
        }
        //判断交易单是否存在
        TradeBase tradeBase = tradeBaseService.selectOne(new EntityWrapper<TradeBase>()
                .eq("order_type", TradeOrderType.TIME_PACKAGE.getCode())
                .eq("order_no", timePackageOrder.getOrderNo()));
        if (Objects.isNull(tradeBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.TRADE_NOT_EXIST);
        }

        //退款金额
        BigDecimal reFee = timePackageOrder.getFee();//默认为月卡实际金额
        //成功与否状态
        boolean flag = true;
        /**
         * 新规则
         * 判断月卡是否激活
         * 1、已激活月卡，按规则退
         * 2、未激活月卡，退全款
         * 退款操作
         * 1、修改user_wallet_charge_order,改为退款成功/已失效、退款失败
         * 2、插入user_wallet_use_record一条数据
         */
        //解冻返回的月卡
//        EntityWrapper<TimePackageOrder> entityWrapper = new EntityWrapper<>();
//        entityWrapper.eq("pre_order_no",timePackageOrder.getOrderNo())
//                .eq("form_type",TimePackOrderFromType.BLOCKED.getCode());
//        TimePackageOrder blockedPackage = timePackageOrderService.selectOne(entityWrapper);
        //月卡价格
        BigDecimal fee = timePackageOrder.getFee();
        if (TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrder.getActiveStatus())) { //当前月卡为使用中的月卡
            //有效时间
            Date validTime = timePackageOrder.getValidTime();
            //月卡总天数
            int num = timePackageOrder.getNum();
            reFee = timePackageOrderService.countMomey(validTime, num, fee);
        } else if (TimePackageOrderActiveStatus.INACTIVATED.getCode().equals(timePackageOrder.getActiveStatus())) { //当前//未激活的月卡
            reFee = fee;
        }
        try {
            //设置user_wallet_charge_order为退款中
            if(Objects.nonNull(chargeOrder)){
                userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUNDING.getCode());
            }
            //操作退款
            OrderBase order = new OrderBase();
            order.setOrderNo(timePackageOrder.getOrderNo());
            order.setOrderStatus(timePackageOrder.getStatus());
            order.setAmount(fee.doubleValue());
            order.setRefund(reFee);
            SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
            chargeOrder.setRefundFee(reFee.doubleValue());
            //判断订单时间在配置之后，就使用新配置
            Date nowTime = chargeOrder.getCtime();
            Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
            if(nowTime.after(newTime)){
                String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
                String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
                String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
                sysUserExt.setWxParenterId(mchId);
                sysUserExt.setWxPartnerSecret(partnerSecret);
                sysUserExt.setWxCertPath(wxCertPath);
            }
            //判断支付类型进行退款   2020-02-24
            Map<String, String> resultMap = new HashMap<String, String>();

            Integer type = tradeBase.getTradeType();
            if(type.equals(PayType.ALIPAY.getCode())){
                resultMap = tradeAlipayService.refund2(order, tradeBase);
                logger.info("====>>> 用户:{}，月卡号：{}，执行支付宝月租退款结果:{}",timePackageOrder.getUserId(), timePackageOrder.getOrderNo(), resultMap.toString());
            }else if(type.equals(PayType.MEITUAN.getCode())){
                logger.info("====>>> 美团月卡订单:{}", chargeOrder);
                return false;
            }else{
                //判断微信交易单是否存在
                TradeWeixin tradeWeiXin = selectById(tradeBase.getTradeNo());
                if (Objects.isNull(tradeWeiXin)) {
                    LeaseException.throwSystemException(LeaseExceEnums.TRADE_WEIXIN_NOT_EXIST);
                }

                String result = executeRefund(order, tradeWeiXin, sysUserExt);
                logger.info("====>>> 用户:{}，月卡号：{}，执行微信月租退款结果:{}",timePackageOrder.getUserId(), timePackageOrder.getOrderNo(), result);
                resultMap = WxUtil.parseXmlToMap(result);
            }
            //退款记录对象
            UserWalletUseRecord userWalletUseRecord = new UserWalletUseRecord();
            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) { //成功
                //设置user_wallet_charge_order为已退款
                if(Objects.nonNull(chargeOrder)) {
                    chargeOrder.setResultCode(resultMap.get("result_code"));
                    chargeOrder.setRemake("退租金成功");
                    userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUNDED.getCode());
                }
                //修改time_package_order为已退款、已失效
                timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                timePackageOrder.setRefundTime(new Date());
                timePackageOrder.setUtime(new Date());
                timePackageOrder.setRefundFee(reFee);
                timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                timePackageOrder.updateById();
                //添加流水记录
                DateForFeeUtil.createFlow(2,2,2,1,
                        new BigDecimal(0),reFee,timePackageOrder.getUserId(),
                        CapitalFlowType.MONTHLY_RENT_REFUND.getCode(),false,1);

                //添加扣除积分
                IntegralUtil.createIntegralRecords(StrategyKey.RENT_WITHDRAWAL.getCode(),timePackageOrder.getUserId(),-reFee.intValue());

                //设置冻结返回的月卡为已退款
//                if(Objects.nonNull(blockedPackage)){
//                    blockedPackage.setStatus(OrderStatus.REFUNDED.getCode());
//                    blockedPackage.setRefundFee(new BigDecimal(0));
//                    blockedPackage.setRefundTime(new Date());
//                    blockedPackage.setUtime(new Date());
//                    blockedPackage.updateById();
//                }
                //设置ResultCode
                userWalletUseRecord.setResultCode(resultMap.get("result_code"));

                //判断退款月卡是否是激活月卡，是-->有未激活月卡，退月卡
                if(TimePackageOrderActiveStatus.ACTIVATION.getCode().equals(timePackageOrderStutas)){
                    //如果用户有该地区未激活月卡，激活月卡
                    TimePackageOrder timePackageOrder1 = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
                            .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                            .eq("user_id", timePackageOrder.getUserId())
                            .eq("city", timePackageOrder.getCity())
                            .eq("status",OrderStatus.PAYED.getCode())
                            .eq("active_status", TimePackageOrderActiveStatus.INACTIVATED.getCode())
                            .last("limit 1")
                    );
                    if(Objects.nonNull(timePackageOrder1)){
                        //设置新的有效期
                        Calendar c = Calendar.getInstance();
                        c.setTime(new Date());
                        c.add(Calendar.DATE, timePackageOrder1.getNum());
                        c.set(Calendar.HOUR_OF_DAY, 0);
                        c.set(Calendar.MINUTE, 0);
                        c.set(Calendar.SECOND, 0);
                        c.set(Calendar.MILLISECOND, 0);
                        timePackageOrder1.setValidTime(c.getTime());
                        timePackageOrder1.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                        timePackageOrder1.setActiveTime(new Date());
                        timePackageOrder1.updateById();
                    }
                }

                //插入record一条月租退款记录
                logger.info("添加月租退款流水记录：用户id=" + timePackageOrder.getUserId() + "，金额=" + reFee + "，操作类型=" + UserWalletUseEnum.REFUND.getCode() + "，交易号=" + tradeBase.getTradeNo());
                userWalletUseRecord.setCtime(new Date());
                userWalletUseRecord.setUtime(new Date());
                userWalletUseRecord.setUsername(currentUser.getNickname());
                userWalletUseRecord.setUserId(timePackageOrder.getUserId());
                userWalletUseRecord.setWalletType(WalletEnum.PACKAGE.getCode());
                userWalletUseRecord.setWalletName(WalletEnum.PACKAGE.getName());
                userWalletUseRecord.setOperationType(UserWalletUseEnum.REFUND.getCode());
                userWalletUseRecord.setTradeNo(tradeBase.getTradeNo());
                userWalletUseRecord.setFee(reFee.doubleValue());
                userWalletUseRecord.setBalance(0d);
                userWalletUseRecordService.insert(userWalletUseRecord);

                eventUtil.publish(order, EventDeviceStatusTypeEnum.USER_OPERATION, "退租金成功");



                //如果是代理商用户，添加一条账单记录
                agentBillDetailService.addAgentBill(chargeOrder);
//添加资金流水
//                DateForFeeUtil.createFlow(2,2,2,1,
//                        new BigDecimal(0),reFee,timePackageOrder.getUserId(),
//                        CapitalFlowType.MONTHLY_RENT_REFUND.getCode(),false,1);

                //插入新的分润记录
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("appKey", "app");
                jsonObject.put("version", "1.0");
                jsonObject.put("data", chargeOrder.getChargeOrderNo());
                try {
                    HttpUtils.sendPost(urlConfig.getShareBenefitUrl()+"/sharebenefit/returnShareBenefit", jsonObject.toJSONString());
                } catch (Exception e) {
                    e.printStackTrace();
                }

            } else {
                //失败
                //修改user_wallet_charge_order为退款失败
                if (Objects.nonNull(chargeOrder)) {
                    chargeOrder.setResultCode(resultMap.get("result_code"));
                    chargeOrder.setRemake(resultMap.get("err_code_des"));
                    userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUND_FAIL.getCode());
                }
                OrderBase failOrder = new OrderBase();
                BeanUtils.copyProperties(order, failOrder);
                failOrder.setOrderStatus(OrderStatus.REFUND_FAIL.getCode());

                eventUtil.publish(order, EventDeviceStatusTypeEnum.USER_OPERATION, "退租金失败");
                flag = false;
            }

            return  flag;
        } catch (Exception e) {
            logger.error("====>>> 用户:{},当前月卡号：{},执行月租退款失败,{}", timePackageOrder.getUserId(), timePackageOrder.getOrderNo(),e);
        }
        //修改user_wallet_charge_order为退款失败
        if(Objects.nonNull(chargeOrder)) {
            userWalletChargeOrderService.updateChargeOrderStatus(chargeOrder, OrderStatus.REFUND_FAIL.getCode());
        }
        return  false;
    }
    /**
     * 线下退款 企业付款到银行卡
     *
     * @param meituanRefundChargeOrder
     * @return
     */
    @Override
    public MeituanRefundChargeOrder offlineRefundmmpaysptrans(MeituanRefundChargeOrder meituanRefundChargeOrder) {
        return this.offlineRefundmmpaysptrans(meituanRefundChargeOrder,null);
    }

    /**
     * 查询企业付款到银行卡到账结果
     *
     * @param meituanRefundChargeOrder
     */
    @Override
    public MeituanRefundChargeOrder queryOfflineRefundOrderResult(MeituanRefundChargeOrder meituanRefundChargeOrder) {
        SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
        meituanRefundChargeOrder = meituanRefundChargeOrderService.selectById(meituanRefundChargeOrder.getId());
        if (Objects.isNull(meituanRefundChargeOrder)) {
            logger.error("查询企业付款到银行卡到账结果,请填写正确的退款订单号");
            return null;
        }
        if(CommonUtil.isNullOrEmpty(meituanRefundChargeOrder.getRefundChargeOrderNo())){
            logger.error("查询企业付款到银行卡到账结果,退款订单号不能为空={}",meituanRefundChargeOrder.getChargeOrderNo());
            return null;
        }
        if(meituanRefundChargeOrder.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())){
            logger.error("查询企业付款到银行卡到账结果,审批状态为={},无需处理"+meituanRefundChargeOrder.getChargeOrderNo());
            return null;
        }
        if(meituanRefundChargeOrder.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())){
            logger.error("查询企业付款到银行卡到账结果,审批状态为={}，无需处理",meituanRefundChargeOrder.getApplyStatusDesc());
            return null;
        }
        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(meituanRefundChargeOrder.getChargeOrderNo());
        if (Objects.isNull(userWalletChargeOrder)) {
            logger.error("查询企业付款到银行卡到账结果,未查到该笔订单支付信息={}"+meituanRefundChargeOrder.getChargeOrderNo());
            return null;
        }
        TimePackageOrder timePackageOrder = null;
        if (userWalletChargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {
            //月租，继续更新月卡信息
            timePackageOrder = timePackageOrderService.getTimePackageOrder(userWalletChargeOrder.getChargeOrderNo());
            if (Objects.isNull(timePackageOrder)) {
                logger.error("查询企业付款到银行卡到账结果,月卡不存在="+userWalletChargeOrder.getChargeOrderNo());
                return null;
            }
        }

        //线下退款，只使用深圳易电进行退款
        String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
        String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
        String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
        sysUserExt.setWxParenterId(mchId);
        sysUserExt.setWxPartnerSecret(partnerSecret);
        sysUserExt.setWxCertPath(wxCertPath);

        Map<String, String> resultMap = new HashMap<String, String>();
        Date refundTime = new Date();
        try {
            String result = executeQueryOfflineRefundResult(meituanRefundChargeOrder.getRefundChargeOrderNo(), sysUserExt);
            logger.info("====>>> 用户:{}，订单号：{}，查询企业付款结果:{}", meituanRefundChargeOrder.getUserId(), meituanRefundChargeOrder.getChargeOrderNo(), result);
            resultMap = WxUtil.parseXmlToMap(result);

            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) { //查询成功
                String wxreason = resultMap.get("reason");
                //再判断status状态
                /*代付订单状态：
                PROCESSING（处理中，如有明确失败，则返回额外失败原因；否则没有错误原因）
                SUCCESS（付款成功）
                FAILED（付款失败,需要替换付款单号重新发起付款）
                BANK_FAIL（银行退票，订单状态由付款成功流转至退票,退票时付款金额和手续费会自动退还）*/
                if("SUCCESS".equalsIgnoreCase(resultMap.get("status"))){
                    String reasons = Objects.nonNull(meituanRefundChargeOrder.getReason())? meituanRefundChargeOrder.getReason()+ "|":""
                            + resultMap.get("pay_succ_time")
                            + "线下付款成功"
                            + (wxreason.length() > 1 ? "|" + wxreason : "");
                    if(reasons.length()>64){
                        reasons = reasons.substring(0,64);
                    }

                    //更新退款订单信息
                    meituanRefundChargeOrder.setUtime(refundTime);
                    meituanRefundChargeOrder.setReason(reasons);
                    meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.SUCCESS.getCode());
                    meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.SUCCESS.getMsg());
                    meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                    meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                    meituanRefundChargeOrder.setApplyTime(refundTime);
                    meituanRefundChargeOrder.setApplyStatus(RefundStatus.REFUNDED.getCode());
                    meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.REFUNDED.getMsg());
                    meituanRefundChargeOrderService.updateById(meituanRefundChargeOrder);
                    //更新基础订单信息
                    userWalletChargeOrder.setResultCode(resultMap.get("status"));
                    userWalletChargeOrder.setRemake(reasons);
                    userWalletChargeOrderService.updateById(userWalletChargeOrder);
                    if (Objects.nonNull(timePackageOrder)) {
                        timePackageOrder.setRefundTime(refundTime);
                        timePackageOrder.setPreOrderNo(reasons);
                        timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                        timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                        timePackageOrderService.updateById(timePackageOrder);
                    }
                }else if("PROCESSING".equalsIgnoreCase(resultMap.get("status"))){
                    //订单处理中，不做任何处理
                    logger.error("线下退款返回处理中，系统不做处理");
                    meituanRefundChargeOrder.setUtime(refundTime);
                    meituanRefundChargeOrder.setReason("银行退款处理中,请稍后查看");
                    meituanRefundChargeOrderService.updateById(meituanRefundChargeOrder);
                }else{
                    String reasons =  "付款失败";
                    if ("FAILED".equalsIgnoreCase(resultMap.get("status"))) {
                        reasons += ",请核查银行卡信息后重新发起付款";
                    } else if ("BANK_FAIL".equalsIgnoreCase(resultMap.get("status"))) {
                        reasons += ",银行退票,请核查银行卡信息后重新发起付款";
                    }
                    if(wxreason.length() > 1) {
                        reasons += "|"+wxreason;
                    }

                    if(reasons.length()>64){
                        reasons = reasons.substring(0,64);
                    }
                    //更新退款订单信息
                    meituanRefundChargeOrder.setUtime(refundTime);
                    meituanRefundChargeOrder.setReason(reasons);
                    meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.FAILED_RETRY.getCode());
                    meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.FAILED_RETRY.getMsg());
                    meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                    meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                    meituanRefundChargeOrder.setApplyTime(refundTime);
                    meituanRefundChargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                    meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                    meituanRefundChargeOrderService.updateById(meituanRefundChargeOrder);
                    //更新基础订单信息
                    userWalletChargeOrder.setResultCode(resultMap.get("status"));
                    userWalletChargeOrder.setRemake(reasons);
                    userWalletChargeOrderService.updateById(userWalletChargeOrder);
                    if (Objects.nonNull(timePackageOrder)) {
                        timePackageOrder.setRefundTime(refundTime);
                        timePackageOrder.setPreOrderNo(reasons);
                        timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                        timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                        timePackageOrderService.updateById(timePackageOrder);
                    }
                }

            } else {
                //请求失败，更新退款失败原因
                meituanRefundChargeOrder.setReason(resultMap.get("err_code_des"));
                meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.FAILED_RETRY.getCode());
                meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.FAILED_RETRY.getMsg());
                meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                meituanRefundChargeOrder.setApplyTime(refundTime);
                meituanRefundChargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                meituanRefundChargeOrderService.updateById(meituanRefundChargeOrder);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return meituanRefundChargeOrder;
    }

    /**
     * 线下退款 企业付款到银行卡
     *
     * @param meituanRefundChargeOrder
     * @param refundFee
     * @return
     */
    @Override
    public MeituanRefundChargeOrder offlineRefundmmpaysptrans(MeituanRefundChargeOrder meituanRefundChargeOrder, BigDecimal refundFee) {
        SysUserExt sysUserExt = sysUserExtService.getLatestSysUserExt();
        meituanRefundChargeOrder = meituanRefundChargeOrderService.selectById(meituanRefundChargeOrder.getId());
        if(Objects.isNull(meituanRefundChargeOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_NOT_EXIT_ERROR);
        }
        UserWalletChargeOrder userWalletChargeOrder= userWalletChargeOrderService.selectById(meituanRefundChargeOrder.getChargeOrderNo());
        if(Objects.isNull(userWalletChargeOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_TRADENO_NOT_EXIT_ERROR);
        }
        TimePackageOrder timePackageOrder = null;
        if (userWalletChargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {
            //月租，继续更新月卡信息
            timePackageOrder = timePackageOrderService.getTimePackageOrder(userWalletChargeOrder.getChargeOrderNo());
            if(Objects.isNull(timePackageOrder)){
                LeaseException.throwSystemException(LeaseExceEnums.DONT_TIME_PACKAGE_ORDER);
            }
        }
        //生成的公钥路径
        String rsaPemPath = SysConfigUtils.get(CommonSystemConfig.class).getOfflineRefundPublicPem();
        //线下退款，只使用深圳易电进行退款
        String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
        String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
        String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
        sysUserExt.setWxParenterId(mchId);
        sysUserExt.setWxPartnerSecret(partnerSecret);
        sysUserExt.setWxCertPath(wxCertPath);
        Map<String, String> resultMap = new HashMap<String, String>();
        Date refundTime = new Date();
        try {
            String result = executeOfflineRefund(meituanRefundChargeOrder, refundFee, sysUserExt);
            logger.info("====>>> 用户:{}，订单号：{}，执行企业付款结果:{}", meituanRefundChargeOrder.getUserId(), meituanRefundChargeOrder.getChargeOrderNo(), result);
            resultMap = WxUtil.parseXmlToMap(result);
            userWalletChargeOrder.setResultCode(resultMap.get("result_code"));
            userWalletChargeOrder.setRefundTime(refundTime);
            String reason = resultMap.get("err_code_des");
            if ("SUCCESS".equalsIgnoreCase(resultMap.get("result_code"))) { //成功
                BigDecimal amount = new BigDecimal(resultMap.get("amount")).divide(BigDecimal.valueOf(100));//付款金额
                String paymentNo = resultMap.get("payment_no");//微信企业付款单号
                BigDecimal cmmsAmt =  new BigDecimal(resultMap.get("cmms_amt")).divide(BigDecimal.valueOf(100));//手续费
                String returnMsg = "金额："+amount+"|手续费："+cmmsAmt+"|"+reason;
                //记录日志
                MeituanRefundChargeOrderLog refundChargeOrderLog = new MeituanRefundChargeOrderLog();
                refundChargeOrderLog.setCtime(refundTime);
                refundChargeOrderLog.setChargeOrderNo(meituanRefundChargeOrder.getChargeOrderNo());
                refundChargeOrderLog.setRefundChargeOrderNo(meituanRefundChargeOrder.getRefundChargeOrderNo());
                refundChargeOrderLog.setResultCode(resultMap.get("result_code"));
                refundChargeOrderLog.setRefundValue(amount);
                refundChargeOrderLog.setErrCodeDes(reason);
                refundChargeOrderLog.setCmmsAmt(cmmsAmt);
                refundChargeOrderLog.setPaymentNo(paymentNo);
                refundChargeOrderLog.setInfo(JSONObject.toJSONString(resultMap));
                //先插入日志
                meituanRefundChargeOrderService.insertOfflineRefundDatalog(refundChargeOrderLog);
                //更新退款订单信息
                meituanRefundChargeOrder.setReason(returnMsg);
                meituanRefundChargeOrder.setPaymentNo(paymentNo);
                meituanRefundChargeOrder.setCmmsAmt(cmmsAmt);
                meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.INITIATED.getCode());
                meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.INITIATED.getMsg());
                meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                meituanRefundChargeOrder.setApplyTime(refundTime);
                meituanRefundChargeOrder.setApplyStatus(RefundStatus.PASS.getCode());
                meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.PASS.getMsg());
                meituanRefundChargeOrder.setRefundValue(amount);
                meituanRefundChargeOrderService.updateById(meituanRefundChargeOrder);
                //更新基础订单信息
                userWalletChargeOrder.setRefundFee(amount.doubleValue());
                userWalletChargeOrder.setResultCode(resultMap.get("result_code"));
                userWalletChargeOrder.setReason(reason);
                userWalletChargeOrder.setRemake(returnMsg);
                userWalletChargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
                userWalletChargeOrderService.updateById(userWalletChargeOrder);
                if(Objects.nonNull(timePackageOrder)){
                    if(Objects.isNull(refundFee)){
                        timePackageOrder.setRefundFee(meituanRefundChargeOrder.getRefundValue());
                    }else{
                        timePackageOrder.setRefundFee(refundFee);
                    }
                    timePackageOrder.setRefundTime(refundTime);
                    timePackageOrder.setPreOrderNo(returnMsg);
                    timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    timePackageOrderService.updateById(timePackageOrder);
                    try {
                        //添加押金流水记录
                        DateForFeeUtil.createFlow(2, 2, 2, 1,
                                new BigDecimal(0), amount, meituanRefundChargeOrder.getUserId(),
                                CapitalFlowType.MONTHLY_RENT_REFUND.getCode(), false, 1);

                        //添加押金扣除积分
                        IntegralUtil.createIntegralRecords(StrategyKey.RENT_WITHDRAWAL.getCode(), meituanRefundChargeOrder.getUserId(), -amount.intValue());
                    }catch (Exception ex){
                        logger.error("线下退款押金流水或积分记录失败");
                        logger.error("{}",ex);
                    }
                }else{
                    try {
                    //添加租金流水记录
                    DateForFeeUtil.createFlow(2,2,2,1,
                            new BigDecimal(0),amount,meituanRefundChargeOrder.getUserId(),
                            CapitalFlowType.DEPOSIT_REFUND.getCode(),false,1);

                    //添加扣除积分
                    IntegralUtil.createIntegralRecords(StrategyKey.RETIREMENT.getCode(),meituanRefundChargeOrder.getUserId(),-amount.intValue());
                    }catch (Exception ex){
                        logger.error("线下退款租金流水或积分记录失败");
                        logger.error("{}",ex);
                    }
                }

            }else{
                BigDecimal amount = new BigDecimal(resultMap.get("amount")).divide(BigDecimal.valueOf(100));//付款金额
                String paymentNo = resultMap.get("payment_no");//微信企业付款单号
                //记录日志
                MeituanRefundChargeOrderLog refundChargeOrderLog = new MeituanRefundChargeOrderLog();
                refundChargeOrderLog.setCtime(refundTime);
                refundChargeOrderLog.setChargeOrderNo(meituanRefundChargeOrder.getChargeOrderNo());
                refundChargeOrderLog.setRefundChargeOrderNo(meituanRefundChargeOrder.getRefundChargeOrderNo());
                refundChargeOrderLog.setResultCode(resultMap.get("result_code"));
                refundChargeOrderLog.setRefundValue(amount);
                refundChargeOrderLog.setErrCodeDes(reason);
                refundChargeOrderLog.setPaymentNo(paymentNo);
                refundChargeOrderLog.setInfo(JSONObject.toJSONString(resultMap));
                //先插入日志
                meituanRefundChargeOrderService.insertOfflineRefundDatalog(refundChargeOrderLog);
                //请求失败，更新退款失败原因
                meituanRefundChargeOrder.setReason(reason);
                meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.FAILED_RETRY.getCode());
                meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.FAILED_RETRY.getMsg());
                meituanRefundChargeOrder.setSysUserId(sysUserExt.getSysUserId());
                meituanRefundChargeOrder.setSysUserName(sysUserExt.getSysUserName());
                meituanRefundChargeOrder.setApplyTime(refundTime);
                meituanRefundChargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                meituanRefundChargeOrderService.updateById(meituanRefundChargeOrder);
                //更新基础订单信息
                if(Objects.isNull(refundFee)){
                    userWalletChargeOrder.setRefundFee(meituanRefundChargeOrder.getRefundValue().doubleValue());
                }else{
                    userWalletChargeOrder.setRefundFee(refundFee.doubleValue());
                }
                userWalletChargeOrder.setResultCode(resultMap.get("result_code"));
                userWalletChargeOrder.setReason(reason);
                userWalletChargeOrder.setRemake(reason);
                userWalletChargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
                userWalletChargeOrderService.updateById(userWalletChargeOrder);
                if(Objects.nonNull(timePackageOrder)){
                    if(Objects.isNull(refundFee)){
                        timePackageOrder.setRefundFee(meituanRefundChargeOrder.getRefundValue());
                    }else{
                        timePackageOrder.setRefundFee(refundFee);
                    }
                    timePackageOrder.setRefundTime(refundTime);
                    timePackageOrder.setPreOrderNo(reason);
                    timePackageOrder.setStatus(OrderStatus.REFUNDED.getCode());
                    timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.EXPIRED.getCode());
                    timePackageOrderService.updateById(timePackageOrder);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return meituanRefundChargeOrder;
    }

    /**
     * 企业付款到银行卡API
     * @param meituanRefundChargeOrder
     * @param refundFee
     * @param sysUserExt
     * @return
     * @throws Exception
     */
    private String executeOfflineRefund(MeituanRefundChargeOrder meituanRefundChargeOrder, BigDecimal refundFee, SysUserExt sysUserExt) throws Exception {
        Integer totalFee = (int) Math.round((meituanRefundChargeOrder.getRefundValue().doubleValue() * 100));
        //如果有传退款金额，这取退款金额，反之取总额
        if(Objects.nonNull(refundFee)){
            totalFee = (int) Math.round((refundFee.doubleValue() * 100));
        }
        //生成的公钥路径
        String rsaPemPath = SysConfigUtils.get(CommonSystemConfig.class).getOfflineRefundPublicPem();
        //商户企业付款单号
        String mch_id = sysUserExt.getWxParenterId().trim();
        String partner_trade_no = meituanRefundChargeOrder.getRefundChargeOrderNo().trim();
        String nonce_str = System.currentTimeMillis() + "";
        String bank_code = meituanRefundChargeOrder.getBankCode().trim();
        String enc_bank_no = meituanRefundChargeOrder.getCardNum().trim();
        String enc_true_name = meituanRefundChargeOrder.getCardName().trim();
        String desc = meituanRefundChargeOrder.getRefundDesc().trim();

        try {
            logger.warn("线下退款,退款单号={},银行卡={},姓名={},银行编号={}", partner_trade_no,enc_bank_no, enc_true_name,bank_code);
            // 对银行账号进行加密
            enc_bank_no = RsaECBEncrypUtuls.getRSA(enc_bank_no, rsaPemPath);// 并转为base64格式

            enc_true_name = RsaECBEncrypUtuls.getRSA(enc_true_name, rsaPemPath); // 对银行账户名加密并转为base64

        } catch (Exception e1) {
            e1.printStackTrace();
        }

        SortedMap<String, String> packageParams = new TreeMap<>();
        packageParams.put("mch_id", mch_id);
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("partner_trade_no", partner_trade_no);
        packageParams.put("enc_bank_no",enc_bank_no);//收款方银行卡号
        packageParams.put("enc_true_name",enc_true_name);//收款方用户名
        packageParams.put("bank_code",bank_code);//收款方开户行
        packageParams.put("amount", totalFee.toString());//付款金额
        packageParams.put("desc", desc);//付款说明 企业付款到银行卡付款说明,即订单备注
        //System.out.println("签名内容=\r\n"+packageParams.toString());
        String sign = SignUtils.createSign(packageParams, sysUserExt.getWxPartnerSecret());
        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<mch_id>" + mch_id + "</mch_id>" +
                "<amount>" + totalFee + "</amount>" +
                "<bank_code>" + bank_code + "</bank_code>" +
                "<desc>" + desc + "</desc>" +
                "<enc_bank_no>" + enc_bank_no + "</enc_bank_no>" +
                "<enc_true_name>" + enc_true_name + "</enc_true_name>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<partner_trade_no>" + partner_trade_no + "</partner_trade_no>" +
                "<sign>" + sign + "</sign>" +
                "</xml>";
        //System.out.println("xml=>\r\n"+postDataXML);
        String wxCertPath = sysUserExt.getWxCertPath();
        if (StringUtils.isBlank(wxCertPath)) {
            wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getWxCertDirectoryPath().trim();
        }
        //wxCertPath="D:/data/Files/apiclient_cert.p12";
        //String result=httpClientResultGetPublicKey(sysUserExt);
        String result = HttpUtil.executeBySslPost("https://api.mch.weixin.qq.com/mmpaysptrans/pay_bank"
                , postDataXML
                , wxCertPath, mch_id);

        if (ParamUtil.isNullOrEmptyOrZero(result)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
        }
        return result;
    }

    private String executeQueryOfflineRefundResult(String refundOrderNo, SysUserExt sysUserExt) throws Exception {

        String mchId = sysUserExt.getWxParenterId().trim();
        //商户企业付款单号
        String partner_trade_no = refundOrderNo.trim();
        String nonce_str = System.currentTimeMillis() + "";
        SortedMap<String, String> packageParams = new TreeMap<>();
        packageParams.put("mch_id", mchId);
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("partner_trade_no", partner_trade_no);
        //System.out.println("签名内容=\r\n"+packageParams.toString());
        String sign = SignUtils.createSign(packageParams, sysUserExt.getWxPartnerSecret());
        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<mch_id>" + mchId + "</mch_id>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<partner_trade_no>" + partner_trade_no + "</partner_trade_no>" +
                "<sign>" + sign + "</sign>" +
                "</xml>";
        //System.out.println("xml=>\r\n" + postDataXML);

        String wxCertPath = sysUserExt.getWxCertPath();
        if (StringUtils.isBlank(wxCertPath)) {
            wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getWxCertDirectoryPath().trim();
        }
        //wxCertPath = "D:/data/Files/apiclient_cert.p12";
        //String result=httpClientResultGetPublicKey(sysUserExt);
        String result = HttpUtil.executeBySslPost("https://api.mch.weixin.qq.com/mmpaysptrans/query_bank"
                , postDataXML
                , wxCertPath, mchId);

        if (ParamUtil.isNullOrEmptyOrZero(result)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
        }
        return result;
    }
    /**
     * 获取微信退款公钥,需要保存本地
     * RSA算法使用说明（非对称加密算法，算法采用RSA/ECB/OAEPPadding模式）
     * 1、 调用获取RSA公钥API获取RSA公钥，落地成本地文件，假设为public.pem
     * 2、 确定public.pem文件的存放路径，同时修改代码中文件的输入路径，加载RSA公钥
     * 3、 用标准的RSA加密库对敏感信息进行加密，选择RSA_PKCS1_OAEP_PADDING填充模式
     *       （eg：Java的填充方式要选 " RSA/ECB/OAEPWITHSHA-1ANDMGF1PADDING"）
     * 4、 得到进行rsa加密并转base64之后的密文
     * 5、 将密文传给微信侧相应字段，如付款接口（enc_bank_no/enc_true_name）
     * 接口默认输出PKCS#1格式的公钥，商户需根据自己开发的语言选择公钥格式
     * @param sysUserExt
     * @return
     * @throws Exception
     */
    private String httpClientResultGetPublicKey(SysUserExt sysUserExt) throws Exception{
        String sign_type ="MD5";
        String nonce_str = System.currentTimeMillis() + "";
        SortedMap<String, String> packageParams = new TreeMap<>();
        packageParams.put("mch_id", sysUserExt.getWxParenterId());
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("sign_type", sign_type);
        logger.info("签名内容="+packageParams.toString());
        String sign = SignUtils.createSign(packageParams, sysUserExt.getWxPartnerSecret());
        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<mch_id>" + sysUserExt.getWxParenterId() + "</mch_id>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<sign_type>" + sign_type + "</sign_type>" +
                "<sign>" + sign + "</sign>" +
                "</xml>";

        String wxCertPath = sysUserExt.getWxCertPath();
        if (StringUtils.isBlank(wxCertPath)) {
            wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getWxCertDirectoryPath().trim();
        }

        String result = HttpUtil.executeBySslPost("https://fraud.mch.weixin.qq.com/risk/getpublickey"
                , postDataXML
                , wxCertPath, sysUserExt.getWxParenterId().trim());
        return result;
    }

    /**
     * 公众号支付
     * @param prePayDto
     * @param userBrowserAgentType 用户浏览器类型
     * @return
     */
    @Override
    public ResponseObject prePayOfficial(PrePayDto prePayDto, Integer userBrowserAgentType) {
        User user = userService.getCurrentUser();
        // TODO 一个用户对多个公众号时无法唯一确定user_wx_ext是哪一个，所以下面这样取是错的

        String orderNo;
        Double fee;
        SysUserExt sysUserExt;
        Map<String, Object> map = null;
        //根据订单号获取订单类型
        Integer orderType = LeaseUtil.getOrderType(prePayDto.getOrderNo());
        //先判断订单类型
        if (orderType.equals(TradeOrderType.INSTALL_FEE.getCode())) {   //开城活动
            loggerOrder.info("微信公众号支付===》用户" + user.getId() + "订单号：" + prePayDto.getOrderNo() + "开城活动订单," + prePayDto.getPayType());
            map = timePackageOrderService.prePayActivity(prePayDto.getOrderNo(), prePayDto.getPayType());

        } else if (orderType.equals(TradeOrderType.TIME_PACKAGE.getCode())) {   //包月套餐
            loggerOrder.info("微信公众号支付===》用户" + user.getId() + "订单号：" + prePayDto.getOrderNo() + "月卡活动订单," + prePayDto.getPayType());
            map = timePackageOrderService.prePayBuyOneActivity(prePayDto.getOrderNo(), prePayDto.getPayType());

        } else if (orderType.equals(TradeOrderType.BUY_COUPON.getCode())) {
            /** 购买优惠券 - 公众号预支付订单 */
            loggerOrder.info("微信公众号支付===》用户" + user.getId() + "订单号：" + prePayDto.getOrderNo() + "月卡活动订单," + prePayDto.getPayType());
            map = couponBuyActivityService.prePay(prePayDto.getOrderNo(), prePayDto.getPayType());

        }else {
            loggerOrder.error("微信公众号支付===》订单号：" + prePayDto.getOrderNo() + "的订单的订单类型不存在");
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_TYPE_NOT_EXIST);
        }

        orderNo = String.valueOf(map.get("orderNo"));
        fee = Double.valueOf(map.get("fee") + "");
        sysUserExt = (SysUserExt) map.get("sysUserExt");
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }


        //获取微信支付的回调
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);
        logger.info("###prePayOfficial  微信回调地址 = {}", callbackUrl);

        TradeBase tradeBase = tradeBaseService.createTrade(orderNo, fee, callbackUrl, prePayDto.getPayType(), orderType);
        //如果是公众号支付 修改WXappid
        if(prePayDto.getPayType().equals(PayType.WX_JSAPI.getCode())){
            CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
            String officialWXAppid = commonSystemConfig.getOfficialWXAppid();
            String officialWXAppSccret = commonSystemConfig.getOfficialWXAppSccret();

            sysUserExt.setWxAppSecret(officialWXAppSccret);
            sysUserExt.setWxAppid(officialWXAppid);
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectOne(new EntityWrapper<UserWalletChargeOrder>().eq("charge_order_no", prePayDto.getOrderNo()));
            if(Objects.isNull(userWalletChargeOrder)){
                LeaseException.throwSystemException(LeaseExceEnums.TRADE_NOT_EXIST);
            }
            String openId = redisService.getUserOpenId(userWalletChargeOrder.getUserId());
            if(Objects.isNull(openId)){
                OauthCode oauthCode = WxUtil.oauthCode(prePayDto.getCode(), sysUserExt);
                if(oauthCode!=null && !StringUtils.isEmpty(oauthCode.getOpenid())){
                    redisService.cacheUserOpenId(userWalletChargeOrder.getUserId(),oauthCode.getOpenid());
                    openId = oauthCode.getOpenid();
                }
            }
            sysUserExt.setWxOpenId(openId);  // 去用户openid放入sysUserExt，方便统一下单取

        }
        //创建tradeWeixin
        createTradeWeixin(tradeBase, sysUserExt);
        if (prePayDto.getPayType() == null) {
            logger.info("prePayDto.getPayType()=" + prePayDto.getPayType() + ",设置默认的 PayType.WX_JSAPI");
            prePayDto.setPayType(PayType.WX_JSAPI.getCode());

        }
        //不同支付类型参数获取
        if (prePayDto.getPayType().equals(PayType.WX_JSAPI.getCode())) {

            return getWxJsapipayInfoOfficial(orderNo, fee, user, sysUserExt, tradeBase);
        } else if (prePayDto.getPayType().equals(PayType.WX_H5.getCode())) {

            return getWxH5Payinfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else if (prePayDto.getPayType().equals(PayType.WX_APP.getCode())) {

            return getWxAppPayInfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.PAYTYPE_NULL);
            return null;
        }

    }

    /**
     * 微信统一下单  公众号
     *
     * @param tradeBase
     * @param callbackUrl
     * @param ip
     * @return
     */
    private Map<String, String> getPrepayIdOfficial(TradeBase tradeBase, User user, SysUserExt sysUserExt, String callbackUrl, String ip, String payType) {

        String nonce_str = System.currentTimeMillis() + "";
        String appId = "";
        String mchId = "";
        String partnerSecret = "";
        if (payType.equals("APP")) {
            CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
            appId = commonSystemConfig.getAppId2();
            mchId = commonSystemConfig.getPartnerId2();
            partnerSecret = commonSystemConfig.getPartnerSecret2();
        } else if (payType.equals("JSAPI")) {
            appId = sysUserExt.getWxAppid();
            mchId = sysUserExt.getWxParenterId();
            partnerSecret = sysUserExt.getWxPartnerSecret();
        }
        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }
        JSONObject attach = new JSONObject();
        attach.put("user_id", user.getId());

        SortedMap<String, String> packageParams = new TreeMap();
        packageParams.put("appid", appId);
        packageParams.put("attach", attach.toJSONString());
        packageParams.put("body", sysUserExt.getWxPayBody());
        packageParams.put("mch_id", mchId);
        packageParams.put("nonce_str", nonce_str);
        packageParams.put("notify_url", callbackUrl);
        // packageParams.put("out_trade_no", tradeBase.getTradeNo());
        packageParams.put("out_trade_no", tradeBase.getOrderNo());
//        UserWxExt wxExt = userWxExtService.getByOpenidAndWxId(user.getOpenid(), sysUserExt.getWxId());
        if (!payType.equals("APP")) {
            packageParams.put("openid", sysUserExt.getWxOpenId());
        }
        packageParams.put("spbill_create_ip", ip);
        packageParams.put("total_fee", String.valueOf((int) (tradeBase.getTotalFee() * 100)));
        packageParams.put("trade_type", payType);
        if (payType.equals("MWEB")) {
            packageParams.put("scene_info", "{\"h5_info\":{\"type\":\"Wap\",\"wap_url\":\"https://charge.gizwits.com\",\"wap_name\":\"租赁消费\"}}");
        }

        String sign = SignUtils.createSign(packageParams, partnerSecret);

        //将要提交给API的数据对象转换成XML格式数据Post给API
        String postDataXML = "<xml>" +
                "<appid>" + appId + "</appid>" +
                "<attach>" + attach.toJSONString() + "</attach>" +
                "<mch_id>" + mchId + "</mch_id>" +
                "<nonce_str>" + nonce_str + "</nonce_str>" +
                "<sign>" + sign + "</sign>" +
                "<body><![CDATA[" + sysUserExt.getWxPayBody() + "]]></body>" +
                "<out_trade_no>" + tradeBase.getOrderNo() + "</out_trade_no>" +
                "<total_fee>" + packageParams.get("total_fee") + "</total_fee>" +
                "<spbill_create_ip>" + ip + "</spbill_create_ip>" +
                "<notify_url>" + callbackUrl + "</notify_url>" +
                "<trade_type>" + payType + "</trade_type>";
        if (!payType.equals("APP")) {
            postDataXML += "<openid>" + sysUserExt.getWxOpenId() + "</openid>";
        }
        if (payType.equals("MWEB")) {
            postDataXML += "<scene_info><![CDATA[{\"h5_info\":{\"type\":\"Wap\",\"wap_url\":\"https://charge.gizwits.com\",\"wap_name\":\"租赁消费\"}}]]></scene_info></xml>";
        } else {
            postDataXML += "</xml>";
        }
        logger.info("postDataXML====>>>" + postDataXML);

        HttpPost httpPost = new HttpPost("https://api.mch.weixin.qq.com/pay/unifiedorder");
        CloseableHttpClient httpClient = HttpClients.createDefault();


        //得指明使用UTF-8编码，否则到API服务器XML的中文不能被成功识别
        StringEntity postEntity = new StringEntity(postDataXML, "UTF-8");
        httpPost.addHeader("Content-Type", "text/xml");
        httpPost.setEntity(postEntity);

        try {
            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();

            String responseContent = EntityUtils.toString(entity, "UTF-8");

            logger.info(responseContent);

            //将从API返回的XML数据映射到Java对象 getObjectFromXML(String xml, Class tClass)
            XStream xStreamForResponseData = new XStream();
            xStreamForResponseData.ignoreUnknownElements();//暂时忽略掉一些新增的字段
            xStreamForResponseData.alias("xml", WxMpPrepayIdResult.class);
            WxMpPrepayIdResult wxMpPrepayIdResult = (WxMpPrepayIdResult) xStreamForResponseData.fromXML(responseContent);
            Map<String, String> resultMap = new HashedMap();
            if (wxMpPrepayIdResult != null) {
                if (wxMpPrepayIdResult.getReturn_code().equals("FAIL")) {
                    resultMap.put("errorMessage", wxMpPrepayIdResult.getReturn_msg());
                    return resultMap;
                }

                if (payType.equals("JSAPI") || payType.equals("APP")) {
                    resultMap.put("prepayId", wxMpPrepayIdResult.getPrepay_id());
                    return resultMap;
                } else if (payType.equals("MWEB")) {
                    resultMap.put("mwebUrl", wxMpPrepayIdResult.getMweb_url());
                    return resultMap;
                }
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("get wxprepayId io error!", e);
        } catch (Exception e) {
            logger.error("get wxprepayId error! ", e);
        }

        return null;
    }

    /**
     * 生成JSAPI支付所需参数   公众号
     *
     * @param orderNo
     * @param fee
     * @param user
     * @param sysUserExt
     * @param tradeBase  @return
     */
    public ResponseObject getWxJsapipayInfoOfficial(String orderNo, Double fee, User user, SysUserExt sysUserExt, TradeBase tradeBase) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrlOfficial(request);
        String ip = WxUtil.getIpAddr(request);
        //获取预支付Id,返回前端使用
        Map<String, String> map = getPrepayIdOfficial(tradeBase, user, sysUserExt, callbackUrl, ip, "JSAPI");
        if (map == null || !map.containsKey("prepayId")) {
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_PREPAYID_ERROR);
        }
        String prepayId = map.get("prepayId");
        Map<String, String> payInfo = new HashMap();
        payInfo.put("appId", sysUserExt.getWxAppid());
        payInfo.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        payInfo.put("nonceStr", System.currentTimeMillis() + "");
        payInfo.put("package", "prepay_id=" + prepayId);
        payInfo.put("signType", "MD5");

        String finalSign = SignUtils.createSign(payInfo, sysUserExt.getWxPartnerSecret());
        payInfo.put("paySign", finalSign);
        payInfo.put("outTradeNo", tradeBase.getOrderNo());
        payInfo.put("orderId", orderNo);
        BigDecimal money = new BigDecimal(fee);
        payInfo.put("money", money.setScale(2, BigDecimal.ROUND_HALF_UP).toString());
        //支付时需要支付的信息
        orderPayRecordService.saveOne(orderNo, PayType.WX_JSAPI.getCode(), payInfo.toString());
        return ResponseObject.ok(payInfo);
    }

    @Override
    public void handleWxPayCallbackOfficial(HttpServletRequest request, HttpServletResponse response) {
        try {
            //回调时间
            Date notifyTime = new Date();
            StringBuffer sb = new StringBuffer();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            String xmlData = sb.toString();
            logger.info("======>>> 获取微信【公众号】支付回调内容: " + xmlData);

            WxMpPayCallback wxMpPayCallback = WxUtil.getJSSDKCallbackData(xmlData);
            if ("FAIL".equals(wxMpPayCallback.getResult_code())) {
                logger.error("===wxPayNotify error, callback message is:===>>>" + xmlData);
                WxUtil.responseToWx(response, "FAIL", "fail");
                return;
            }

            /*if (!"APP".equals(wxMpPayCallback.getTrade_type())) {
                //检查微信用户是否在系统中存在
                User user = userService.getUserByIdOrOpenidOrMobile(wxMpPayCallback.getOpenid());
                if (user == null) {
                    logger.error("===>> 微信支付回调openid[" + wxMpPayCallback.getOpenid() + "]在系统中不存在");
                    WxUtil.responseToWx(response, "FAIL", "fail");
                    return;
                }
            }*/

            Map<String, String> callbackDataMap = WxUtil.parseXmlToMap(xmlData);
            //根据回调
            if (!verfy(wxMpPayCallback, callbackDataMap)) {
                logger.error("===wxPayNotify error,verify not pass====>>>");
                WxUtil.responseToWx(response, "FAIL", "fail");
                return;
            } else {
                if (wxPayCallbackInnerLogic(wxMpPayCallback.getOut_trade_no(), wxMpPayCallback.getTransaction_id(), wxMpPayCallback.getTotal_fee(), wxMpPayCallback.getTime_end(), notifyTime)) {
                    logger.info("微信【公众号】支付完成的回调：本次交易成功，交易单号:" + wxMpPayCallback.getOut_trade_no() + "交易金额为:" + wxMpPayCallback.getTotal_fee() + "交易完成时间:" + wxMpPayCallback.getTime_end());
                }
                WxUtil.responseToWx(response, "SUCCESS", "OK");
            }
        } catch (Exception ex) {
            logger.error("===> 处理微信【公众号】支付回调失败，ex===>" + ex);
            ex.printStackTrace();
        }
    }

    @Override
    public ResponseObject prePayByType(PrePayDto prePayDto) {
        User user = userService.getCurrentUser();
        String orderNo = "";
        Double fee =0d;
        SysUserExt sysUserExt = new SysUserExt();
        Map<String, Object> map = null;

        //根据传过来的类型判断订单类型
        Integer orderType = prePayDto.getType();
        if(orderType.equals(TradeOrderType.OVERDUE.getCode())){
            //逾期扣费补缴订单
            //支付加锁，防止同时多次支付 2020-04-13
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(prePayDto.getOrderNo());
            if (Objects.isNull(userWalletChargeOrder)) {
                LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
            }
            Integer userId = userWalletChargeOrder.getUserId();
            String city = userWalletChargeOrder.getCity();
            orderNo = userWalletChargeOrder.getChargeOrderNo();
            fee = userWalletChargeOrder.getFee();

            UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("user_id", userId)
                    .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                    .like("city", city)
                    .gt("overdue_money", 0)
                    .orderBy("utime", false)
                    .last("LIMIT 1"));
            if(Objects.isNull(userWallet)){
                loggerOrder.error("订单号{}，用户{}，城市{}，补缴金额{}，逾期扣费补缴重复支付", orderNo, userId, city, fee);
                LeaseException.throwSystemException(LeaseExceEnums.PAY_FAILUR);
            }

            String resId = redisService.generateLockId(TradeWeixinServiceImpl.class, userId+"_"+city+"_"+fee.toString());
            boolean isLock = redisService.lock(resId, true, 2, 1);
            if(!isLock){
                loggerOrder.error("订单号{}，用户{}，城市{}，补缴金额{}，获取锁失败重复支付", orderNo, userId, city, fee);
                LeaseException.throwSystemException(LeaseExceEnums.PAY_FAILUR);
            }

            sysUserExt = sysUserExtService.getLatestSysUserExt();
            sysUserExt.setWxPayBody("逾期扣费补缴");
            //将订单状态修改为支付中
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletChargeOrder, UserWalletChargeOrderType.PAYING.getCode());
            userWalletChargeOrder.setPayType(prePayDto.getPayType());
            userWalletChargeOrderService.updateById(userWalletChargeOrder);
        }else if(orderType.equals(TradeOrderType.DELAY_DEPOSIT_SERVICE.getCode())){
            //延缴押金服务费订单
            //支付加锁，防止同时多次支付 2020-04-13
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(prePayDto.getOrderNo());
            if (Objects.isNull(userWalletChargeOrder)) {
                LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
            }
            Integer userId = userWalletChargeOrder.getUserId();
            String city = userWalletChargeOrder.getCity();
            orderNo = userWalletChargeOrder.getChargeOrderNo();
            fee = userWalletChargeOrder.getFee();

            String resId = redisService.generateLockId(TradeWeixinServiceImpl.class, userId+"_"+city+"_"+fee.toString());
            boolean isLock = redisService.lock(resId, true, 2, 1);
            if(!isLock){
                loggerOrder.error("订单号{}，用户{}，城市{}，延缴押金服务费金额{}，获取锁失败重复支付", orderNo, userId, city, fee);
                LeaseException.throwSystemException(LeaseExceEnums.PAY_FAILUR);
            }

            sysUserExt = sysUserExtService.getLatestSysUserExt();
            sysUserExt.setWxPayBody("延缴押金服务费");
            //将订单状态修改为支付中
            userWalletChargeOrderService.updateChargeOrderStatus(userWalletChargeOrder, UserWalletChargeOrderType.PAYING.getCode());
            userWalletChargeOrder.setPayType(prePayDto.getPayType());
            userWalletChargeOrderService.updateById(userWalletChargeOrder);
        }else{
            loggerOrder.error("订单号：" + prePayDto.getOrderNo() + "的订单的订单类型"+ prePayDto.getType() +"不存在");
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_TYPE_NOT_EXIST);
        }

        Date nowTime = new Date();
        Date newTime=  SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayTime();
        if(nowTime.after(newTime)){
            String mchId = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchid();//商户ID
            String partnerSecret = SysConfigUtils.get(CommonSystemConfig.class).getSZYDNewPayWxMchSecret();//商户秘钥
            String wxCertPath = SysConfigUtils.get(CommonSystemConfig.class).getSZYDWxCertDirectoryPath();//证书路径
            sysUserExt.setWxParenterId(mchId);
            sysUserExt.setWxPartnerSecret(partnerSecret);
            sysUserExt.setWxCertPath(wxCertPath);
        }

        //获取微信支付的回调
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String callbackUrl = getPayCallbackUrl(request);

        TradeBase tradeBase = tradeBaseService.createTrade(orderNo, fee, callbackUrl, prePayDto.getPayType(), orderType);
        //如果是APPWX支付 修改WXappid
        if(prePayDto.getPayType().equals(PayType.WX_APP.getCode())){
            CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
            sysUserExt.setWxAppid(commonSystemConfig.getAppId2());
        }
        //创建tradeWeixin
        createTradeWeixin(tradeBase, sysUserExt);
        if (prePayDto.getPayType() == null) {
            logger.info("prePayDto.getPayType()=" + prePayDto.getPayType() + ",设置默认的 PayType.WX_JSAPI");
            prePayDto.setPayType(PayType.WX_JSAPI.getCode());
        }
        //不同支付类型参数获取
        if (prePayDto.getPayType().equals(PayType.WX_JSAPI.getCode())) {
            return getWxJsapipayInfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else if (prePayDto.getPayType().equals(PayType.WX_H5.getCode())) {
            return getWxH5Payinfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else if (prePayDto.getPayType().equals(PayType.WX_APP.getCode())) {
            return getWxAppPayInfo(orderNo, fee, user, sysUserExt, tradeBase);
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.PAYTYPE_NULL);
            return null;
        }
    }

    /**
     * 生成回调地址
     *
     * @param request
     * @return
     */
    private String getPayCallbackUrlOfficial(HttpServletRequest request) {
        String callbackUrl = ContextUtil.getHostWithContextPath(request);
        if (StringUtils.isBlank(SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath())) {
            callbackUrl += "/app/wxPay/wxPayNotifyOfficial";
            logger.warn("===> 系统未配置微信支付回调URI,采用默认wxPayNotify=" + callbackUrl);
        } else {
            if (SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath().startsWith("/")) {
                callbackUrl += SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath().substring(1, SysConfigUtils.get(CommonSystemConfig.class).getWxPayCallBackUrlPath().length());
            }
        }
        return callbackUrl;
    }

}
