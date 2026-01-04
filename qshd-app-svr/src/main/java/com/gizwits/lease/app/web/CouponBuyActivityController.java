package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.coupon.dto.CouponBuyActivityDTO;
import com.gizwits.lease.coupon.service.CouponBuyActivityService;
import com.gizwits.lease.user.dto.TokenDto;
import io.swagger.annotations.ApiImplicitParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * 购买优惠券活动
 *
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/06/02 10:07
 */
@RestController
@RequestMapping(value = "/app/couponBuyActivity")
public class CouponBuyActivityController extends BaseController {

    @Autowired
    private CouponBuyActivityService couponBuyActivityService;


    /**
     * 获取活动倒计时（毫秒）
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 10:50
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject<java.lang.Long>
     **/
    @RequestMapping(value = "/getActivityCountdown", method = RequestMethod.POST)
    public ResponseObject<Long> getActivityCountdown(@RequestBody ResponseObject<CouponBuyActivityDTO> dto){
        return couponBuyActivityService.getActivityCountdown(dto.getData());
    }


    /**
     * 发送验证码
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/28 18:21
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject
     **/
    @RequestMapping(value = "/sendSmsVerify", method = RequestMethod.POST)
    public ResponseObject sendSmsVerify(@RequestBody ResponseObject<CouponBuyActivityDTO> dto) {
        return couponBuyActivityService.sendSmsVerify(dto.getData());
    }


    /**
     * 登录
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/02 16:02
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject<com.gizwits.lease.user.dto.TokenDto>
     **/
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ResponseObject<TokenDto> login(@RequestBody ResponseObject<CouponBuyActivityDTO> dto){
        return couponBuyActivityService.login(dto.getData());
    }


    /**
     * 创建 优惠券购买订单   【返回订单号】
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/05/28 21:02
     * @param dto
     * @return com.gizwits.boot.base.ResponseObject
     **/
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/createCouponBuyOrder", method = RequestMethod.POST)
    public ResponseObject<String> createCouponBuyOrder(@RequestBody ResponseObject<CouponBuyActivityDTO> dto) {
        return couponBuyActivityService.createCouponBuyOrder(dto.getData());
    }


}
