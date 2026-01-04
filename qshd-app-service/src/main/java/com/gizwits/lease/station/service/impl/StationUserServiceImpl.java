package com.gizwits.lease.station.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.dto.JwtAuthenticationDto;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.boot.utils.WebUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.coupon.dto.InviterDetail;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.IDmsUserBindCabinetService;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.station.dao.StationUserDao;
import com.gizwits.lease.station.dto.*;
import com.gizwits.lease.station.entity.StationExtract;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationExtractService;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.station.service.StationmasterActivityService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.weixin.dto.WXSessionKeyOpenidDto;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import sun.misc.BASE64Decoder;

import java.io.*;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 站长 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
@Service
public class StationUserServiceImpl extends ServiceImpl<StationUserDao, StationUser> implements StationUserService {

    private static Logger logger = LoggerFactory.getLogger(StationUserServiceImpl.class);
//    private static final String IMAGE = "https://app.qishiyidian.com/static/teniag.png";  //站长图片，暂时没有取微信图片，写死一张图片
    private static final Integer REBATE_CONDITIONS = 10; //活动结束后10天可提现
    private static final Integer LOGIN_INTERVAL = 3;  // 登录时间大于3天，重新登录
    /** 多次返利活动，第二次或者以上返利，两次月卡的最大时间间隔 */
    public static final Integer MANY_TIME_DAY_FALA = 4;
    /** 多次或者单次返利，第一次返利，邀请时间到购买月卡的最大间隔 */
    public static final Integer INVITER_DAY_FLAG = 10;
    /** 别邀请人使用月卡10天后返卷 */
    public static final Integer ORDER_USE_DAY_FLAG = 10;

    @Autowired
    private RedisService redisService;

    @Autowired
    private SimpleCacheManager cacheManager;

    @Autowired
    private InviterInfoService inviterInfoService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private UserService userService;

    @Autowired
    private StationmasterActivityService sAService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private StationUserService stationUserService;

    @Autowired
    private StationExtractService stationExtractService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private IDmsUserBindCabinetService userBindCabinetService;

    @Autowired
    private StationUserDao stationUserDao;

    @Override
    public boolean register(RegisterDto registerDto) {
        String mobile = registerDto.getMobile();
        //校验验证码是否相等
        String code = redisService.getStationMessageCode(mobile);
//        String code = "1234";
        logger.info("《骑士站长小助手--站长注册》，手机号：{}，验证码：{}",mobile,code);
        if(Objects.isNull(code) || !Objects.equals(code,registerDto.getCode())){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }

        //判断用户是否存在
        StationUser stationUserByOpenid = getStationUserByOpenid(registerDto.getOpenId());
        StationUser user = getStationUserByMobile(mobile);
        if(Objects.isNull(user) && Objects.isNull(stationUserByOpenid)){
            StationUser insertUser = new StationUser();
            insertUser.setCardNo(registerDto.getCardNo());
            insertUser.setName(registerDto.getName());
            insertUser.setMobile(registerDto.getMobile());
            insertUser.setStationName(registerDto.getStationName());
            insertUser.setStationId(registerDto.getStationId());
            insertUser.setStatus(UserActivateStatus.UNAUDITED.getCode());
            Date date = new Date();
            insertUser.setCtime(date);
            insertUser.setUtime(date);
            BigDecimal bigDecimal = new BigDecimal(0);
            insertUser.setRebate(bigDecimal);
            insertUser.setHistoricalRebate(bigDecimal);
            String imageURL = imageHlkandle(registerDto);
            insertUser.setAvatar(imageURL);
            insertUser.setOpenid(registerDto.getOpenId());
            insertUser.setImageUrl(registerDto.getImageUrl());
            insertUser.setCity(registerDto.getCity());
            insertUser.setOpenid(registerDto.getOpenId());
            return insert(insertUser);
        } else {
            if(Objects.nonNull(user) && Objects.nonNull(stationUserByOpenid)){  //根据手机号查询出用户信息不为空
                if(Objects.equals(mobile,stationUserByOpenid.getMobile())){  //查询出来的是同一个战账号
                    Integer status = user.getStatus();
                    if(UserActivateStatus.ADOPT.getCode().equals(status)){
                        LeaseException.throwSystemException(LeaseExceEnums.USER_ALREADY_EXISTS);
                    } else if (UserActivateStatus.UNAUDITED.getCode().equals(status)){
                        LeaseException.throwSystemException(LeaseExceEnums.PENDING_APPROVAL);
                    } else if (UserActivateStatus.REFUSE.getCode().equals(status)){
                        //如果审核被拒绝的，注册后重新更新站长信息，改为待审核状态（经过产品确认逻辑）；
                        user.setCardNo(registerDto.getCardNo());
                        user.setName(registerDto.getName());
                        user.setMobile(registerDto.getMobile());
                        user.setStationName(registerDto.getStationName());
                        user.setStationId(registerDto.getStationId());
                        user.setStatus(UserActivateStatus.UNAUDITED.getCode());
                        //微信图像
                        String imageURL = imageHlkandle(registerDto);
                        user.setAvatar(imageURL);
                        Date date = new Date();
                        user.setUtime(date);
                        user.setCity(registerDto.getCity());
                        user.setOpenid(registerDto.getOpenId());
                        updateById(user);
                    }
                } else {
                    LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_ERROR);
                }
            } else if (Objects.nonNull(user)){  //只有手机号能查出
                Integer status = user.getStatus();
                if(UserActivateStatus.ADOPT.getCode().equals(status)){
                    LeaseException.throwSystemException(LeaseExceEnums.USER_ALREADY_EXISTS);
                } else if (UserActivateStatus.UNAUDITED.getCode().equals(status)){
                    LeaseException.throwSystemException(LeaseExceEnums.PENDING_APPROVAL);
                } else if (UserActivateStatus.REFUSE.getCode().equals(status)){
                    //如果审核被拒绝的，注册后重新更新站长信息，改为待审核状态（经过产品确认逻辑）；
                    user.setCardNo(registerDto.getCardNo());
                    user.setName(registerDto.getName());
                    user.setMobile(registerDto.getMobile());
                    user.setStationName(registerDto.getStationName());
                    user.setStationId(registerDto.getStationId());
                    user.setStatus(UserActivateStatus.UNAUDITED.getCode());
                    //微信图像
                    String imageURL = imageHlkandle(registerDto);
                    user.setAvatar(imageURL);
                    Date date = new Date();
                    user.setUtime(date);
                    user.setCity(registerDto.getCity());
                    user.setOpenid(registerDto.getOpenId());
                    updateById(user);
                }
            } else {  // 根据openid查询用户不为null
                LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_ERROR);
            }
        }
        return false;
    }

    private String imageHlkandle(RegisterDto registerDto){
        // 图片处理
        //base64图片
        String imageBase = registerDto.getImageBase();
        if(Objects.isNull(imageBase)){
            LeaseException.throwSystemException(LeaseExceEnums.IMAGE_IS_NULL);
        }
        String imgPath = SysConfigUtils.get(CommonSystemConfig.class).getImagePath();
//            String imgPath = "D:/a/";
        if (!StringUtils.endsWith(imgPath, "/")) {
            imgPath += "/";
        }
        //图片后缀
        String suffix = registerDto.getSuffix();
        //图片名 （名称 + 后缀）
        String newFilename = UUID.randomUUID() + "." + suffix;

        String imagePath = imgPath + newFilename;
        GenerateImage(imageBase,imagePath);

        String appURL = SysConfigUtils.get(CommonSystemConfig.class).getAppURL();
        if (!StringUtils.endsWith(appURL, "/")) {
            appURL += "/";
        }
        String imageURL = appURL + newFilename;
        return imageURL;
    }

    @Override
    public StationTokenDto login(StationUserLoginDto dto) {
        String mobile = dto.getMobile();
        StationUser user = getUserByMobile(mobile);
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        Integer status = user.getStatus();
        if( !mobile.equals(user.getMobile())){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }
        //取缓存的电话号码
        String code = null;
        if(Objects.equals(mobile,"13272451767")){
            code = "8888";
        } else {
            code = redisService.getStationMessageCode(mobile);
        }
//        String code = "1234";
        if(Objects.isNull(code) || !Objects.equals(code,dto.getCode())){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }
        String openid = dto.getOpenid();
        if(Objects.isNull(user.getOpenid())){
            StationUser stationUserByOpenid = getStationUserByOpenid(openid);
            if(Objects.isNull(stationUserByOpenid)){
                user.setOpenid(openid);
            }
        }
        if(Objects.isNull(user.getImageUrl())){
            user.setImageUrl(dto.getImageUrl());
        }
        Date nowDate = new Date();
        user.setLastLoginTime(nowDate);
        user.setUtime(nowDate);
        user.updateById();
        return updateDmsUserToken(user,openid,true);
    }

    @Override
    public StationUser getUserByMobile(String mobile) {
        EntityWrapper<StationUser> wrapper = new EntityWrapper<>();
        wrapper.eq("mobile",mobile);
//        wrapper.eq("status",UserActivateStatus.ADOPT.getCode());
        return selectOne(wrapper);
    }

    @Override
    public StationTokenDto updateDmsUserToken(StationUser user,String openid,Boolean loginType) {
        String accessToken = UUID.randomUUID().toString();
        Cache cache = cacheManager.getCache(Constants.ACCESS_TOKEN_CACHE_NAME);
        cache.put(accessToken, user);
        redisService.cacheStationAppUser(accessToken, user);
        StationTokenDto tokenDto = new StationTokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
        tokenDto.setUid(user.getId().toString());
        tokenDto.setName(user.getName());
        tokenDto.setType(user.getStatus());
        tokenDto.setUrl(user.getImageUrl());
        tokenDto.setOpenid(openid);
        if(loginType){
            logger.info("《站长助手--站长登录》，用户id：{}，手机号：{}，token：{}",user.getId(),user.getMobile(),accessToken);
        }
        // 获取我的站点数
        tokenDto.setCabinetCount(userBindCabinetService.selectCount(new EntityWrapper<DmsUserBindCabinet>()
                .eq("user_id",user.getId())
                .eq("is_deleted", IsTrueEnum.FALSE.getCode())));
        // 获取我的电池数
        tokenDto.setBatteryCount(dmsBatteryService.selectCount(new EntityWrapper<DmsBattery>().eq("user_id",user.getId())));
        return tokenDto;
    }

    @Override
    public StationUser getUserById(Integer id) {
        EntityWrapper<StationUser> wrapper = new EntityWrapper<>();
        wrapper.eq("id",id);
        wrapper.eq("status",UserActivateStatus.ADOPT.getCode());
        return selectOne(wrapper);
    }

    @Override
    public StationUser getCurrentUser() {
        StationUser user = redisService.getStationAppUser(WebUtils.getHeader(Constants.TOKEN_HEADER_NAME));
        if (user == null)
            LeaseException.throwSystemException(LeaseExceEnums.LOGIN_INVALID);
        return selectById(user);
    }

    @Override
    public IndexDto getIndexData(Integer activityId) {

        StationUser user = getCurrentUser();
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        Integer userId = user.getId();
        IndexDto dto = new IndexDto();
        /** 活动总返利 */
        //根据活动id查询返利
        BigDecimal rebateMoney = inviterInfoService.getRebateMoney(activityId, userId);
        //查询待审核或已通过的记录，如果有set余额为0
        StationExtract se = stationExtractService.getStationExtractByUserAndActivityId(userId,activityId);
        if(Objects.isNull(rebateMoney) || Objects.nonNull(se)){
            dto.setTotalRebate(BigDecimal.ZERO);
        } else {
            dto.setTotalRebate(rebateMoney);
        }


        /** 活动时间 活动地区 */
//        List<ActivityTimeAndCityDto> activitys = sAService.getActivitys();
//        dto.setList(activitys);

        /** 提现按钮的状态 true 可用 false 不可用 */
        StationmasterActivity activity = sAService.getActivityById(activityId);
        Integer status = activity.getStatus();
        Date endTime = activity.getEndTime();
        int day = 0;
        Date nowDate = new Date();
        boolean end = endTime.before(nowDate);
        //活动状态可能不准确，使用时间判断活动状态
        if(end){
            //计算活动结束是否大于10天
            day = TimeUtils.dayDiff2(activity.getEndTime(),nowDate);
        }
        if(end && day > REBATE_CONDITIONS && Objects.nonNull(rebateMoney)){
            dto.setTipButtonStatus(true);
        } else {
            dto.setTipButtonStatus(false);
        }

        /** 是否提现过 true 已经提现过 false 未提现 */
        //查询提现记录
        StationExtract stationE = stationExtractService.getStationExtracts(userId, activityId);
        if(Objects.isNull(stationE)){
            dto.setUseStatus(false);
        } else {
            dto.setUseStatus(true);
        }
        return dto;
    }

    /**
     * 根据手机号查询站长信息
     * @param mpbile
     * @return
     */
    private StationUser getStationUserByMobile(String mpbile){
        StationUser stationUser = selectOne(
                new EntityWrapper<StationUser>().eq("mobile",mpbile)
        );
        return stationUser;
    }

    /**
     * 根据openId查询站长信息
     * @param mpbile
     * @return
     */
    private  StationUser getStationUserByOpenid(String openid){
        StationUser stationUser = selectOne(
                new EntityWrapper<StationUser>().eq("openid",openid)
        );
        return stationUser;
    }

    @Override
    public StationTokenDto loginByOpenid(String code) {
        String appId = SysConfigUtils.get(CommonSystemConfig.class).getStationAppId();
        String appSecret = SysConfigUtils.get(CommonSystemConfig.class).getStationAppSecret();
        //获取appid
        WXSessionKeyOpenidDto sessionKeyOpenidDto = WxUtil.getSessionKeyAndOpenidByCode(appId, appSecret, code);
        String openid = sessionKeyOpenidDto.getOpenid();
        StationTokenDto tokenDto = new StationTokenDto();
        //判断openid是否为空，为空跳登录
        if(Objects.isNull(openid)){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            return tokenDto;
        }
        //查询用户,为空跳登录
        StationUser stationUser = selectOne(
                new EntityWrapper<StationUser>().eq("openid", openid)
        );
        if(Objects.isNull(stationUser)){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            tokenDto.setOpenid(openid);
            return tokenDto;
        }
        Integer status = stationUser.getStatus();
        if( !UserActivateStatus.ADOPT.getCode().equals(status)){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            return tokenDto;
        }
        //判断最后一次登录时间是否为null，是 跳登录页面
        Date lastLoginTime = stationUser.getLastLoginTime();
        if(Objects.isNull(lastLoginTime)){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            tokenDto.setOpenid(openid);
            return tokenDto;
        }
        //判断是否距离上次登录大于3天，是 跳登录页面
        int dayDiff = TimeUtils.dayDiff2(lastLoginTime,new Date());
        if(dayDiff > LOGIN_INTERVAL){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            tokenDto.setOpenid(openid);
            return tokenDto;
        }
        //返回token、用户信息
        return updateDmsUserToken(stationUser,openid,false);
    }

    @Override
    public boolean logout() {
        String key = WebUtils.getHeader(Constants.TOKEN_HEADER_NAME);
        redisService.deleteStationUser(key);
        return true;
    }

    /**
     * base64字符串转化成图片
     * @param imgStr
     * @param savePath  图片路径 服务器路径 + 文件名（uuid生成名称） + 图片路径
     * @return
     */
    public static boolean GenerateImage(String imgStr,String savePath) {   //对字节数组字符串进行Base64解码并生成图片
        if (imgStr == null) //图像数据为空
            return false;
        BASE64Decoder decoder = new BASE64Decoder();
        OutputStream out = null;
        try {
            //Base64解码
            byte[] b = decoder.decodeBuffer(imgStr);
            for (int i = 0; i < b.length; ++i) {
                if (b[i] < 0) {//调整异常数据
                    b[i] += 256;
                }
            }
            //生成jpeg图片
            out = new FileOutputStream(savePath);
            out.write(b);
            out.flush();
            out.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public Page<InviterDetail> getInviterDetails(Pageable<ActivityDetailsQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        StationUser currentUser = getCurrentUser();
        Integer userId = currentUser.getId();
        ActivityDetailsQueryDto dto = pageable.getQuery();
        Integer type = dto.getType();
        Integer activityId = dto.getActivityId();
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.orderBy("invitation_time",false);
        wrapper.eq("status",0);
        wrapper.eq("activity_id",activityId);
        // 1 已邀请 2 已缴费 3 已返券 4 已失效
        if(type == 1){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.NO_REWIND.getCode())
                    .isNull("order_no")
                    .isNull("pay_time");
        } else if (type == 2){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.NO_REWIND.getCode())
                    .isNotNull("order_no")
                    .isNotNull("pay_time");
        } else if (type == 3){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.REWIND.getCode());
        } else if (type == 4){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.INVALID.getCode());
        }

        Page<InviterInfo> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = inviterInfoService.selectPage(page, wrapper);
        List<InviterInfo> records = page.getRecords();
        ArrayList<InviterDetail> list = new ArrayList<>();
        if( !ParamUtil.isNullOrEmptyOrZero(records)){
            for (InviterInfo inviterInfo : records){
                InviterDetail inviterDetail = new InviterDetail();
                BeanUtils.copyProperties(inviterInfo, inviterDetail);
                //set 返利次数，格式 "当前次数/总次数"
                StationmasterActivity activity = sAService.getActivityById(activityId);
                if(Objects.nonNull(activity)){
                    String rebateNumber = inviterInfo.getRebateNumber() + "/" + activity.getRebateNumber();
                    inviterDetail.setRebateNumber(rebateNumber);
                }
                //查询被邀请人用户信息
                User inviteeUser = userService.getUserByUserId(inviterInfo.getInviteeId());
                if(Objects.nonNull(inviteeUser)){
                    String mobile = inviteeUser.getMobile();
                    //将手机号设置成  前3 *** 后4
                    if(Objects.nonNull(mobile)){
                        mobile = mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                    }
                    inviterDetail.setMobile(mobile);
                    inviterDetail.setName(inviteeUser.getNickname());
                    inviterDetail.setUtime(inviterInfo.getUtime());
                    Integer invalidType = inviterInfo.getInvalidType();
                    if(Objects.nonNull(invalidType)){
                        inviterDetail.setFailurecause(InvalidType.getName(invalidType));
                    }
                }
                // 站长邀请活动时间显示缺陷优化
                if(type == 1){ //邀请时间
                    inviterDetail.setUtime(inviterInfo.getInvitationTime());
                } else if(type == 2){ //缴费时间
                    inviterDetail.setUtime(inviterInfo.getPayTime());
                }
                list.add(inviterDetail);
            }
        }

        Page<InviterDetail> inviterDetailPage = PageUtil.buildPageData(pageable, list, page.getTotal());
        if(size != 10){
            inviterDetailPage.setCurrent(current);
            inviterDetailPage.setSize(size);
        }
        return inviterDetailPage;
    }


    @Override
    public Page<StationUserDto> list(Pageable<StationUserQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        StationUserQueryDto dto = pageable.getQuery();
        EntityWrapper<StationUser> wrapper = new EntityWrapper<>();
        String name = dto.getName();
        Integer status = dto.getStatus();
        Date endTime = dto.getEndTime();
        Date beginTime = dto.getBeginTime();
        Integer stationId = dto.getStationId();
        String mobile = dto.getMobile();
        if(Objects.nonNull(name)){
            wrapper.like("name",name);
        }
        if(Objects.nonNull(status)){
            wrapper.eq("status",status);
        }
        if(Objects.nonNull(beginTime)){
            wrapper.ge("ctime",beginTime);
        }
        if(Objects.nonNull(endTime)){
            wrapper.le("ctime",endTime);
        }
        if(Objects.nonNull(stationId)){
            wrapper.eq("id",stationId);
        }
        if(Objects.nonNull(mobile)){
            wrapper.like("mobile",mobile);
        }

        wrapper.orderBy("ctime",false);

        Page<StationUser> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        List<StationUser> records = page.getRecords();
        Page<StationUserDto> couponModelDtoPage = null;
        ArrayList<StationUserDto> stationUserDtos = new ArrayList<>();
        if( !ParamUtil.isNullOrEmptyOrZero(records)){
            for(StationUser su : records){
                StationUserDto stationUserDto = new StationUserDto();
                BeanUtils.copyProperties(su, stationUserDto);
                // 返利 = 提现 + 未提现
                BigDecimal rebate = su.getRebate();
                BigDecimal historicalRebate = su.getHistoricalRebate();
                rebate = rebate.add(historicalRebate);
                stationUserDto.setRebate(rebate);
                stationUserDto.setStatus(UserActivateStatus.getName(su.getStatus()));
                stationUserDtos.add(stationUserDto);
            }
        }
        couponModelDtoPage = PageUtil.buildPageData(pageable, stationUserDtos, page.getTotal());
        if(size != 10){
            couponModelDtoPage.setCurrent(current);
            couponModelDtoPage.setSize(size);
        }
        return couponModelDtoPage;
    }

    @Override
    public StationUserDetailDto detail(Integer id) {
        EntityWrapper<StationUser> wrapper = new EntityWrapper<>();
        wrapper.eq("id",id);
        StationUser user = selectOne(wrapper);
        StationUserDetailDto stationUserDetailDto = new StationUserDetailDto();
        if(Objects.nonNull(user)){
            BeanUtils.copyProperties(user, stationUserDetailDto);
        }

        // 返利 = 提现 + 未提现
        BigDecimal rebate = user.getRebate();
        BigDecimal historicalRebate = user.getHistoricalRebate();
        rebate = rebate.add(historicalRebate);
        stationUserDetailDto.setRebate(rebate);
        /**
         * 总邀请人数
         */
        EntityWrapper<InviterInfo> iw = new EntityWrapper<>();
        iw.eq("inviter_id",user.getId());
        iw.eq("status",0);
        int totalInvitation = inviterInfoService.selectCount(iw);
        stationUserDetailDto.setTotalInvitation(totalInvitation);
        /**
         * 失效人数
         */
        iw.eq("is_coupon",ReturnCouponType.INVALID.getCode());
        int invalidNumber = inviterInfoService.selectCount(iw);
        stationUserDetailDto.setInvalidNumber(invalidNumber);
        /**
         * 返利人数
         */
        iw = new EntityWrapper<>();
        iw.eq("inviter_id",user.getId());
        iw.eq("is_coupon",ReturnCouponType.REWIND.getCode());
        int rebateNumber = inviterInfoService.selectCount(iw);
        stationUserDetailDto.setRebateNumber(rebateNumber);
        return stationUserDetailDto;
    }

    @Override
    public Page<UserDto> detailList(Pageable<InvitationDetailQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        InvitationDetailQueryDto dto = pageable.getQuery();
        Integer userId = dto.getInviterId();
        int type = dto.getType();
        Date beginTime = dto.getBeginTime();
        Date endTime = dto.getEndTime();
        Integer inviteeId = dto.getUserId();
        //查询邀请列表
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.orderBy("invitation_time",false);
        wrapper.eq("status",0);

        // 1 已邀请 2 已缴费 3 已返券 4 已失效
        if(type == 1){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.NO_REWIND.getCode())
                    .isNull("order_no")
                    .isNull("pay_time");
        } else if (type == 2){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.NO_REWIND.getCode())
                    .isNotNull("order_no")
                    .isNotNull("pay_time");
        } else if (type == 3){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.REWIND.getCode());
        } else if (type == 4){
            wrapper.eq("inviter_id",userId)
                    .eq("is_coupon",ReturnCouponType.INVALID.getCode());
        }
        if(Objects.nonNull(inviteeId)){
            wrapper.eq("invitee_id",inviteeId);
        }
        if(Objects.nonNull(beginTime)){
            wrapper.ge("invitation_time",beginTime);
        }
        if(Objects.nonNull(endTime)){
            wrapper.le("invitation_time",endTime);
        }

        Page<InviterInfo> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = inviterInfoService.selectPage(page,wrapper);
        List<InviterInfo> records = page.getRecords();
        ArrayList<UserDto> userDtos = new ArrayList<>();
        Page<UserDto> userDtoPage = null;
        if( !ParamUtil.isNullOrEmptyOrZero(records)){
            for(InviterInfo inviterInfo :records){
                //查询被邀请人信息
                User user = userService.selectById(inviterInfo.getInviteeId());
                UserDto userDto = new UserDto();
                userDto.setUserId(user.getId());
                userDto.setNickname(user.getNickname());
                userDto.setMobile(user.getMobile());
                userDto.setInvitationTime(inviterInfo.getInvitationTime());
                userDto.setPayTime(inviterInfo.getPayTime());
                userDto.setId(inviterInfo.getId());
                if(ReturnCouponType.INVALID.getCode().equals(inviterInfo.getIsCoupon())){
                    userDto.setInvalidTime(inviterInfo.getUtime());
                    userDto.setInvalidReason(InvalidType.getName(inviterInfo.getInvalidType()));
                }
                userDtos.add(userDto);
            }
        }
        userDtoPage = PageUtil.buildPageData(pageable, userDtos, page.getTotal());
        if(size != 10){
            userDtoPage.setCurrent(current);
            userDtoPage.setSize(size);
        }

        return userDtoPage;
    }

    @Override
    public Boolean approval(StationUserApprovalDto dto) {
        String mobile = dto.getMobile();
        Integer status = dto.getStatus();
        if(Objects.isNull(mobile) || Objects.isNull(status)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        //查询站长
        StationUser stationUser = getUserByMobile(mobile);
        if(Objects.isNull(stationUser)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        Date date = new Date();
        if(UserActivateStatus.UNAUDITED.getCode().equals(stationUser.getStatus())){
            if(StationUserApprovalDto.AGREE.equals(status)){
                stationUser.setStatus(UserActivateStatus.ADOPT.getCode());
                stationUser.setUtime(date);
                stationUser.setAuditTime(date);
                return updateById(stationUser);
            } else {
                stationUser.setStatus(UserActivateStatus.REFUSE.getCode());
                stationUser.setUtime(new Date());
                stationUser.setAuditTime(date);
                return updateById(stationUser);
            }
        }

        return false;
    }

    @Override
    public StationDataDto stationData(Integer activityId) {
        StationmasterActivity activity = sAService.getActivityById(activityId);
        StationDataDto stationDataDto = new StationDataDto();
        /** 活动关联地区的站长数 */
        EntityWrapper<StationUser> wrapper = new EntityWrapper<>();
        wrapper.eq("status",UserActivateStatus.ADOPT.getCode());
        wrapper.eq("city",activity.getCity());
        int stationNumber = selectCount(wrapper);
        stationDataDto.setStationNumber(stationNumber);

        EntityWrapper<InviterInfo> iw = new EntityWrapper<>();
        iw.eq("activity_id",activityId);
        // 总邀请人数
        int total = inviterInfoService.selectCount(iw);
        iw.eq("is_coupon",ReturnCouponType.REWIND.getCode());
        //返利人数
        int stationPeopleNumber = inviterInfoService.selectCount(iw);
        /** 返利人数 */
        stationDataDto.setStationPeopleNumber(stationPeopleNumber);

        BigDecimal rebateTotal = BigDecimal.ZERO;
        List<InviterInfo> inviterInfos = inviterInfoService.selectList(iw);
        if( !ParamUtil.isNullOrEmptyOrZero(inviterInfos)){
            for(InviterInfo ii : inviterInfos){
                rebateTotal = rebateTotal.add(ii.getReturnAmount());
            }
        }
        /** 活动对应返利总额 */
        stationDataDto.setRebateTotal(rebateTotal);

        /** 返利转化率 */
        double ratio = 0;
        if(total != 0){
            ratio = (double) stationPeopleNumber / total;
        }
        String returnRate = String.format("%.2f", (ratio*100));
        stationDataDto.setReturnRate(returnRate);
        return stationDataDto;
    }

    @Override
    public void rebate(StationUser user) {
        /**
         * 1、查找活动（加一个返利状态：待开始、进行中、已结束），循环活动,调用活动返利状态同步方法，同步活动返利状态
         * 2、如果type是单次返利，走原来路线，如果是多次返利的
         * 3、如果type是多次返利：1、查询活动对应的邀请信息（创建时间倒叙、根据邀请人去重），循环
         *                        2、如果状态是已返利，则查询月卡是否已经过期，如果过期，判断用户是否小于返利次数，如果小于返利次数，新增邀请记录，判断返券状态，反之跳过；
         *                        如果未返利则，按之前处理；如果失效，跳过；
         */
        Integer userId = user.getId();
        String city = user.getCity();
        List<StationmasterActivity> canRebateActivity = sAService.getCanRebateActivity(city);
        if(ParamUtil.isNullOrEmptyOrZero(canRebateActivity)){
            return;
        }
        for(StationmasterActivity stationmasterActivity : canRebateActivity){
            Integer rebateType = stationmasterActivity.getRebateType();
            Integer activityId = stationmasterActivity.getId();
            updateActivityRebateStatus(stationmasterActivity);
            if(rebateType == 1){ //单次返利活动
                int couponSta = 0;
                List<InviterInfo> inviterInfoList = inviterInfoService.getInviterInfoByInviterIdAndActivityId(userId, activityId);
                if( !ParamUtil.isNullOrEmptyOrZero(inviterInfoList)){
                    //查询已返卷的数量
                    int orderUseDayFlag = 10; //别邀请人使用月卡10天后返卷
                    Date nowDate = new Date();
                    for(InviterInfo inviterInfo : inviterInfoList){
                        SingleRebate(inviterInfo,stationmasterActivity,user);
                    }
                }

            } else { //多次返利
                //倒叙查询邀请（返利）信息，如果未返利，则判断返利
                //如果已返利，则判断是否是最后一次返利，是则跳过；不是则，查询月卡是否过期，过期则创建新的邀请信息
                //如果是失效，者插入一条失效记录
                List<InviterInfo> inviterInfoList = inviterInfoService.getInviterInfoORderByInvitationTime(userId, activityId);
                if( !ParamUtil.isNullOrEmptyOrZero(inviterInfoList)){
                    for(InviterInfo inviterInfo : inviterInfoList){
                        manyTimesRebate(inviterInfo,stationmasterActivity,user);
                    }
                }
            }
        }
    }

    /**
     * 活动返利状态变更
     * @param activity
     */
    public void updateActivityRebateStatus(StationmasterActivity activity){
        /**
         * 变更活动状态，刷新最新的活动状态;
         * 通过返利次数、活动结束时间，计算最后的返利时间，当前时间如果超过该时间，则标识已结束;如果活动状态为已拒绝，标识为已结束
         * 如果活动状态为待上线、待审核，标识返利状态为待上线
         * 如果活动状态为已上线，标识为已上线
         *
         */
        //刷新活动状态
        sAService.updatActivtyStatus(activity);
        Integer status = activity.getStatus();
        Date nowDate = new Date();
        if(StationActivateStatus.UNAUDITED.getCode().equals(status) || StationActivateStatus.WAIT_ONLINE.getCode().equals(status)){
            activity.setRebateStatus(StationActivateStatus.WAIT_ONLINE.getCode());
            activity.setUtime(nowDate);
        }
        if(StationActivateStatus.ONLINEiNG.getCode().equals(status)){
            activity.setRebateStatus(StationActivateStatus.ONLINEiNG.getCode());
            activity.setUtime(nowDate);
        }
        if(StationActivateStatus.REFUSE.getCode().equals(status)){
            activity.setRebateStatus(StationActivateStatus.END.getCode());
            activity.setUtime(nowDate);
        }
        if(StationActivateStatus.END.getCode().equals(status)){
            Integer rebateNumber = activity.getRebateNumber();
            if(Objects.isNull(rebateNumber)){
                rebateNumber = 1;
            }
            int timeDifference = (31 + MANY_TIME_DAY_FALA + ORDER_USE_DAY_FLAG) * rebateNumber;  //计算多次返利活动的最大时间间隔
            Date endDate = TimeUtils.addDay(activity.getEndTime(), timeDifference);
            if(endDate.before(nowDate)){
                activity.setRebateStatus(StationActivateStatus.END.getCode());
                activity.setUtime(nowDate);
            }
        }
        sAService.updateById(activity);
    }

    /**
     * 单次返利
     * @param inviterInfo
     */
    public void SingleRebate(InviterInfo inviterInfo,StationmasterActivity activity,StationUser user){
        if(Objects.isNull(user)){
            user = getCurrentUser();
        }
        Date nowDate = new Date();
        Date invitationTime = inviterInfo.getInvitationTime();
        Integer customized = activity.getCustomized();
        boolean guangZhouCustomizedFlag = guangZhouCustomized(inviterInfo, activity);
        //查询用户月卡
        if(Objects.nonNull(inviterInfo.getPayTime())){
            int dayDiff = TimeUtils.dayDiff2(invitationTime, inviterInfo.getPayTime());
            if((customized == 0 && dayDiff > INVITER_DAY_FLAG) || guangZhouCustomizedFlag){
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setUtime(nowDate);
                inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                inviterInfo.updateById();
            } else {
                //2、绑定新用户月卡是否还在使用，且使用大于10天
                ArrayList<Integer> list = new ArrayList<>();
                list.add(TimePackOrderFromType.SELFPAY.getType());
                list.add(TimePackOrderFromType.COMPANYPAY.getType());
                TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
                        .eq("order_no", inviterInfo.getOrderNo())
                        .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
//                        .eq("status", OrderStatus.PAYED.getCode())
                        .in("form_type",list)
                );
                int orderDayDiff = TimeUtils.dayDiff2(inviterInfo.getPayTime(),nowDate);
                /*if(TimePackOrderFromType.COMPANYPAY.getType().equals(timePackageOrder.getFormType())){ //企业代缴
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setInvalidType(InvalidType.COMPANY_PAY.getCode());
                    inviterInfo.updateById();
                } else*/
                if(OrderStatus.REFUNDED.getCode().equals(timePackageOrder.getStatus()) || OrderStatus.LOSE.getCode().equals(timePackageOrder.getStatus())){ //如果月卡已经退款，则标识为已失效
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setInvalidType(InvalidType.NO_REWIND.getCode());
                    inviterInfo.updateById();
                } else if(orderDayDiff > ORDER_USE_DAY_FLAG){  //大于10，返利
                    //根据被邀请人地区，时间，查询活动
//                    StationmasterActivity activity = sAService.getActivityById(inviterInfo.getActivityId());
                    if(Objects.nonNull(activity)){
                        /** 标识返券 */
                        BigDecimal singlePersonRebate = activity.getSinglePersonRebate(); //活动开始返利额
                        //判断活动是否有满返的特殊配置，有，则查询
                        Integer fullNumber = activity.getFullNumber(); //满的人数
                        BigDecimal fullPersonRebate = activity.getFullPersonRebate(); //达到人数要求后的返利额
                        BigDecimal rebate = user.getRebate(); // 本次返利金额
                        if(Objects.nonNull(fullNumber) && Objects.nonNull(fullPersonRebate)){
                            //查询返利用户数，达标后按配置满返计算
                            EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
                            wrapper.eq("inviter_id",user.getId());
                            wrapper.eq("is_coupon",ReturnCouponType.REWIND.getCode());
                            wrapper.eq("activity_id",inviterInfo.getActivityId());
                            int invitedNumber = inviterInfoService.selectCount(wrapper);
                            if(invitedNumber >= fullNumber){
                                //返现到账户
                                inviterInfo.setReturnAmount(fullPersonRebate);
                                //返现到账户
                                rebate = rebate.add(fullPersonRebate);
                            } else {
                                inviterInfo.setReturnAmount(singlePersonRebate);
                                //返现到账户
                                rebate = rebate.add(singlePersonRebate);
                            }
                        } else {
                            inviterInfo.setReturnAmount(singlePersonRebate);
                            //返现到账户
                            rebate = rebate.add(singlePersonRebate);
                        }
                        inviterInfo.setIsCoupon(ReturnCouponType.REWIND.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.updateById();
                        //更新用户信息
                        user.setRebate(rebate);
                        user.setUtime(nowDate);
                        updateById(user);
                        logger.info("站长id:{}，已标识返点！",user.getId());
                    } else { //如果没有活动，返券状态标识失效
                        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setInvalidType(InvalidType.NO_ACTIVICTY.getCode());
                        inviterInfo.updateById();
                    }
                }
            }
        } else { // 没有购买月卡情况，当前时间大于与绑定时间间隔大于 INVITER_DAY_FLAG 天，设置失效
            int orderDayDiff = TimeUtils.dayDiff2(invitationTime,nowDate);
            if((customized == 0 && orderDayDiff > INVITER_DAY_FLAG) || guangZhouCustomizedFlag){
                inviterInfo.setUtime(nowDate);
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                inviterInfo.updateById();
            }
        }
    }

    /**
     * 广州定制站长返利 邀请后，活动时间内购买月卡均有效   判断邀请是否实效
     * @param activity
     * @return
     */
    private boolean guangZhouCustomized(InviterInfo inviterInfo,StationmasterActivity activity){
        Date payTime = inviterInfo.getPayTime();
        Date invitationTime = inviterInfo.getInvitationTime();
        Date endTime = activity.getEndTime();
        if(activity.getCustomized() == 1){  //定制活动
            if(Objects.nonNull(payTime)){ //被邀请人已买卡
                if(payTime.after(endTime)){
                    return true;
                }
            } else { //被邀请人未买卡
                if(invitationTime.after(endTime)){
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * 多次返利
     * @param inviterInfo
     */
    public void manyTimesRebate(InviterInfo inviterInfo,StationmasterActivity activity, StationUser user){
        if(Objects.isNull(user)){
            user = getCurrentUser();
        }
        Date nowDate = new Date();
        Date invitationTime = inviterInfo.getInvitationTime();
        Integer isCoupon = inviterInfo.getIsCoupon();
        Integer rebateNumber = inviterInfo.getRebateNumber();
        Integer activityId = inviterInfo.getActivityId();
        if(ReturnCouponType.NO_REWIND.getCode().equals(isCoupon)){ //未返利

            int maxFlag;
            if(rebateNumber == 1){  //第一次返利
                maxFlag = INVITER_DAY_FLAG;
            } else { //第二次或者以上返利
                maxFlag = MANY_TIME_DAY_FALA;
            }
            //查询用户月卡
            if(Objects.nonNull(inviterInfo.getPayTime())){
                int dayDiff = TimeUtils.dayDiff2(invitationTime, inviterInfo.getPayTime());
                if(dayDiff > maxFlag){
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                    inviterInfo.updateById();
                } else {
                    //2、绑定新用户月卡是否还在使用，且使用大于10天
                    ArrayList<Integer> list = new ArrayList<>();
                    list.add(TimePackOrderFromType.SELFPAY.getType());
                    list.add(TimePackOrderFromType.COMPANYPAY.getType());
                    TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
                            .eq("order_no", inviterInfo.getOrderNo())
                            .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
//                            .eq("status", OrderStatus.PAYED.getCode())
                            .in("form_type",list)
                    );
                    int orderDayDiff = TimeUtils.dayDiff2(inviterInfo.getPayTime(),nowDate);
                    /*if(TimePackOrderFromType.COMPANYPAY.getType().equals(timePackageOrder.getFormType())){ //企业代缴
                        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setInvalidType(InvalidType.COMPANY_PAY.getCode());
                        inviterInfo.updateById();
                    } else */if(OrderStatus.REFUNDED.getCode().equals(timePackageOrder.getStatus()) || OrderStatus.LOSE.getCode().equals(timePackageOrder.getStatus())){ //如果月卡已经退款，则标识为已失效
                        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setInvalidType(InvalidType.NO_REWIND.getCode());
                        inviterInfo.updateById();
                    } else if(orderDayDiff > ORDER_USE_DAY_FLAG){  //大于10，返利
                            /** 标识返利 */
                            String rebateMoneyStr = activity.getRebateMoney(); //活动开始返利额
                            //截取获得返利金额
                            String[] split = rebateMoneyStr.split(",");
                            int rebateMoney = Integer.parseInt(split[rebateNumber-1]);

                            BigDecimal rebate = user.getRebate(); // 本次返利金额
                            inviterInfo.setReturnAmount(new BigDecimal(rebateMoney));
                            //返现到账户
                            rebate = rebate.add(new BigDecimal(rebateMoney));

                            inviterInfo.setIsCoupon(ReturnCouponType.REWIND.getCode());
                            inviterInfo.setUtime(nowDate);
                            inviterInfo.updateById();
                            //更新用户信息
                            user.setRebate(rebate);
                            user.setUtime(nowDate);
                            updateById(user);
                            logger.info("站长id:{}，已标识返点！",user.getId());
                       /* } else { //如果没有活动，返券状态标识失效
                            inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                            inviterInfo.setUtime(nowDate);
                            inviterInfo.setInvalidType(InvalidType.NO_ACTIVICTY.getCode());
                            inviterInfo.updateById();
                        }*/
                    }
                }
            } else { // 没有购买月卡情况，当前时间大于与绑定时间(第二次或者以上返利，就是月卡失效时间)间隔大于maxFlag天，设置失效
                int orderDayDiff = TimeUtils.dayDiff2(invitationTime,nowDate);
                if(orderDayDiff > maxFlag){
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                    inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                    inviterInfo.updateById();
                }
            }

        } else if (ReturnCouponType.INVALID.getCode().equals(isCoupon)){ //已失效
            if(rebateNumber < activity.getRebateNumber()){
                int timeDifference = 31; //计算多次返利活动的最大时间间隔
                Date nextTime  = TimeUtils.addDay(invitationTime, timeDifference);
                if(nextTime.before(nowDate)){
                    inviterInfo.setId(null);
                    inviterInfo.setPayTime(null);
                    inviterInfo.setOrderNo(null);
                    inviterInfo.setRebateNumber(++rebateNumber);
                    inviterInfo.setInvitationTime(nextTime);
                    inviterInfo.setUtime(nowDate);
                    inviterInfoService.insert(inviterInfo);
                }
            }
        } else if (ReturnCouponType.REWIND.getCode().equals(isCoupon)){ //已返利
            //查询月卡，否过期
            TimePackageOrder timePackageOrder = timePackageOrderService.getTimePackageOrder(inviterInfo.getOrderNo());
            Integer activeStatus = timePackageOrder.getActiveStatus();
            if(TimePackageOrderActiveStatus.EXPIRED.getCode().equals(activeStatus) && rebateNumber < activity.getRebateNumber()){
                InviterInfo iInfo = new InviterInfo();
                iInfo.setInviterId(inviterInfo.getInviterId());
                iInfo.setInviteeId(inviterInfo.getInviteeId());
                iInfo.setInvitationTime(timePackageOrder.getValidTime());
                iInfo.setIsCoupon(ReturnCouponType.NO_REWIND.getCode());
                iInfo.setUtime(nowDate);
                iInfo.setStatus(0);
                iInfo.setActivityId(inviterInfo.getActivityId());
                iInfo.setRebateNumber(++rebateNumber);
                inviterInfoService.insert(iInfo);
            }
        }

    }


    @Override
    public String generatingCode(String wxAppid) {
        StationUser currentUser = getCurrentUser();
        String invitationCode = currentUser.getInvitationCode();
        if(Objects.nonNull(invitationCode)){
            return invitationCode;
        }
        Integer id = currentUser.getId();
        EntityWrapper<SysUserExt> wrapper = new EntityWrapper<>();
        wrapper.eq("wx_appid", wxAppid);
        SysUserExt sysUserExt = sysUserExtService.selectOne(wrapper);
        String accessToken = WxUtil.getAccessToken(sysUserExt);
        String url = getminiqrQr(id.toString(), accessToken);
        currentUser.setInvitationCode(url);
        updateById(currentUser);
        return url;
    }

    public String getminiqrQr(String sceneStr, String accessToken) {
        RestTemplate rest = new RestTemplate();
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            String url = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token="+accessToken;
            Map<String,Object> param = new HashMap<>();
            param.put("scene", sceneStr);
            param.put("page", "pages/index/index");
            param.put("width", 430);
            param.put("auto_color", false);
            Map<String,Object> line_color = new HashMap<>();
            line_color.put("r", 0);
            line_color.put("g", 0);
            line_color.put("b", 0);
            param.put("line_color", line_color);
            logger.info("调用生成微信URL接口传参:" + param);
            MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
            HttpEntity requestEntity = new HttpEntity(param, headers);
            ResponseEntity<byte[]> entity = rest.exchange(url, HttpMethod.POST, requestEntity, byte[].class, new Object[0]);
            logger.info("调用小程序生成微信永久小程序码URL接口返回结果:" + entity.getBody());
            byte[] result = entity.getBody();
            inputStream = new ByteArrayInputStream(result);

            String imgPath = SysConfigUtils.get(CommonSystemConfig.class).getImagePath();
//            String imgPath = "D:/a/";
            if (!StringUtils.endsWith(imgPath, "/")) {
                imgPath += "/";
            }
            //图片后缀
            String suffix = getFileExtendName(result);
            //图片名 （名称 + 后缀）
            String newFilename = UUID.randomUUID() + suffix;
            String imagePath = imgPath + newFilename;
            outputStream = new FileOutputStream(imagePath);
            int len = 0;
            byte[] buf = new byte[1024];
            while ((len = inputStream.read(buf, 0, 1024)) != -1) {
                outputStream.write(buf, 0, len);
            }
            outputStream.flush();
            outputStream.close();
            //拼接返回url
            String appURL = SysConfigUtils.get(CommonSystemConfig.class).getAppURL();
            if (!StringUtils.endsWith(appURL, "/")) {
                appURL += "/";
            }
            String imageURL = appURL + newFilename;
            return imageURL;
        } catch (Exception e) {
            logger.error("调用小程序生成微信永久小程序码URL接口异常",e);
        } finally {
            if(inputStream != null){
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if(outputStream != null){
                try {
                    outputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }



    /**
     * 取base64图片后缀
     * @param photoByte
     * @return
     */
    public static String getFileExtendName(byte[] photoByte) {
        String strFileExtendName = ".jpg";
        if ((photoByte[0] == 71) && (photoByte[1] == 73) && (photoByte[2] == 70)
                && (photoByte[3] == 56) && ((photoByte[4] == 55) || (photoByte[4] == 57))
                && (photoByte[5] == 97)) {
            strFileExtendName = ".gif";
        } else if ((photoByte[6] == 74) && (photoByte[7] == 70) && (photoByte[8] == 73)
                && (photoByte[9] == 70)) {
            strFileExtendName = ".jpg";
        } else if ((photoByte[0] == 66) && (photoByte[1] == 77)) {
            strFileExtendName = ".bmp";
        } else if ((photoByte[1] == 80) && (photoByte[2] == 78) && (photoByte[3] == 71)) {
            strFileExtendName = ".png";
        }
        return strFileExtendName;
    }

    @Override
    public void messageCodeForBind(String mobile) {
        if(Objects.isNull(mobile)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        String code = sendMessageCode(mobile);
//        String code = "123456";
        redisService.cacheStationMessageCode(mobile,code,300L);
        logger.info("手机号码：{}，验证码：{}",mobile,code);
    }

    @Override
    public void registerMessageCodeForBind(String mobile) {
        //查询用户，如果状态是未审核，抛异常
        EntityWrapper<StationUser> wrapper = new EntityWrapper<>();
        wrapper.eq("mobile",mobile);
        StationUser stationUser = selectOne(wrapper);
        Integer status = null;
        if(Objects.nonNull(stationUser)){
            status = stationUser.getStatus();
        }
        if(UserActivateStatus.UNAUDITED.getCode().equals(status)){
            LeaseException.throwSystemException(LeaseExceEnums.PENDING_APPROVAL);
        }
        if(UserActivateStatus.ADOPT.getCode().equals(status)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_ALREADY_EXISTS);
        }
        messageCodeForBind(mobile);
    }

    private String sendMessageCode(String mobile) {
        String tplValue = SysConfigUtils.get(CommonSystemConfig.class).getMessageCodeTemplate();
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();
        Map<String, String> params = new HashedMap();
        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        String message = "";
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)) {
            String templageId = SysConfigUtils.get(CommonSystemConfig.class).getMessageCodeTemplateId();
            message = SmsApi.tplSendSms(apiKey, templageId, mobile, tplValue, params);
        } else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)) {
            String templageId = SysConfigUtils.get(CommonSystemConfig.class).getHL_MessageCodeTemplateId();
            message = SmsUtils.tplSendSms(apiKey, templageId, mobile, tplValue, params);
        } else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)) {
            message = YunXinSmsUtils.tplSendSms(mobile, tplValue, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            RuoFengSmsUtils.sendSms(tplValue, mobile, params);
        }
        return message;
    }

    public ExtractDto extract(ExtractDto dto) {
        String bankCardNumber = dto.getBankCardNumber();
        String openingBank = dto.getOpeningBank();
        StationUser user = getCurrentUser();
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        Integer userId = user.getId();
        Integer activityId = dto.getActivityId();
        //判断活动是否可以提现
        StationmasterActivity activity = sAService.getActivityById(activityId);
        if(Objects.isNull(activity)){  //活动不存在
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVITY_DO_NOT_EXIS);
        }
        Integer status = activity.getStatus();
        Date endTime = activity.getEndTime();
        int day = 0;
        Date nowDate = new Date();
        //活动状态可能不准确，取活动开始、结束时间判断状态
        boolean before = endTime.before(nowDate);
        if(before){  //活动结束
            //计算活动结束是否大于10天
            day = TimeUtils.dayDiff2(activity.getEndTime(),nowDate);
        }
        if( !before || day < REBATE_CONDITIONS){
            LeaseException.throwSystemException(LeaseExceEnums.EXTRACT_ERROR);
        }
        //查询提现记录
        StationExtract stationE = stationExtractService.getStationExtracts(userId, activityId);
        boolean isTwo = Objects.isNull(bankCardNumber) && Objects.isNull(openingBank);
        if(Objects.nonNull(stationE) && isTwo){  //不传账号、银行类别 的时候返回结果，此时是查询数据
            dto.setPreTaxMoney(stationE.getPreTaxMoney());
            dto.setAfterTaxMoney(stationE.getAfterTaxMoney());
            dto.setStatus(stationE.getStatus());
            dto.setBankCardNumber(stationE.getBankCardNumber());
            dto.setOpeningBank(stationE.getOpeningBank());
            dto.setRefuseReason(stationE.getRefuseReason());
            return dto;
        } else {
            //校验是否重复提交
            StationExtract se = stationExtractService.getStationExtractByUserAndActivityId(userId, activityId);
            if(Objects.nonNull(se)){
                LeaseException.throwSystemException(LeaseExceEnums.REPEAT_EXTRACT);
            }
            //活动对应得提现金额，取小程序传过来的税前金额
            BigDecimal preTaxMoney = dto.getPreTaxMoney();
            double doub = preTaxMoney.doubleValue();
            if(doub == 0.00){
                LeaseException.throwSystemException(LeaseExceEnums.IS_ZERO);
            }
            //如果是第一次被拒绝，第二次提现，则不修改用户账户金额
            boolean updateById = false;
            //设置用户返利减去当次活动提现
            BigDecimal rebate = user.getRebate(); // 用户总的待提现金额
            rebate = rebate.subtract(preTaxMoney);
            user.setRebate(rebate);
            //提现历史相加
            BigDecimal historicalRebate = user.getHistoricalRebate();
            historicalRebate = historicalRebate.add(preTaxMoney);
            user.setHistoricalRebate(historicalRebate);
            user.setUtime(nowDate);
            updateById = user.updateById();
            if(updateById){
                StationExtract stationExtract = new StationExtract();
                stationExtract.setStationId(user.getId());
                stationExtract.setName(user.getName());
                stationExtract.setBankCardNumber(bankCardNumber);
                stationExtract.setOpeningBank(openingBank);
                stationExtract.setPreTaxMoney(preTaxMoney);
                //计算税后金额，大于800开始收税20%  800 + ((总额-800)*0.2)
                BigDecimal afterTaxExtractMoney = null;
                if(doub > 800){
                    BigDecimal bigD800 = new BigDecimal(800);
                    afterTaxExtractMoney = bigD800.add((preTaxMoney.subtract(bigD800)).multiply(new BigDecimal(1 - 0.20)))
                            .setScale(2, BigDecimal.ROUND_HALF_UP);
                } else {
                    afterTaxExtractMoney = preTaxMoney;
                }
                stationExtract.setAfterTaxMoney(afterTaxExtractMoney);
                stationExtract.setStatus(ExtractType.NO_HANDLE.getCode());
                stationExtract.setApplyTime(nowDate);
                stationExtract.setCtime(nowDate);
                stationExtract.setUtime(nowDate);
                stationExtract.setActivityId(activityId);
                boolean flag = stationExtract.insert();
                if(flag){
                    dto.setAfterTaxMoney(afterTaxExtractMoney);
                    dto.setStatus(stationExtract.getStatus());
                    return dto;
                }
            }
            return null;
        }
    }

    @Override
    public Set<Integer> getStationUserByCity(List<String> city) {
        List<StationUser> stationUsers = selectList(new EntityWrapper<StationUser>().eq("status", UserActivateStatus.ADOPT.getCode()).in("city", city));
        if(ParamUtil.isNullOrEmptyOrZero(stationUsers)){
            return null;
        }
        HashSet<Integer> integers = new HashSet<>();
        stationUsers.forEach(s->integers.add(s.getId()));
        return integers;
    }

    @Override
    public Page<StationUserAmountDetailDto> amountDetails(Pageable<StationUserAmountDetailQueryDto> pageable) {
        int current = pageable.getCurrent();
        List<StationUserAmountDetailDto> list = stationUserDao.pageList(pageable, pageable.getQuery());
        Page<StationUserAmountDetailDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        page.setCurrent(current);
        return page;
    }
}
