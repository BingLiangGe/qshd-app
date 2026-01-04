package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.dto.*;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 收费模式 前端控制器
 * </p>
 *
 * @author Joke
 * @since 2018-07-04
 */
@RestController
@EnableSwagger2
@Api(description = "收费标准")
@RequestMapping("/app/feeStandard")
public class FeeStandardController extends BaseController {
	@Autowired
	private FeeStandardService feeStandardService;

	@Autowired
	DeviceExtCabinetService deviceExtCabinetService;

	@Autowired
	UserService userService;

	@Autowired
	private TimePackageOrderService timePackageOrderService;

	@Autowired
	private UserWalletService userWalletService;

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "列表", notes = "列表", consumes = "application/son")
	@RequestMapping(value = "/byArea", method = RequestMethod.POST)
	public ResponseObject byArea(@RequestBody @Valid RequestObject<FeeStandardAreaDto> requestObject) {
		return success(feeStandardService.detail(requestObject.getData().getProvince(), requestObject.getData().getCity()));
	}

	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@ApiOperation(value = "押金和月卡信息", notes = "押金和月卡的收费标准:type1：未缴纳押金2：未缴纳月租3：押金和月卡都未缴纳", consumes = "application/son")
	@RequestMapping(value = "/getDepositAndTimePackageOrder", method = RequestMethod.POST)
	public ResponseObject getDepositAndTimePackageOrder(@RequestBody @Valid RequestObject<String> requestObject) {

		String deviceSno = requestObject.getData();
		if ("".equals(deviceSno)|| Objects.isNull(deviceSno)){
			LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DEVICEEXTCABINET_SNO_NOT_EXIST);
		}
		DeviceExtCabinetDto deviceCabinet = deviceExtCabinetService.get(deviceSno);
		if (Objects.isNull(deviceCabinet)){
			LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DEVICEEXTCABINET_SNO_NOT_EXIST);
		}

		User currentUser =userService.getCurrentUser();
		Integer userId = currentUser.getId();

		FeeStandardForAppDto feeStandardForAppDto = new FeeStandardForAppDto();
		feeStandardForAppDto.setCity(deviceCabinet.getCity());
		feeStandardForAppDto.setProvince(deviceCabinet.getProvince());
		feeStandardForAppDto.setDeposit(deviceCabinet.getFeeStandard().getDeposit());
		feeStandardForAppDto.setTimePackageFee(new BigDecimal(299d));

		TimePackageOrder validOrderByArea = timePackageOrderService.getValidOrder(userId, deviceCabinet.getProvince(), deviceCabinet.getCity());


		UserWallet depositWallet = userWalletService.selectUserWallet(userId, WalletEnum.DEPOSIT.getCode(), deviceCabinet.getProvince(), deviceCabinet.getCity());
		if (depositWallet == null || depositWallet.getMoney() <= 0d) {
			feeStandardForAppDto.setType(1);
		}

		if (validOrderByArea==null){
			feeStandardForAppDto.setType(2);
			if (1==feeStandardForAppDto.getType()){
				feeStandardForAppDto.setType(3);

			}
		}
		return success(feeStandardForAppDto);
	}
}
