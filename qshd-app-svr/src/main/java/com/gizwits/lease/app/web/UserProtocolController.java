package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.protocol.service.UserProtocolService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zsy
 * @since 2019-03-26
 */
@RestController
@EnableSwagger2
@Api(description = "协议接口")
@RequestMapping("/app/protocol/userProtocol")
public class UserProtocolController extends BaseController {


    @Autowired
    private UserProtocolService userProtocolService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "协议列表", notes = "协议列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject list(@RequestBody @Valid RequestObject<Integer> requestObject) {
        return success(userProtocolService.getUserProtocolDto(requestObject.getData()));

    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户是否同意协议/协议是否更新", notes = "用户是否同意协议/协议是否更新", consumes = "application/json")
    @RequestMapping(value = "/getProtocolStatus", method = RequestMethod.POST)
    public ResponseObject protocolStatus() {
        return success(userProtocolService.protocolStatus());
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更新用户协议记录", notes = "更新用户协议记录", consumes = "application/json")
    @RequestMapping(value = "/protocolRecord", method = RequestMethod.POST)
    public ResponseObject protocolRecord() {
        return success(userProtocolService.updateProtocolRecord());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户协议详情（h5接口）", notes = "用户协议详情（h5接口）", consumes = "application/json")
    @RequestMapping(value = "/protocoldetail", method = RequestMethod.POST)
    public ResponseObject protocolDetail(@RequestBody @Valid RequestObject<Integer> requestObject) {
        return success(userProtocolService.getUserProtocolByType(requestObject.getData()));
    }


}
