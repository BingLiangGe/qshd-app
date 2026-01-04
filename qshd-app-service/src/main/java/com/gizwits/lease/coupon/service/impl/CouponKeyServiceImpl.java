package com.gizwits.lease.coupon.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.IdGenerator;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.OpenCityType;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.coupon.dao.CouponKeyDao;
import com.gizwits.lease.coupon.dto.CouponDataDto;
import com.gizwits.lease.coupon.entity.*;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.CouponKeyService;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.coupon.vo.CouponKeyVo;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.dto.OpenCityConfig;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.station.service.StationmasterActivityService;
import com.gizwits.lease.user.dto.OpenCityActivityDto;
import com.gizwits.lease.user.dto.OpenCityCouponDto;
import com.gizwits.lease.user.dto.UserGiveMoneyDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserMessage;
import com.gizwits.lease.user.service.UserMessageService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.*;
import com.gizwits.lease.utils.TimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 优惠券-兑换码 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */

@Service
public class CouponKeyServiceImpl extends ServiceImpl<CouponKeyDao, CouponKey> implements CouponKeyService {

    private static final Logger logger = LoggerFactory.getLogger("COUPON_LOGGER");
    private static final Integer num = 0; //表示不限领
    public static final  int COUNT = 6;   //广州定制，满6人返

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private UserService userService;

    @Autowired
    private InviterInfoService inviterInfoService;

    @Autowired
    private CouponCommonServiceImpl couponCommonService;

    @Autowired
    private CouponService couponService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private StationUserService stationService;

    @Autowired
    private StationmasterActivityService activityService;

    @Autowired
    private UserMessageService userMessageService;
    @Autowired
    private RedisService redisService;


    /**
     * 兑换key到优惠券
     * @param couponKeyVo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean ExchangeKey(CouponKeyVo couponKeyVo,User user) {
        //TODO 获取用户信息 判断用户是否有效
        if(user == null){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        //User user = userService.getUserByOpenid(couponKeyVo.getWxOpenId());
        logger.info("获取用户信息：{} UserID:{}  使用CouponKey:{}",user.getUsername(),user.getId(),couponKeyVo.getCouponKey());

        //TODO 获取兑换码信息 判断是否被使用   未领取就先变更为已领取
        EntityWrapper<CouponKey> wrapperCouponKey = new EntityWrapper<>();
        wrapperCouponKey.eq("coupon_key",couponKeyVo.getCouponKey());
        CouponKey couponKey = selectOne(wrapperCouponKey);
        if(Objects.isNull(couponKey)){
            LeaseException.throwSystemException(LeaseExceEnums.COUPONKEY_SELECT_NULL_ERROR);
        }
        if(Objects.nonNull(couponKey.getValidTime())){
            if(couponKey.getValidTime().before(new Date())){
                //Date1.after(Date2),当Date1大于Date2时，返回TRUE，当小于等于时，返回false
                LeaseException.throwSystemException(LeaseExceEnums.COUPONKEY_VALIDTIME_ERROR);
            }
        }

//        || Objects.nonNull(couponKey.getUserId())
        if(couponKey.getStatus() != 0 ){
            //如果为1 则已领取过，返回异常
            LeaseException.throwSystemException(LeaseExceEnums.COUPONKEY_STATUS_RECEIVE_ERROR);
        }
        logger.info("获取优惠券信息：{}  coupon_key:{}",couponKey.getStatus(),couponKey.getCouponKey());

        //获取所属的优惠券活动信息
        Coupon coupon = couponService.selectById(couponKey.getCouponId());
        if(coupon==null){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_NULL_OPEN_CITY);
        }

        //判断是否满足个人领取数量限制
        Integer peopleNumber = coupon.getPeopleLimitNumber();
        // 当前用户领取的数量
        Integer userCount = couponDataService.getCouponCount(coupon.getCouponId(),user.getId());
        // 判断是否满足优惠券数量限制
        if( !num.equals(peopleNumber) && userCount >= peopleNumber){
            LeaseExceEnums couponPeopleMaxError = LeaseExceEnums.COUPON_PEOPLE_MAX_ERROR;
            couponPeopleMaxError.setMessage(coupon.getName() + "活动每位用户仅限兑换"+coupon.getPeopleLimitNumber()+"张，建议将兑换码分享给其他骑手呗！");
            LeaseException.throwSystemException(couponPeopleMaxError);
        }

        //判断该用户是否可用
        CouponData checkCoupon = new CouponData();
        checkCoupon.setUserType(coupon.getUserType());
        checkCoupon.setUserId(user.getId());
        Integer checkResult = couponDataService.checkCouponIsUsable(checkCoupon);
        if(checkResult > 0){
            //检测未通过
            //适用用户类型  0 全部用户；1 新用户；2 活跃用户；3  非活跃用户；4 回流用户；5 新用户+回流用户
            if(coupon.getUserType() == 1){
                LeaseException.throwSystemException(LeaseExceEnums.NEW_USER_COUPON2);
            }else if(coupon.getUserType() == 5){
                LeaseException.throwSystemException(LeaseExceEnums.NEW_USER_COUPON3);
            }else{
                LeaseException.throwSystemException(LeaseExceEnums.UNUSE_COUPON2);
            }
        }

        //TODO 进入未领取的流程
        couponKey.setStatus(1);
        couponKey.setUserId(user.getId());
        couponKey.setUtime(new Date());
        updateById(couponKey);

       /* Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        //TODO 根据后台设置单位计算使用有效期
        switch (couponKey.getUnit()) {
            case "天":
                c.add(Calendar.DATE, couponKey.getNum());
                break;
            case "月":
                c.add(Calendar.MONTH, couponKey.getNum());
                break;
            case "年":
                c.add(Calendar.YEAR, couponKey.getNum());
                break;
        }*/

        //TODO 插入兑换码对应的券到表

        CouponData couponData = new CouponData();
        couponData.setCouponId(couponKey.getCouponId());
        couponData.setCity(couponKey.getCity());
        couponData.setProvince(couponKey.getProvince());
        couponData.setCouponId(couponKey.getCouponId());
        couponData.setCouponKey(couponKey.getCouponKey());
        couponData.setUserId(couponKey.getUserId());
        couponData.setUnit(couponKey.getUnit());
        couponData.setNum(couponKey.getNum());
        couponData.setType(couponKey.getType());
        couponData.setValidTime(couponKey.getValidTime());
        couponData.setFree(couponKey.getFree());
        couponData.setFreeFlag(couponKey.getFreeFlag());
        couponData.setPermanentValidity(couponKey.getPermanentValidity());

        if(couponDataService.insert(couponData)){
            logger.info("兑换成功：{} ,用户：{} ",couponKey.getCouponKey(),user.getNickname());
            return true;
        }
        logger.info("兑换失败：{} ,用户：{} ",couponKey.getCouponKey(),user.getNickname());
        LeaseException.throwSystemException(LeaseExceEnums.COUPONDATA_INSERT_ERROR);
        return false;
    }

    @Override
    public Integer couponReturn(CouponDataDto couponDataDto) throws IOException {
        Integer count = selectCount(new EntityWrapper<CouponKey>()
                .eq("user_id",couponDataDto.getUserId())
                .eq("status",0)
                .eq("type",0)
                .gt("valid_time",new Date()));
/*        .eq("city",couponDataDto.getCity())
                .eq("province",couponDataDto.getProvince())*/

        // TODO 邀请人 ：查询新带旧优惠券的返卷信息，如果满足条件，则返卷； 被邀请人 ： 查询是否购买月卡，购买则填充
        // 1、被邀请人
        InviterInfo invInfo = inviterInfoService.getInviterInfo(couponDataDto.getUserId());
        if(Objects.nonNull(invInfo) && ReturnCouponType.NO_REWIND.getCode().equals(invInfo.getIsCoupon())
            && Objects.isNull(invInfo.getOrderNo())){
            //查询当前使用中月卡，有，则填充邀请信息
            EntityWrapper<TimePackageOrder> entityWrapper = new EntityWrapper<>();
            ArrayList<Integer> list = new ArrayList<>();
            list.add(TimePackOrderFromType.SELFPAY.getType());
            list.add(TimePackOrderFromType.COMPANYPAY.getType());
            entityWrapper.eq("status", OrderStatus.PAYED.getCode())
                    .eq("user_id", couponDataDto.getUserId())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                    .eq("active_status",TimePackageOrderActiveStatus.ACTIVATION.getCode())
                    .in("form_type",list);
            TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(entityWrapper);
            if(Objects.nonNull(timePackageOrder)){
                Date nowDate = new Date();
                invInfo.setOrderNo(timePackageOrder.getOrderNo());
                invInfo.setPayTime(timePackageOrder.getActiveTime());
                invInfo.setUtime(nowDate);
                // 只有在购买月卡后才能关联活动,只有站长纳新才关联活动
                Integer inviterId = invInfo.getInviterId();
                StationUser stationUser = stationService.getUserById(inviterId);
                String city = timePackageOrder.getCity();
                if(Objects.nonNull(stationUser)){
                    //根据地区（后面加的 站长地区） 绑定时间 查活动
                    String stationCity = stationUser.getCity();
                    if(Objects.isNull(invInfo.getActivityId())){
                        StationmasterActivity activity = activityService.getActivityByCityAndTimeAndRebateStatus(stationCity, invInfo.getInvitationTime());
                        if(Objects.nonNull(activity)){
                            invInfo.setActivityId(activity.getId());
                        }
                    }

                    //新增 如果站长和被邀请人不在一个地区，则标识失效
                    if( !Objects.equals(stationCity,city)){
                        invInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        invInfo.setInvalidType(InvalidType.ACTIVICTY_AREA.getCode());
                        invInfo.setUtime(nowDate);
                    }

                } else {  //老带新
                    //老用户、新用户不同地区邀请直接失效
                    TimePackageOrder inviterOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", inviterId).orderBy("ctime", false).last("limit 1"));
                    if(Objects.nonNull(inviterOrder)){
                        if( !Objects.equals(inviterOrder.getCity(),city)){
                            invInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                            invInfo.setInvalidType(InvalidType.ACTIVICTY_AREA.getCode());
                            invInfo.setUtime(nowDate);
                        }
                    }

                }

                invInfo.updateById();
            }
        }
        // 2 邀请人
        //判断邀请时间与购买月卡时间是否大于3天
        List<InviterInfo> inviterInfoList = inviterInfoService.getInviterInfoList(couponDataDto.getUserId());

        int couponSta = 0;
        if (!ParamUtil.isNullOrEmptyOrZero(inviterInfoList)) {

            //查询已返卷的数量
            int inviterDayFlag = 3;  //被邀请人间隔大于3天，不返卷，isCoupon标识为失效
            int orderUseDayFlag = 10; //别邀请人使用月卡10天后返卷
            Date nowDate = new Date();
            for(InviterInfo inviterInfo : inviterInfoList){

                //广州定制活动
                boolean flag = guangZhouCustomized(inviterInfo);
                if(flag){
                    continue;
                }

                Date invitationTime = inviterInfo.getInvitationTime();
                if(Objects.nonNull(inviterInfo.getPayTime())){
                    int dayDiff = TimeUtils.dayDiff2(invitationTime, inviterInfo.getPayTime());
                    if(dayDiff > inviterDayFlag){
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
                                .eq("status", OrderStatus.PAYED.getCode())
                                .in("form_type",list)
                        );
                        int orderDayDiff = TimeUtils.dayDiff2(inviterInfo.getPayTime(),nowDate);
                        if(Objects.isNull(timePackageOrder)){ //如果月卡已经退款，则标识为已失效
                            inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                            inviterInfo.setUtime(nowDate);
                            inviterInfo.setInvalidType(InvalidType.NO_REWIND.getCode());
                            inviterInfo.updateById();
                        } else if(orderDayDiff > orderUseDayFlag){
                            //给定绑定地区
                            //返卷，返回状态给小程序，提示有老带新优惠券返还
                            couponCommonService.grantOldBeltNewCoupon(couponDataDto.getUserId(), invitationTime, CouponGrantConditionType.OLD_BELT_NEW.getCode(),inviterInfo);
                        }
                    }
                } else { // 没有购买月卡情况，当前时间大于与绑定时间间隔大于3天，设置失效
                    int orderDayDiff = TimeUtils.dayDiff2(invitationTime,nowDate);
                    if(orderDayDiff > inviterDayFlag){
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                        inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                        inviterInfo.updateById();
                    }
                }
            }

            // 满 6 人返券
            List<InviterInfo> inviterInfos = inviterInfoService.selectList(new EntityWrapper<InviterInfo>().
                    eq("inviter_id", couponDataDto.getUserId()).
                    eq("is_coupon", ReturnCouponType.WAIT_COUPON.getCode()).groupBy("coupon_id"));
            if(Objects.nonNull(inviterInfos) && inviterInfos.size() > 0){
                for (InviterInfo inviterInfo : inviterInfos){   // 暂时不处理 活动过期后人数不达标，标识失效的
                    Integer couponId = inviterInfo.getCouponId();
                    List<InviterInfo> list = inviterInfoService.selectList(new EntityWrapper<InviterInfo>().
                            eq("inviter_id", couponDataDto.getUserId()).
                            eq("is_coupon", ReturnCouponType.WAIT_COUPON.getCode()).orderBy("invitation_time"));

                    int size = list.size();
                    int returnCount = size / COUNT;  //返券次数
                    if(returnCount >= 1){
                        couponCommonService.guangZhougrantOldBeltNewCoupon(returnCount, couponId,list);
                    }
                }
            }


        }

//        if (count > 0 && couponSta == 1) { //返两种券
//            return 3;
//        } else if (couponSta == 1) {
//            return 1;
//        } else if (count > 0) {
//            return 2;
//        } else {
//            return 4;
//        }
        return 0;
    }


    /**
     * 广州老带新定制活动处理逻辑  失效 / 有活动，return true .反之false
     * @param inviterInfo
     */
    private boolean guangZhouCustomized(InviterInfo inviterInfo){
        // 要取活动配置的 邀请有效时间、生效等待时间，来判断邀请关系是否有效  注意不要遗漏  关系成功加积分 ，发券成功加消息推送
        Date invitationTime = inviterInfo.getInvitationTime();
        TimePackageOrder timePackageOrder = timePackageOrderService.getNewTimePackageOrder(inviterInfo.getInviterId());
        if(Objects.isNull(timePackageOrder)){  // 邀请人没有过月卡
            inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
            inviterInfo.setUtime(new Date());
            inviterInfo.setInvalidType(InvalidType.NO_PACKAGE.getCode());
            inviterInfo.updateById();
            return true;
        }

        Coupon coupon = couponService.getCustomizedCouponByTypeAndTime(CouponGrantConditionType.OLD_BELT_NEW.getCode(), invitationTime, timePackageOrder.getProvince(),timePackageOrder.getCity());
        if(Objects.isNull(coupon)){
            return false;
        }

        Integer invitationRebateDay = coupon.getInvitationRebateDay();  // 返券等待时间  0 购买月卡后即生效 其它值表示，多少天后生效效
        Integer invitationValidDay = coupon.getInvitationValidDay();   // 邀请有效时间  0 活动内有效  其它值表示，多少天有效
        Date payTime = inviterInfo.getPayTime();
        Date nowDate = new Date();
        if(Objects.nonNull(payTime)){
            //判断是否失效
           handleCustomizedInviterInfoValidDay(inviterInfo, coupon);

            //是否满足 已确认，待返券
            handleCustomizedInviterInfoRebateDay(inviterInfo, coupon);

        } else { // 没有购买月卡情况
            if(invitationValidDay != 0){  //邀请后 invitationValidDay 天有效
                int dayDiff = TimeUtils.dayDiff2(invitationTime, nowDate);
                if(dayDiff > invitationValidDay){
                    setInviterInfoInvalid(inviterInfo);
                }
            }
        }

        return true;
    }

    /**
     * 州定制活动 判断是否满足 已确认，待返券
     * @param inviterInfo
     * @param coupon
     * @return
     */
    private boolean handleCustomizedInviterInfoRebateDay(InviterInfo inviterInfo,Coupon coupon){
        Integer invitationRebateDay = coupon.getInvitationRebateDay();
        Date payTime = inviterInfo.getPayTime();
        Date nowDate = new Date();
        try {
            //查询是否有月卡
            ArrayList<Integer> list = new ArrayList<>();
            list.add(TimePackOrderFromType.SELFPAY.getType());
            list.add(TimePackOrderFromType.COMPANYPAY.getType());
            TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
                    .eq("order_no", inviterInfo.getOrderNo())
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                    .eq("status", OrderStatus.PAYED.getCode())
                    .in("form_type",list)
            );
            if(Objects.isNull(timePackageOrder)){ //如果月卡已经退款，则标识为已失效
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setUtime(nowDate);
                inviterInfo.setInvalidType(InvalidType.NO_REWIND.getCode());
                inviterInfo.updateById();
            } else {
                if(Objects.nonNull(invitationRebateDay)){
                    if(invitationRebateDay == 0){ //购买月卡即生效
                        boolean after = payTime.after(coupon.getGrantEndTime());
                        if(after){  //在活动之后购买，即失效
                            setInviterInfoInvalid(inviterInfo);
                        } else {
                            setWaitCoupon(inviterInfo);
                            //添加积分
                            IntegralUtil.createIntegralRecords(StrategyKey.OLD_WITH_NEW.getCode(),inviterInfo.getInviterId(),null);
                        }
                    } else { //购买后多少天生效
                        int dayDiff = TimeUtils.dayDiff2(payTime, nowDate);
                        if(dayDiff > invitationRebateDay){
                            setWaitCoupon(inviterInfo);
                            //添加积分
                            IntegralUtil.createIntegralRecords(StrategyKey.OLD_WITH_NEW.getCode(),inviterInfo.getInviterId(),null);
                        }
                    }
                }
            }

        } catch (IOException e) {
            logger.error("定制老带新添加积分异常：{}", e);
        }
        return true;
    }

    /**
     * 广州定制活动邀请有效时间判断
     * @param inviterInfo
     * @param coupon
     * @return
     */
    private boolean handleCustomizedInviterInfoValidDay(InviterInfo inviterInfo,Coupon coupon){
        Date payTime = inviterInfo.getPayTime();
        Date invitationTime = inviterInfo.getInvitationTime();
        Integer invitationValidDay = coupon.getInvitationValidDay();
        if(invitationValidDay == 0){  //活动内有效
            boolean after = payTime.after(coupon.getGrantEndTime());
            if(after){
                setInviterInfoInvalid(inviterInfo);
            }
        } else {  //邀请后 invitationValidDay 天有效
            int dayDiff = TimeUtils.dayDiff2(invitationTime, payTime);
            if(dayDiff > invitationValidDay){
                setInviterInfoInvalid(inviterInfo);
            }
        }
        return true;
    }

    private void setWaitCoupon(InviterInfo inviterInfo){
        inviterInfo.setIsCoupon(ReturnCouponType.WAIT_COUPON.getCode());
        inviterInfo.setUtime(new Date());
        inviterInfo.updateById();
    }

    /**
     * 邀请关系过期失效
     * @param inviterInfo
     */
    private void setInviterInfoInvalid(InviterInfo inviterInfo){
        inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
        inviterInfo.setUtime(new Date());
        inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
        inviterInfo.updateById();
    }


    @Override
    public boolean updateCouponReturn(CouponDataDto couponDataDto) {
        CouponKey couponKey = selectOne(new EntityWrapper<CouponKey>()
                .eq("user_id",couponDataDto.getUserId())
                .eq("status",0)
                .eq("type",0)
                .gt("valid_time",new Date()));
//        .eq("city",couponDataDto.getCity())
//                .eq("province",couponDataDto.getProvince())
        if (Objects.isNull(couponKey)){
            logger.error("修改返点卷状态为已领用,查询不到用户{}的券",couponDataDto.getUserId());
            return  false;
        }
        couponKey.setStatus(1);
        updateById(couponKey);

        CouponKeyVo couponKeyVo = new CouponKeyVo();
        couponKeyVo.setCouponKey(couponKey.getCouponKey());
        User user = userService.getCurrentUser();
//        ExchangeKey(couponKeyVo,user);

        CouponData couponData = new CouponData();
        couponData.setCity(couponKey.getCity());
        couponData.setProvince(couponKey.getProvince());
        couponData.setCouponId(couponKey.getCouponId());
        couponData.setCouponKey(couponKey.getCouponKey());
        couponData.setUserId(couponKey.getUserId());
        couponData.setUnit(couponKey.getUnit());
//        couponData.setNum(couponKey.getNum());
        couponData.setName(couponKey.getName());
        couponData.setFree(couponKey.getFree());
        couponData.setType(couponKey.getType());
        couponData.setValidTime(couponKey.getValidTime());

        if(couponDataService.insert(couponData)){
            logger.info("兑换成功：{} ,用户：{} ",couponKey.getCouponKey(),user.getNickname());
        }
        //添加流水
        DateForFeeUtil.createFlow(1,1,1,1,
                new BigDecimal(couponData.getFree()),
                new BigDecimal(0),couponData.getUserId(),CapitalFlowType.RETURN_CREDITS.getCode(),false,1);
        // 添加消息通知

        UserMessage userMessage = new UserMessage();
        userMessage.setCtime(new Date());
        userMessage.setMessage("您有新的优惠卷提醒");
        userMessage.setStatus(0);
        userMessage.setType(UserMessageType.COUPON.getCode());
        userMessage.setUserId(couponData.getUserId());

        userMessageService.insert(userMessage);

        return true;
    }





    /**
     * 添加一个兑换码
     *
     * @param couponKey
     */
    @Override
    public void add(CouponKey couponKey) {
        CouponKey key = selectById(new EntityWrapper<CouponKey>().eq("coupon_key",couponKey.getCouponKey()));
        logger.info(key.getCouponKey());
        if(Objects.isNull(key)){
            logger.info("插入兑换码success：{}",couponKey.getCouponKey());
            insert(couponKey);
        }else {
            logger.warn("兑换码ERROR：{}已存在，跳过插入",key.getCouponKey());
        }

    }

    @Override
    public String grant(Coupon coupon,List<Integer> userIds,String reason) {
        if(ParamUtil.isNullOrEmptyOrZero(userIds)){
            return "用户为空，未发放优惠券";
        }

        StringBuffer ret = new StringBuffer();
        for(Integer userId : userIds){
            //校验优惠券模板是否是进行中状态
            if( !CouponStatusType.CONDUCT.getCode().equals(coupon.getStatus())){
                ret = ret.append("该优惠券活动不是进行中状态不能发放优惠券;");
                break;
            }
            //判断是否是系统用户
            User user = userService.getUserByUserId(userId);
            if(Objects.isNull(user)){
                ret = ret.append("用户").append(userId).append("不存在;");
                continue;
            }
            int couponNumber = coupon.getCouponNumber();

            //判断是否满足个人领取数量限制
            Integer peopleNumber = coupon.getPeopleLimitNumber();
            // 当前用户领取的数量
            Integer userCount = couponDataService.getCouponCount(coupon.getCouponId(),userId);
            // 判断是否满足优惠券数量限制
            if( !num.equals(peopleNumber) && userCount >= peopleNumber){
                ret = ret.append("用户").append(userId).append("已经超过最大领取数量;");
                continue;
            }
            //2、生成卷，插入coupon_key
            CouponKey couponKey = couponService.generateDataLong(coupon, userId);
            //3、生成卷的记录，插入coupon_date
            if(Objects.nonNull(couponKey)){
                //操作人
                SysUser sysUser = sysUserService.getCurrentUser();
                boolean b = couponDataService.generateCouponData(couponKey, reason, sysUser.getUsername());

                BigDecimal fee = new BigDecimal(0);
                if(couponKey.getType().equals(CouponType.IMMEDIATE.getCode())){
                    BigDecimal dayFee =  DateForFeeUtil.dateFee(couponKey.getCity());
                    fee = dayFee.multiply(new BigDecimal(couponKey.getNum()));
                }else{
                    fee = new BigDecimal(couponKey.getFree());
                }

                //添加流水
                DateForFeeUtil.createFlow(1,1,1,1,
                        fee,new BigDecimal(0),userId,
                        CapitalFlowType.CUSTOMER_SERVICE_PROVIDES_PREFERENTIAL_VOUCHERS.getCode(),false,1);

                // 存入待推送消息记录
                UserMessage userMessage = new UserMessage();
                userMessage.setCtime(new Date());
                userMessage.setMessage("您有新的优惠卷提醒");
                userMessage.setStatus(0);
                userMessage.setType(UserMessageType.COUPON.getCode());
                userMessage.setUserId(userId);

                userMessageService.insert(userMessage);
            }

            // 同一优惠券模板创建的优惠券数量
            int typeCount = couponDataService.getTypeCount(coupon.getCouponId());
            //如果达到发放最大值，则结束活动
            if (typeCount >= couponNumber) {

                coupon.setStatus(CouponStatusType.END.getCode());
                coupon.setUtime(new Date());
                coupon.updateById();
                ret = ret.append("优惠券数量已发放完，活动自动结束;");
                break;
            }

        }
        return ret.toString();
    }

    @Override
    public  HashMap<String,Object> getCouponByUser() {
        HashMap<String,Object> map = new HashMap<>();
        //判断用户是否有月卡，没有给出提示
        User user = userService.getCurrentUser();
        Integer userId = user.getId();
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",userId).eq("active_status",TimePackageOrderActiveStatus.ACTIVATION.getCode());
        TimePackageOrder order = timePackageOrderService.selectOne(wrapper);
        if(Objects.isNull(order)){
            map.put("flag",false);
            map.put("message","抱歉，你没有缴纳押金或租金，无法领取。");
            return map;
        }
        //查询所有的优惠券模板
        List<Coupon> couponList = couponService.getCouponByTypeAndTime(CouponGrantConditionType.USER_RECEIPT.getCode(), new Date(), order.getProvince(), order.getCity());
        if(ParamUtil.isNullOrEmptyOrZero(couponList)){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_NULL_ERROR);
        }
        //判断是否有用户领券活动，没有提示  //判断是否在活动范围内，不在给出提示 //判断活动是否在优惠券发放时间范围内，不在给出提示
        if(ParamUtil.isNullOrEmptyOrZero(couponList)){
            map.put("flag",false);
            map.put("message","抱歉，优惠券活动不存在，无法领取。");
            return map;
//            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_NULL_ERROR);
        }
        //用户领取添加coupon_key 、 coupon_data，添加资金流失
        //判断是否满足个人领取数量限制
        Coupon coupon = couponList.get(0);
        Integer peopleNumber = coupon.getPeopleLimitNumber();
        // 当前用户领取的数量
        Integer userCount = couponDataService.getCouponCount(coupon.getCouponId(),userId);
        // 判断是否满足优惠券数量限制 ,排除个人不限领情况
        if(!num.equals(peopleNumber) && userCount >= peopleNumber){
            map.put("flag",false);
            map.put("message","抱歉，您已经领取过，无法继续领取。");
            return map;
        }
        //2、生成卷，插入coupon_key
        CouponKey couponKey = couponService.generateDataLong(coupon, userId);
        //3、生成卷的记录，插入coupon_date
        if(Objects.nonNull(couponKey)){
            couponCommonService.generateCouponData(couponKey);
            logger.info("COUPON_NEW 1:用户 {},优惠券 {},已返券！",userId,couponKey.getCouponKey());
//            couponCommonService.createCouponFlow(couponKey);     //记录资金流水，该功能还在测试，注释掉
            map.put("flag",true);
            map.put("message","请在骑士i换电，个人中心中，优惠券查看。");
            return map;
        }
        map.put("flag",true);
        map.put("message","未知错误，请联系客服。");
        return map;
    }

    @Override
    public boolean getCouponStatu() {
        User user = userService.getCurrentUser();
        Integer userId = user.getId();
        EntityWrapper<TimePackageOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",userId).eq("active_status",TimePackageOrderActiveStatus.ACTIVATION.getCode());
        TimePackageOrder order = timePackageOrderService.selectOne(wrapper);
        if(Objects.isNull(order)){
            return false;
        }
        //查询所有的优惠券模板
        List<Coupon> couponList = couponService.getCouponByTypeAndTime(CouponGrantConditionType.USER_RECEIPT.getCode(), new Date(), order.getProvince(), order.getCity());
        if(ParamUtil.isNullOrEmptyOrZero(couponList)){
            return false;
        }
        Coupon coupon = couponList.get(0);
        List<CouponData> couponDataList = couponDataService.selectList(new EntityWrapper<CouponData>().eq("coupon_id", coupon.getCouponId()).eq("user_id",userId));
        if( !ParamUtil.isNullOrEmptyOrZero(couponDataList)){
            //比较优惠券数量，与没人限领
            if(coupon.getPeopleLimitNumber() > couponDataList.size() ){
                return false;
            }
            return true;
        }

        return false;
    }

    @Override
    public CouponDataDto getGiveCouponDetail(String couponDataId) {
        logger.info("红包分享详情传参getGiveCouponDetail:{}",couponDataId);
        //解密id
        String encrypt = null;
        try {
            encrypt = AesTools.decrypt(couponDataId);
        } catch (Exception e) {
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_ERROR);
        }
        logger.info("红包分享详情解密id:{}",encrypt);

        //查couponData
        CouponData data = couponDataService.selectById(Integer.valueOf(encrypt));
        if(Objects.isNull(data)){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_NULL);
        }
        // 如果已经赠送出去，查最新的人
        String mobile = null;
        if(Objects.nonNull(data.getGive()) && data.getGive() == 1){
            CouponData newData = couponDataService.selectOne(new EntityWrapper<CouponData>().eq("coupon_key", data.getCouponKey()).eq("is_give", 0));
            User user = userService.selectOne(new EntityWrapper<User>().eq("id", newData.getUserId()));
            if(Objects.nonNull(user)){
                mobile = user.getMobile();
            }
        }
        CouponDataDto couponDataDto = new CouponDataDto();
        BeanUtils.copyProperties(data, couponDataDto);
        couponDataDto.setIsReceive(data.getGive());
        Coupon coupon = couponService.selectById(data.getCouponId());
        couponDataDto.setUserType(coupon.getUserType());
        couponDataDto.setProductType(coupon.getProductType());
        couponDataDto.setMobile(mobile);
        return couponDataDto;
    }

    @Override
    public Boolean getReceiveMoney(UserGiveMoneyDto dto) {
        /**
         * 通过分享链接进入h5页面，目前是做不到区分游客、登录用户
         * 1、判断验证码是否一致，否，异常
         * 2、判断用户是否注册，未注册，就注册，已经注册 校验码是否正确
         * 3、是否同一用户，是，异常，否领券,
         * 4、标识上一个红包已赠送
         * 5、添加记录
         *
         * 同一个用户领取  抛异常
         */
        String mobile = dto.getMobile();
        String message = dto.getMessage();
        String code = redisService.getRegisterMessageCode(mobile);
        logger.info("红包领取手机号：{}，前端验证码：{}，缓存验证码：{}",mobile, message, code);
        if( !Objects.equals(message, code)){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }
        Date nowDate = new Date();
        User user = userService.selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted", 0));
        if(Objects.isNull(user)){  // 无此用户，进行注册

            //注册
            user = new User();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setMobile(mobile);
            user.setCtime(nowDate);
            user.setUtime(nowDate);
            user.setLastLoginTime(nowDate);
            userService.insertOrUpdate(user);
        }
        //校验发券
        String couponId = dto.getCouponId();
        String encrypt = "";
        try {
            encrypt = AesTools.decrypt(couponId);
        } catch (Exception e) {
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_ERROR);
        }
        CouponData couponData = couponDataService.selectById(Integer.valueOf(encrypt));
        if(Objects.isNull(couponData)){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_NULL);
        }
        Date validTime = couponData.getValidTime();
        if(couponData.getPermanentValidity() != -1 && Objects.nonNull(validTime) && validTime.before(nowDate)){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_INVALID);
        }
        if(couponData.getUsed() == 2 ){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_USED);
        }
        Integer give = couponData.getGive();
        if(Objects.nonNull(give) && give == 1){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_NOT_GIVE);
        }
        if(Objects.equals(user.getId(),couponData.getUserId())){
            LeaseException.throwSystemException(LeaseExceEnums.SAME_GIVE_COUPON);
        }
        couponData.setGive(1);
        couponData.setUtime(nowDate);
        boolean flag = couponData.updateById();
        if(flag){
            CouponKey couponKey = selectOne(new EntityWrapper<CouponKey>().eq("coupon_key", couponData.getCouponKey()));
            couponKey.setUserId(user.getId());
            flag = couponDataService.generateCouponData(couponKey,"用户领取"+ couponData.getUserId() +"红包",user.getUsername());
            //分享领取红包记录
            if(flag){
                CouponGiveRecord couponGiveRecord = new CouponGiveRecord();
                couponGiveRecord.setCouponKey(couponData.getCouponKey());
                couponGiveRecord.setFree(couponData.getFree());
                couponGiveRecord.setUnit(couponData.getUnit());
                couponGiveRecord.setGiveUserId(couponData.getUserId());
                couponGiveRecord.setReceiverUserId(user.getId());
                couponGiveRecord.setCtime(nowDate);
                couponGiveRecord.insert();

                // 记录邀请关系
                inviterInfoService.saveInviterInfo(couponData.getUserId() ,user.getId());

                return true;
            }
        }
        return false;
    }

    @Override
    public OpenCityCouponDto getOpenCityCoupon(OpenCityActivityDto dto) {

        String cityType = dto.getCityType();
        // 活动配置校验
        OpenCityConfig cityConfig = userService.checkOpenCity(cityType);
        String city = cityConfig.getCity();
        Integer couponId = cityConfig.getCouponId();
        String message = dto.getMessage();
        String mobile = dto.getMobile();
        String code = redisService.getRegisterMessageCode(dto.getMobile());
//        String code = "1111";

        logger.info("红包领取手机号：{}，前端验证码：{}，缓存验证码：{}",mobile, message, code);
        if( !Objects.equals(message, code)){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }
        Date nowDate = new Date();
        User user = userService.selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted", 0));
        if(Objects.isNull(user)){  // 无此用户，进行注册

            //注册
            user = new User();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setMobile(mobile);
            user.setCtime(nowDate);
            user.setUtime(nowDate);
            user.setLastLoginTime(nowDate);
            userService.insertOrUpdate(user);

            ArrayList<String> list = new ArrayList<>();
            list.add(mobile);
            // 发送注册短信
            userService.sendMessageBySvr(7, list, null, null);

        }

        // 校验是否是老用户
        ArrayList<Integer> list = new ArrayList<>();
        list.add(TimePackOrderFromType.COMPANYPAY.getType());
        list.add(TimePackOrderFromType.SELFPAY.getType());
        int count = timePackageOrderService.selectCount(new EntityWrapper<TimePackageOrder>()
                .eq("user_id", user.getId())
                .eq("city", city)
                .in("form_type", list)
                .ne("open_city_type", OpenCityType.IS_OPEN_CITY.getType())
                .last("limit 1"));
        if(count > 0){
            LeaseException.throwSystemException(LeaseExceEnums.NOT_NEW_USER);
        }

        Integer userId = user.getId();
        Coupon coupon = couponService.selectById(couponId);
        if(Objects.isNull(coupon)){
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVITY_CONFIG_END);
        }
        //判断是否满足个人领取数量限制
        Integer peopleNumber = coupon.getPeopleLimitNumber();
        // 当前用户领取的数量
        Integer userCount = couponDataService.getCouponCount(couponId ,userId);
        // 判断是否满足优惠券数量限制
        if( !num.equals(peopleNumber) && userCount >= peopleNumber){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_MAX_ERROR);
        }
        //2、生成卷，插入coupon_key
        CouponKey couponKey = couponService.generateDataLong(coupon, userId);
        //3、生成卷的记录，插入coupon_date
        CouponData couponData = null;
        OpenCityCouponDto openCityCouponDto = new OpenCityCouponDto();
        if(Objects.nonNull(couponKey)){
            couponData = couponDataService.insertCouponData(couponKey, "开城活动用户领取", "system");
            if(Objects.isNull(couponData)){
                openCityCouponDto.setResult(false);
                return openCityCouponDto;
            }
            BigDecimal fee = new BigDecimal(0);
            if(couponKey.getType().equals(CouponType.IMMEDIATE.getCode())){
                BigDecimal dayFee =  DateForFeeUtil.dateFee(couponKey.getCity());
                fee = dayFee.multiply(new BigDecimal(couponKey.getNum()));
            }else{
                fee = new BigDecimal(couponKey.getFree());
            }

            //添加流水
            DateForFeeUtil.createFlow(1,1,1,1,
                    fee,new BigDecimal(0),userId,
                    CapitalFlowType.CUSTOMER_SERVICE_PROVIDES_PREFERENTIAL_VOUCHERS.getCode(),false,1);

            // 存入待推送消息记录
            UserMessage userMessage = new UserMessage();
            userMessage.setCtime(new Date());
            userMessage.setMessage("您有新的优惠卷提醒");
            userMessage.setStatus(0);
            userMessage.setType(UserMessageType.COUPON.getCode());
            userMessage.setUserId(userId);

            userMessageService.insert(userMessage);
        }

        Date validTime = couponData.getValidTime();
        if(Objects.nonNull(validTime)){
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            openCityCouponDto.setEffectiveTime(sdf.format(validTime));
        }
        openCityCouponDto.setResult(true);
        return openCityCouponDto;

    }

    /**
     * 检查优惠券活动是否有效
     * 是否在活动时间内
     * 是否状态符合预期
     *
     * @param coupon
     * @param user
     * @return
     */
    @Override
    public boolean checkActiveCoupon(Coupon coupon,User user) {
        //判断活动时间
        if(!coupon.getStatus().equals(0)){
            logger.error("检查优惠券活动是否有效|状态码={}|{}",coupon.getStatus(),user.getId());
            return false;
        }

        Date activeNowTime =new Date();
        if(coupon.getGrantStartTime().getTime()>activeNowTime.getTime()){
            logger.error("检查优惠券活动是否有效|该城市活动还未开始|{}|{}",coupon.getStatus(),user.getId());
            return false;
        }else if(coupon.getGrantEndTime().getTime()<activeNowTime.getTime()){
            logger.error("检查优惠券活动是否有效|该城市活动已结束|{}|{}",coupon.getStatus(),user.getId());
            return false;
        }
        Integer userId = user.getId();
        //判断是否满足个人领取数量限制
        Integer peopleNumber = coupon.getPeopleLimitNumber();
        // 当前用户领取的数量
        Integer userCount = couponDataService.getCouponCount(coupon.getCouponId() ,userId);
        // 判断是否满足优惠券数量限制
        if( !num.equals(peopleNumber) && userCount >= peopleNumber){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_MAX_ERROR);
        }
        return true;
    }

    /**
     * 领取优惠券
     *
     * @param coupon
     * @param user
     * @param reason
     * @return
     */
    @Override
    public boolean receiveCoupon(Coupon coupon, User user, String reason) {


        Integer userId = user.getId();
        //判断是否满足个人领取数量限制
        Integer peopleNumber = coupon.getPeopleLimitNumber();
        // 当前用户领取的数量
        Integer userCount = couponDataService.getCouponCount(coupon.getCouponId() ,userId);
        // 判断是否满足优惠券数量限制
        if( !num.equals(peopleNumber) && userCount >= peopleNumber){
            LeaseException.throwSystemException(LeaseExceEnums.COUPON_MAX_ERROR);
        }
        //2、生成卷，插入coupon_key
        CouponKey couponKey = couponService.generateDataLong(coupon, userId);
        //3、生成卷的记录，插入coupon_date
        CouponData couponData = null;
        if(Objects.nonNull(couponKey)){
            couponData = couponDataService.insertCouponData(couponKey, reason, "系统活动");
            if(Objects.isNull(couponData)){
                return false;
            }
            BigDecimal fee = new BigDecimal(0);
            if(couponKey.getType().equals(CouponType.IMMEDIATE.getCode())){
                BigDecimal dayFee =  DateForFeeUtil.dateFee(couponKey.getCity());
                fee = dayFee.multiply(new BigDecimal(couponKey.getNum()));
            }else{
                fee = new BigDecimal(couponKey.getFree());
            }

            //添加流水
            DateForFeeUtil.createFlow(1,1,1,1,
                    fee,new BigDecimal(0),userId,
                    CapitalFlowType.CUSTOMER_SERVICE_PROVIDES_PREFERENTIAL_VOUCHERS.getCode(),false,1);

            // 存入待推送消息记录
            UserMessage userMessage = new UserMessage();
            userMessage.setCtime(new Date());
            userMessage.setMessage("您有新的优惠卷提醒");
            userMessage.setStatus(0);
            userMessage.setType(UserMessageType.COUPON.getCode());
            userMessage.setUserId(userId);

            userMessageService.insert(userMessage);

            return true;
        }
        return false;
    }

}
