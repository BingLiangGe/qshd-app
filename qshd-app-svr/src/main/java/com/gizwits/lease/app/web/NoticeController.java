package com.gizwits.lease.app.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.BrowserUtil;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.vo.DeviceUsingVo;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.notice.dto.NoticePageQueryDto;
import com.gizwits.lease.notice.service.NoticeService;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.dto.*;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.dto.EarlyEndDto;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.order.vo.AppOrderDetailVo;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.ChargeCardOrderDto;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserChargeCardOrder;
import com.gizwits.lease.user.service.UserChargeCardOrderService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.wallet.dto.DepositOrderQuery;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  公告 前端控制器
 *  </p>
 */
@EnableSwagger2
@Api(description = "小程序公告接口")
@RestController
@RequestMapping("/app/notice")
public class NoticeController extends BaseController {

    @Autowired
    private NoticeService noticeService;

    @ApiOperation(value = "返回公告列表", notes = "返回公告列表")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getNotice", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject getNotice(@RequestBody @Valid RequestObject<Pageable<NoticePageQueryDto>> requestObject) {

        return success(noticeService.getNotice(requestObject.getData()));
    }

    @ApiOperation(value = "返回公告详情", notes = "返回公告详情")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getNoticeDetail", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject getNoticeDetail(@RequestBody @Valid RequestObject<Integer> requestObject) {

        return success(noticeService.getNoticeDetail(requestObject.getData()));
    }



}
