package com.gizwits.lease.device.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.order.dto.OffLineOrderResultDto;
import com.gizwits.lease.order.service.OrderBaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.ohmynoti.controller
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-12 10:29
 * @Description: 用户在借订单指令或者下发了还订单指令之后柜子离线了，间隔了若干时间之后柜子上报了订单结果
 */
@Slf4j
@RestController
@EnableSwagger2
@Api(description = "电池柜")
@RequestMapping("/app/order/cabinet")
public class CabinetOffLineOrderSyncController extends BaseController {

    Logger logger = LoggerFactory.getLogger (CabinetOffLineOrderSyncController.class);

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    OrderBaseService orderBaseService;



    @Autowired
    DeviceService deviceService;

        @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
        @ApiOperation(value = "柜子上报扫码换电离线订单结果", notes = "柜子上报扫码换电离线订单结果orderInOrOutType 0 代表借订单 1代表归还订单  OrderInOrOutType.java", consumes = "application/json")
        @PostMapping("/list")
        public ResponseObject reportOffLineOrderListResult(@RequestBody @Valid RequestObject<OffLineOrderResultDto> requestObject) {
            Long beginTime = System.currentTimeMillis();
            OffLineOrderResultDto orderResultDto = requestObject.getData ();
            if ("qshd".equals (requestObject.getVersion ())&&"cabinet2.0".equals (requestObject.getAppKey ())){
                orderBaseService.syncCabinet2OrderResult (orderResultDto);
            }else if ("qshd".equals (requestObject.getVersion ())&&"cabinet2.0_dms".equals (requestObject.getAppKey ())){//运营人员订单结果上报
                deviceService.syncCabinet2ReportCtrlBatteryResult (orderResultDto);
            } else {
                orderBaseService.syncOffLineOrder (orderResultDto);
            }
            Long endTidme = System.currentTimeMillis();
            logger.info("柜子上报离线订单结果处理耗时【{}】毫秒:",(endTidme-beginTime));
            return success();
    }

}
