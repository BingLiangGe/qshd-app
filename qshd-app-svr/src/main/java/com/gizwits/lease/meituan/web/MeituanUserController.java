package com.gizwits.lease.meituan.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.coupon.dao.CouponActiveBuyOneFreeOneDao;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import com.gizwits.lease.fee.service.FeeStandardPromotionService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.integral.dto.RecordQueryDto;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.meituan.dto.LeaveNotifyDto;
import com.gizwits.lease.meituan.dto.UserSyncDto;
import com.gizwits.lease.meituan.vo.QualificationInfosVo;
import com.gizwits.lease.packages.dto.BlockedPackageDto;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.refund.entity.RefundReason;
import com.gizwits.lease.refund.service.RefundReasonService;
import com.gizwits.lease.user.dto.*;
import com.gizwits.lease.user.entity.CapitalFlow;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.CapitalFlowService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.vo.CardNoAndNameVo;
import com.gizwits.lease.wallet.dto.RefundDepositeOrderDto;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.weixin.dto.WxUserDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * Copyright (C), 2018-2019, 骑士换电
 * FileName: MeituanUserController
 * Author:   fuzball
 * Date:     2019/9/27 15:31
 * Description: 美团用户绑定注册发送验证码等信息
 * History:
 * <author>          <time>          <version>          <desc>
 * 作者姓名           修改时间        版本号          描述
 */
@Slf4j
@RestController
@EnableSwagger2
@Api(description = "美团用户接口")
@RequestMapping("/meituan/user")
public class MeituanUserController extends BaseController {

    private Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private UserService userService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private RefundReasonService refundReasonService;

    @Autowired
    private RecordService recordService;

    @Autowired
    private CapitalFlowService capitalFlowService;

    @Autowired
    private ChinaAreaService chinaAreaService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private FeeStandardPromotionService feeStandardPromotionService;

    @Autowired
    private InviterInfoService inviterInfoService;

    @Autowired
    CouponActiveBuyOneFreeOneDao couponActiveBuyOneFreeOneDao;

    @ApiOperation(value = "用户登录", notes = "用户通过验证码进行登录", consumes = "application/json")
    @Version(uri = "/loginforMessageCode", version = "boliwei")
    @RequestMapping(value = "/loginforMessageCode", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject<TokenDto> loginForMessageCode(@RequestBody @Valid RequestObject<UserForRegisterDto> requestObject) throws IOException {
        TokenDto tokenDto =userService.messageCodeForLogin(requestObject.getData());
        tokenDto.setUserToken(tokenDto.getJwtAuthenticationDto().getToken());
        return success(tokenDto);
    }

    @ApiOperation(value = "mt美团-身份校验", notes = "用户通过手机号MD5进行登录", consumes = "application/json")
    @RequestMapping(value = "/mtAuthentication", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject<TokenDto> mtAuthentication(@RequestBody @Valid RequestObject<UserForAuthDto> requestObject) throws IOException {
        //简单加密
        UserForAuthDto authDto =requestObject.getData();

        TokenDto tokenDto =userService.mtAuthlogin(authDto);
        return success(tokenDto);
    }

    @ApiOperation(value = "mt用户登录", notes = "用户通过验证码进行登录", consumes = "application/json")
    @RequestMapping(value = "/mtlogin", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject<TokenDto> mtlogin(@RequestBody @Valid RequestObject<String> requestObject) throws IOException {
        //简单加密
        String mtLongId = requestObject.getData();
        //去除后部分字符
        String mtDeviceId = mtLongId.substring(0,mtLongId.length()-6);

        TokenDto tokenDto =userService.mtlogin(mtDeviceId);
        return success(tokenDto);
    }

    @ApiOperation(value = "刷新登录状态", notes = "刷新用户登录状态", consumes = "application/json")
    @Version(uri = "/resetUserToken", version = "boliwei")
    @RequestMapping(value = "/resetUserToken", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject<TokenDto> resetUserTokenTime(@RequestBody @Valid RequestObject<String> requestObject ,HttpServletRequest servletRequest) throws IOException {
        User user = userService.getCurrentUser();
        String token = servletRequest.getHeader(Constants.TOKEN_HEADER_NAME);
        redisService.cacheAppUser(token, user);
        return success();
    }

    @ApiOperation(value = "短信验证码（忘记密码）", notes = "短信验证码（忘记密码）", consumes = "application/json")
    @RequestMapping(value = "/messageCode", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject messageCodeForApp(@RequestBody @Valid RequestObject<String> requestObject) {
        userService.messageCodeForForgetPassword(requestObject.getData());
        return success();
    }

    @ApiOperation(value = "短信验证码(注册）", notes = "短信验证码（注册），如果注册过则发送验证码供登陆验证", consumes = "application/json")
    @RequestMapping(value = "/message", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject messageAuthenticationCode(@RequestBody @Valid RequestObject<UserForMobileDto> requestObject) {
        UserForMobileDto mobileDto = requestObject.getData();
        if (mobileDto.getMobile().length() > 5) {
            userService.messageCodeForRegister(mobileDto.getMobile());
        }else {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_ILLEGAL);
        }
        return success();
    }

    /*@ApiOperation(value = "第三方绑定（通过手机号）", notes = "第三方绑定（通过手机号）",consumes = "application/json")
    @RequestMapping(value = "/thirdBindByMobile",method = RequestMethod.POST)
    public @ResponseBody ResponseObject thirdBindByMobile(@RequestBody @Valid RequestObject<UserForThirdBindDto> requestObject){
        return success(userService.thirdBindByMobile(requestObject.getData()));
    }*/

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户个人详情", notes = "用户用户个人详情详情", consumes = "application/json")
    @RequestMapping(value = "/get", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject<UserForDetailDto> getUser(@RequestBody @Valid RequestObject requestObject) {
        return success(userService.detail());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更新用户手机版本相关信息", notes = "更新用户手机版本相关信息",consumes = "application/json")
    @RequestMapping(value = "/updateUserMobileinfo",method = RequestMethod.POST)
    public @ResponseBody ResponseObject updateUserMobileinfo(@RequestBody @Valid RequestObject<UserUpdateMobileInfoDto> requestObject ){
        userService.updateUserMobileVersionInfo(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取用户押金和租金缴纳信息", notes = "获取用户押金和租金缴纳信息", consumes = "application/json")
    @RequestMapping(value = "/getUserCardInfo", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getUserdeposit(@RequestBody @Valid RequestObject requestObject) {
        return success(userWalletService.groupByArea());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取用户延迟缴纳押金信息", notes = "获取用户延迟缴纳押金信息", consumes = "application/json")
    @RequestMapping(value = "/getDelayDepositInfo", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getDelayDepositInfo(@RequestBody @Valid RequestObject requestObject) {
        return success(userWalletService.getDelayDepositInfo());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取用户钱包余额", notes = "获取用户钱包余额", consumes = "application/json")
    @RequestMapping(value = "/getUserWalletBalance", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getUserWalletBalance(@RequestBody @Valid RequestObject requestObject) {
        User currentUser = userService.getCurrentUser();
        return success(userWalletService.selectUserWallet(currentUser.getId(), WalletEnum.BALENCE.getCode()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取用户押金余额", notes = "获取用户押金余额", consumes = "application/json")
    @RequestMapping(value = "/getUserDeposit", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getUserDeposit(@RequestBody @Valid RequestObject requestObject) {
        return success(userWalletService.getUserDeposit());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "押金退款(验证码接口='/app/user/messageCodeBind')", notes = "押金退款(验证码接口='/app/user/messageCodeBind')", consumes = "application")
    @RequestMapping(value = "/refund/order", method = RequestMethod.POST)
    public ResponseObject refundOrder(@RequestBody @Valid RequestObject<RefundDepositeOrderDto> requestObject) {
        userWalletChargeOrderService.refundDepositeApply(requestObject.getData());
        return success();
    }
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "退款原因选项", notes = "退款原因选项", consumes = "application")
    @RequestMapping(value = "/refund/userfeedbacklist", method = RequestMethod.POST)
    public ResponseObject userFeedbackList(@RequestBody @Valid RequestObject<Page<RefundReason>> requestObject) {
        return success(refundReasonService.selectPage(requestObject.getData()));
    }

    @ApiOperation(value = "短信验证码（绑定）", notes = "短信验证码（绑定）", consumes = "application/json")
    @RequestMapping(value = "/messageCodeBind", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject messageCodeForBind(@RequestBody @Valid RequestObject<String> requestObject) {
        userService.messageCodeForBind(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户退月卡信息（可退天，退款金额）", notes = "用户退月卡信息（可退天，退款金额）", consumes = "application/json")
    @PostMapping(value = "/retreatTimePackageInfo")
    public ResponseObject retreatTimePackageInfo(@RequestBody @Valid RequestObject<String> requestObject){
        Map<String, Object> map = timePackageOrderService.retreatTimePackageInfo(requestObject.getData());
        return  success(map);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户退月卡", notes = "用户退月卡", consumes = "application/json")
    @PostMapping(value = "/retreatTimePackage")
    public ResponseObject retreatTimePackage(@RequestBody @Valid RequestObject<String> requestObject){
        boolean b = timePackageOrderService.retreatTimePackage(requestObject.getData());
//        logger.info("==================================================退月卡情况:"+b);
        return  success(b);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "冻结/解冻月卡", notes = "冻结/解冻月卡", consumes = "application")
    @PostMapping(value = "/setFrozenOrThaw")
    public ResponseObject setFrozenOrThaw(@RequestBody @Valid RequestObject<BlockedPackageDto> requestObject) {
        BlockedPackageDto data = requestObject.getData();
        String s = timePackageOrderService.setFrozenOrThaw(data.getIsBlocked(), data.getProvince(), data.getCity());
        return success(s);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "列表", notes = "列表", consumes = "application/son")
    @RequestMapping(value = "/intList", method = RequestMethod.POST)
    public ResponseObject<List<Record>> list(@RequestBody @Valid RequestObject<RecordQueryDto> requestObject) {
        List<Record> list = recordService.list(requestObject.getData());
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户卡片情况统计", notes = "用户卡片情况统计", consumes = "application/son")
    @RequestMapping(value = "/card", method = RequestMethod.POST)
    public ResponseObject card() {
        //获取当前登录用户
        User user = userService.getCurrentUser();
        Integer[] status = {2};
        List<TimePackageOrder> list = timePackageOrderService.selectList(new EntityWrapper<TimePackageOrder>()
                .eq("user_id",user.getId()).in("status",status)
                .ge("active_status",0));
        Integer month = 0;
        Integer season = 0;
        Integer half = 0;
        Integer year = 0;
        Integer day = 0;

        for(TimePackageOrder timePackageOrder : list){
            Integer num = timePackageOrder.getNum();
            if(timePackageOrder.getFormType().equals(1)){
                day = day + 1;
            }else {
                if(num>=31 && num < 93){
                    month = month + 1;
                }else if(num>=93 && num < 186){
                    season = season + 1;
                }else if(num>=186 && num < 372){
                    half = half + 1;
                }else if (num>=372){
                    year = year + 1;
                }else {
                    day = day + 1;
                }
            }
        }
        Map<String,Object> map = new HashMap<>();
        map.put("month",month);
        map.put("season",season);
        map.put("half",half);
        map.put("year",year);
        map.put("day",day);

        boolean flag = false;
        String buyOneGetOneActivityIds = SysConfigUtils.get(CommonSystemConfig.class).getBuyOneGetOneActivityId();
        if(Objects.nonNull(buyOneGetOneActivityIds)){
            String[] splits = buyOneGetOneActivityIds.split(",");
            if(Objects.nonNull(splits)){
                Date nowDate = new Date();
                try {
                    for(String split:splits){
                        Integer activityId = Integer.valueOf(split);
                        CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = new CouponActiveBuyOneFreeOne();
                        couponActiveBuyOneFreeOne.setId(activityId);
                        couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneDao.selectOne(couponActiveBuyOneFreeOne);
                        if(Objects.nonNull(couponActiveBuyOneFreeOne)){
                            String city = couponActiveBuyOneFreeOne.getCity();
                            Date statTime = couponActiveBuyOneFreeOne.getStatTime();
                            Date endTime = couponActiveBuyOneFreeOne.getEndTime();
                            if(nowDate.before(endTime) && nowDate.after(statTime)){
                                flag = true;
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    logger.error("买一送一标识异常 e：{}", e);
                }
            }
        }

        if(flag){
            map.put("buyOneGivOne", 1);
            map.put("remark", "买一送一");
        } else {
            map.put("buyOneGivOne", 0);
            map.put("remark", null);
        }
        return success(map);
    }



//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "根据传入类型 获取当前用户不同月卡列表", notes = "根据传入类型 获取当前用户不同月卡列表", consumes = "application/son")
//    @RequestMapping(value = "/packageGroup", method = RequestMethod.POST)
//    public ResponseObject packageGroup(@RequestBody @Valid RequestObject<String> requestObject) {
//        //获取当前登录用户
//        User user = userService.getCurrentUser();
//        String type = requestObject.getData();
//        Integer[] status = {2,7};
//        EntityWrapper<TimePackageOrder> entityWrapper = new EntityWrapper<>();
//        entityWrapper.eq("user_id",user.getId());
//        entityWrapper.in("status",status);
//        if(type.equals("month")){
//            entityWrapper.eq("num",31);
//        }else if(type.equals("season")){
//            entityWrapper.eq("num",93);
//        }else if(type.equals("half")){
//            entityWrapper.eq("num",188);
//        }else if(type.equals("year")){
//            entityWrapper.eq("num",372);
//        }else {
//            entityWrapper.lt("num",31);
//        }
//        List<TimePackageOrder> list = timePackageOrderService.selectList(entityWrapper);
//
//        return success(list);
//    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "根据身份证号、姓名实名认证", notes = "根据身份证号、姓名实名认证", consumes = "application/json")
    @RequestMapping(value = "/realNameAuthentication", method = RequestMethod.POST)
    public ResponseObject realNameAuthentication(@RequestBody @Valid RequestObject<RealNameAuthenticationDto> requestObject) throws IOException {
        boolean b = userService.realNameAuthentication(requestObject.getData());
        return success(b);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户资金列表", notes = "用户资金列表", consumes = "application/son")
    @RequestMapping(value = "/capitalist", method = RequestMethod.POST)
    public ResponseObject capitalist(@RequestBody @Valid RequestObject<Pageable<CapitalFlowDto>> requestObject) {
        Page<CapitalFlowExportDto> page = capitalFlowService.pageList(requestObject.getData());

        CapitalFlowDto capitalFlowDto = requestObject.getData().getQuery();
        EntityWrapper<CapitalFlow>  entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id",requestObject.getData().getQuery().getUserId());

        if(Objects.nonNull(capitalFlowDto.getYear()) && Objects.nonNull(capitalFlowDto.getMonth())){
            String data = capitalFlowDto.getYear()+"-"+capitalFlowDto.getMonth();
            entityWrapper.like("ctime",data);
        }
        if(Objects.nonNull(capitalFlowDto.getTypes())){
            entityWrapper.in("type",capitalFlowDto.getTypes());
        }

        List<CapitalFlow> list = capitalFlowService.selectList(entityWrapper);

        BigDecimal income = new BigDecimal(0);
        BigDecimal expenditure = new BigDecimal(0);
        for(CapitalFlow capitalFlow : list){
            int a = 0;
            if(Objects.nonNull(capitalFlow.getCurrentAmount())){
                a = capitalFlow.getCurrentAmount().compareTo(BigDecimal.ZERO);
            }
            if(a > 0){
                income = income.add(capitalFlow.getCurrentAmount());
            }else if(a < 0){
                expenditure = expenditure.add(capitalFlow.getCurrentAmount());
            }
        }
        Map<String,Object> map = new HashMap<>();
        map.put("income",income);
        map.put("expenditure",expenditure);
        map.put("page",page);
        return success(map);
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "返回身份证号、姓名", notes = "返回身份证号、姓名", consumes = "application/json")
    @RequestMapping(value = "/getCardNoAndName", method = RequestMethod.POST)
    public ResponseObject getCardNoAndName() {
        CardNoAndNameVo vo = userService.getCardNoAndName();
        return success(vo);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "短信验证码（更换用户手机号）", notes = "短信验证码（更换用户手机号）", consumes = "application/json")
    @RequestMapping(value = "/messageCodeChange", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject messageCodeForChange(@RequestBody @Valid RequestObject<String> requestObject) {
        String code = userService.messageCodeForChange(requestObject.getData());
        //测试用才返回 code, 正式线上要删除
        return success(code);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更换用户手机号", notes = "更换用户手机号", consumes = "application/json")
    @RequestMapping(value = "/changePhone", method = RequestMethod.POST)
    public ResponseObject changeUserMobile(@RequestBody @Valid RequestObject<UserForChangeMobileDto> requestObject) {
        return success(userService.changeUserMobile(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "设置或修改头像")
    @RequestMapping(value = "/changeAvatar" ,method = RequestMethod.POST)
    public ResponseObject changeAvatar(HttpServletRequest request,
                              @RequestParam(value = "file",required = true) MultipartFile file){
        return success(userService.changeAvatar(request, file));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "修改用户名", notes = "修改用户名",consumes = "application/json")
    @RequestMapping(value = "/updateUsername",method = RequestMethod.POST)
    public @ResponseBody ResponseObject updateUsername(@RequestBody @Valid RequestObject<UserUpdateDto> requestObject ){
        userService.updateUsername(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团用户同步", notes = "同步美团用户", consumes = "application/json")
    @RequestMapping(value = "/usersync", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject userSync(@RequestBody @Valid RequestObject<UserSyncDto> requestObject) {
        return userService.userSync(requestObject.getData());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "骑⼿离职通知", notes = "骑⼿离职通知", consumes = "application/json")
    @RequestMapping(value = "/leaveNotify", method = RequestMethod.POST)
    @ResponseBody
    public ResponseObject leaveNotify(@RequestBody @Valid RequestObject<LeaveNotifyDto> requestObject) {
        return userService.leaveNotify(requestObject.getData());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团用户根据身份证号、姓名实名认证", notes = "美团用户根据身份证号、姓名实名认证", consumes = "application/json")
    @RequestMapping(value = "/mtRealNameAuthentication", method = RequestMethod.POST)
    public ResponseObject mtRealNameAuthentication(@RequestBody @Valid RequestObject<RealNameAuthenticationDto> requestObject) throws IOException {
        return userService.mtRealNameAuthentication(requestObject.getData());
    }


    @ApiOperation(value = "美团用户信息查询", notes = "美团用户信息查询", consumes = "application/json")
    @RequestMapping(value = "/userinfo", method = RequestMethod.POST)
    public ResponseObject userinfo(@RequestBody @Valid RequestObject<MeiTuanUserDto> requestObject){
        MeiTuanUserDto meiTuanUserDto = requestObject.getData();
        Integer cityCode = Objects.nonNull(meiTuanUserDto.getCityId()) ? meiTuanUserDto.getCityId() : 0;
        String mtDriverId = meiTuanUserDto.getMtDriverId();
        logger.info("美团用户信息查询tid:{}",meiTuanUserDto.getTid());

        // 得到美团用户
        User user = userService.getUserByMtDeviceId(mtDriverId);

        TimePackageOrder timePackageOrder = null;
        UserWallet userWallet = null;
        Map<String, Object> map = new HashMap<>();

        // 如果能得到用户, 查询用户是否有激活中的月卡 和 押金
        if(Objects.nonNull(user)){
            List<QualificationInfosVo> list = new ArrayList<>();

            if (cityCode > 0) {
                // 得到用户工作城市
                ChinaArea chinaArea = chinaAreaService.selectOne(new EntityWrapper<ChinaArea>().eq("code", cityCode));
                userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("user_id", user.getId())
                        .eq("wallet_type", WalletEnum.DEPOSIT.getCode()).gt("money", 0)
                        .eq("city", chinaArea.getName()));
                long timeexpires = 0;
                long validTime = System.currentTimeMillis()/1000;
                if(Objects.nonNull(userWallet)) {
                    List<TimePackageOrder> packageOrderlist = timePackageOrderService.getUserValidOrderListByCity(user.getId(), userWallet.getProvince(), userWallet.getCity());
                    for (TimePackageOrder order : packageOrderlist) {
                        if (order.getActiveStatus().equals(TimePackageOrderActiveStatus.INACTIVATED.getCode())) {
                            timeexpires = timeexpires + order.getNum() * 60 * 60 * 24;
                        } else if (order.getActiveStatus().equals(TimePackageOrderActiveStatus.ACTIVATION.getCode())) {
                            validTime = order.getValidTime().getTime()/1000;
                        } else if (order.getActiveStatus().equals(TimePackageOrderActiveStatus.FREEZE.getCode())) {
                            validTime = order.getValidTime().getTime()/1000;
                        }
                    }

                }
                QualificationInfosVo vo = new QualificationInfosVo();
                vo.setCityId(cityCode);
                vo.setDepositStatus(userWallet == null ? 0 : 1);
                vo.setFreeDeposit(0);
                vo.setRentExpires(validTime + timeexpires);
                vo.setCurRentExpires(validTime);
                list.add(vo);
            } else {
                //查所有
                List<TimePackageOrder> packageOrderslist = timePackageOrderService.getUserValidOrderList(user.getId());
                List<UserWallet> walletList = userWalletService.selectList(new EntityWrapper<UserWallet>().eq("user_id", user.getId())
                        .eq("wallet_type", WalletEnum.DEPOSIT.getCode()).gt("money", 0));
                //Collection<UserWalletAreaInfo> areaInfos = userWalletService.groupByArea();
                for (UserWallet wallet : walletList) {
                    if (Objects.nonNull(wallet.getCity())) {
                        QualificationInfosVo vo = new QualificationInfosVo();
                        // 得到用户工作城市
                        ChinaArea chinaArea = chinaAreaService.selectOne(new EntityWrapper<ChinaArea>().eq("name", wallet.getCity()));
                        if (Objects.nonNull(chinaArea)) {
                            vo.setCityId(chinaArea.getCode());
                        } else {
                            vo.setCityId(0);
                        }
                        vo.setDepositStatus(wallet == null ? 0 : 1);//押⾦状态1 已缴纳 0 未缴纳
                        vo.setFreeDeposit(0);//是否免押 1 免押 0 不免呀
                        List<TimePackageOrder> packageOrderlist = timePackageOrderService.getUserValidOrderListByCity(user.getId(), wallet.getProvince(), wallet.getCity());
                        long timeexpires = 0;
                        long validTime = System.currentTimeMillis()/1000;
                        for (TimePackageOrder order : packageOrderlist) {
                            if (order.getActiveStatus().equals(TimePackageOrderActiveStatus.INACTIVATED.getCode())) {
                                timeexpires = timeexpires + order.getNum() * 60 * 60 * 24;
                            } else if (order.getActiveStatus().equals(TimePackageOrderActiveStatus.ACTIVATION.getCode())) {
                                validTime = order.getValidTime().getTime()/1000;
                            } else if (order.getActiveStatus().equals(TimePackageOrderActiveStatus.FREEZE.getCode())) {
                                validTime = order.getValidTime().getTime()/1000;
                            }
                        }
                        vo.setCurRentExpires(validTime);
                        vo.setRentExpires(validTime + timeexpires);//有效期时间戳 单位秒
                        list.add(vo);
                    }
                }
            }

            map.put("phone",user.getMobile());
            map.put("mtDriverId",mtDriverId);
            map.put("realNameCertification",user.getAuthenticationType());

            map.put("qualificationInfos", list);

            /*map.put("freeDeposit",0);
            map.put("cityId",cityCode);
            map.put("depositStatus",userWallet == null ? 0 : 1);
            map.put("rentExpires",timePackageOrder == null ? null : timePackageOrder.getValidTime().getTime());*/

        }

        return success(map);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "查询供应商提供给美团⽤户的套餐信息", notes = "查询供应商提供给美团⽤户的套餐信息", consumes = "application/json")
    @RequestMapping(value = "/paymentpackageinfo", method = RequestMethod.POST)
    public ResponseObject paymentpackageinfo(@RequestBody @Valid RequestObject<MeiTuanUserDto> requestObject) {
        MeiTuanUserDto meiTuanUserDto = requestObject.getData();
        Integer cityId = meiTuanUserDto.getCityId();
        logger.info("tid:{}",meiTuanUserDto.getTid());
        Map<String ,Object> map = new HashMap<>();

        // 得到用户工作城市
        ChinaArea chinaArea = chinaAreaService.selectOne(new EntityWrapper<ChinaArea>().eq("code",cityId));
        if(Objects.isNull(chinaArea)){
            map.put("needPayDeposit",-1);
            map.put("needPayRent",-1);
            map.put("depositPackageInfo",null);
            map.put("rentPackageInfoList",null);
            map.put("cityId",cityId);
            map.put("costRule",null);
            logger.warn("缴费套餐信息查询：{}", JSONObject.toJSONString(map));
            return success(map);
        }
        // 根据美团用户标识 获取用户
        User user = null;
        if(Objects.nonNull(meiTuanUserDto.getMtDriverId())){
            user = userService.selectOne(new EntityWrapper<User>().eq("mt_driver_id",meiTuanUserDto.getMtDriverId()));
            if(Objects.nonNull(user)){
            UserWallet userWallet = userWalletService.selectUserWallet(user.getId(),WalletEnum.DEPOSIT.getCode(),chinaArea.getParentName(),chinaArea.getName());

            List<TimePackageOrder> list = timePackageOrderService.getUserValidOrderList(user.getId());

            if(Objects.nonNull(userWallet)){
                if(userWallet.getMoney()>0) {
                    map.put("needPayDeposit", 0);
                }else {
                    //押金金额为0 或负数  fix bug
                    map.put("needPayDeposit",1);
                }
            }else {
                map.put("needPayDeposit",1);
            }
            if(Objects.nonNull(list)){
                map.put("needPayRent",0);
            }else {
                map.put("needPayRent",1);
            }
            }else{
                map.put("needPayDeposit",-1);
                map.put("needPayRent",-1);
            }
        }else {
            map.put("needPayDeposit",-1);
            map.put("needPayRent",-1);
        }

        // 根据用户城市获取押金套餐与月卡套餐
        EntityWrapper entityWrapper = new EntityWrapper<FeeStandard>();
        entityWrapper.eq("city",chinaArea.getName());
        entityWrapper.eq("is_deleted",false);
        FeeStandard feeStandard = feeStandardService.selectOne(entityWrapper);
        // 的到套餐价格
        EntityWrapper feeStandardEntityWrapper = new EntityWrapper<FeeStandard>();
        List<FeeStandardPromotion> feeStandardPromotions = new ArrayList<>();
        if(Objects.nonNull(feeStandard)) {
            feeStandardEntityWrapper.eq("fee_standard_id", feeStandard.getId());
            feeStandardPromotions = feeStandardPromotionService
                    .selectList(feeStandardEntityWrapper);
        }
        map.put("depositPackageInfo",feeStandard);
        map.put("rentPackageInfoList",feeStandardPromotions);
        map.put("cityId",cityId);
        map.put("costRule",Objects.isNull(feeStandard)? "当前城市暂未开通":feeStandard.getCostRule());
        logger.warn("缴费套餐信息查询：{}", JSONObject.toJSONString(map));
        return success(map);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "通过手机号查询登录方式或注册", notes = "通过手机号查询登录方式或注册", consumes = "application/json")
    @RequestMapping(value = "/checkUserByMobile", method = RequestMethod.POST)
    public ResponseObject checkUserByMobile(@RequestBody @Valid RequestObject<String> requestObject) {
        return success(userService.checkUserByMobile(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "APP通过密码登录", notes = "APP通过密码登录", consumes = "application/json")
    @RequestMapping(value = "/loginForPassword", method = RequestMethod.POST)
    public ResponseObject loginForPassword(@RequestBody @Valid RequestObject<UserLoginDto> requestObject) throws IOException {
        return success(userService.loginForPassword(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "设置密码", notes = "设置密码", consumes = "application/json")
    @RequestMapping(value = "/forgetPassword", method = RequestMethod.POST)
    public ResponseObject forgetPassword(@RequestBody @Valid RequestObject<UserResetPasswordDto> requestObject) {
        userService.forgetPwd(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户注册，带密码和推荐人", notes = "用户注册，带密码和推荐人", consumes = "application/json")
    @RequestMapping(value = "/registerForPassword", method = RequestMethod.POST)
    public ResponseObject registerForPassword(@RequestBody @Valid RequestObject<UserForRegisterDto> requestObject) throws IOException {
        return success(userService.registerForPassword(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "老带新/站长拉新 优惠券绑定新用户", notes = "老老带新/站长拉新 优惠券绑定新用户", consumes = "application/json")
    @RequestMapping(value = "/inviterInfo", method = RequestMethod.POST)
    public ResponseObject inviterInfo(@RequestBody @Valid RequestObject<Integer> requestObject){
        return success(inviterInfoService.saveInviterInfo(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "通过openID登录或注册或绑定手机号", notes = "通过openID登录或注册或绑定手机号", consumes = "application/json")
    @RequestMapping(value = "/checkUserByOpenId", method = RequestMethod.POST)
    public ResponseObject checkUserByOpenId(@RequestBody @Valid RequestObject<UserForThirdLoginDto> requestObject) throws IOException {
        return success(userService.checkUserByOpenId(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "微信注册", notes = "微信注册", consumes = "application/json")
    @RequestMapping(value = "/wxRegister", method = RequestMethod.POST)
    public ResponseObject wxRegister(@RequestBody @Valid RequestObject<WxUserDto> requestObject) throws IOException {
        return success(userService.wxRegister(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "绑定手机号码，带推荐人", notes = "绑定手机号码，带推荐人", consumes = "application/json")
    @RequestMapping(value = "/bindPhone", method = RequestMethod.POST)
    public ResponseObject bindPhone(@RequestBody @Valid RequestObject<UserForRegisterDto> requestObject) throws IOException {
        return success(userService.bindPhone(requestObject.getData()));
    }

}
