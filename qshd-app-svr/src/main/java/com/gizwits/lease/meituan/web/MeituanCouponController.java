package com.gizwits.lease.meituan.web;


import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.coupon.dto.CouponDataDto;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.CouponKeyService;
import com.gizwits.lease.coupon.vo.CouponKeyVo;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;


@Slf4j
@RestController
@EnableSwagger2
@Api(description = "美团用户优惠卷接口")
@RequestMapping("/meituan/coupon")
public class MeituanCouponController extends BaseController{

    @Autowired
    private CouponDataService couponDataService;

    @Autowired
    private UserService userService;

    @Autowired
    private CouponKeyService couponKeyService;


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "优惠券列表", notes = "优惠券列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<Page<CouponDataDto>> list(@RequestBody @Valid RequestObject<Pageable<CouponDataDto>> requestObject){

        return success(couponDataService.listPage(requestObject.getData()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "兑换优惠券", notes = "兑换优惠券", consumes = "application/json")
    @RequestMapping(value = "/exchange", method = RequestMethod.POST)
    public ResponseObject exchange(@RequestBody @Valid RequestObject<CouponKeyVo> requestObject){
        User user = userService.getCurrentUser();
        boolean bol = couponKeyService.ExchangeKey(requestObject.getData(),user);
        return success(bol);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "使用优惠券", notes = "使用优惠券", consumes = "application/json")
    @RequestMapping(value = "/used", method = RequestMethod.POST)
    public ResponseObject used(@RequestBody @Valid RequestObject<CouponDataDto> requestObject){

        return success(couponDataService.used(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "当前用户返点集合", notes = "当前用户返点集合", consumes = "application/json")
    @RequestMapping(value = "/couponReturnList", method = RequestMethod.POST)
    public ResponseObject couponReturnList(@RequestBody @Valid RequestObject<CouponDataDto> requestObject){
        return success(couponDataService.appCouponReturnList(requestObject.getData()));
    }
}
