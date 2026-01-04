package com.gizwits.lease.app.web;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.UserBindDeviceService;
import com.gizwits.lease.device.vo.*;
import com.gizwits.lease.fee.dto.FeeStandardDto;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.product.dto.AppProductDataPointDto;
import com.gizwits.lease.product.entity.ProductDataPoint;
import com.gizwits.lease.product.service.ProductDataPointService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;

/**
 * Created by GaGi on 2017/8/4.
 */
@EnableSwagger2
@Api(description = "提供设备控制接口")
@RestController
@RequestMapping("/app/device")
public class DeviceController extends BaseController {
    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    private ProductDataPointService productDataPointService;

    @Autowired
    private UserBindDeviceService userBindDeviceService;

    @Autowired
    private FeeStandardService feeStandardService;

    Logger logger = LoggerFactory.getLogger("micehal---DeviceController");

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "发送控制指令", consumes = "application/json")
    @PostMapping("/fire")
    public ResponseObject<Boolean> fire(@RequestBody @Valid RequestObject<DeviceForFireDto> requestObject) {
        DeviceForFireDto dto = requestObject.getData();
        if (ParamUtil.isNullOrEmptyOrZero(requestObject.getData().getAttrs())) {
            return success(deviceService.remoteDeviceControl(dto.getSno(), dto.getName(), dto.getValue()));
        } else {
            return success(deviceService.remoteDeviceControl(dto.getSno(), dto.getAttrs()));
        }
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取控制指令", consumes = "application/json")
    @PostMapping("/get/dataPoint")
    public ResponseObject<Boolean> getDataPoint(@RequestBody @Valid RequestObject<AppProductDataPointDto> requestObject) {
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "刷新页面获取设备详情，userToken,productKey等信息", consumes = "application/json")
    @PostMapping("/intoDevicePage")
    @DefaultVersion()
    public ResponseObject<DeviceWebSocketVo> intoDevicePage(@RequestBody @Valid RequestObject<DevicePageDto> requestObject) {
        DeviceWebSocketVo data = deviceService.getInfoForControlDevice(requestObject.getData());
        return success(data);
    }

    @Version(uri = "/intoDevicePage",version = "1.1")
    public ResponseObject<DeviceWebSocketVo> intoDevicePage2(@RequestBody @Valid RequestObject<DevicePageDto> requestObject) {
        DeviceWebSocketVo data = deviceService.getInfoForControlDevice2(requestObject.getData());
        return success(data);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "刷新页面获取多个设备详情，userToken,productKey等信息", consumes = "application/json")
    @PostMapping("/intoBatchDevicePage")
    public @ResponseBody ResponseObject<BatchDeviceWebSocketVo> intoBatchDevicePage(@RequestBody @Valid RequestObject<BatchDevicePageDto> requestObject) {
        BatchDeviceWebSocketVo data = deviceService.getInfoForControlBatchDevice(requestObject.getData());
        return success(data);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "详情", consumes = "application/json")
    @PostMapping("/detail")
    @DefaultVersion
    public ResponseObject<DeviceForDetailDto> detail(@RequestBody RequestObject<String> requestObject) {
        return success(deviceService.detailForApp(requestObject.getData()));
    }

    @Version(uri = "/detail", version = "boliwei")
    public ResponseObject<DeviceForDetailDto> detailForBoliwei(@RequestBody RequestObject<String> requestObject) {
        DeviceForDetailDto dto = deviceService.detailForApp(requestObject.getData());
        FeeStandardDto feeStandardDto = feeStandardService.detail(dto.getLaunchArea().getProvince(), dto.getLaunchArea().getCity());
        dto.setFeeStandard(feeStandardDto);
        return success(dto);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取产品的数据点", consumes = "application/json")
    @PostMapping("/datapoint")
    public ResponseObject<List<ProductDataPoint>> datapoint(@RequestBody RequestObject<String> requestObject) {
        return success(productDataPointService.getProdcutAllDataPoint(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "绑定设备", consumes = "application/json")
    @PostMapping("/bindDevice")
    public ResponseObject bindDevice(@RequestBody RequestObject<UserBindDeviceDto> requestObject) {

        return success(userBindDeviceService.bindDevice(requestObject.getData()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "解绑设备", consumes = "application/json")
    @PostMapping("/unBinddevice")
    public ResponseObject unBindDevice(@RequestBody RequestObject<String> requestObject) {
        userBindDeviceService.unBindDevice(requestObject.getData());
        return success();
    }
//michea modify
//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "附近设备列表", consumes = "application/json")
    @PostMapping("/position")
    public ResponseObject<List<DeviceDistanceDto>> position(@RequestBody RequestObject<DevicePositionQueryDto> requestObject) {
        return success(deviceService.findByPosition(requestObject.getData()));
    }
//michea modify
//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "附近电池柜列表", consumes = "application/json")
    @PostMapping("/cabinetPosition")
    public ResponseObject<List<DeviceExtCabinetPositionVo>> cabinetPosition(@RequestBody RequestObject<DevicePositionQueryDto> requestObject) {
        List<DeviceExtCabinetPositionVo> list = deviceExtCabinetService.getCabinetPosition(requestObject.getData());
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "电柜详情", consumes = "application/json")
    @PostMapping("/cabinet")
    public ResponseObject<DeviceExtCabinetDto> cabinet(@RequestBody RequestObject<String> requestObject) {
        return success(deviceExtCabinetService.getForApp(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取设备最新状态", notes = "获取设备最新状态", consumes = "application/json")
    @PostMapping("/status")
    public ResponseObject status(@RequestBody @Valid RequestObject<String> requestObject) {
        JSONObject jsonObject = deviceService.getCurrentStatusBySno(requestObject.getData());
        return success(jsonObject);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "站点最近可用柜子", notes = "站点最近可用柜子", consumes = "application/json")
    @PostMapping("/latelyCabinet")
    public ResponseObject latelyCabinet(@RequestBody @Valid RequestObject<String> requestObject) {
        LatelyDeviceDto latelyDeviceDto = deviceService.latelyCabinet(requestObject.getData());
        return success(latelyDeviceDto);
    }


}
