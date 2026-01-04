package com.gizwits.lease.coupon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.coupon.dao.InviterInfoDao;
import com.gizwits.lease.coupon.dto.InviterDetail;
import com.gizwits.lease.coupon.dto.InviterInfoData;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.enums.CouponGrantConditionType;
import com.gizwits.lease.enums.InvalidType;
import com.gizwits.lease.enums.ReturnCouponType;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.sharebenefit.service.ShareBenefitInviterService;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.station.service.StationmasterActivityService;
import com.gizwits.lease.station.service.impl.StationUserServiceImpl;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.TimeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-04-03
 */
@Service
public class InviterInfoServiceImpl extends ServiceImpl<InviterInfoDao, InviterInfo> implements InviterInfoService {

    @Autowired
    private UserService userService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private InviterInfoService inviterInfoService;

    @Autowired
    private StationUserService stationUserService;

    @Autowired
    private InviterInfoDao inviterInfoDao;

    @Autowired
    private StationmasterActivityService stationmasterActivityService;

    @Autowired
    private CouponService couponService;

    @Autowired
    private StationmasterActivityService activityService;

    @Autowired
    private ShareBenefitInviterService shareBenefitInviterService;


    @Override
    public boolean saveInviterInfo(Integer oldUserId) {
        //两种情况 可能是老带新，也可能是站长纳新
        //邀请人信息
        User user = userService.getUserByUserId(oldUserId);
        //新用户信息
        User currentUser = userService.getCurrentUser();
        Integer inviteeId = currentUser.getId();

        StationUser stationUser = null;
        if(Objects.nonNull(user)){ //老带新
            if(Objects.isNull(user)){
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            //邀请人没有月卡，不绑定关系
            List<TimePackageOrder> oldTPO = timePackageOrderService.getTimePackageOrderAll(oldUserId);
            if(ParamUtil.isNullOrEmptyOrZero(oldTPO)){
                return false;
            }
        } else { //查询站长信息
            stationUser = stationUserService.getUserById(oldUserId);

            //插入新的邀请关系  2020-03-17
            List<TimePackageOrder> timePackageOrderList = timePackageOrderService.getTimePackageOrderAll(inviteeId);
            if(ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)){
                shareBenefitInviterService.insertShareBenefitInviter(stationUser, inviteeId);
            }
        }

        //邀请人存在且不是同一个人
        if((Objects.nonNull(user) || Objects.nonNull(stationUser))&& !oldUserId.equals(inviteeId)){
            //判断是否是新用户（没有月卡（优惠券除外））
            List<TimePackageOrder> timePackageOrderList = timePackageOrderService.getTimePackageOrderAll(inviteeId);
            if(ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)){
                //查询是否有绑定记录，没有则新增，有则修改
                InviterInfo inviterInfo = getInfo(inviteeId);
                Date nowDate = new Date();

                //如果站长信息不为null，查询站长活动？（不包括已结束的活动）
                StationmasterActivity activity = null;
                if(Objects.nonNull(stationUser)){
                    activity = stationmasterActivityService.getActivityBy(stationUser.getCity(), nowDate);
                }

                if(Objects.nonNull(inviterInfo)){
                    Integer inviterId = inviterInfo.getInviterId();
                    //邀请人不是同一个人,或者状态为已失效（因为走到这一步的话，状态只有未返券和已失效）
                    if( !inviterId.equals(oldUserId) || ReturnCouponType.INVALID.getCode().equals(inviterInfo.getIsCoupon())){
                        //被别人二次邀请后，上一条信息标识为已失效
                        if( !ReturnCouponType.INVALID.getCode().equals(inviterInfo.getIsCoupon())){
                            inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                            inviterInfo.setUtime(nowDate);
                            inviterInfo.setInvalidType(InvalidType.INVALID.getCode());
                            updateById(inviterInfo);

                            //删除邀请关系  2020-03-20
                            shareBenefitInviterService.deleteShareBenefitInviter(inviterInfo.getInviteeId());
                        }

                        //查询新的邀请用户是否曾经邀请过，邀请过的话，标记 status 失效
                        InviterInfo oldInviterInfo = getInviterInfoByUser(oldUserId, inviteeId);
                        if(Objects.nonNull(oldInviterInfo)){
                            oldInviterInfo.setStatus(DeleteStatus.DELETED.getCode());
                            oldInviterInfo.setUtime(nowDate);
                            updateById(oldInviterInfo);
                        }

                        inviterInfo = new InviterInfo();
                        inviterInfo.setInviterId(oldUserId);
                        inviterInfo.setInviteeId(inviteeId);
                        inviterInfo.setInvitationTime(nowDate);
                        inviterInfo.setIsCoupon(ReturnCouponType.NO_REWIND.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setStatus(DeleteStatus.NOT_DELETED.getCode());
                        //如果是站长拉新，则set活动id,无活动，标识失效
                        updateInviterInfo(stationUser,inviterInfo,activity);
                        //默认第1次返利
                        inviterInfo.setRebateNumber(1);

                        // 关联活动id（分站长拉新、老带新）
                        setActivityId(inviterInfo);
                        inviterInfo.setExtractStatus(0);
                        return insert(inviterInfo);
                    } else { //邀请人是同一个人，不处理
                    }
                } else {
                    inviterInfo = new InviterInfo();
                    inviterInfo.setInviterId(oldUserId);
                    inviterInfo.setInviteeId(inviteeId);
                    inviterInfo.setInvitationTime(nowDate);
                    inviterInfo.setIsCoupon(ReturnCouponType.NO_REWIND.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setStatus(DeleteStatus.NOT_DELETED.getCode());
                    //如果是站长拉新，则set活动id,无活动，标识失效
                    updateInviterInfo(stationUser,inviterInfo,activity);
                    //默认第1次返利
                    inviterInfo.setRebateNumber(1);
                    inviterInfo.setExtractStatus(0);
                    // 关联活动id（分站长拉新、老带新）
                    setActivityId(inviterInfo);
                    return insert(inviterInfo);
                }
            }
        }
        return false;
    }

    /**
     * set 活动id  （站长、老带新）
     * @param inviterInfo
     */
    @Override
    public void setActivityId(InviterInfo inviterInfo){
        Integer inviterId = inviterInfo.getInviterId();
        Date invitationTime = inviterInfo.getInvitationTime();

        User user = userService.getUserByUserId(inviterId);
        if(Objects.nonNull(user)){ // 老带新
            TimePackageOrder order = timePackageOrderService.getNewTimePackageOrder(inviterId);
            List<Coupon> couponList = couponService.getCouponByTypeAndTime(CouponGrantConditionType.OLD_BELT_NEW.getCode(), invitationTime, order.getProvince(),order.getCity());
            if( !ParamUtil.isNullOrEmptyOrZero(couponList)){
                inviterInfo.setCouponId(couponList.get(0).getCouponId());
            }
        } else { // 站长拉新
            StationUser stationUser = stationUserService.getUserById(inviterId);
            StationmasterActivity activity = activityService.getActivityByCityAndTimeAndRebateStatus(stationUser.getCity(), invitationTime);
            if(Objects.nonNull(activity)){  //
                inviterInfo.setActivityId(activity.getId());
            }
        }

    }

    private void updateInviterInfo(StationUser stationUser,InviterInfo inviterInfo,StationmasterActivity activity){
        if(Objects.nonNull(stationUser)){
            if(Objects.nonNull(activity)){
                inviterInfo.setActivityId(activity.getId());
            } else {
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setInvalidType(InvalidType.NO_ACTIVICTY.getCode());
            }
        }
    }

    private InviterInfo getInfo(Integer inviteeId) {
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.eq("invitee_id",inviteeId);
        wrapper.eq("status",DeleteStatus.NOT_DELETED.getCode());
        wrapper.orderBy("invitationTime",false);
        return selectOne(wrapper);
    }

    /**
     * 根据邀请人、被邀请人查询记录
     * @param inviterId
     * @param inviteeId
     * @return
     */
    private InviterInfo getInviterInfoByUser(Integer inviterId,Integer inviteeId){
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.eq("invitee_id",inviteeId);
        wrapper.eq("inviter_id",inviterId);
        wrapper.eq("status",DeleteStatus.NOT_DELETED.getCode());
        return selectOne(wrapper);
    }

    @Override
    public InviterInfo getInviterInfo(Integer inviteeId) {
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.eq("invitee_id",inviteeId);
        wrapper.eq("is_coupon",ReturnCouponType.NO_REWIND.getCode());
        return selectOne(wrapper);
    }

    @Override
    public List<InviterInfo> getInviterInfoList(Integer integerId) {
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.eq("inviter_id",integerId);
        wrapper.eq("is_coupon",ReturnCouponType.NO_REWIND.getCode());
        List<InviterInfo> inviterInfos = selectList(wrapper);
        return inviterInfos;
    }

    @Override
    public InviterInfoData getOldUser() {
        InviterInfoData inviterInfoData = new InviterInfoData();
        User currentUser = userService.getCurrentUser();
        Integer inviteeId = currentUser.getId();
        //查询用户月卡，有月卡返回 null
        List<TimePackageOrder> timePackageOrderList = timePackageOrderService.getTimePackageOrderAll(inviteeId);
        if( !ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)){
            inviterInfoData.setType(1);
            return inviterInfoData;
        }
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.eq("invitee_id", inviteeId);
        wrapper.eq("is_coupon", ReturnCouponType.NO_REWIND.getCode());
        InviterInfo inviterInfo = selectOne(wrapper);
        Date date = new Date();
        if (Objects.nonNull(inviterInfo)){

            //判断是否是 广州定制站长活动，是 邀请后活动时间内购买月卡均可返利
            if(inviterInfo.getInviterId() > 100000000){  //站长id 100000000 起始
                StationmasterActivity activity = stationmasterActivityService.getActivityById(inviterInfo.getActivityId());
                InviterInfoData guangZhouDate = guangZhouStationmasterCustomized(inviterInfo, activity);
                if(Objects.nonNull(guangZhouDate)){
                    return guangZhouDate;
                }
            } else {
                InviterInfoData guangZhouDate = oldBeltNewCustomized(inviterInfo);
                if(Objects.nonNull(guangZhouDate)){
                    return guangZhouDate;
                }
            }

            int inviterDayFlag = 3; //用户绑定的有效天数
//            int stationInviterDayFlag = 10; //站长拉新，10天
            Date payTime = inviterInfo.getPayTime();
            int dayDiff = 0;
            if(Objects.nonNull(payTime)){
                dayDiff = TimeUtils.dayDiff2(inviterInfo.getInvitationTime(),payTime);
            } else {
                dayDiff = TimeUtils.dayDiff2(inviterInfo.getInvitationTime(),date);
            }
            //区分站长拉新、老带新
            Integer inviterId = inviterInfo.getInviterId();

            StationUser sUser = null;
            User inviterUser = userService.getUserByUserId(inviterId);

            //兼容站长纳新
            if(Objects.isNull(inviterUser)) {
                sUser = stationUserService.getUserById(inviterId);

                //站长拉新，10天
                inviterDayFlag = StationUserServiceImpl.INVITER_DAY_FLAG;

            }


            if (dayDiff > inviterDayFlag) {
                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                inviterInfo.setUtime(date);
                inviterInfo.updateById();
            } else {
                //兼容站长纳新
                if(Objects.isNull(inviterUser)){
                    inviterInfoData.setName(sUser.getName());
                } else {
                    inviterInfoData.setName(inviterUser.getNickname());
                }

            }
        }
        inviterInfoData.setType(2);
        return inviterInfoData;
    }

    //站长拉新广州定制
    private InviterInfoData guangZhouStationmasterCustomized(InviterInfo inviterInfo, StationmasterActivity activity){
        if(Objects.nonNull(activity)){
            Integer customized = activity.getCustomized();
            if(customized == 1){ //广州定制的标识
                boolean flag = inviterInfo.getInvitationTime().before(activity.getEndTime());
                InviterInfoData inviterInfoData = new InviterInfoData();
                if(flag){
                    Integer inviterId = inviterInfo.getInviterId();
                    StationUser sUser = null;
                    sUser = stationUserService.getUserById(inviterId);
                    inviterInfoData.setType(2);
                    inviterInfoData.setName(sUser.getName());
                } else {
                    inviterInfoData.setType(2);
                }
                return inviterInfoData;
            }
        }
        return null;
    }

    // 广州老带新定制
    private InviterInfoData oldBeltNewCustomized(InviterInfo inviterInfo){
        Integer inviterId = inviterInfo.getInviterId();
        Date invitationTime = inviterInfo.getInvitationTime();
        TimePackageOrder order = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().
                eq("status", OrderStatus.PAYED.getCode()).
                eq("active_status", TimePackageOrderActiveStatus.ACTIVATION.getCode()).
                eq("user_id", inviterId).
                last("limit 1"));
        //查询活动 判断是否是广州站长拉新活动，如果是，取活动配置 邀请有效时间，返利有效时间
        if(Objects.nonNull(order)){
            Date nowDate = new Date();
            List<Coupon> couponList = couponService.getCouponByTypeAndTime(CouponGrantConditionType.OLD_BELT_NEW.getCode(), invitationTime, order.getProvince(), order.getCity());
            if(Objects.nonNull(couponList) && couponList.size() > 0){
                for(Coupon coupon : couponList){
                    Integer customized = coupon.getCustomized();
                    if(Objects.nonNull(customized) && customized == 1){  // 广州定制
                        User user = userService.getUserByUserId(inviterId);
                        Integer invitationValidDay = coupon.getInvitationValidDay();  //邀请有效时间
                        InviterInfoData inviterInfoData = new InviterInfoData();
                        if(invitationValidDay == 0){   // 活动时间内购买月卡有效
                            boolean flag = inviterInfo.getInvitationTime().before(coupon.getGrantEndTime());
                            inviterInfoData.setType(2);
                            inviterInfoData.setName(user.getNickname());
                            return inviterInfoData;
                        } else {  // 邀请后 invitationValidDay 天有效
                            int dayDiff = TimeUtils.dayDiff2(invitationTime, nowDate);
                            if(dayDiff > invitationValidDay){
                                inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                                inviterInfo.setInvalidType(InvalidType.REWIND.getCode());
                                inviterInfo.setUtime(nowDate);
                                inviterInfo.updateById();
                            } else {
                                inviterInfoData.setName(user.getNickname());
                            }
                            inviterInfoData.setType(2);
                            return inviterInfoData;
                        }
                    }
                }
            }
        }
        return null;
    }


    @Override
    public HashMap<String, Objects> getCountUser() {
        HashMap map = new HashMap<String, Objects>();

        User currentUser = userService.getCurrentUser();
        Integer inviterId = currentUser.getId();
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.eq("inviter_id",inviterId);
        wrapper.eq("is_coupon",1);
        int i = selectCount(wrapper);
        map.put("countUser", i);

        EntityWrapper<InviterInfo> wrapperCount = new EntityWrapper<>();
        wrapperCount.eq("inviter_id",inviterId);
        int j = selectCount(wrapperCount);
        map.put("count", j);

        InviterInfo inviterInfo = inviterInfoService.getInviterInfo(inviterId);
        String nickname = null;
        if(Objects.nonNull(inviterInfo)){
            Integer id = inviterInfo.getInviterId();
            User userByUserId = userService.getUserByUserId(id);
            //兼容站长纳新
            if(Objects.nonNull(userByUserId)){
                nickname = userByUserId.getNickname();
            } else {
                StationUser sUser = stationUserService.getUserById(id);
                nickname = sUser.getName();
            }
        }
        map.put("inviter", nickname);
        return map;
    }

    @Override
    public Page<InviterDetail> getInviterDetails(Pageable<Integer> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();

        User currentUser = userService.getCurrentUser();
        Integer userId = currentUser.getId();
        int type = pageable.getQuery();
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
            ArrayList<Integer> list = new ArrayList<>();
            list.add(ReturnCouponType.NO_REWIND.getCode());
            list.add(ReturnCouponType.WAIT_COUPON.getCode());
            wrapper.eq("inviter_id",userId)
                    .in("is_coupon", list)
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
        page = selectPage(page, wrapper);

        List<InviterInfo> records = page.getRecords();
        ArrayList<InviterDetail> list = new ArrayList<>();
        if( !ParamUtil.isNullOrEmptyOrZero(records)){
            for (InviterInfo inviterInfo : records){
                InviterDetail inviterDetail = new InviterDetail();
                BeanUtils.copyProperties(inviterInfo, inviterDetail);
                //查询被邀请人用户信息
                User inviteeUser = userService.getUserByUserId(inviterInfo.getInviteeId());
                if(Objects.nonNull(inviteeUser)){
                    inviterDetail.setName(inviteeUser.getNickname());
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
    public List<JSONObject> getInviterDetailsCount() {
        List<JSONObject> list = new ArrayList<JSONObject>();

        User currentUser = userService.getCurrentUser();
        Integer userId = currentUser.getId();

        // 1 已邀请 2 已缴费 3 已返券 4 已失效
        EntityWrapper<InviterInfo> wrapper1 = new EntityWrapper<>();
        wrapper1.eq("status",0)
                .eq("inviter_id",userId)
                .eq("is_coupon",ReturnCouponType.NO_REWIND.getCode())
                .isNull("order_no")
                .isNull("pay_time");
        int count1 = selectCount(wrapper1);
        JSONObject jSONObject1 = new JSONObject();
        jSONObject1.put("name", "已邀请");
        jSONObject1.put("iconText", "邀");
        jSONObject1.put("type", 1);
        jSONObject1.put("counts", count1);
        list.add(jSONObject1);

        EntityWrapper<InviterInfo> wrapper2 = new EntityWrapper<>();
        ArrayList<Integer> arrylist = new ArrayList<>();
        arrylist.add(ReturnCouponType.NO_REWIND.getCode());
        arrylist.add(ReturnCouponType.WAIT_COUPON.getCode());
        wrapper2.eq("status",0)
                .eq("inviter_id",userId)
                .in("is_coupon", arrylist)
                .isNotNull("order_no")
                .isNotNull("pay_time");
        int count2 = selectCount(wrapper2);
        JSONObject jSONObject2 = new JSONObject();
        jSONObject2.put("name", "已缴费");
        jSONObject2.put("iconText", "缴");
        jSONObject2.put("type", 2);
        jSONObject2.put("counts", count2);
        list.add(jSONObject2);

        EntityWrapper<InviterInfo> wrapper3 = new EntityWrapper<>();
        wrapper3.eq("status",0)
                .eq("inviter_id",userId)
                .eq("is_coupon",ReturnCouponType.REWIND.getCode());
        int count3 = selectCount(wrapper3);
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("name", "已返券");
        jSONObject3.put("iconText", "返");
        jSONObject3.put("type", 3);
        jSONObject3.put("counts", count3);
        list.add(jSONObject3);

        EntityWrapper<InviterInfo> wrapper4 = new EntityWrapper<>();
        wrapper4.eq("status",0)
                .eq("inviter_id",userId)
                .eq("is_coupon",ReturnCouponType.INVALID.getCode());
        int count4 = selectCount(wrapper4);
        JSONObject jSONObject4 = new JSONObject();
        jSONObject4.put("name", "已失效");
        jSONObject4.put("iconText", "失");
        jSONObject4.put("type", 4);
        jSONObject4.put("counts", count4);
        list.add(jSONObject4);

        return list;
    }

    @Override
    public BigDecimal getRebateMoney(Integer activityId, Integer stationUserId) {
        return inviterInfoDao.getActityRebateMoney(activityId,stationUserId);
    }

    @Override
    public List<InviterInfo> getInviterInfoByInviterIdAndActivityId(Integer inviterId, Integer activityId) {
        EntityWrapper<InviterInfo> wrapper = new EntityWrapper<>();
        wrapper.eq("inviter_id",inviterId);
        wrapper.eq("activity_id",activityId);
        wrapper.eq("is_coupon",ReturnCouponType.NO_REWIND.getCode());
        List<InviterInfo> inviterInfos = selectList(wrapper);
        return inviterInfos;
    }

    @Override
    public List<InviterInfo> getInviterInfoORderByInvitationTime(Integer inviterId, Integer activityId) {
        List<InviterInfo> list = inviterInfoDao.getInviterInfoORderByInvitationTime(activityId, inviterId);
        return list;
    }

    @Override
    public void setInvalidInfo(Integer inviterId, Integer couponId) {
        inviterInfoDao.setInvalidInfo(inviterId,couponId);
    }

    @Override
    public BigDecimal getInviterRebateMoney(Integer activityId, Integer stationUserId, Integer rebateNumber) {
        BigDecimal inviterRebateMoney = inviterInfoDao.getInviterRebateMoney(activityId, stationUserId, rebateNumber);
        return inviterRebateMoney;
    }

    @Override
    public void updateEtractStatus(Integer activityId, Integer stationUserId, Integer rebateNumber, Integer extractId) {
        inviterInfoDao.updateEtractStatusAndExtractId(activityId, stationUserId, rebateNumber, extractId);
    }

    @Override
    public boolean saveInviterInfo(Integer oldUserId, Integer newUserId) {
        //两种情况 可能是老带新，也可能是站长纳新
        //邀请人信息
        User user = userService.getUserByUserId(oldUserId);
        //新用户信息
        User newUser = userService.getUserByUserId(newUserId);
        Integer inviteeId = newUser.getId();

        StationUser stationUser = null;
        if(Objects.nonNull(user)){ //老带新
            /*if(Objects.isNull(user)){
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }*/
            //邀请人没有月卡，不绑定关系
            List<TimePackageOrder> oldTPO = timePackageOrderService.getTimePackageOrderAll(oldUserId);
            if(ParamUtil.isNullOrEmptyOrZero(oldTPO)){
                return false;
            }
        } else { //查询站长信息
            stationUser = stationUserService.getUserById(oldUserId);

            //插入新的邀请关系  2020-03-17
            List<TimePackageOrder> timePackageOrderList = timePackageOrderService.getTimePackageOrderAll(inviteeId);
            if(ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)){
                shareBenefitInviterService.insertShareBenefitInviter(stationUser, inviteeId);
            }
        }

        //邀请人存在且不是同一个人
        if((Objects.nonNull(user) || Objects.nonNull(stationUser))&& !oldUserId.equals(inviteeId)){
            //判断是否是新用户（没有月卡（优惠券除外））
            List<TimePackageOrder> timePackageOrderList = timePackageOrderService.getTimePackageOrderAll(inviteeId);
            if(ParamUtil.isNullOrEmptyOrZero(timePackageOrderList)){
                //查询是否有绑定记录，没有则新增，有则修改
                InviterInfo inviterInfo = getInfo(inviteeId);
                Date nowDate = new Date();

                //如果站长信息不为null，查询站长活动？（不包括已结束的活动）
                StationmasterActivity activity = null;
                if(Objects.nonNull(stationUser)){
                    activity = stationmasterActivityService.getActivityBy(stationUser.getCity(), nowDate);
                }

                if(Objects.nonNull(inviterInfo)){
                    Integer inviterId = inviterInfo.getInviterId();
                    //邀请人不是同一个人,或者状态为已失效（因为走到这一步的话，状态只有未返券和已失效）
                    if( !inviterId.equals(oldUserId) || ReturnCouponType.INVALID.getCode().equals(inviterInfo.getIsCoupon())){
                        //被别人二次邀请后，上一条信息标识为已失效
                        if( !ReturnCouponType.INVALID.getCode().equals(inviterInfo.getIsCoupon())){
                            inviterInfo.setIsCoupon(ReturnCouponType.INVALID.getCode());
                            inviterInfo.setUtime(nowDate);
                            inviterInfo.setInvalidType(InvalidType.INVALID.getCode());
                            updateById(inviterInfo);

                            //删除邀请关系  2020-03-20
                            shareBenefitInviterService.deleteShareBenefitInviter(inviterInfo.getInviteeId());
                        }

                        //查询新的邀请用户是否曾经邀请过，邀请过的话，标记 status 失效
                        InviterInfo oldInviterInfo = getInviterInfoByUser(oldUserId, inviteeId);
                        if(Objects.nonNull(oldInviterInfo)){
                            oldInviterInfo.setStatus(DeleteStatus.DELETED.getCode());
                            oldInviterInfo.setUtime(nowDate);
                            updateById(oldInviterInfo);
                        }

                        inviterInfo = new InviterInfo();
                        inviterInfo.setInviterId(oldUserId);
                        inviterInfo.setInviteeId(inviteeId);
                        inviterInfo.setInvitationTime(nowDate);
                        inviterInfo.setIsCoupon(ReturnCouponType.NO_REWIND.getCode());
                        inviterInfo.setUtime(nowDate);
                        inviterInfo.setStatus(DeleteStatus.NOT_DELETED.getCode());
                        //如果是站长拉新，则set活动id,无活动，标识失效
                        updateInviterInfo(stationUser,inviterInfo,activity);
                        //默认第1次返利
                        inviterInfo.setRebateNumber(1);

                        // 关联活动id（分站长拉新、老带新）
                        setActivityId(inviterInfo);
                        inviterInfo.setExtractStatus(0);
                        return insert(inviterInfo);
                    } else { //邀请人是同一个人，不处理
                    }
                } else {
                    inviterInfo = new InviterInfo();
                    inviterInfo.setInviterId(oldUserId);
                    inviterInfo.setInviteeId(inviteeId);
                    inviterInfo.setInvitationTime(nowDate);
                    inviterInfo.setIsCoupon(ReturnCouponType.NO_REWIND.getCode());
                    inviterInfo.setUtime(nowDate);
                    inviterInfo.setStatus(DeleteStatus.NOT_DELETED.getCode());
                    //如果是站长拉新，则set活动id,无活动，标识失效
                    updateInviterInfo(stationUser,inviterInfo,activity);
                    //默认第1次返利
                    inviterInfo.setRebateNumber(1);
                    inviterInfo.setExtractStatus(0);
                    // 关联活动id（分站长拉新、老带新）
                    setActivityId(inviterInfo);
                    return insert(inviterInfo);
                }
            }
        }
        return false;
    }
}
