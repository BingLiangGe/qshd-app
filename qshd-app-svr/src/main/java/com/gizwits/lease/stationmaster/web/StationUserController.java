package com.gizwits.lease.stationmaster.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.Stationmaster.entity.StationmasterCardBag;
import com.gizwits.lease.reason.service.ReasonOptionService;
import com.gizwits.lease.station.dto.*;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.service.StationExtractService;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.station.service.StationmasterActivityService;
import com.gizwits.lease.station.service.StationmasterCardBagService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @author
 * @since 2019-05-24
 */
@Api(value = "站长管理")
@RestController
@RequestMapping("/app/station/user")
public class StationUserController extends BaseController {


    @Autowired
    private StationUserService stationUserService;

    @Autowired
    private StationmasterActivityService stationmasterActivityService;

    @Autowired
    private ReasonOptionService reasonOptionService;

    @Autowired
    private StationExtractService stationExtractService;

    @Autowired
    private StationmasterCardBagService stationmasterCardBagService;

    @ApiOperation(value = "用户注册", notes = "用户注册",consumes = "application/json")
    @RequestMapping(value = "/register",method = RequestMethod.POST)
    public ResponseObject register(@RequestBody @Valid RequestObject<RegisterDto> requestObject ){
        return success(stationUserService.register(requestObject.getData()));
    }

    @ApiOperation(value = "用户登录", notes = "用户登录",consumes = "application/json")
    @RequestMapping(value = "/login",method = RequestMethod.POST)
    public @ResponseBody ResponseObject<StationTokenDto> login(@RequestBody @Valid RequestObject<StationUserLoginDto> requestObject ){
        return success(stationUserService.login(requestObject.getData()));
    }

    @ApiOperation(value = "用户根据openid登录", notes = "用户根据openid登录",consumes = "application/json")
    @RequestMapping(value = "/login/auto",method = RequestMethod.POST)
    public @ResponseBody ResponseObject<StationTokenDto> loginByOpenid(@RequestBody @Valid RequestObject<String> requestObject ){
        String code = requestObject.getData();
        return success(stationUserService.loginByOpenid(code));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户退出登录", notes = "用户退出登录",consumes = "application/json")
    @RequestMapping(value = "/logout",method = RequestMethod.POST)
    public @ResponseBody ResponseObject logout(){
        return success(stationUserService.logout());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "活动详情", notes = "活动详情",consumes = "application/json")
    @RequestMapping(value = "/index",method = RequestMethod.POST)
    public @ResponseBody ResponseObject indexData(@RequestBody @Valid RequestObject<Integer> requestObject ){
        Integer activityId = requestObject.getData();
        return success(stationUserService.getIndexData(activityId));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "活动里的返利详情", notes = "活动里的返利详情",consumes = "application/json")
    @RequestMapping(value = "/detail",method = RequestMethod.POST)
    public ResponseObject detail(@RequestBody @Valid RequestObject<Pageable<ActivityDetailsQueryDto>> requestObject){
        Pageable<ActivityDetailsQueryDto> data = requestObject.getData();
        return success(stationUserService.getInviterDetails(data));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "统计返利", notes = "统计站长已达到返利条件的邀请，加返利金额",consumes = "application/json")
    @RequestMapping(value = "/rebate",method = RequestMethod.POST)
    public @ResponseBody ResponseObject rebate(){
        StationUser user = stationUserService.getCurrentUser();
        stationUserService.rebate(user);
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "生成小程序的二维码", notes = "生成小程序的二维码",consumes = "application/json")
    @RequestMapping(value = "/generatingCode",method = RequestMethod.POST)
    public @ResponseBody ResponseObject generatingCode(@RequestBody @Valid RequestObject<String> requestObject ){
        return success(stationUserService.generatingCode(requestObject.getData()));
    }

    @ApiOperation(value = "短信验证码（绑定）", notes = "短信验证码（绑定）", consumes = "application/json")
    @RequestMapping(value = "/messageCodeBind", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject messageCodeForBind(@RequestBody @Valid RequestObject<String> requestObject) {
        stationUserService.messageCodeForBind(requestObject.getData());
        return success();
    }

    @ApiOperation(value = "注册短信验证码（绑定）", notes = "注册短信验证码（绑定）", consumes = "application/json")
    @RequestMapping(value = "/registerMessageCodeForBind", method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject registerMessageCodeForBind(@RequestBody @Valid RequestObject<String> requestObject) {
        stationUserService.registerMessageCodeForBind(requestObject.getData());
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "站长提现操作", notes = "站长提现操作",consumes = "application/json")
    @RequestMapping(value = "/extract",method = RequestMethod.POST)
    public @ResponseBody ResponseObject extract(@RequestBody @Valid RequestObject<ExtractDto> requestObject ){
        ExtractDto data = requestObject.getData();
        return success(stationUserService.extract(data));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "首页活动列表", notes = "首页活动列表",consumes = "application/json")
    @RequestMapping(value = "/activityList",method = RequestMethod.POST)
    public @ResponseBody ResponseObject getActivityList(@RequestBody @Valid RequestObject<Pageable<ActivityDetailsQueryDto>> requestObject){
        Pageable<ActivityDetailsQueryDto> pageable = requestObject.getData();
        Page<ActivityTimeAndCityDto> page = stationmasterActivityService.getActivityList(pageable);
        return success(page);
    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "站长拉新银行卡、地区下拉框", notes = "站长拉新银行卡、地区下拉框",consumes = "application/json")
    @RequestMapping(value = "/getStationDropdownBoxe",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getReasonOptionByType(@RequestBody @Valid RequestObject<Integer> requestObject){
        return success(reasonOptionService.getStationDropdownBox(requestObject.getData()));
    }

    @ApiOperation(value = "站长拉新 提现列表", notes = "站长拉新 提现列表",consumes = "application/json")
    @RequestMapping(value = "/getExtractList",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getExtractList(@RequestBody @Valid RequestObject<Pageable<StationUserQueryDto>> requestObject){
        Page<StationmasterExtractDto> page = stationExtractService.stationmasterExtractList(requestObject.getData());
        return success(page);
    }

    @ApiOperation(value = "站长更新银行卡", notes = "站长拉银行卡",consumes = "application/json")
    @RequestMapping(value = "/cardUpdate",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject update(@RequestBody @Valid RequestObject<StationmasterCardBag> requestObject){
        return success(stationmasterCardBagService.updateCard(requestObject.getData()));
    }

    @ApiOperation(value = "站长插入银行卡", notes = "站长拉银行卡",consumes = "application/json")
    @RequestMapping(value = "/cardAdd",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject add(@RequestBody @Valid RequestObject<StationmasterCardBag> requestObject){
        return success(stationmasterCardBagService.addCard(requestObject.getData()));
    }

    @ApiOperation(value = "站长银行卡分页列表", notes = "站长拉银行卡",consumes = "application/json")
    @RequestMapping(value = "/updateCard",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject getStationCard(@RequestBody @Valid RequestObject<Integer> requestObject){
        return success(stationmasterCardBagService.stationmasterExtractList(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "提现列表返利金额明细", notes = "提现列表返利金额明细", consumes = "application/json")
    @RequestMapping(value = "/amountdetails", method = RequestMethod.POST)
    public ResponseObject amountDetails(@RequestBody @Valid RequestObject<Pageable<StationUserAmountDetailQueryDto>> requestObject){
        Pageable<StationUserAmountDetailQueryDto> pageable = requestObject.getData();
        return success(stationUserService.amountDetails(pageable));
    }


}
