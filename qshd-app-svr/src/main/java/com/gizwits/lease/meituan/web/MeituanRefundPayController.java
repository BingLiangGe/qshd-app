package com.gizwits.lease.meituan.web;

import com.gexin.fastjson.JSON;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.meituan.dto.*;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineApplyDto;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultFindDto;
import com.gizwits.lease.meituan.dto.offline.RefundOfflineResultsyncDto;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * @Author fuzball
 * @Description 美团侧退款相关
 * @Date 2019/12/25 15:10
 * @Param
 * @return
 **/
@EnableSwagger2
@Api(value = "美团退款")
@RestController
@RequestMapping(value = "/meituan/refundPay")
public class MeituanRefundPayController extends BaseController {
    private static Logger logger = LoggerFactory.getLogger(MeituanRefundPayController.class);
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private MeituanRefundChargeOrderService meituanRefundChargeOrderService;

    /**
     * 线上退款版
     * 查询可退款信息（美团侧缴纳部分）
     * 美团侧申请供应商侧退款（供应商完成校验和租期/押⾦状态的变更）
     * 查询供应商申请退款结果
     * 美团侧退款结果通知供应商---- 这里是线上退款，暂不做
     */
    @ApiOperation(value = "查询可退款信息（美团侧缴纳部分）", notes = "线下流程->⽤户在美团骑⼿APP申请退款时，先调⽤该接⼝获取美团侧部分的可退款信息")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/refundableInfoquery", method = RequestMethod.POST)
    public ResponseObject refundableInfoquery(@RequestBody @Valid ResponseObject<RefundableInfoqueryDto> responseObject) {
        //调⽤场景：⽤户在美团骑⼿APP申请退款时，先调⽤该接⼝获取美团侧部分的可退款信息（是否可退款、美团侧缴纳
        //部分的可退⾦额及对应的订单号）
        RefundableInfoqueryDto refundableInfoqueryDto = responseObject.getData();
        User user = userService.getCurrentUser();
        //根据美团标识，比较用户
        user = userService.checkMeituanUser(user, refundableInfoqueryDto.getMtDriverId());
        //查询该用户可退信息
        RefundableInfoDto infoDto = userService.checkMeituanIsRefund(user,refundableInfoqueryDto);
        //插入数据

        logger.warn("美团查询id:{}可退款信息:{}", user.getId(), JSON.toJSONString(infoDto));
        return success(infoDto);
    }

    @ApiOperation(value = "查询供应商申请退款结果", notes = "查询供应商申请退款结果")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/refundapplyresultquery", method = RequestMethod.POST)
    public ResponseObject refundapplyresultquery(@RequestBody @Valid ResponseObject<RefundapplyResultQueryDto> responseObject) {

        //接⼝描述：查询供应商申请退款结果，
        //调⽤场景：当调⽤“美团侧申请供应商侧退款”接⼝超时情况下，调⽤该接⼝查询申请结果。
        RefundapplyResultQueryDto resultQueryDto = responseObject.getData();
        User user = userService.getCurrentUser();
        //根据美团标识，比较用户
        user = userService.checkMeituanUser(user, resultQueryDto.getMtDriverId());
        RefundFindResultDto resultDto=  meituanRefundChargeOrderService.refundapplyresultquery(user,resultQueryDto);
        logger.warn("美团申请id:{}供应商侧退款结果:{}", user.getId(), JSON.toJSONString(resultDto));
        /*if(Objects.isNull(resultDto)){
            //返回结果为null，返回异常
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_REFUNDAPPLY_ERROR);
        }*/
        return success(resultDto);
    }

    @ApiOperation(value = "美团侧申请供应商侧退款", notes = "美团侧申请供应商侧退款（供应商完成校验和租期/押⾦状态的变更）")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/refundapply", method = RequestMethod.POST)
    public ResponseObject refundapply(@RequestBody @Valid ResponseObject<RefundapplyqueryDto> responseObject) {
        //接⼝描述：先校验退款⾦额⼀致性、各订单的退款⾦额，若校验不通过，则返回“不可退款”；若通过，则扣减租期/押⾦状态，返回结果。
        //调⽤场景：⽤户确认退款时，先让供应商扣减押⾦状态/租期。（只有该接⼝返回成功，美团侧才给⽤户退钱）
        RefundapplyqueryDto refundapplyqueryDto = responseObject.getData();
        User user = userService.getCurrentUser();
        //根据美团标识，比较用户
        user = userService.checkMeituanUser(user, refundapplyqueryDto.getMtDriverId());
        RefundableInfoqueryDto refundableInfoqueryDto = new RefundableInfoqueryDto();
        List<RefundableInfoqueryDto.RefundItemParam> itemParamList = new ArrayList<>();
        for (RefundapplyqueryDto.refundItems items : refundapplyqueryDto.getRefundItems()) {
            RefundableInfoqueryDto.RefundItemParam itemParam = new RefundableInfoqueryDto.RefundItemParam();
            itemParam.setRefundType(items.getType());
            itemParam.setTradeNo(items.getTradeNo());
            itemParamList.add(itemParam);
        }
        refundableInfoqueryDto.setMtDriverId(refundapplyqueryDto.getMtDriverId());
        refundableInfoqueryDto.setRefundItems(itemParamList);
        //查询该用户可退信息
        RefundableInfoDto infoDto = userService.checkMeituanIsRefund(user, refundableInfoqueryDto);
        RefundapplyResultDto resultDto=  meituanRefundChargeOrderService.refundapply(user,infoDto,refundapplyqueryDto);
        logger.warn("美团申请id:{}供应商侧退款结果:{}", user.getId(), JSON.toJSONString(resultDto));
        if(Objects.isNull(resultDto)){
            //返回结果为null，返回异常
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_REFUNDAPPLY_ERROR);
        }

        return success(resultDto);
    }


    /**
     * 线下退款版
     * 查询可退款信息（美团侧缴纳部分）
     * ⽤户线下退款结果推送
     *
     */

    @ApiOperation(value = "⽤户线下退款结果推送", notes = "线下退款-⽤户线下退款结果推送")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/offlinerefundresultsync", method = RequestMethod.POST)
    public ResponseObject offlinerefundresultsync(@RequestBody @Valid ResponseObject<RefundOfflineResultFindDto> responseObject) {
        //接⼝描述：⽤户线下退款结果推送
        //调⽤场景：当⽤户与电池的绑定关系发⽣变更（借、换、还）时，将⽤户最新的绑定关系推送给美团
        //接⼝描述：⽤户线下从美团APP，跳转H5页面，填好数据，提交到后台线下申请退款
        RefundOfflineResultFindDto resultFindDto = responseObject.getData();
        User user = userService.getCurrentUser();
        //根据美团标识，比较用户
        user = userService.checkMeituanUser(user, resultFindDto.getMtDriverId());
        //线下申请退款
        RefundOfflineResultsyncDto resultsyncDto= meituanRefundChargeOrderService.findofflinerefundApplyResult(user,resultFindDto);

        return success(resultsyncDto);
    }


    @ApiOperation(value = "⽤户线下发起退款申请", notes = "线下退款-⽤户线下发起退款申请")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/offlinerefundApplysync", method = RequestMethod.POST)
    public ResponseObject offlinerefundApplysync(@RequestBody @Valid ResponseObject<RefundOfflineApplyDto> responseObject) {
        //接⼝描述：⽤户线下从美团APP，跳转H5页面，填好数据，提交到后台线下申请退款
        RefundOfflineApplyDto offlineApplyDto = responseObject.getData();
        User user = userService.getCurrentUser();
        //根据美团标识，比较用户
        user = userService.checkMeituanUser(user, offlineApplyDto.getMtDriverId());
        //线下申请退款
        RefundOfflineResultsyncDto resultsyncDto= meituanRefundChargeOrderService.offlinerefundApply(user,offlineApplyDto);

        return success(resultsyncDto);
    }

}
