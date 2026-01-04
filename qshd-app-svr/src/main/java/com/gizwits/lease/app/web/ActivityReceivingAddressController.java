package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.gizwits.lease.activity.entity.ActivityReceivingAddress;
import com.gizwits.lease.activity.service.ActivityReceivingAddressService;
import com.gizwits.lease.station.dto.UserDto;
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


@RestController
@EnableSwagger2
@Api(description = "抽奖地址添加")
@RequestMapping("/app/adds")
public class ActivityReceivingAddressController extends BaseController {

    @Autowired
    private ActivityReceivingAddressService activityReceivingAddressService;


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "添加地址",notes = "添加地址",consumes = "application/json")
    @RequestMapping(value = "/addAddr",method = RequestMethod.POST)
    public ResponseObject addAddr(@RequestBody @Valid RequestObject<ActivityReceivingAddress> requestObject){
        ActivityReceivingAddress activityReceivingAddress = requestObject.getData();
        activityReceivingAddress.setIsDeleted(0);
        return success(activityReceivingAddressService.insert(activityReceivingAddress));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "修改地址",notes = "修改地址",consumes = "application/json")
    @RequestMapping(value = "/updaAddr",method = RequestMethod.POST)
    public ResponseObject updaAddr(@RequestBody @Valid RequestObject<ActivityReceivingAddress> requestObject){
        ActivityReceivingAddress activityReceivingAddress = requestObject.getData();
        return success(activityReceivingAddressService.updateById(activityReceivingAddress));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "查询地址",notes = "查询地址",consumes = "application/json")
    @RequestMapping(value = "/getAdds",method = RequestMethod.POST)
    public ResponseObject getAdds(@RequestBody @Valid RequestObject<ActivityReceivingAddress> requestObject){
        ActivityReceivingAddress activityReceivingAddress = requestObject.getData();
        activityReceivingAddress = activityReceivingAddressService.selectOne(new EntityWrapper<ActivityReceivingAddress>()
                .eq("user_id",activityReceivingAddress.getUserId()));
        return success(activityReceivingAddress);
    }
}
