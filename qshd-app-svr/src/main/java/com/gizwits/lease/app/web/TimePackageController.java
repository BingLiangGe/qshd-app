package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.coupon.dto.CouponApprovalDto;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.device.web.DeviceCabinetController;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.dto.BlockedPackageDto;
import com.gizwits.lease.packages.dto.TimePackageChargeOrderAddDto;
import com.gizwits.lease.packages.dto.TimePackageCouponDto;
import com.gizwits.lease.packages.dto.TimePackageOrderList;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.packages.service.TimePackageService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 包时套餐 前端控制器
 * </p>
 *
 * @author Joke
 * @since 2018-05-14
 */
@EnableSwagger2
@Api("包时套餐")
@RestController
@RequestMapping("/app/packages")
public class TimePackageController extends BaseController {

	@Autowired
	private TimePackageService timePackageService;
	@Autowired
	private TimePackageOrderService timePackageOrderService;
	@Autowired
	private UserWalletService userWalletService;
    @Autowired
    private UserService userService;
	@Autowired
	private CouponService couponService;

	Logger logger = LoggerFactory.getLogger(TimePackageController.class);

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "套餐列表", notes = "套餐列表", consumes = "application/json")
	@PostMapping(value = "/list")
	public ResponseObject list() {
		return success(timePackageService.list());
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "下单", notes = "下单", consumes = "application/json")
	@PostMapping(value = "/order/add")
	public ResponseObject add(@RequestBody @Valid RequestObject<TimePackageChargeOrderAddDto> requestObject) {
		return success(timePackageOrderService.add(requestObject.getData()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "双十一购买抵扣券", notes = "双十一购买抵扣券", consumes = "application/json")
	@PostMapping(value = "/order/addCoupon")
	public ResponseObject addCoupon(@RequestBody @Valid RequestObject<TimePackageCouponDto> requestObject) {
		TimePackageCouponDto couponDto = requestObject.getData();
		logger.warn("city:{},type:{}", couponDto.getCity(), couponDto.getType());
		//查找活动配置
		boolean isRefund = true;
		try {
			Date nowTime = new Date();
			String format = "yyyy-MM-dd HH:mm:ss";
			String startTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneStattime();
			String endTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneEndtime();
			Date startTime = new SimpleDateFormat(format).parse(startTimestr);
			Date endTime = new SimpleDateFormat(format).parse(endTimestr);
			isRefund = DateUtil.isEffectiveDate(nowTime, startTime, endTime);
		} catch (Exception ex) {
			logger.error("{}", ex);
		}
		String orderno = null;
		if (!couponDto.getCity().equals("深圳市") && !couponDto.getCity().equals("佛山市")) {
			LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_NULL_ERROR);
		}


		if (isRefund) {
			User currentUser = userService.getCurrentUser();

			if (couponDto.getType() == 2) {//活动2 花99 买 299的券
				//查询当前是否已有未支付订单
				BigDecimal fee = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOne99coupon();//99券
				Integer package_num = 0;
				UserWalletChargeOrder chargeOrder = timePackageOrderService.getUser1111(currentUser,fee,package_num,true);
				if(Objects.nonNull(chargeOrder)){
					if(chargeOrder.getStatus()>=OrderStatus.FINISH.getCode()){
						LeaseException.throwSystemException(LeaseExceEnums.DUBLEONE_USER_TWO_ERROR);
					}else{
						orderno =  chargeOrder.getChargeOrderNo();
					}
				}else{
					String  couponIDList = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneactivity();
					String[] couponID = null;
					int cid= 0;
					if (couponIDList.endsWith(",")) {//判断最后一位是不是逗号
						couponID = couponIDList.substring(0, couponIDList.length() - 1).split(",");
					} else {
						couponID = couponIDList.split(",");
					}
					if(couponDto.getCity().equals("深圳市")){
						cid= Integer.valueOf(couponID[0]);//深圳
					}else{
						cid= Integer.valueOf(couponID[1]);//佛山id
					}
					CouponApprovalDto couponApprovalDto = couponService.getApprovalDetail(cid);
					orderno = timePackageOrderService.addCoupon(couponApprovalDto);
				}

			} else if (couponDto.getType() == 3) {//活动3 花1111 买 155天的月卡   100张
				Integer doubleOnetotal = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneTotal155();
				//查询155天已付款月卡数量
				BigDecimal fee = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOne1111card();
				Integer package_num = 155;
				Integer total= timePackageOrderService.getTotal111(fee,package_num);
				if(total>=doubleOnetotal){
					LeaseException.throwSystemException(LeaseExceEnums.DUBLEONE_ERROR);
				}

				//查询当前是否已有未支付订单
				UserWalletChargeOrder chargeOrder = timePackageOrderService.getUser1111(currentUser,fee,package_num,false);
				if(Objects.nonNull(chargeOrder)){
					if(chargeOrder.getStatus()>=OrderStatus.FINISH.getCode()){
						LeaseException.throwSystemException(LeaseExceEnums.DUBLEONE_USER_THREE_ERROR);
					}else{

						EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
						timePackageOrderEntityWrapper.eq("user_id", currentUser.getId()).eq("city", couponDto.getCity()).isNotNull("cabinet_sno").orderBy("utime", false).last("limit 1");
						TimePackageOrder lastTimePackageOrder = timePackageOrderService.selectOne(timePackageOrderEntityWrapper);
						if (Objects.isNull(lastTimePackageOrder)) {
							LeaseException.throwSystemException(LeaseExceEnums.CONTACT_CUSTOMER_SERVICE2,"检测到您还未绑定"+couponDto.getCity()+"的换电柜，请先联系客服获取所在地区换电二维码，缴纳押金月租后即可参与活动");
						}

						orderno =  chargeOrder.getChargeOrderNo();
					}
				}else{

					EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<>();
					timePackageOrderEntityWrapper.eq("user_id", currentUser.getId()).eq("city", couponDto.getCity()).isNotNull("cabinet_sno").orderBy("utime", false).last("limit 1");
					TimePackageOrder lastTimePackageOrder = timePackageOrderService.selectOne(timePackageOrderEntityWrapper);
					if (Objects.isNull(lastTimePackageOrder)) {
						LeaseException.throwSystemException(LeaseExceEnums.CONTACT_CUSTOMER_SERVICE2,"检测到您还未绑定"+couponDto.getCity()+"的换电柜，请先联系客服获取所在地区换电二维码，缴纳押金月租后即可参与活动");
					}

					orderno = timePackageOrderService.add1111(couponDto.getCity(),fee,package_num);
				}

			} else {
				LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
			}
		} else {
			LeaseException.throwSystemException(LeaseExceEnums.STATE_MISMATCH);
		}

		return success(orderno);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "双十二购买月卡", notes = "双十二购买月卡", consumes = "application/json")
	@PostMapping(value = "/order/addCouponDouble12")
	public ResponseObject addCouponDouble12(@RequestBody @Valid RequestObject<TimePackageCouponDto> requestObject) {
		TimePackageCouponDto couponDto = requestObject.getData();
		logger.warn("city:{},type:{}", couponDto.getCity(), couponDto.getType());
		//查找活动配置
		boolean isRefund = true;
		try {
			Date nowTime = new Date();
			String format = "yyyy-MM-dd HH:mm:ss";
			String startTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneStattime();
			String endTimestr = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneEndtime();
			Date startTime = new SimpleDateFormat(format).parse(startTimestr);
			Date endTime = new SimpleDateFormat(format).parse(endTimestr);
			isRefund = DateUtil.isEffectiveDate(nowTime, startTime, endTime);
		} catch (Exception ex) {
			logger.error("{}", ex);
		}
		String orderno = null;
		if (!couponDto.getCity().equals("深圳市")) {
			LeaseException.throwSystemException(LeaseExceEnums.COUPON_IS_NULL_ERROR);
		}

		if (isRefund) {
			User currentUser = userService.getCurrentUser();

			if (couponDto.getType() == 1) {//活动1 花750 买 93天的月卡
				Integer doubleOnetotal = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneTotal155();
				//查询93天已付款月卡数量
				BigDecimal fee = SysConfigUtils.get(CommonSystemConfig.class).getDoubleTwo2card();
				Integer package_num = 93;
				Integer total= timePackageOrderService.getTotal111(fee,package_num);
				if(total>=doubleOnetotal){
					LeaseException.throwSystemException(LeaseExceEnums.DUBLETWO_ERROR);
				}

				//查询当前是否已有未支付订单
				UserWalletChargeOrder chargeOrder = timePackageOrderService.getUser1111(currentUser,fee,package_num,false);
				if(Objects.nonNull(chargeOrder)){
					if(chargeOrder.getStatus()>=OrderStatus.FINISH.getCode()){
						LeaseException.throwSystemException(LeaseExceEnums.DUBLETWO_USER_TWO_ERROR);
					}else{
						//不检测月卡，检测押金
						UserWallet userWallet = userWalletService.selectUserWallet(currentUser.getId(), WalletEnum.DEPOSIT.getCode(), "广东省", couponDto.getCity());
						if (userWallet.getMoney() < 399d && userWallet.getCompanyId() == 0) {
							LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT,couponDto.getCity());
						}

						orderno =  chargeOrder.getChargeOrderNo();
					}
				}else{
					//不检测月卡，检测押金
					UserWallet userWallet = userWalletService.selectUserWallet(currentUser.getId(), WalletEnum.DEPOSIT.getCode(), "广东省", couponDto.getCity());
					if (userWallet.getMoney() < 399d && userWallet.getCompanyId() == 0) {
						LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT,couponDto.getCity());
					}

					orderno = timePackageOrderService.add1111(couponDto.getCity(),fee,package_num);
				}

			} else if (couponDto.getType() == 2) {//活动1 花1212 买 188天的月卡   100张
				Integer doubleOnetotal = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneTotal155();
				//查询188天已付款月卡数量
				BigDecimal fee = SysConfigUtils.get(CommonSystemConfig.class).getDoubleTwo1212card();
				Integer package_num = 188;
				Integer total= timePackageOrderService.getTotal111(fee,package_num);
				if(total>=doubleOnetotal){
					LeaseException.throwSystemException(LeaseExceEnums.DUBLETWO_ERROR);
				}

				//查询当前是否已有未支付订单
				UserWalletChargeOrder chargeOrder = timePackageOrderService.getUser1111(currentUser,fee,package_num,false);
				if(Objects.nonNull(chargeOrder)){
					if(chargeOrder.getStatus()>=OrderStatus.FINISH.getCode()){
						LeaseException.throwSystemException(LeaseExceEnums.DUBLETWO_USER_THREE_ERROR);
					}else{

						//不检测月卡，检测押金
						UserWallet userWallet = userWalletService.selectUserWallet(currentUser.getId(), WalletEnum.DEPOSIT.getCode(), "广东省", couponDto.getCity());
						if (userWallet.getMoney() < 399d && userWallet.getCompanyId() == 0) {
							LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, couponDto.getCity());
						}

						orderno =  chargeOrder.getChargeOrderNo();
					}
				}else{
					//不检测月卡，检测押金
					UserWallet userWallet = userWalletService.selectUserWallet(currentUser.getId(), WalletEnum.DEPOSIT.getCode(), "广东省", couponDto.getCity());
					if (userWallet.getMoney() < 399d && userWallet.getCompanyId() == 0) {
						LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT,couponDto.getCity());
					}

					orderno = timePackageOrderService.add1111(couponDto.getCity(),fee,package_num);
				}

			} else {
				LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
			}
		} else {
			LeaseException.throwSystemException(LeaseExceEnums.STATE_MISMATCH);
		}

		return success(orderno);
	}



	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "冻结/解冻月卡", notes = "冻结/解冻月卡", consumes = "application")
	@PostMapping(value = "/order/setFrozenOrThaw")
	public ResponseObject setFrozenOrThaw(@RequestBody @Valid RequestObject<BlockedPackageDto> requestObject) {
		BlockedPackageDto data = requestObject.getData();
		String s = timePackageOrderService.setFrozenOrThaw(data.getIsBlocked(), data.getProvince(), data.getCity());
		return success(s);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "返回活动剩余次数，活动天数", notes = "返回活动剩余次数，活动天数", consumes = "application")
	@PostMapping(value = "/order/remind")
	public ResponseObject remind(@RequestBody @Valid RequestObject<String> requestObject) {
		String data = requestObject.getData();
		Map<String, Integer> map = timePackageOrderService.getNumber(data);
		return success(map);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "用户退月卡", notes = "用户退月卡", consumes = "application/json")
	@PostMapping(value = "/retreatTimePackage")
	public ResponseObject retreatTimePackage(@RequestBody @Valid RequestObject<String> requestObject){
		boolean b = timePackageOrderService.retreatTimePackage(requestObject.getData());
		return  success(b);
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "用户退月卡信息（可退天，退款金额）", notes = "用户退月卡信息（可退天，退款金额）", consumes = "application/json")
	@PostMapping(value = "/retreatTimePackageInfo")
	public ResponseObject retreatTimePackageInfo(@RequestBody @Valid RequestObject<String> requestObject){
		Map<String, Object> map = timePackageOrderService.retreatTimePackageInfo(requestObject.getData());
		return  success(map);
	}

}
