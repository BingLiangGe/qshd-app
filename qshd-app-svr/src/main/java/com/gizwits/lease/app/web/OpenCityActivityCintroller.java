package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.IdGenerator;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveDto;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveRegDto;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.coupon.entity.CouponActiveReceiveLog;
import com.gizwits.lease.coupon.entity.CouponUserActionLog;
import com.gizwits.lease.coupon.service.CouponActiveBuyOneFreeOneService;
import com.gizwits.lease.coupon.service.CouponKeyService;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.coupon.vo.ReceiveCouponActiveVo;
import com.gizwits.lease.enums.CouponStatusType;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.dto.OpenCityPackageAddDto;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.reason.service.ReasonOptionService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.OpenCityActivityDto;
import com.gizwits.lease.user.dto.OpenCityActivityLoginDto;
import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.IntegralUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;


/**
 * @describe:
 * @Author: zhousy
 * @Date: 2020-05-12
 **/
@EnableSwagger2
@Api(description = "开城活动")
@RestController
@RequestMapping(value = "/app/opencityactivity")
public class OpenCityActivityCintroller extends BaseController {

    protected final static Logger logger = LoggerFactory.getLogger("USER_LOGGER");
    @Autowired
    private RedisService redisService;


    @Autowired
    private UserService userService;

    @Autowired
    private CouponKeyService couponKeyService;

    @Autowired
    private ReasonOptionService reasonOptionService;

    @Autowired
    private CouponService couponService;
    @Autowired
    private CouponActiveBuyOneFreeOneService couponActiveBuyOneFreeOneService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "开城巨惠手机验证码", notes = "开城巨惠手机验证码（老用户不发短信，只发新用户）", consumes = "application/json")
    @RequestMapping(value = "/getOpenCityMessage", method = RequestMethod.POST)
    public ResponseObject getOpenCityMessage(@RequestBody @Valid RequestObject<OpenCityActivityLoginDto> requestObject){
        userService.getOpenCityMessage(requestObject.getData());
        return success();
    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "开城巨惠一重豪礼：7天优惠券", notes = "开城巨惠一重豪礼：7天优惠券", consumes = "application/json")
    @RequestMapping(value = "/getOpenCityCoupon", method = RequestMethod.POST)
    public ResponseObject getOpenCityCoupon(@RequestBody @Valid RequestObject<OpenCityActivityDto> requestObject){

        return success(couponKeyService.getOpenCityCoupon(requestObject.getData()));
    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "开城巨惠活动配置", notes = "开城巨惠活动配置", consumes = "application/json")
    @RequestMapping(value = "/getopencityconfig", method = RequestMethod.POST)
    public ResponseObject getOpenCityConfig(@RequestBody @Valid RequestObject<String> requestObject){
        String data = requestObject.getData();
        return success(reasonOptionService.getOpenCity(data));
    }

    //    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "开城活动买卡前 登陆/注册", notes = "开城活动买卡前 登陆/注册", consumes = "application/json")
    @PostMapping(value = "/login")
    public ResponseObject login(@RequestBody @Valid RequestObject<OpenCityActivityDto> requestObject) {
        return success(userService.OpenCityLogin(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "开城活动下单", notes = "开城活动下单", consumes = "application/json")
    @PostMapping(value = "/add")
    public ResponseObject add(@RequestBody @Valid RequestObject<OpenCityPackageAddDto> requestObject) {
        OpenCityPackageAddDto addDto = requestObject.getData();
        User user = userService.getCurrentUser();
        String lockId= redisService.generateLockId(ReceiveCouponActiveDto.class,user.getId() + "_" + addDto.getCityType());
        boolean islock = redisService.lock(lockId,true,10,1);
        if(!islock) {
            logger.error("重复开城活动下单，检测【Redis】 获取锁失败：{}", lockId);
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVCE_BUSY);
        }
        return timePackageOrderService.addOpenCity(addDto);
    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "微信分享配置", notes = "微信分享配置", consumes = "application/json")
    @PostMapping(value = "/weixinconfig")
    public ResponseObject weiXinConfig(@RequestBody @Valid RequestObject<String> requestObject,HttpServletRequest request) {

        return success(userService.getweiXinSignature(requestObject.getData(),request));
    }

    @ApiOperation(value = "领取活动优惠券", notes = "领取活动优惠券", consumes = "application/json")
    @RequestMapping(value = "/receiveCoupon", method = RequestMethod.POST)
    public ResponseObject receiveCoupon(@RequestBody @Valid RequestObject<ReceiveCouponActiveDto> requestObject) {
        ReceiveCouponActiveDto data = requestObject.getData();
        if (Objects.isNull(data.getActiveId())) {
            logger.error("活动已失效|{}",requestObject.getData());
            return new ResponseObject("-1", "活动已失效");
        }

        Coupon coupon = couponService.selectById(data.getActiveId());
        if (Objects.isNull(coupon)) {
            logger.error("活动不存在|{}",requestObject.getData());
            return new ResponseObject("-1", "活动不存在");
        }
        //判断活动类型，只有用户领取的才能领取
        if(!coupon.getGrantCondition().equals(3)){
            return new ResponseObject("-1", "领取失败，您无法参与此活动");
        }
        //判断活动状态
        if(!coupon.getStatus().equals(0)){
            if(coupon.getStatus().equals(CouponStatusType.RELEASE.getCode())|| coupon.getStatus().equals(CouponStatusType.AUDIT.getCode())) {
                logger.error("该城市活动还未开始|状态码={}|{}",coupon.getStatus(),requestObject.getData());
                return new ResponseObject("-1", "该城市活动还未开始");
            }else{
                logger.error("该城市活动已结束|状态码={}|{}",coupon.getStatus(),requestObject.getData());
                return new ResponseObject("-1", "该城市活动已结束");
            }
        }
        Date activeNowTime =new Date();
        //判断活动时间
        if(coupon.getGrantStartTime().getTime()>activeNowTime.getTime()){
            logger.error("该城市活动还未开始|{}",requestObject.getData());
            return new ResponseObject("-1", "该城市活动还未开始");
        }else if(coupon.getGrantEndTime().getTime()<activeNowTime.getTime()){
            logger.error("该城市活动已结束|{}",requestObject.getData());
            return new ResponseObject("-1", "该城市活动已结束");
        }
        if(!coupon.getShareHash().equals(data.getVerifySign())){
            logger.error("活动签名校验失败|{}",requestObject.getData());
            return new ResponseObject("-1", "活动签名校验失败");
        }
        boolean flag = false;
        if (Objects.nonNull(coupon.getCity())) {
            if(Objects.isNull(data.getCity())){
                logger.error("请检查城市参数|{}",requestObject.getData());
                return new ResponseObject("-1", "请检查城市参数");
            }
            //活动配置无城市
            if (!coupon.getCity().equals(data.getCity())) {
                logger.error("该城市无次活动|{}",requestObject.getData());
                return new ResponseObject("-1", "该城市无次活动");
            }
            flag = true;
        } else {
            flag = true;
        }

        if (flag) {
            String message = data.getMessage();
            String mobile = data.getMobile();
            String code = redisService.getRegisterMessageCode(mobile);

            logger.info("领取活动优惠券：{}，前端验证码：{}，缓存验证码：{}", mobile, message, code);
            if (!Objects.equals(message, code)) {
                LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
            }
            Date nowDate = new Date();
            User user = userService.getUserByMobile(data.getMobile());
            boolean isNewUser = false;
            if (Objects.isNull(user)) {  // 无此用户，进行注册
                //注册
                user = new User();
                String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
                user.setUsername(username);
                user.setMobile(mobile);
                user.setCtime(nowDate);
                user.setUtime(nowDate);
                user.setLastLoginTime(nowDate);
                userService.insertOrUpdate(user);
                user = userService.getUserByMobile(mobile);
                isNewUser =true;
            }
            //记录活动参与
            CouponActiveReceiveLog receiveLog = new CouponActiveReceiveLog();
            receiveLog.setCouponId(coupon.getCouponId());
            receiveLog.setCouponName(coupon.getName());
            receiveLog.setCtime(new Date());
            receiveLog.setProvince(coupon.getProvince());
            receiveLog.setCity(coupon.getCity());
            receiveLog.setCouponType(coupon.getType());
            receiveLog.setUserId(user.getId());
            if(isNewUser){//用户类型  1 新用户   2老用户
                receiveLog.setUserType(1);
            }else{
                receiveLog.setUserType(2);
            }
            receiveLog.insert();

            couponKeyService.receiveCoupon(coupon, user, coupon.getCity() + "活动");
            return success();
        }
        return new ResponseObject("-1", "该城市不参与此次活动");
    }

    @ApiOperation(value = "领取活动优惠券注册/登录手机验证码", notes = "领取活动优惠券注册/登录手机验证码(新/老用户发短信)", consumes = "application/json")
    @RequestMapping(value = "/getreceiveCouponMessage", method = RequestMethod.POST)
    public ResponseObject getreceiveCouponMessage(@RequestBody @Valid RequestObject<ReceiveCouponActiveRegDto> requestObject) {
        ReceiveCouponActiveRegDto activeDto = requestObject.getData();
        userService.getreceiveCouponMessage(activeDto.getMobile());
        return success();
    }

    @ApiOperation(value = "校验用户领取活动优惠券情况", notes = "校验用户领取活动优惠券情况", consumes = "application/json")
    @RequestMapping(value = "/verifySignReceiveMessage", method = RequestMethod.POST)
    public ResponseObject verifySignReceiveMessage(@RequestBody @Valid RequestObject<ReceiveCouponActiveRegDto> requestObject) {
        ReceiveCouponActiveRegDto activeDto = requestObject.getData();
        User user = userService.getUserByMobile(activeDto.getMobile());
        if(Objects.nonNull(user)) {
            if(Objects.nonNull(activeDto.getActiveId())) {
                Coupon coupon = couponService.selectById(activeDto.getActiveId());
                if (Objects.isNull(coupon)) {
                    logger.error("活动不存在|{}", requestObject.getData());
                    return new ResponseObject("-1", "活动不存在");
                }
                if (Objects.isNull(coupon.getShareHash())) {
                    logger.error("该活动无签名，校验失败{}|{}", coupon.getCouponId(), requestObject.getData());
                    return new ResponseObject("-1", "活动签名校验失败");
                }
                if (!coupon.getShareHash().equals(activeDto.getVerifySign())) {
                    logger.error("活动签名校验失败|{}", requestObject.getData());
                    return new ResponseObject("-1", "活动签名校验失败");
                }
                boolean checkcoupon = couponKeyService.checkActiveCoupon(coupon, user);
                if (!checkcoupon) {
                    return new ResponseObject("-1", "活动已失效");
                }
            }
            if(Objects.nonNull(activeDto.getBuyActiveId())){
                CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne =couponActiveBuyOneFreeOneService.findActiveBuyOne(activeDto.getBuyActiveId());
                if(Objects.isNull(couponActiveBuyOneFreeOne)){
                    logger.error("买一送一活动不存在|{}", requestObject.getData());
                    return new ResponseObject("-1", "该活动不存在");
                }
                return couponActiveBuyOneFreeOneService.checkActiveBuyOne(couponActiveBuyOneFreeOne,activeDto,user);
            }
        }
        return success();
    }

    @ApiOperation(value = "东莞买一送一活动下单 登陆/注册", notes = "买一送一活动下单 登陆/注册", consumes = "application/json")
    @PostMapping(value = "/activelogin")
    public ResponseObject activelogin(@RequestBody @Valid RequestObject<ReceiveCouponActiveDto> requestObject) {
        ReceiveCouponActiveDto activeDto =requestObject.getData();
        String message = activeDto.getMessage();
        String mobile = activeDto.getMobile();
        String code = redisService.getRegisterMessageCode(mobile);

        logger.info("买一送一活动：{}，前端验证码：{}，缓存验证码：{}", mobile, message, code);
        if (!Objects.equals(message, code)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }
        CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneService.findActiveBuyOne(activeDto.getBuyActiveId());
        if(Objects.isNull(couponActiveBuyOneFreeOne)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        if(!couponActiveBuyOneFreeOne.getCity().equals(activeDto.getCity())){
            logger.error("买一送一活动城市未开通|{}", requestObject.getData());
            return new ResponseObject("-1", "该城市无此活动");
        }
        Date nowDate = new Date();
        User user = userService.getUserByMobile(activeDto.getMobile());
        boolean isNewUser = false;
        if (Objects.isNull(user)) {  // 无此用户，进行注册
            //注册
            user = new User();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setMobile(mobile);
            user.setCtime(nowDate);
            user.setUtime(nowDate);
            user.setLastLoginTime(nowDate);
            userService.insertOrUpdate(user);
            user = userService.getUserByMobile(mobile);
            isNewUser =true;
            //注册积分
            try {
                IntegralUtil.createIntegralRecords(StrategyKey.REGISTER.getCode(),user.getId(),null);
            } catch (IOException e) {
                logger.error("register integral exception：{}",e.getMessage(),e);
            }
        }
        //记录活动参与
        CouponActiveReceiveLog receiveLog = new CouponActiveReceiveLog();
        receiveLog.setCouponId(couponActiveBuyOneFreeOne.getCouponId());
        receiveLog.setCouponName(couponActiveBuyOneFreeOne.getCouponName());
        receiveLog.setCtime(new Date());
        receiveLog.setProvince(couponActiveBuyOneFreeOne.getProvince());
        receiveLog.setCity(couponActiveBuyOneFreeOne.getCity());
        receiveLog.setBuyOneActiveId(couponActiveBuyOneFreeOne.getId());
        receiveLog.setUserId(user.getId());
        if(isNewUser){//用户类型  1 新用户   2老用户
            receiveLog.setUserType(1);
        }else{
            receiveLog.setUserType(2);
        }
        receiveLog.insert();
        //登陆
        TokenDto tokenDto = userService.updateUserToken(user);
        tokenDto.setUid(user.getId() + "");
        tokenDto.setUserToken(tokenDto.getJwtAuthenticationDto().getToken());

        // 登陆积分
        try {
            IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),user.getId(),null);
        } catch (IOException e) {
            logger.error("login integral exception：{}",e.getMessage(),e);
        }

        return success(tokenDto);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "东莞买一送一活动下单", notes = "东莞买一送一活动下单", consumes = "application/json")
    @PostMapping(value = "/dgpayone")
    public ResponseObject dgpayone(@RequestBody @Valid RequestObject<ReceiveCouponActiveDto> requestObject) {
        ReceiveCouponActiveDto activeDto = requestObject.getData();
        CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneService.findActiveBuyOne(activeDto.getBuyActiveId());

        if(Objects.isNull(activeDto.getBuyActiveId())){
            logger.error("买一送一活动参数错误|{}", requestObject.getData());
            return new ResponseObject("-1", "参数错误");
        }
        if(!couponActiveBuyOneFreeOne.getCity().equals(activeDto.getCity())){
            logger.error("买一送一活动城市未开通|{}", requestObject.getData());
            return new ResponseObject("-1", "该城市无此活动");
        }
        User user = userService.getCurrentUser();
        String lockId= redisService.generateLockId(ReceiveCouponActiveDto.class,user.getId() + "_" + activeDto.getBuyActiveId());
        boolean islock = redisService.lock(lockId,true,10,1);
        if(!islock) {
            logger.error("重复提交买一送一活动参数错误，检测【Redis】 获取锁失败：{}", lockId);
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVCE_BUSY);
        }

        String orderNo = timePackageOrderService.addBuyOneActiveChargeOrder(activeDto,user);
        return success(orderNo);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "活动数据统计", notes = "活动数据统计", consumes = "application/json")
    @PostMapping(value = "/cnzz")
    public ResponseObject cnzz(@RequestBody @Valid RequestObject<ReceiveCouponActiveVo> requestObject) {
        ReceiveCouponActiveVo activeVo = requestObject.getData();
        CouponUserActionLog actionLog = new CouponUserActionLog();
        actionLog.setCtime(new Date());
        boolean isInsert = false;
        int count =0;
        boolean isOldUusr =false;
        if(Objects.nonNull(activeVo.getAction())) {
            actionLog.setAction(activeVo.getAction());
            isInsert =true;
        }
        if(Objects.nonNull(activeVo.getActiveId())) {
            actionLog.setActiveId(activeVo.getActiveId());
            isInsert =true;
        }
        if(Objects.nonNull(activeVo.getActiveName())) {
            actionLog.setActiveName(activeVo.getActiveName());
            isInsert =true;
        }
        if(Objects.nonNull(activeVo.getBuyActiveId())) {
            actionLog.setBuyActiveId(activeVo.getBuyActiveId());
        }
        actionLog.setProvince(activeVo.getProvince());
        actionLog.setCity(activeVo.getCity());
        if(Objects.nonNull(activeVo.getType())) {
            actionLog.setType(activeVo.getType());
        }
        if(Objects.nonNull(activeVo.getUrl())) {
            actionLog.setUrl(activeVo.getUrl());
            isInsert = true;
        }

        actionLog.setUserId(activeVo.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String ctime = sdf.format(new Date());
        try {
            if(Objects.nonNull(activeVo.getMobile()) && Objects.nonNull(activeVo.getUserId())) {
                User user = userService.selectById(activeVo.getUserId());
                if(Objects.nonNull(user)){
                    isOldUusr =true;
                    actionLog.setMobile(user.getMobile());
                }else{
                    user = userService.selectById(activeVo.getUserId());
                    if(Objects.nonNull(user)){
                        isOldUusr =true;
                        actionLog.setMobile(user.getMobile());
                    }
                }

                isInsert = true;

                count = userService.hasUserCount(user.getId()+"",ctime);
                if(count>0){
                    actionLog.setUserType(1);
                }else{
                    if(isOldUusr) {
                        actionLog.setUserType(2);
                    }
                }
            }else{
                if(Objects.nonNull(activeVo.getUserId())) {
                    User user = userService.selectById(activeVo.getUserId());
                    if(Objects.nonNull(user)){
                        isOldUusr =true;
                        actionLog.setMobile(user.getMobile());
                    }
                    if(count==0 && isOldUusr==false){
                        count = userService.hasUserCount(activeVo.getUserId()+"",ctime);
                        if(count>0){
                            actionLog.setUserType(1);
                        }
                    }else{
                        if(isOldUusr) {
                            actionLog.setUserType(2);
                        }
                    }
                    isInsert =true;
                }else if(Objects.nonNull(activeVo.getMobile())) {
                    actionLog.setMobile(activeVo.getMobile());
                    isInsert = true;

                    User user = userService.getUserByMobile(activeVo.getMobile());
                    if(Objects.nonNull(user)){
                        isOldUusr =true;
                        actionLog.setMobile(user.getMobile());
                    }else{
                        actionLog.setMobile(activeVo.getMobile());
                    }
                    count = userService.hasUserCount(activeVo.getMobile(),ctime);
                    if(count>0){
                        actionLog.setUserType(1);
                    }else{
                        if(isOldUusr) {
                            actionLog.setUserType(2);
                        }
                    }
                }
            }
        }catch (Exception ex){
            logger.error("上报统计数据过程异常={}",ex);
        }

        if(isInsert) {
            actionLog.insert();
        }
        return success();
    }

    @ApiOperation(value = "买一送一动配置(h5)", notes = "买一送一动配置(h5)", consumes = "application/json")
    @RequestMapping(value = "/getbuyonefreeonecf", method = RequestMethod.POST)
    public ResponseObject getBuyOneFreeOneConfig(@RequestBody @Valid RequestObject<Integer> requestObject){
        Integer data = requestObject.getData();
        return success(reasonOptionService.getBuyOneFreeOneConfig(data));
    }

}
