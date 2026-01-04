package com.gizwits.lease.coupon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.utils.IdGenerator;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.coupon.dto.CouponBuyActivityDTO;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.service.CouponBuyActivityService;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.enums.CouponStatusType;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.IntegralUtil;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 优惠卷购买活动
 *
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/05/28 16:41
 */
@Service
@Slf4j
public class CouponBuyActivityServiceImpl implements CouponBuyActivityService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CouponService couponService;

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Resource(name = "redisTemplate")
    private RedisTemplate redisTemplate;

    /** N分钟内只能发送N次 */
    private String CHECK_MOBILE_SEND_COUNT_REDIS_KEY = "checkMobileSendCountRedisKey_";
    /** 时间限制（分钟） */
    private Integer CHECK_MOBILE_SEND_COUNT_TIMEOUT = 1;
    /** N分钟内最大发送次数 */
    private Integer CHECK_MOBILE_SEND_MAX_COUNT = 2;


    /** N分钟内错误验证次数 */
    private String CHECK_MOBILE_FAIL_VERIFY_COUNT_REDIS_KEY = "checkMobileFailVerifyCountRedisKey_";
    /** 时间限制（分钟） */
    private Integer CHECK_MOBILE_FAIL_VERIFY_COUNT_TIMEOUT = 10;
    /** N分钟内最大发送次数 */
    private Integer CHECK_MOBILE_FAIL_VERIFY_MAX_COUNT = 5;


    /**
     * 获取活动倒计时（毫秒）
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 10:50
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject<java.lang.Long>
     **/
    public ResponseObject<Long> getActivityCountdown(CouponBuyActivityDTO dto) {
        log.info("###getActivityCountdown  优惠卷购买活动、获取活动倒计时（毫秒）    入参  dto = {}", JSONObject.toJSONString(dto));
        if (StringUtils.isEmpty(dto.getActiveId())) {
            return new ResponseObject("1", "活动ID为空", 0);
        }
        Coupon coupon = couponService.selectById(dto.getActiveId());
        if (Objects.isNull(coupon)) {
            log.error("###getActivityCountdown  优惠卷购买活动、获取活动倒计时（毫秒）   活动不存在");
            return new ResponseObject("1", "当前活动不存在或已过期", 0);
        }
        if (!StringUtils.isEmpty(coupon.getShareHash())) {
            if(!coupon.getShareHash().equals(dto.getVerifySign())){
                log.error("###getActivityCountdown  优惠卷购买活动、获取活动倒计时（毫秒）  活动签名校验失败");
                return new ResponseObject("1", "活动签名校验失败", 0);
            }
        }

        //判断活动状态
        if (!coupon.getStatus().equals(CouponStatusType.CONDUCT.getCode())) {
            if (coupon.getStatus().equals(CouponStatusType.RELEASE.getCode()) || coupon.getStatus().equals(CouponStatusType.AUDIT.getCode())) {
                log.error("###getActivityCountdown  优惠卷购买活动、获取活动倒计时（毫秒）  该活动还未开始 状态码={}", coupon.getStatus());
                return new ResponseObject("0", "该活动还未开始", 0);
            } else {
                log.error("###getActivityCountdown  优惠卷购买活动、获取活动倒计时（毫秒）  状态码={}", coupon.getStatus());
                return new ResponseObject("0", "该活动已结束", 0);
            }
        }

        //发放结束时间
        long curTime = System.currentTimeMillis();
        long endTime = coupon.getGrantEndTime().getTime();
        log.info("###getActivityCountdown  优惠卷购买活动、获取活动倒计时（毫秒）    出参 = {}", (endTime - curTime));
        return new ResponseObject("0", "成功", (endTime - curTime) );
    }


    /**
     * 发送验证码
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/28 18:21
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject
     **/
    public ResponseObject sendSmsVerify(CouponBuyActivityDTO dto) {
        log.info("###sendSmsVerify  优惠卷购买活动、发送验证码    入参  dto = {}", JSONObject.toJSONString(dto));
        ResponseObject checkResult = checkActivityInfo(dto, Boolean.FALSE);
        if(!"0".equals(checkResult.getCode())){
            return checkResult;
        }

        //加锁
        String lockId= redisService.generateLockId(CouponBuyActivityDTO.class,dto.getMobile() + "_" + dto.getActiveId());
        boolean islock = redisService.lock(lockId,true,10,1);
        if(!islock) {
            log.error("###sendSmsVerify  优惠卷购买活动、发送验证码  重复发送，检测【Redis】 获取锁失败：{}", lockId);
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVCE_BUSY);
        }

        //校验手机限定时间内失败次数
        String checkMobileResult = this.checkMobileFailVerifyCount(dto.getMobile(), Boolean.FALSE);
        if(!StringUtils.isEmpty(checkMobileResult)){
            return new ResponseObject("1", checkMobileResult);
        }

        //校验手机限定时间内发送的次数
        checkMobileResult = this.checkMobileSendCount(dto.getMobile(), Boolean.FALSE);
        if(!StringUtils.isEmpty(checkMobileResult)){
            return new ResponseObject("1", checkMobileResult);
        }

        //发送的手机号
        List<String> mobileList = new ArrayList<>();
        mobileList.add(dto.getMobile());
        //验证码
        int code = (int)((Math.random()*9+1)*1000);
        List<String> params = new ArrayList<>();
        params.add(String.valueOf(code));
        //构建短信发送参数
        JSONObject sendSmsParamDTO = new JSONObject();
        sendSmsParamDTO.put("type", "1");//1=短信验证码
        sendSmsParamDTO.put("mobileList", mobileList);
        sendSmsParamDTO.put("params", params);
        sendSmsParamDTO.put("source", "couponBuyActivity");
        //获取消息服务-短信发送接口地址
        String msgUrl = SysConfigUtils.get(CommonSystemConfig.class).getMessageServer();
        ResponseEntity<ResponseObject> sendResult= restTemplate.postForEntity(msgUrl, sendSmsParamDTO, ResponseObject.class);
        log.info("###sendSmsVerify  优惠卷购买活动、发送验证码   短信发送结果 = "+JSONObject.toJSONString(sendResult));
        if(sendResult!=null && sendResult.getBody() != null && "0".equals(sendResult.getBody().getCode())){
            //发送成功、缓存至redis
            this.checkMobileSendCount(dto.getMobile(), Boolean.TRUE);
            redisService.cacheRegisterMessageCode(dto.getMobile(), String.valueOf(code), 300L);
            return new ResponseObject("0", "发送成功");
        }else{
            return new ResponseObject("1", "发送失败");
        }
    }

    /**
     * 登录
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 16:02
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject<com.gizwits.lease.user.dto.TokenDto>
     **/
    public ResponseObject<TokenDto> login(CouponBuyActivityDTO dto){
        log.info("###login  优惠卷购买活动、登录    入参  dto = {}", JSONObject.toJSONString(dto));
        ResponseObject<Coupon> checkResult = checkActivityInfo(dto, Boolean.FALSE);
        if(!"0".equals(checkResult.getCode())){
            return new ResponseObject(checkResult.getCode(), checkResult.getMessage());
        }

        if (StringUtils.isEmpty(dto.getVerifyCode())) {
            return new ResponseObject("1", "验证码为空");
        }
        //校验验证码
        String code = redisService.getRegisterMessageCode(dto.getMobile());
        log.info("###login  优惠卷购买活动、登录   前端验证码：{}，缓存验证码：{}", dto.getVerifyCode(), code);
        if (!Objects.equals(dto.getVerifyCode(), code)) {
            //记录失败次数
            this.checkMobileFailVerifyCount(dto.getMobile(), Boolean.TRUE);
            return new ResponseObject(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE.getCode(),
                    LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE.getMessage());
        }
        //用户是否已注册？
        User user = userService.getUserByMobile(dto.getMobile());
        if (Objects.isNull(user)) {
            //注册
            Date nowDate = new Date();
            user = new User();
            String username = dto.getMobile().substring(dto.getMobile().length() - 5, dto.getMobile().length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setMobile(dto.getMobile());
            user.setCtime(nowDate);
            user.setUtime(nowDate);
            user.setLastLoginTime(nowDate);
            boolean insert = userService.insert(user);
            if(!insert){
                return new ResponseObject("1", "新用户、注册失败");
            }
            user = userService.getUserByMobile(dto.getMobile());
            if(user==null){
                return new ResponseObject("1", "用户不存在");
            }

            //增加 注册积分
            try {
                IntegralUtil.createIntegralRecords(StrategyKey.REGISTER.getCode(),user.getId(),null);
            } catch (IOException e) {
                log.error("###login  优惠卷购买活动、登录   注册送积分异常",e);
            }
        }

        //登陆
        TokenDto tokenDto = userService.updateUserToken(user);
        tokenDto.setUserToken(tokenDto.getJwtAuthenticationDto().getToken());

        // 登陆积分
        try {
            IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),user.getId(),null);
        } catch (IOException e) {
            log.error("###login  优惠卷购买活动、登录   登录送积分异常",e);
        }
        log.info("###login  优惠卷购买活动、登录    出参 = {}", JSONObject.toJSONString(tokenDto));
        return new ResponseObject("0", "登录成功", tokenDto);
    }



    /**
     * 创建 优惠券购买订单   【返回订单号】
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/28 21:02
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject
     **/
    public ResponseObject<String> createCouponBuyOrder(CouponBuyActivityDTO dto){
        log.info("###createCouponBuyOrder  优惠卷购买活动、创建订单    入参  dto = {}", JSONObject.toJSONString(dto));
        //获取登录用户
        User user = userService.getCurrentUser();

        ResponseObject<Coupon> checkResult = this.checkActivityInfo(dto, Boolean.TRUE);
        if(!"0".equals(checkResult.getCode())){
            return new ResponseObject(checkResult.getCode(), checkResult.getMessage());
        }

        //加锁
        String lockId= redisService.generateLockId(CouponBuyActivityDTO.class,user.getId() + "_" + dto.getActiveId());
        boolean islock = redisService.lock(lockId,true,10,1);
        if(!islock) {
            log.error("###createCouponBuyOrder  优惠卷购买活动、创建订单  重复下单，检测【Redis】 获取锁失败：{}", lockId);
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVCE_BUSY);
        }

        //获取活动信息
        Coupon coupon = checkResult.getData();

        ArrayList<Integer> list = new ArrayList<>();
        list.add(OrderStatus.FINISH.getCode());
        list.add(OrderStatus.REFUNDED.getCode());

        /** 判断活动总共 可 领取的总数 */
        if(coupon.getCouponNumber()!=null && coupon.getCouponNumber().intValue() >= 0){
            int totalCount = userWalletChargeOrderService.selectCount(new EntityWrapper<UserWalletChargeOrder>()
                    .in("status", list)
                    .eq("coupon_id", coupon.getCouponId()));
            /*EntityWrapper<CouponData> wrapper = new EntityWrapper<>();
            wrapper.eq("coupon_id", coupon.getCouponId());
            wrapper.eq("is_delete", 0);
            int totalCount = couponDataService.selectCount(wrapper);*/
            log.info("###createCouponBuyOrder  优惠卷购买活动、创建订单  当前活动总共下单数 = {}， 活动限制下单数 = {}", totalCount, coupon.getCouponNumber());
            if( totalCount >= coupon.getCouponNumber().intValue() ){
                log.info("###createCouponBuyOrder  优惠卷购买活动、创建订单  本次活动参与次数已达上限 coupon_id = {}, user_id = {}", coupon.getCouponId(), user.getId());
                return new ResponseObject("1", "本次活动参与次数已达上限，感谢您的参与！更多活动，敬请关注骑士换电。");
            }
        }


        /** 判断个人 可 领取的总数 */
        //PeopleLimitNumber = 0 为不限制
        if(coupon.getPeopleLimitNumber() > 0){
            int thisUserCount = userWalletChargeOrderService.selectCount(new EntityWrapper<UserWalletChargeOrder>()
                    .eq("user_id",user.getId())
                    .in("status", list)
                    .eq("coupon_id", coupon.getCouponId()));

            /*EntityWrapper<CouponData> wrapper = new EntityWrapper<>();
            wrapper.eq("coupon_id", coupon.getCouponId());
            wrapper.eq("user_id", user.getId());
            wrapper.eq("is_delete", 0);
            int thisUserCount = couponDataService.selectCount(wrapper);*/

            log.info("###createCouponBuyOrder  优惠卷购买活动、创建订单  当前用户{}该活动{}总共下单数 = {}， 活动限制每人下单数 = {}", user.getId(), coupon.getCouponId(), thisUserCount, coupon.getPeopleLimitNumber());

            //每人限量数量
            if(thisUserCount >= coupon.getPeopleLimitNumber() ){
                log.info("###createCouponBuyOrder  优惠卷购买活动、创建订单  当前用户已限购 userId = {}, CouponId = {}, userCount = {}, limitCount = {}",
                        user.getId(), coupon.getCouponId(), thisUserCount, coupon.getPeopleLimitNumber());
                //return new ResponseObject("1", "当前活动每人仅限参与"+coupon.getPeopleLimitNumber()+"次，您已超出限额。谢谢参与！");
                return new ResponseObject("1", "本次活动您参与的次数已达上限，感谢您的参与！更多活动，敬请关注骑士换电。");
            }
        }

        //创建 钱包充值 订单
        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        String chargeOrderNo = LeaseUtil.generateOrderNo(TradeOrderType.BUY_COUPON.getCode());
        userWalletChargeOrder.setChargeOrderNo(chargeOrderNo);
        userWalletChargeOrder.setWalletType(WalletEnum.COUPON.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.COUPON.getName());
        userWalletChargeOrder.setCtime(new Date());
        userWalletChargeOrder.setUsername(user.getNickname());
        userWalletChargeOrder.setUserId(user.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());//创建订单
        userWalletChargeOrder.setFee(coupon.getPaymentAmount().doubleValue());//支付金额
        userWalletChargeOrder.setCouponId(coupon.getCouponId());//对应优惠券活动ID
        userWalletChargeOrder.setProvince(coupon.getProvince());
        userWalletChargeOrder.setCity(coupon.getCity());
        //能否退款，默认为1 true 可退款，不可退款标识为 0 false
        userWalletChargeOrder.setIsrefund(false);

        log.info("###createCouponBuyOrder  优惠卷购买活动、创建订单  保存的钱包充值订单信息  = {}", JSONObject.toJSONString(userWalletChargeOrder));

        //保存充值订单
        boolean insert = userWalletChargeOrder.insert();
        if(!insert){
            return new ResponseObject("1", "订单创建失败");
        }
        log.info("###createCouponBuyOrder  优惠卷购买活动、创建订单   创建成功   orderNo = "+userWalletChargeOrder.getChargeOrderNo());
        return new ResponseObject("0", "订单创建成功", userWalletChargeOrder.getChargeOrderNo());
    }



    /**
     * 微信 预支付
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/29 18:43
     * @param chargeOrderNo
     * @param payType
     * @return java.util.Map<java.lang.String,java.lang.Object>
     **/
    public Map<String, Object> prePay(String chargeOrderNo, Integer payType) {
        log.info("###prePay  优惠卷购买活动、微信 预支付    入参  chargeOrderNo = {}, payType = {}", chargeOrderNo, payType);


        //加锁
        String lockId= redisService.generateLockId(CouponBuyActivityDTO.class,chargeOrderNo + "_" + payType);
        boolean islock = redisService.lock(lockId,true,10,1);
        if(!islock) {
            log.error("###prePay  优惠卷购买活动、微信 预支付  重复下单，检测【Redis】 获取锁失败：{}", lockId);
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVCE_BUSY);
        }


        UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectById(chargeOrderNo);

        if (userWalletChargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        Product product = productService.selectOne(new EntityWrapper<Product>()
                .eq("gizwits_product_key", SpecialProduct.BOLIWEI_CABINET_PK)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        SysUserExt sysUserExt = sysUserExtService.selectById(product.getManufacturerId());
        sysUserExt.setWxPayBody("优惠券购买活动");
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
        Map<String, Object> map = new HashMap<>();
        map.put("orderNo", userWalletChargeOrder.getChargeOrderNo());

        map.put("fee", userWalletChargeOrder.getFee());
        map.put("sysUserExt", sysUserExt);
        map.put("subject", TradeOrderType.BUY_COUPON.getName());
        map.put("body", "骑士换电-购买优惠券");

        UserWalletChargeOrder forUpdate = new UserWalletChargeOrder();
        forUpdate.setChargeOrderNo(userWalletChargeOrder.getChargeOrderNo());
        forUpdate.setPayType(payType);
        forUpdate.setStatus(OrderStatus.PAYING.getCode());
        forUpdate.setUtime(new Date());
        forUpdate.setPayType(PayType.WEIXINPAY.getCode());
        forUpdate.setIsrefund(userWalletChargeOrder.getIsrefund());
        forUpdate.setRemake("优惠券购买活动");
        userWalletChargeOrderService.updateById(forUpdate);

        log.info("###prePay  优惠卷购买活动、微信 预支付    出参  = {}", map);
        return map;
    }



    /**
     * 校验参数、活动配置信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/28 17:55
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject
     **/
    private ResponseObject<Coupon> checkActivityInfo(CouponBuyActivityDTO dto, Boolean isLogin){
        if (StringUtils.isEmpty(dto.getActiveId())) {
            return new ResponseObject("1", "活动ID为空");
        }

        if( !isLogin ){
            //未登录的 需校验秘钥和手机号
            if (StringUtils.isEmpty(dto.getVerifySign())) {
                return new ResponseObject("1", "活动签名为空");
            }
            if (StringUtils.isEmpty(dto.getMobile())) {
                return new ResponseObject("1", "手机号码为空");
            }
        }

        Coupon coupon = couponService.selectById(dto.getActiveId());
        log.info("######checkActivityInfo  校验参数、活动配置信息  coupon = {}", JSONObject.toJSONString(coupon));
        if (Objects.isNull(coupon)) {
            log.error("###sendSmsVerify 优惠卷购买活动、发送验证码   活动不存在");
            return new ResponseObject("1", "当前活动不存在或已过期");
        }
        if( !isLogin ){
            //未登录的 需校验秘钥
            if (!StringUtils.isEmpty(coupon.getShareHash())) {
                if(!coupon.getShareHash().equals(dto.getVerifySign())){
                    log.error("###getActivityCountdown  优惠卷购买活动、获取活动倒计时（毫秒）  活动签名校验失败");
                    return new ResponseObject("1", "活动签名校验失败", 0);
                }
            }
        }
        //判断活动状态
        if (!coupon.getStatus().equals(0)) {
            if (coupon.getStatus().equals(CouponStatusType.RELEASE.getCode()) || coupon.getStatus().equals(CouponStatusType.AUDIT.getCode())) {
                log.error("###sendSmsVerify  优惠卷购买活动、发送验证码  该活动还未开始 状态码={}", coupon.getStatus());
                return new ResponseObject("1", "该活动还未开始");
            } else {
                log.error("###sendSmsVerify  优惠卷购买活动、发送验证码  该活动已结束  状态码={}", coupon.getStatus());
                return new ResponseObject("1", "该活动已结束");
            }
        }
        Date activeNowTime = new Date();
        //判断活动时间
        if (coupon.getGrantStartTime().getTime() > activeNowTime.getTime()) {
            log.error("###sendSmsVerify  优惠卷购买活动、发送验证码  该活动还未开始 活动信息 = {}", JSONObject.toJSONString(coupon));
            return new ResponseObject("1", "该活动还未开始");
        } else if (coupon.getGrantEndTime().getTime() < activeNowTime.getTime()) {
            log.error("###sendSmsVerify  优惠卷购买活动、发送验证码  该活动已结束 活动信息 = {}", JSONObject.toJSONString(coupon));
            return new ResponseObject("1", "该活动已结束");
        }
        return new ResponseObject("0", "ok", coupon);
    }


    /**
     * 检查手机号N分钟内发送了几次短信、超出限制进行提示
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 09:25
     * @param mobile
     * @param isOp  true：判断且缓存次数   false：只判断次数
     * @return java.lang.String
     **/
    private String checkMobileSendCount(String mobile, Boolean isOp){
        String result = null;
        String countStr = (String)redisTemplate.opsForValue().get(CHECK_MOBILE_SEND_COUNT_REDIS_KEY + mobile);
        if (StringUtils.isEmpty(countStr)) {
            if(isOp){
                //之前不存在、存入
                redisTemplate.opsForValue().set(CHECK_MOBILE_SEND_COUNT_REDIS_KEY + mobile, String.valueOf(1), CHECK_MOBILE_SEND_COUNT_TIMEOUT, TimeUnit.MINUTES);
            }
        }else{
            //之前存在、判断已发送次数
            int count = Integer.parseInt(countStr);
            if(count >= CHECK_MOBILE_SEND_MAX_COUNT){
                //result = "短时间内发送短信过于频繁、请于"+CHECK_MOBILE_SEND_COUNT_TIMEOUT+"分钟后重试!";
                result = "短信请求太频繁，请稍后再试！";

            }else{
                if(isOp) {
                    //覆盖原值、但不清除过期时间
                    redisTemplate.opsForValue().set(CHECK_MOBILE_SEND_COUNT_REDIS_KEY + mobile, String.valueOf(count + 1), 0);
                }
            }
        }
        return result;
    }

    /**
     * 检查手机在N分钟内失败校验的次数
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 09:49
     * @param mobile
     * @param isOp  true：判断且缓存次数   false：只判断次数
     * @return java.lang.String
     **/
    private String checkMobileFailVerifyCount(String mobile, Boolean isOp) {
        String result = null;
        String countStr = (String)redisTemplate.opsForValue().get(CHECK_MOBILE_FAIL_VERIFY_COUNT_REDIS_KEY + mobile);
        if (StringUtils.isEmpty(countStr)) {
            if(isOp){
                //之前不存在、存入
                redisTemplate.opsForValue().set(CHECK_MOBILE_FAIL_VERIFY_COUNT_REDIS_KEY + mobile, String.valueOf(1), CHECK_MOBILE_FAIL_VERIFY_COUNT_TIMEOUT, TimeUnit.MINUTES);
            }
        }else{
            //之前存在、判断已发送次数
            int count = Integer.parseInt(countStr);
            if(count >= CHECK_MOBILE_FAIL_VERIFY_MAX_COUNT){
                result = "短时间内验证码 验证失败次数过多、请于"+CHECK_MOBILE_FAIL_VERIFY_COUNT_TIMEOUT+"分钟后重试!";

            }else{
                if(isOp){
                    //覆盖原值、但不清除过期时间
                    redisTemplate.opsForValue().set(CHECK_MOBILE_FAIL_VERIFY_COUNT_REDIS_KEY + mobile, String.valueOf(count+1), 0);
                }
            }
        }
        return result;
    }



}
