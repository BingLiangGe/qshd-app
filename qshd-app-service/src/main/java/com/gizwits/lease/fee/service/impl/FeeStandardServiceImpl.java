package com.gizwits.lease.fee.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.boot.utils.WebUtils;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.coupon.dao.CouponActiveBuyOneFreeOneDao;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.FeeStandardType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.dao.FeeStandardDao;
import com.gizwits.lease.fee.dto.*;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardDeposit;
import com.gizwits.lease.fee.entity.FeeStandardGive;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import com.gizwits.lease.fee.service.FeeStandardDepositService;
import com.gizwits.lease.fee.service.FeeStandardGiveService;
import com.gizwits.lease.fee.service.FeeStandardPromotionService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.MeituanPushLogUtil;
import com.gizwits.lease.wallet.dto.DepositOrderQuery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 收费模式 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-07-04
 */
@Service
public class FeeStandardServiceImpl extends ServiceImpl<FeeStandardDao, FeeStandard> implements FeeStandardService {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private FeeStandardPromotionService feeStandardPromotionService;
	@Autowired
	private FeeStandardGiveService feeStandardGiveService;
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private ChinaAreaService chinaAreaService;
	@Autowired
	private MeituanPushLogUtil meituanPushLogUtil;
	@Autowired
	private FeeStandardDepositService feeStandardDepositService;
	@Autowired
	CouponActiveBuyOneFreeOneDao couponActiveBuyOneFreeOneDao;
	@Autowired
	TimePackageOrderService timePackageOrderService;
	@Autowired
	private UserService userService;
	@Autowired
	private RedisService redisService;


	@Override
	public Page<FeeStandardDto> list(Pageable<FeeStandardQueryDto> pageable) {
		List<FeeStandardDto> list = baseMapper.list(pageable, pageable.getQuery());
		Page<FeeStandardDto> page = new Page<>();
		BeanUtils.copyProperties(pageable, page);
		page.setRecords(list);
		list.forEach(feeStandardDto -> {
			EntityWrapper<Device> deviceEntityWrapper = new EntityWrapper<>();
			AreaUtil.wrapLike(deviceEntityWrapper, feeStandardDto.getProvince(), feeStandardDto.getCity()).eq("is_deleted", 0);
			int count = deviceService.selectCount(deviceEntityWrapper);
			feeStandardDto.setDeviceCount(count);
		});
		return page;
	}

	@Override
	public FeeStandardDto detail(Integer id) {
		FeeStandard feeStandard = selectById(id);
		return fillDetail(feeStandard);
	}

	@Override
	public FeeStandardDto detail(String province, String city) {
		EntityWrapper<FeeStandard> wrapper = new EntityWrapper<>();
		AreaUtil.wrapLike(wrapper, province, city).eq("is_deleted", 0);
		FeeStandard feeStandard = selectOne(wrapper);
		return fillDetail(feeStandard);
	}

	private FeeStandardDto fillDetail(FeeStandard feeStandard) {
		if (feeStandard == null) return null;

		List<FeeStandardPromotion> feeStandardPromotionList = feeStandardPromotionService
				.selectList(new EntityWrapper<FeeStandardPromotion>().eq("fee_standard_id", feeStandard.getId()).orderBy("fee"));

		List<FeeStandardPromotionDto> feeStandardPromotionDtoList = new ArrayList<FeeStandardPromotionDto>();
		boolean chargeFlag = false;
		int index = 0;
		for(int i = 0;i<feeStandardPromotionList.size();i++){
			FeeStandardPromotion feeStandardPromotion = feeStandardPromotionList.get(i);
			FeeStandardPromotionDto feeStandardPromotionDto = new FeeStandardPromotionDto();
			BeanUtils.copyProperties(feeStandardPromotion, feeStandardPromotionDto);
			//计算原价
			BigDecimal price = feeStandard.getPrice();
			BigDecimal totalFee = price.multiply(new BigDecimal(feeStandardPromotion.getNum()));
			feeStandardPromotionDto.setTotalFee(totalFee);

			feeStandardPromotionDtoList.add(feeStandardPromotionDto);

			Integer num = feeStandardPromotion.getNum();
			Integer tpkNum = SysConfigUtils.get(CommonSystemConfig.class).getTimePackageNum();
			if(Objects.nonNull(num) && Objects.equals(num, tpkNum)){
				chargeFlag = true;
				index = i;
			}
		}

		// 特定价格排到第一，双月卡需求
		if(chargeFlag){
			Collections.swap(feeStandardPromotionDtoList,0,index);
		}

		List<FeeStandardGive> feeStandardGiveList = feeStandardGiveService
				.selectList(new EntityWrapper<FeeStandardGive>().eq("fee_standard_id", feeStandard.getId()).orderBy("full_num"));

		FeeStandardDto feeStandardDto = new FeeStandardDto();
		BeanUtils.copyProperties(feeStandard, feeStandardDto);
		feeStandardDto.setPromotionList(feeStandardPromotionDtoList);
		feeStandardDto.setGiveList(feeStandardGiveList);

		// 买一送一标识
//		User currentUser = userService.getCurrentUser();
		User currentUser = redisService.getAppUser(WebUtils.getHeader(Constants.TOKEN_HEADER_NAME));
		if(Objects.nonNull(currentUser)){
			currentUser = userService.selectById(currentUser.getId());
			// 买一送一活动
			boolean flag = false;
			String buyOneGetOneActivityIds = SysConfigUtils.get(CommonSystemConfig.class).getBuyOneGetOneActivityId();
//		String buyOneGetOneNewUserCitys = SysConfigUtils.get(CommonSystemConfig.class).getBuyOneGetOneNewUserCity();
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
								String activityCity = couponActiveBuyOneFreeOne.getCity();
								Date statTime = couponActiveBuyOneFreeOne.getStatTime();
								Date endTime = couponActiveBuyOneFreeOne.getEndTime();
								Integer userType = couponActiveBuyOneFreeOne.getUserType();  // 用户类型  1 新用户   2老用户    0 不限制用户
								if(Objects.equals(feeStandard.getCity(), activityCity) && nowDate.before(endTime) && nowDate.after(statTime)){
									if(Objects.nonNull(userType)){
										if(userType.intValue() == 1){
											feeStandardDto.setBuyOneGivOne(2);
											feeStandardDto.setRemark("买一送一，仅限新用户");
										} else if(userType.intValue() == 2){
											feeStandardDto.setBuyOneGivOne(1);
											feeStandardDto.setRemark("买一送一");
										} else if (userType.intValue() == 0){
											feeStandardDto.setBuyOneGivOne(1);
											feeStandardDto.setRemark("买一送一");
										}
									} else {
										feeStandardDto.setBuyOneGivOne(0);
									}

									//是否弹出分享框
									ArrayList<Integer> list = new ArrayList<>();
									list.add(OrderStatus.PAYED.getCode());
									list.add(OrderStatus.REFUNDED.getCode());
									int count = timePackageOrderService.selectCount(new EntityWrapper<TimePackageOrder>()
											.eq("user_id",currentUser.getId())
											.eq("city", feeStandard.getCity())
											.in("status", list)
											.eq("buy_one_active_id", couponActiveBuyOneFreeOne.getId()));
									if(count == 0){
										feeStandardDto.setPopupType(1);
										feeStandardDto.setUrl(couponActiveBuyOneFreeOne.getUrl());
										feeStandardDto.setShareTitle(couponActiveBuyOneFreeOne.getShareTitle());
										feeStandardDto.setShareContent(couponActiveBuyOneFreeOne.getShareContent());
									}

									break;
								} else {  // 无活动
									feeStandardDto.setBuyOneGivOne(0);
								}
							} else {
								feeStandardDto.setBuyOneGivOne(0);
							}
						}
					} catch (Exception e) {
						logger.error("买一送一标识异常 e：{}", e);
					}
				}
			} else { // 无活动  0 无活动；1 所有用户买一送一，2 新用户买一送一
				feeStandardDto.setBuyOneGivOne(0);
			}
		}
		return feeStandardDto;
	}

	@Override
	public void add(FeeStandardAddDto dto, Integer sysUserId) {
		// 检查城市重复
		EntityWrapper<FeeStandard> wrapper = new EntityWrapper<>();
		AreaUtil.wrapLike(wrapper, dto.getProvince(), dto.getCity()).eq("is_deleted", 0);
		if (selectCount(wrapper) > 0) {
			LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_FEE_STANDARD_CITY_EXIST);
		}
		checkDiscountList(dto.getPromotionList(), dto.getGiveList());

		FeeStandard feeStandard = new FeeStandard();
		BeanUtils.copyProperties(dto, feeStandard);
		//TODO DAY更改按月
		feeStandard.setType(FeeStandardType.DAY.getCode());
		// 暂时写死
        //TODO 由天写死成按月，此处涉及app端 TimePackageController里面add方法，TimePackageOrderServiceImpl里面add实现Calendar的判断
		feeStandard.setUnit("天");
		feeStandard.setSysUserId(sysUserId);
		feeStandard.setServiceType(dto.getServiceType());
		if (insert(feeStandard)) {
			if (!CollectionUtils.isEmpty(dto.getPromotionList())) {
				dto.getPromotionList().forEach(feeStandardPromotion -> feeStandardPromotion.setFeeStandardId(feeStandard.getId()));
				feeStandardPromotionService.insertBatch(dto.getPromotionList());
			}
			if (!CollectionUtils.isEmpty(dto.getGiveList())) {
				dto.getGiveList().forEach(feeStandardGive -> feeStandardGive.setFeeStandardId(feeStandard.getId()));
				feeStandardGiveService.insertBatch(dto.getGiveList());
			}

			//新增收费城市，推送到美团项目  2020.01.13
			JSONArray jsonArray = new JSONArray();
			JSONObject cabinet = new JSONObject();
			ChinaArea chinaArea = chinaAreaService.getAreaByName(feeStandard.getCity());
			if(Objects.nonNull(chinaArea)){
				cabinet.put("cityId", chinaArea.getCode());
			}else{
				cabinet.put("cityId",110100);
			}
			cabinet.put("cityName", feeStandard.getCity());
			JSONObject deviceDto = new JSONObject();
			deviceDto.put("syncContent", 3);
			deviceDto.put("cabinet", cabinet);
			jsonArray.add(deviceDto);
			//String url = "http://meituan.qishilidian.com/meituan/cabinet/incrementsync";
			//HttpRespObject httpRespObject = HttpUtil.sendPost(url, jsonArray.toJSONString(), null);
			meituanPushLogUtil.meituanIncrementsync(jsonArray);

		}
	}

	@Override
	public void edit(FeeStandardEditDto dto) {
		// 检查城市重复
		EntityWrapper<FeeStandard> wrapper = new EntityWrapper<>();
		AreaUtil.wrapLike(wrapper, dto.getProvince(), dto.getCity()).eq("is_deleted", 0).ne("id", dto.getId());
		if (selectCount(wrapper) > 0) {
			LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_FEE_STANDARD_CITY_EXIST);
		}
		checkDiscountList(dto.getPromotionList(), dto.getGiveList());

		FeeStandard feeStandard = new FeeStandard();
		BeanUtils.copyProperties(dto, feeStandard);
		feeStandard.setUtime(new Date());
		feeStandard.setServiceType(dto.getServiceType());
		if (updateById(feeStandard)) {
			feeStandardPromotionService.delete(new EntityWrapper<FeeStandardPromotion>().eq("fee_standard_id", feeStandard.getId()));
			if (!CollectionUtils.isEmpty(dto.getPromotionList())) {
				dto.getPromotionList().forEach(feeStandardPromotion -> feeStandardPromotion.setFeeStandardId(feeStandard.getId()));
				feeStandardPromotionService.insertBatch(dto.getPromotionList());
			}
			feeStandardGiveService.delete(new EntityWrapper<FeeStandardGive>().eq("fee_standard_id", feeStandard.getId()));
			if (!CollectionUtils.isEmpty(dto.getGiveList())) {
				dto.getGiveList().forEach(feeStandardGive -> feeStandardGive.setFeeStandardId(feeStandard.getId()));
				feeStandardGiveService.insertBatch(dto.getGiveList());
			}
		}
	}

	private void checkDiscountList(List<FeeStandardPromotion> promotionList, List<FeeStandardGive> giveList){
		// 检查促销的价格和购买数量的重复
		if (!CollectionUtils.isEmpty(promotionList)) {
			promotionList.forEach(promotion1 -> {
				if (promotionList.stream().anyMatch(promotion2 -> !promotion1.equals(promotion2) && promotion1.getFee().compareTo(promotion2.getFee()) == 0)) {
					LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_PROMOTION_SAME_FEE);
				}
			});
			promotionList.forEach(promotion1 -> {
				if (promotionList.stream().anyMatch(promotion2 -> !promotion1.equals(promotion2) && promotion1.getNum().compareTo(promotion2.getNum()) == 0)) {
					LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_PROMOTION_SAME_NUM);
				}
			});
		}

		// 检查满赠需要满足于的数量重复
		if(!CollectionUtils.isEmpty(giveList)) {
			giveList.forEach(give1 -> {
				if (giveList.stream().anyMatch(give2 -> !give1.equals(give2) && give1.getFullNum().compareTo(give2.getFullNum()) == 0)) {
					LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_GIVE_SAME_FULL_NUM);
				}
			});
		}
	}

	@Override
	public void delete(List<Integer> ids) {
		FeeStandard feeStandard = new FeeStandard();
		feeStandard.setIsDeleted(true);
		feeStandard.setUtime(new Date());
		update(feeStandard, new EntityWrapper<FeeStandard>().in("id", ids));
	}

	@Override
	public List<String> gitCity() {
		return baseMapper.gitCity();
	}

	@Override
	public FeeStandard getFeeStandard(String city) {
		EntityWrapper<FeeStandard> wrapper = new EntityWrapper<>();
		wrapper.eq("city",city).eq("is_deleted",0);
		wrapper.orderBy("ctime",false);
		wrapper.last("limit 1");
		FeeStandard feeStandard = selectOne(wrapper);
		return feeStandard;
	}

	@Override
	public JSONArray byFeeStandardId(DepositOrderQuery depositOrderQuery) {
		Integer feeStandardId =  depositOrderQuery.getFeeStandardId();
		if(Objects.isNull(feeStandardId)){
			LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
		}

		FeeStandard feeStandard = selectById(feeStandardId);
		if(Objects.isNull(feeStandard)){
			LeaseException.throwSystemException(LeaseExceEnums.SERVICE_MODE_NOT_EXIST);
		}
		JSONArray jsonArray = new JSONArray();
		JSONObject deposit = new JSONObject();
		deposit.put("deposit_type", 0);
		deposit.put("money", feeStandard.getDeposit().doubleValue());
		deposit.put("province", feeStandard.getProvince());
		deposit.put("city", feeStandard.getCity());
		jsonArray.add(deposit);
		if(feeStandard.getDepositType().equals(1)){
			JSONObject deposit1 = new JSONObject();
			deposit1.put("deposit_type", 1);
			deposit1.put("money", feeStandard.getDeposit().doubleValue());
			deposit1.put("province", feeStandard.getProvince());
			deposit1.put("city", feeStandard.getCity());


			FeeStandardDeposit feeStandardDeposit = feeStandardDepositService.selectOne(new EntityWrapper<FeeStandardDeposit>()
					.eq("fee_standard_id", feeStandard.getId())
					.orderBy("ctime", false)
					.last("LIMIT 1"));
			if(Objects.nonNull(feeStandardDeposit)){
				deposit1.put("discount_money", feeStandardDeposit.getDepositFee());
				deposit1.put("service_fee", feeStandardDeposit.getServiceFee());
				deposit1.put("remark", "支付￥"+feeStandardDeposit.getServiceFee()+"服务费，即可享受"+feeStandardDeposit.getDays()+"天延迟缴纳押金服务，服务费不可退款");
				jsonArray.add(deposit1);
			}
		}
		return jsonArray;
	}
}
