package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.refund.dto.RefundDepositCityDto;
import com.gizwits.lease.refund.dto.RefundOfflineDto;
import com.gizwits.lease.refund.dto.RefundOfflineUpdateDto;
import com.gizwits.lease.refund.entity.RefundReason;
import com.gizwits.lease.refund.service.RefundReasonService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.wallet.dto.RechargeRuleForDetailDto;
import com.gizwits.lease.wallet.dto.RefundDepositeOrderDto;
import com.gizwits.lease.wallet.dto.UserWalletUseRecordDto;
import com.gizwits.lease.wallet.dto.WalletPayDto;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.service.RechargeMoneyRuleService;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.wallet.service.UserWalletUseRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;

/**
 * Created by GaGi on 2017/8/4.
 */
@EnableSwagger2
@Api(value = "提供操作钱包，余额的接口")
@RestController
@RequestMapping(value = "/app/wallet")
public class WalletController extends BaseController {
    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private RechargeMoneyRuleService rechargeMoneyRuleService;

    @Autowired
    private UserWalletUseRecordService userWalletUseRecordService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;
    @Autowired
    private RefundReasonService refundReasonService;


   /* @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "当前余额", notes = "当前余额", consumes = "application/json")
    @RequestMapping(value = "/balanceForMobileOrOpenid", method = RequestMethod.POST)
    public ResponseObject<UserWallet> balanceForMobileOrOpenid(@RequestBody @Valid RequestObject<UserWalletDto> requestObject) {
        requestObject.getData().setWalletType(WalletEnum.BALENCE.getCode());
        return success(userWalletService.selectUserWallet(requestObject.getData()));
    }*/

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "当前钱包（押金和余额）", notes = "当前钱包（押金和余额）", consumes = "application/json")
    @RequestMapping(value = "/balance", method = RequestMethod.POST)
    public ResponseObject<List<UserWallet>> balance(@RequestBody @Valid RequestObject requestObject) {
        return success(userWalletService.getAllWallet());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "余额支付", notes = "余额支付", consumes = "application")
    @RequestMapping(value = "/pay", method = RequestMethod.POST)
    public ResponseObject pay(@RequestBody @Valid RequestObject<WalletPayDto> requestObject) {
        userWalletService.pay(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "充值数据页面", notes = "", consumes = "application/json")
    @RequestMapping(value = "/recharge", method = RequestMethod.POST)
    public ResponseObject<RechargeRuleForDetailDto> recharge(@RequestBody @Valid RequestObject requestObject) {
        RechargeRuleForDetailDto rechargeDto = rechargeMoneyRuleService.getRuleDetail(1);
        return success(rechargeDto);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户钱包使用记录", notes = "用户钱包充值记录", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<Page<UserWalletUseRecordDto>> list(@RequestBody @Valid RequestObject<Pageable> requestObject) {
        return success(userWalletUseRecordService.listPage(requestObject.getData()));
    }

    /*@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "押金退款", notes = "押金退款", consumes = "application")
    @RequestMapping(value = "/refund", method = RequestMethod.POST)
    public ResponseObject refund(@RequestBody @Valid RequestObject<String> requestObject) {
        userWalletChargeOrderService.refund(requestObject.getData());
        return success();
    }*/

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "押金金额", notes = "押金金额", consumes = "application")
    @RequestMapping(value = "/refund/money", method = RequestMethod.POST)
    public ResponseObject refundMoney(@RequestBody @Valid RequestObject requestObject) {
        return success(SysConfigUtils.get(CommonSystemConfig.class).getDeposit());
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

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户缴费信息（按地区分组）", notes = "用户缴费信息（按地区分组）", consumes = "application")
    @RequestMapping(value = "/groupByArea")
    public ResponseObject groupByArea() {
        return success(userWalletService.groupByArea());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "押金线下退款重新提交银行信息", notes = "押金线下退款重新提交银行信息", consumes = "application")
    @RequestMapping(value = "/refund/orderOfflineupdate", method = RequestMethod.POST)
    public ResponseObject refundOrderOfflineupdate(@RequestBody @Valid RequestObject<RefundOfflineUpdateDto> requestObject) {
        return success( userWalletChargeOrderService.refundOrderOfflineupdate(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "押金线下退款申请", notes = "押金线下退款申请", consumes = "application")
    @RequestMapping(value = "/refund/orderOffline", method = RequestMethod.POST)
    public ResponseObject refundOrderOffline(@RequestBody @Valid RequestObject<RefundOfflineDto> requestObject) {
        return success( userWalletChargeOrderService.refundOrderOffline(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取可以退款的押金订单列表", notes = "获取可以退款的押金订单列表", consumes = "application")
    @RequestMapping(value = "/refund/desipotorderList", method = RequestMethod.POST)
    public ResponseObject desipotorderList(@RequestBody @Valid RequestObject<RefundDepositCityDto> requestObject) {
        RefundDepositCityDto depositCityDto = requestObject.getData();
        return success( userWalletChargeOrderService.getdesipotorderRefundList(depositCityDto.getProvince(),depositCityDto.getCity()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "查看已提交过的退款申请订单列表", notes = "查看已提交过的退款申请订单列表", consumes = "application")
    @RequestMapping(value = "/refund/applyorderList", method = RequestMethod.POST)
    public ResponseObject applyorderList(@RequestBody @Valid RequestObject requestObject) {

        return success( userWalletChargeOrderService.getApplyorderRefundList());
    }
}
