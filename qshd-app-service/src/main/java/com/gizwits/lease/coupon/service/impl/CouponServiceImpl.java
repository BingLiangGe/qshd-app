package com.gizwits.lease.coupon.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.company.dao.CompanyUserDao;
import com.gizwits.lease.company.entity.Company;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyService;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.coupon.dao.CouponDao;
import com.gizwits.lease.coupon.dto.*;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.CouponKeyService;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.enums.CouponDataUsed;
import com.gizwits.lease.enums.CouponGrantConditionType;
import com.gizwits.lease.enums.CouponStatusType;
import com.gizwits.lease.enums.CouponType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.RedeemCodeUtils;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import org.apache.xmlbeans.impl.tool.Extension;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * 优惠券模板业务类实现
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponDao,Coupon> implements CouponService {


    private static final Integer PERMANENT_VALIDITY = -1;  // 表示 coupon 永久有效


    @Autowired
    private CouponDao couponDao;

    @Autowired
    private CouponKeyService couponKeyService;

    @Autowired
    private ChinaAreaService chinaAreaService;

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private FeeStandardService feeStandardService;
    @Autowired
    private CompanyUserDao companyUserDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private CompanyService companyService;

    @Override
    public void generateData(CouponDto couponDto) {
        Integer userId = couponDto.getUserId();
        Integer couponId = couponDto.getCouponId();
        Coupon coupon = couponDao.selectById(couponId);

        //生成优惠券Key
        String code2 = RedeemCodeUtils.createBigStrOrNumberRadom(10);
        CouponKey couponKey = new CouponKey();
        couponKey.setCouponKey(code2);
        couponKey.setCity(coupon.getCity());
        couponKey.setCouponId(coupon.getCouponId());
//        couponKey.setNum(coupon.getNum());
        couponKey.setFree(coupon.getNum());
        couponKey.setName(coupon.getName());
        couponKey.setProvince(coupon.getProvince());
        couponKey.setType(coupon.getType());
        couponKey.setUnit(coupon.getUnit());
        couponKey.setUtime(new Date());

        //当前时间往后推60天
        Date nowDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(nowDate); //需要将date数据转移到Calender对象中操作
        calendar.add(calendar.DATE, 60);//把日期往后增加n天.正数往后推,负数往前移动
        nowDate=calendar.getTime();   //这个时间就是日期往后推一天的结果

        couponKey.setValidTime(nowDate);
        couponKey.setCtime(new Date());
        couponKey.setUserId(userId);
        couponKey.setIsDelete(false);
        couponKey.setStatus(0);
        couponKeyService.insert(couponKey);

    }

    /**
     * 电池找回，财务审批退回审批天数优惠券
     * @param cardRemandDto
     */
    @Override
    public CouponKey  generateRemandCard(CouponCardRemandDto cardRemandDto){
        Integer userId = cardRemandDto.getUserId();
        Integer couponId = cardRemandDto.getCouponId();
        Coupon coupon = couponDao.selectById(couponId);

        //生成优惠券Key
        String code2 = RedeemCodeUtils.createBigStrOrNumberRadom(10);
        CouponKey couponKey = new CouponKey();
        couponKey.setCouponKey(code2);
        couponKey.setCity(cardRemandDto.getCity());
        couponKey.setCouponId(coupon.getCouponId());
        couponKey.setNum(cardRemandDto.getNum());
        couponKey.setFree(0d);
        couponKey.setName(coupon.getName());
        couponKey.setProvince(cardRemandDto.getProvince());
        couponKey.setType(coupon.getType());
        couponKey.setUnit(coupon.getUnit());
        couponKey.setUtime(new Date());

        //当前时间往后推31天
        Date nowDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(nowDate); //需要将date数据转移到Calender对象中操作
        calendar.add(calendar.DATE, 31);//把日期往后增加n天.正数往后推,负数往前移动
        nowDate=calendar.getTime();   //这个时间就是日期往后推一天的结果

        couponKey.setValidTime(nowDate);
        couponKey.setCtime(new Date());
        couponKey.setUserId(userId);
        couponKey.setIsDelete(false);
        couponKey.setStatus(0);
        couponKeyService.insert(couponKey);
        return couponKey;
    }
    @Override
    public CouponKey generateDataLong(Coupon coupon,Integer userId) {
        //生成优惠券Key
        String code2 = RedeemCodeUtils.createBigStrOrNumberRadom(12);
        CouponKey couponKey = new CouponKey();
        couponKey.setCouponKey(code2);
        couponKey.setCity(coupon.getCity());
        couponKey.setCouponId(coupon.getCouponId());
        couponKey.setFree(coupon.getNum());
        couponKey.setName(coupon.getName());
        couponKey.setProvince(coupon.getProvince());
        couponKey.setType(coupon.getType());
        couponKey.setUnit(coupon.getUnit());
        couponKey.setIsrefund(coupon.getIsrefund());
        Date nowDate = new Date();
        couponKey.setUtime(nowDate);

        //判断 有效期 是固定的开始时间-结束时间 有效天 或者 永久有效
        if(Objects.nonNull(coupon.getEndTime())){
            couponKey.setValidTime(coupon.getEndTime());
        } else if(PERMANENT_VALIDITY.equals(coupon.getValidDay())) {
            couponKey.setPermanentValidity(PERMANENT_VALIDITY);
        } else {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(nowDate);
            calendar.add(Calendar.DATE, coupon.getValidDay());
            nowDate=calendar.getTime();
            couponKey.setValidTime(nowDate);
        }
        couponKey.setCtime(new Date());
        couponKey.setUserId(userId);
        couponKey.setIsDelete(false);
        double num = coupon.getNum();

        couponKey.setNum((int)num);
        couponKey.setStatus(CouponDataUsed.NORMAL.getUsed());
        couponKey.setFreeFlag(coupon.getFreeFlag());
        boolean flag = couponKeyService.insert(couponKey);
        if(flag){
            return couponKey;
        }

        return null;

    }


    @Override
    public boolean addCoupon(ModifyCouponDto dto) {
        //异常判断
        //发放结束时间大于开始时间
        if(Objects.nonNull(dto.getEndTime()) && dto.getGrantStartTime().after(dto.getGrantEndTime()) ){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"优惠券发放结束时间不能小于发放开始时间！");
        }
        //有效期结束时间 大于开始时间
        // 有效期开始时间大于发放开始时间
        if(Objects.nonNull(dto.getEndTime())){
            if(dto.getEndTime().before(dto.getGrantStartTime())){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"优惠卷有效期结束时间不能小于发放开始时间！");
            }
        }

        // 同一地区，相同时间，只能创建一个活动


        //用户领取券创建数量校验
        checkCoupon(dto);
        Coupon coupon = new Coupon();
        coupon.setType(dto.getType());
        String city = dto.getCity();
        coupon.setCity(city);
        boolean isRefund = true;
        if (Objects.nonNull(dto.getIsrefund())) {
            isRefund = dto.getIsrefund();
        }
        coupon.setIsrefund(isRefund);
        //查询省
        if(Objects.nonNull(city) && city != ""){
            ChinaArea chinaArea = chinaAreaService.getAreaByName(dto.getCity());
            if(Objects.isNull(chinaArea)){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"地区不存在！");
            }
            coupon.setProvince(chinaArea.getParentName());
        }
        Date nowDate = new Date();
        String sharHash = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR,dto.getName()+nowDate.getTime());
        if(sharHash.length()>100){
            sharHash = sharHash.substring(0,100);
        }

        coupon.setShareHash(sharHash);
        coupon.setCtime(nowDate);
        coupon.setStartTime(dto.getStartTime());
        coupon.setEndTime(dto.getEndTime());
        coupon.setStatus(CouponStatusType.AUDIT.getCode());
        coupon.setUtime(nowDate);
        if(CouponType.ACTIVITY.getCode().equals(dto.getType())){
            coupon.setUnit("元");
        } else if(CouponType.IMMEDIATE.getCode().equals(dto.getType())){
            coupon.setUnit("天");
        }
        coupon.setNum(dto.getNum());
        coupon.setName(dto.getName());
        coupon.setCouponNumber(dto.getCouponNumber());
        coupon.setGrantStartTime(dto.getGrantStartTime());
        coupon.setGrantEndTime(dto.getGrantEndTime());
        coupon.setRemarks(dto.getRemarks());
        coupon.setPeopleLimitNumber(dto.getPeopleLimitNumber());
        coupon.setValidDay(dto.getValidDay());
        coupon.setGrantCondition(dto.getGrantCondition());
        coupon.setFreeFlag(dto.getFreeFlag());
        coupon.setCustomized(dto.getCustomized());
        coupon.setInvitationRebateDay(dto.getInvitationRebateDay());
        coupon.setInvitationValidDay(dto.getInvitationValidDay());
        coupon.setUserType(dto.getUserType());
        coupon.setGiveType(dto.getGiveType());
        coupon.setProductType(dto.getProductType());
        // TODO 折算单价、单日成本、总成本
        double couponNum = coupon.getNum();   // 每张金额/天数
        Integer couponNumber = coupon.getCouponNumber();
        double totalCost = 0d;
        //判断优惠券是天数卷还是现金卷
        if(CouponType.ACTIVITY.getCode().equals(coupon.getType())){  //满减现金卷
            //折算单价
            coupon.setUnitPrice(couponNum);
            //总成本
            if(Objects.nonNull(couponNumber)){
                totalCost = couponNum * couponNumber;
                coupon.setTotalCost(totalCost);
            }

        } else if (CouponType.IMMEDIATE.getCode().equals(coupon.getType())){ //天数卷
            double price = 0d; //折算单价
            //如果地区不限制，则取深圳的基础单价

            if(Objects.isNull(coupon.getCity()) || city == ""){ //地区为空，表示不限制
                //不限地区，取深圳的单价
                FeeStandard feeStandard = feeStandardService.getFeeStandard("深圳市");
                price = feeStandard.getPrice().doubleValue();
            } else {
                //天数卷，取基础单价
                FeeStandard feeStandard = feeStandardService.getFeeStandard(coupon.getCity());

                if(Objects.nonNull(feeStandard)){
                    price = feeStandard.getPrice().doubleValue();
                }
            }
            coupon.setUnitPrice(price);
            //总成本
            if(Objects.nonNull(couponNumber)){
                totalCost = price * couponNumber;
                coupon.setTotalCost(totalCost);
            }
        }
        //活动天数  开始--结束时间
        int activityDays = TimeUtils.dayDiff2(coupon.getGrantStartTime(), coupon.getGrantEndTime());
        //每日成本
        double oneDayCost = totalCost / activityDays;
        coupon.setOneDayCost(oneDayCost);
        return insert(coupon);
    }

    @Override
    public List<Coupon> getCouponByTypeAndTime(Integer grantCondition, Date date,String province, String city) {

        Date nowDate = new Date();
        List<Integer> list = new ArrayList<>();
        list.add(CouponStatusType.CONDUCT.getCode());
        list.add(CouponStatusType.RELEASE.getCode());
        list.add(CouponStatusType.END.getCode());
        //在时间内的模板
        EntityWrapper<Coupon> wrapper = new EntityWrapper<>();
        wrapper.eq("grant_condition",grantCondition);
        wrapper.le("grant_start_time",nowDate);
        wrapper.ge("grant_end_time",date);
        wrapper.in("status",list);
        wrapper.eq("province",province).eq("city",city);
        wrapper.or();
        wrapper.eq("grant_condition",grantCondition);
        wrapper.le("grant_start_time",nowDate);
        wrapper.ge("grant_end_time",date);
        wrapper.in("status",list);
        wrapper.isNull("province").isNull("city");
        wrapper.orderBy("ctime",true);
        List<Coupon> couponList = selectList(wrapper);
        return couponList;
    }

    @Override
    public Coupon getCustomizedCouponByTypeAndTime(Integer grantCondition, Date date, String province, String city) {
        Coupon coupon = couponDao.getCouponByCityAndDate(grantCondition, date, province, city);
        return coupon;
    }

    @Override
    public Page<CouponModelDto> getPage(Pageable<CouponQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();

        Page<Coupon> page = getCouponPage(pageable,1);
        List<Coupon> couponList = page.getRecords();

        List<CouponModelDto> couponModelDtoList = new ArrayList<>();
        Date nowDate = new Date();

        //更新已结束
        for (Coupon coupon : couponList){
            //更新结束时间在当前时间之前的优惠券模板为已结束状态
            updateCoupon(coupon,nowDate);
            CouponModelDto couponModelDto = new CouponModelDto();
            BeanUtils.copyProperties(coupon, couponModelDto);
            //纠正
            couponModelDto.setStartTime(coupon.getGrantStartTime());
            couponModelDto.setEndTime(coupon.getGrantEndTime());

            Integer couponNumber = coupon.getCouponNumber();
            //查询已发数量
            Integer grantNumber = couponDataService.getTypeCount(coupon.getCouponId());
            couponModelDto.setGrantNumber(grantNumber);
            //计算剩余数量
            Integer surplusMumber = null;
            if(Objects.nonNull(couponNumber)){
                if(Objects.nonNull(grantNumber)){
                    surplusMumber = couponNumber - grantNumber;
                } else {
                    surplusMumber = couponNumber;
                }
            }
            couponModelDto.setSurplusMumber(surplusMumber);
            //set 面额
            String denomination = coupon.getNum() + coupon.getUnit();
            couponModelDto.setDenomination(denomination);
            couponModelDtoList.add(couponModelDto);
        }
        Page<CouponModelDto> couponModelDtoPage = PageUtil.buildPageData(pageable, couponModelDtoList, page.getTotal());
        if(size != 10){
            couponModelDtoPage.setCurrent(current);
            couponModelDtoPage.setSize(size);
        }
        return couponModelDtoPage;
    }

    /**
     * 更新结束时间在当前时间之前的优惠卷模板为已结束状态、待发布--发布中
     * @param coupon
     * @param nowDate
     */
    private void updateCoupon(Coupon coupon,Date nowDate){
        Integer status = coupon.getStatus();
        Date grantStartTime = coupon.getGrantStartTime();
        Date grantEndTime = coupon.getGrantEndTime(); // 发放结束时间
        if(!CouponStatusType.END.getCode().equals(status) &&
                !CouponStatusType.REFUSE.getCode().equals(status) &&
                !CouponStatusType.LOWER_SHELF.getCode().equals(status) &&
                !CouponStatusType.CANCEL.getCode().equals(status)){
            if(Objects.nonNull(grantEndTime) && grantEndTime.before(nowDate)){
                coupon.setStatus(CouponStatusType.END.getCode());
                coupon.setUtime(nowDate);
                coupon.updateById();
            }
        }
        //待发布--发布中
        if(CouponStatusType.RELEASE.getCode().equals(status) &&
                Objects.nonNull(grantStartTime) && grantStartTime.before(nowDate) && grantEndTime.after(nowDate)){
            coupon.setStatus(CouponStatusType.CONDUCT.getCode());
            coupon.setUtime(nowDate);
            coupon.updateById();
        }

    }

    /**
     * 查询 Coupon 分页
     * @param pageable
     * @param type 1 优惠券模板分页  2 财务列表
     * @return
     */

    private Page<Coupon> getCouponPage(Pageable<CouponQueryDto> pageable,Integer type){
        CouponQueryDto couponQueryDto = pageable.getQuery();
        //分页查询优惠卷模板
        EntityWrapper<Coupon> entityWrapper = new EntityWrapper<>();
        if("2".equals(type)){
            entityWrapper.orderBy("grant_start_time",false);
        } else {
            entityWrapper.orderBy("ctime",false);
            ArrayList<Integer> list = new ArrayList<>();
            list.add(CouponType.IMMEDIATE.getCode());
            list.add(CouponType.ACTIVITY.getCode());
            entityWrapper.in("type",list);
        }

        if(Objects.nonNull(couponQueryDto)){
            if(Objects.nonNull(couponQueryDto.getCouponId())){
                entityWrapper.eq("coupon_id",couponQueryDto.getCouponId());
            }

            if(Objects.nonNull(couponQueryDto.getStatus())){
                entityWrapper.eq("status",couponQueryDto.getStatus());
            }

            if(Objects.nonNull(couponQueryDto.getName())){
                entityWrapper.like("name",couponQueryDto.getName());
            }

            if(Objects.nonNull(couponQueryDto.getBeginTime())){

                entityWrapper.ge("grant_start_time",couponQueryDto.getBeginTime());
            }

            if(Objects.nonNull(couponQueryDto.getEndTime())){
                entityWrapper.le("grant_end_time",couponQueryDto.getEndTime());
            }
        }
        Page<Coupon> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, entityWrapper);
        return page;
    }


    @Override
    public String grant(CouponGrantDto dto) {
        Coupon coupon = selectOne(new EntityWrapper<Coupon>().eq("coupon_id", dto.getCouponId()));
        if(Objects.isNull(coupon)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"优惠券模板不存在！");
        }
        // 判断模板是否可发放
        if( !CouponGrantConditionType.CUSTOM_SERVICE_REWARD.getCode().equals(coupon.getGrantCondition())){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"该模板不能手动发放优惠券！");
        }

        Integer grantType = dto.getGrantType();
        if(CouponGrantDto.PEOPLE.equals(grantType)){  // 个人
            if(ParamUtil.isNullOrEmptyOrZero(dto.getIds()) ){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR,"用户id不能为空");
            }
            return couponKeyService.grant(coupon,dto.getIds(),dto.getRemarks());
        } else if(CouponGrantDto.COMPANY.equals(grantType)){
            List<Integer> companyIds = dto.getIds();
            if(ParamUtil.isNullOrEmptyOrZero(companyIds)){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"===> 警告：企业发放优惠券券，companyId不能为null");
            }

            StringBuilder sb = new StringBuilder();
            for(Integer companyId : companyIds){
                Company company = companyService.selectOne(new EntityWrapper<Company>().eq("id", companyId).eq("is_deleted", 0));
                if(Objects.isNull(company)){
                    sb.append(companyId + " ");
                }
            }
            if(!"".equals(sb.toString())){
                LeaseException.throwSystemException(sb.toString(), LeaseExceEnums.COMPANY_NOT_EXIST,"，该次操作失败，请重新操作");
            }
            List<Integer> allCompanyUserIds = new ArrayList<>();
            for(Integer companyId : companyIds){
                List<Integer> companyUserIds = companyUserDao.getUserIdByCompanyId(companyId);
                List<Integer> blacklistUserId = userDao.getUserIdByStatus(companyUserIds);
                companyUserIds.removeAll(blacklistUserId);
                allCompanyUserIds.addAll(companyUserIds);
            }
            return couponKeyService.grant(coupon,allCompanyUserIds,dto.getRemarks());

        } else {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR," ===> grantType无对应类型");
        }
        return null;
    }

    @Override
    public boolean update(CouponUpdateDto dto) {
        Coupon coupon = selectOne(new EntityWrapper<Coupon>().eq("coupon_id", dto.getCouponId()));
        if(Objects.isNull(coupon)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"优惠券模板不存在！");
        }
        //只有进行中的优惠券模板能进行下架操作
        if(CouponStatusType.LOWER_SHELF.getCode().equals(dto.getStatus())){
            if( !CouponStatusType.CONDUCT.getCode().equals(coupon.getStatus())){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"该状态不能进行下架操作！");
            }
        }
        //只有待发布的优惠券模板能进行取消发布操作
        if(CouponStatusType.CANCEL.getCode().equals(dto.getStatus())){
            if( !CouponStatusType.RELEASE.getCode().equals(coupon.getStatus())){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"该状态不能进行取消发布操作！");
            }
        }
        coupon.setCouponId(dto.getCouponId());
        coupon.setStatus(dto.getStatus());
        coupon.setUtime(new Date());
        return updateById(coupon);
    }

    @Override
    public Page<CouponApprovalDto> getApprovalPage(Pageable<CouponQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        //查询分页

        Page<Coupon> page = getCouponPage(pageable,2);
        List<Coupon> couponList = page.getRecords();
        Date nowDate = new Date();
        List<CouponApprovalDto> list = new ArrayList<>();
        for(Coupon coupon : couponList){
            //更新结束时间在当前时间之前的优惠券模板为已结束状态
            updateCoupon(coupon,nowDate);
            //面额、活动天数
            CouponApprovalDto couponApprovalDto = handleCouponApprovalDto(coupon);
            list.add(couponApprovalDto);
        }

        Page<CouponApprovalDto> couponApprovalDtoPage = PageUtil.buildPageData(pageable, list, page.getTotal());

        if(size != 10){
            couponApprovalDtoPage.setCurrent(current);
            couponApprovalDtoPage.setSize(size);
        }
        return couponApprovalDtoPage;
    }

    /**
     * 面额、活动天数、发放数
     * @param coupon
     * @return
     */
    private CouponApprovalDto handleCouponApprovalDto(Coupon coupon){
        CouponApprovalDto couponApprovalDto = new CouponApprovalDto();
        BeanUtils.copyProperties(coupon, couponApprovalDto);
        // TODO 面额、活动天数、发放数量
        //面额
        String denomination = coupon.getNum() + coupon.getUnit();
        couponApprovalDto.setDenomination(denomination);
        //活动天数  开始--结束时间
        Date grantStartTime = coupon.getGrantStartTime();
        Date grantEndTime = coupon.getGrantEndTime();

        if(Objects.nonNull(grantStartTime) && Objects.nonNull(grantEndTime)){
            int activityDays = TimeUtils.dayDiff2(coupon.getGrantStartTime(), coupon.getGrantEndTime());
            couponApprovalDto.setActivityDays(activityDays);
        }
        //发放数量
        Integer couponCount = couponDataService.getTypeCount(coupon.getCouponId());
        couponApprovalDto.setGrantNumber(couponCount);
        return couponApprovalDto;
    }

    @Override
    public boolean updateApproval(CouponGrantDto dto) {
        //查询模板
        Coupon coupon = selectOne(new EntityWrapper<Coupon>().eq("coupon_id", dto.getCouponId()));
        if(Objects.isNull(coupon)){

            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"优惠券模板不存在！");
        }
        //判断是否是待审核
        if( !CouponStatusType.AUDIT.getCode().equals(coupon.getStatus())){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"只有待审核状态才能审核！");
        }
        Date grantStartTime = coupon.getGrantStartTime();
        Date grantEndTime = coupon.getGrantEndTime();
        Date nowDate = new Date();
        if(CouponGrantDto.AGREE.equals(dto.getAction())){  // 同意

            if(Objects.nonNull(grantStartTime) && Objects.nonNull(grantEndTime) ){
                if(grantStartTime.before(nowDate) && grantEndTime.after(nowDate)){ //进行中
                    coupon.setStatus(CouponStatusType.CONDUCT.getCode());
                } else if (grantStartTime.after(nowDate)) { // 待发布
                    coupon.setStatus(CouponStatusType.RELEASE.getCode());
                }
                coupon.setUtime(new Date());
            }
        } else if (CouponGrantDto.REFUSE.equals(dto.getAction())){ //拒绝
            coupon.setStatus(CouponStatusType.REFUSE.getCode());
            coupon.setRefuseReason(dto.getRemarks());
            coupon.setUtime(new Date());
        }
        return updateById(coupon);
    }

    @Override
    public CouponApprovalDto getApprovalDetail(Integer couponId) {
        //查询模板
        Coupon coupon = selectOne(new EntityWrapper<Coupon>().eq("coupon_id", couponId));
        if(Objects.isNull(coupon)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"优惠券模板不存在！");
        }
        CouponApprovalDto couponApprovalDto = handleCouponApprovalDto(coupon);
        return couponApprovalDto;
    }

    /**
     * 校验发放条件为3的优惠券是否重复（同一地区，同一时间段只能一条；不限地区，同意时间只能一条）
     * @param dto
     */
    public void checkCoupon(ModifyCouponDto dto){
        Integer grantCondition = dto.getGrantCondition();
        if(CouponGrantConditionType.USER_RECEIPT.getCode().equals(grantCondition)) {
            String city = dto.getCity();
            Date startTime = dto.getGrantStartTime();
            //查询省
            List<Coupon> couponList ;
            if (Objects.nonNull(city) && city != "") {
                ChinaArea chinaArea = chinaAreaService.getAreaByName(city);
                if (Objects.isNull(chinaArea)) {
                    LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(), "地区不存在！");
                }
                couponList = getCoupon(grantCondition, startTime, chinaArea.getParentName(), dto.getCity());
            } else {
                couponList = getCoupon(grantCondition, startTime, null, null);
            }
            if( !ParamUtil.isNullOrEmptyOrZero(couponList)){
                LeaseException.throwSystemException(LeaseExceEnums.COUPON_CREATE_ERROR);
            }

        }
    }

    /**
     * 查询优惠券活动，用于校验用户使用券创建
     * @param grantCondition
     * @param date
     * @param province
     * @param city
     * @return
     */
    public List<Coupon> getCoupon(Integer grantCondition, Date date,String province, String city) {

        Date nowDate = new Date();
        List<Integer> list = new ArrayList<>();
        list.add(CouponStatusType.CONDUCT.getCode());
        list.add(CouponStatusType.RELEASE.getCode());
        list.add(CouponStatusType.AUDIT.getCode());

        //在时间内的模板
        EntityWrapper<Coupon> wrapper = new EntityWrapper<>();
        wrapper.eq("grant_condition",grantCondition);
        wrapper.le("grant_start_time",date);
        wrapper.ge("grant_end_time",date);
        wrapper.in("status",list);
        if(Objects.nonNull(province) && city != "" && Objects.nonNull(city)){
            wrapper.eq("province",province).eq("city",city);
        }
        List<Coupon> couponList = selectList(wrapper);
        return couponList;
    }
}
