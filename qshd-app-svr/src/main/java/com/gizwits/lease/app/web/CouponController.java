package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.coupon.dto.CouponDataDto;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.CouponKeyService;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.coupon.service.InviterRuleService;
import com.gizwits.lease.coupon.vo.CouponKeyVo;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.integral.TitleService;
import com.gizwits.lease.integral.dto.ReturnDto;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.integral.entity.Title;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.dto.UserForRegisterDto;
import com.gizwits.lease.user.dto.UserGiveMoneyDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.IntegralUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.io.IOException;
import java.util.*;

/**
 * Created by fuzball on 2018/8/10.
 */
@EnableSwagger2
@Api(description = "提供操作优惠券兑换接口")
@RestController
@RequestMapping(value = "/app/coupon")
public class CouponController extends BaseController {
    @Autowired
    private CouponKeyService couponKeyService;

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private UserService userService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private InviterInfoService inviterInfoService;

    @Autowired
    private RecordService recordService;

    @Autowired
    private TitleService titleService;

    @Autowired
    private InviterRuleService inviterRuleService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "兑换优惠券", notes = "兑换优惠券", consumes = "application/json")
    @RequestMapping(value = "/exchange", method = RequestMethod.POST)
    public ResponseObject exchange(@RequestBody @Valid RequestObject<CouponKeyVo> requestObject){
        User user = userService.getCurrentUser();
        boolean bol = couponKeyService.ExchangeKey(requestObject.getData(),user);
        return success(bol);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "优惠券列表", notes = "优惠券列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<Page<CouponDataDto>> list(@RequestBody @Valid RequestObject<Pageable<CouponDataDto>> requestObject){
        
        return success(couponDataService.listPage(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "使用优惠券", notes = "使用优惠券", consumes = "application/json")
    @RequestMapping(value = "/used", method = RequestMethod.POST)
    public ResponseObject used(@RequestBody @Valid RequestObject<CouponDataDto> requestObject){

        return success(couponDataService.used(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "轮询是否有需要提示用户", notes = "轮询是否有需要提示用户", consumes = "application/json")
    @RequestMapping(value = "/couponReturn", method = RequestMethod.POST)
    public ResponseObject<Map<String,Object>> couponReturn(@RequestBody @Valid RequestObject<CouponDataDto> requestObject) throws IOException {
        Map<String,Object> map = new HashMap<>();
        // 得到是否有返券 并保存到map
        TimePackageOrder timePackageOrder = new TimePackageOrder();
        EntityWrapper<TimePackageOrder> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("status", OrderStatus.PAYED.getCode())
                .gt("valid_time", new Date())
                .eq("user_id", requestObject.getData().getUserId())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        timePackageOrder = timePackageOrderService.selectOne(entityWrapper);
        //如果不为空，则修改该卡状态为激活
        if (Objects.nonNull(timePackageOrder)) {//旧数据兼容
            if (timePackageOrder.getActiveStatus().equals(TimePackageOrderActiveStatus.EXPIRED.getCode())) {
                timePackageOrder.setActiveStatus(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                timePackageOrder.setActiveTime(timePackageOrder.getPayTime());
                timePackageOrderService.updateById(timePackageOrder);
            }
        }
        Integer integer = couponKeyService.couponReturn(requestObject.getData());
//        map.put("couponReturn",integer);

        //得到是否有获得积分 或 升级信息
//        List<Record> list = recordService.selectList(new EntityWrapper<Record>()
//                .eq("user_id",requestObject.getData().getUserId())
//                .eq("status",0)
//                .eq("push",0));
//        List<ReturnDto> dtoList = new ArrayList<>();
//        if(list.size() > 0){
//            for(Record record : list){
//                ReturnDto returnDto = new ReturnDto();
//                returnDto.setId(record.getId());
//                returnDto.setChange(record.getChange().intValue());
//                returnDto.setTrue(record.isTrue());
//                dtoList.add(returnDto);
//            }
//        }
//        map.put("record",dtoList);

        return success(map);
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "修改返点卷状态为已领用", notes = "修改返点卷状态为已领用", consumes = "application/json")
    @RequestMapping(value = "/updateCouponReturn", method = RequestMethod.POST)
    public ResponseObject updateCouponReturn(@RequestBody @Valid RequestObject<CouponDataDto> requestObject){
        return success(couponKeyService.updateCouponReturn(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "当前用户返点卷总数", notes = "当前用户返点卷总数(接口废弃，改用couponReturnList接口返回count)", consumes = "application/json")
    @RequestMapping(value = "/couponRtrunCount", method = RequestMethod.POST)
    public ResponseObject couponRtrunCount(@RequestBody @Valid RequestObject<CouponDataDto> requestObject){
        return success(couponDataService.couponRtrunCount(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "当前用户返点集合", notes = "当前用户返点集合", consumes = "application/json")
    @RequestMapping(value = "/couponReturnList", method = RequestMethod.POST)
    public ResponseObject couponReturnList(@RequestBody @Valid RequestObject<CouponDataDto> requestObject){
        return success(couponDataService.couponReturnList(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "老带新/站长拉新 优惠券绑定新用户", notes = "老老带新/站长拉新 优惠券绑定新用户", consumes = "application/json")
    @RequestMapping(value = "/inviterInfo", method = RequestMethod.POST)
    public ResponseObject inviterInfo(@RequestBody @Valid RequestObject<Integer> requestObject){
        return success(inviterInfoService.saveInviterInfo(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "老带新老用户的用户名", notes = "老带新老用户的用户名", consumes = "application/json")
    @RequestMapping(value = "/getOldUser", method = RequestMethod.POST)
    public ResponseObject getOldUser(){
        return success(inviterInfoService.getOldUser());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "已邀请人数、邀请人昵称", notes = "已邀请人数、邀请人昵称", consumes = "application/json")
    @RequestMapping(value = "/getCountUser", method = RequestMethod.POST)
    public ResponseObject getCountUser(){
        return success(inviterInfoService.getCountUser());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "邀请详情", notes = "邀请详情", consumes = "application/json")
    @RequestMapping(value = "/getInviterDetails", method = RequestMethod.POST)
    public ResponseObject getInviterDetails(@RequestBody @Valid RequestObject<Pageable<Integer>> requestObject){
        Pageable<Integer> data = requestObject.getData();
        return success(inviterInfoService.getInviterDetails(data));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "邀请详情数量", notes = "邀请详情数量", consumes = "application/json")
    @RequestMapping(value = "/getInviterDetailsCount", method = RequestMethod.POST)
    public ResponseObject getInviterDetailsCount(){
        return success(inviterInfoService.getInviterDetailsCount());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "分享邀请规则", notes = "分享邀请规则", consumes = "application/json")
    @RequestMapping(value = "/getInviterRule", method = RequestMethod.POST)
    public ResponseObject getInviterRule(){
        return success(inviterRuleService.list());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户领券(活动)", notes = "用户领券（活动）", consumes = "application/json")
    @RequestMapping(value = "/getCouponByUser", method = RequestMethod.POST)
    public ResponseObject getCouponByUser(){
        HashMap<String, Object> map = couponKeyService.getCouponByUser();
        return success(map);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "返回用户领取状态 true 已领取，false 未领取", notes = "返回用户领取状态", consumes = "application/json")
    @RequestMapping(value = "/getCouponStatus", method = RequestMethod.POST)
    public ResponseObject getCouponStatu(){
        boolean flag = couponKeyService.getCouponStatu();
        return success(flag);
    }


    @ApiOperation(value = "红包分享的详情数据", notes = "红包分享的详情数据", consumes = "application/json")
    @RequestMapping(value = "/givedetail", method = RequestMethod.POST)
    public ResponseObject getGiveCouponDetail(@RequestBody @Valid RequestObject<String> requestObject){
        return success(couponKeyService.getGiveCouponDetail(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "分享红包领取", notes = "注册、登录、领取红包", consumes = "application/json")
    @RequestMapping(value = "/givemoney", method = RequestMethod.POST)
    public ResponseObject getReceiveMoney(@RequestBody @Valid RequestObject<UserGiveMoneyDto> requestObject){

        return success(couponKeyService.getReceiveMoney(requestObject.getData()));
    }

}
