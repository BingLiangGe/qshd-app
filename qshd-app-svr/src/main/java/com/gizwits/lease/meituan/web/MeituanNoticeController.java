package com.gizwits.lease.meituan.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.notice.dto.NoticePageQueryDto;
import com.gizwits.lease.notice.service.NoticeService;
import com.gizwits.lease.reason.service.ReasonOptionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

@Slf4j
@RestController
@EnableSwagger2
@Api(description = "APP公告接口")
@RequestMapping("/meituan/notice")
public class MeituanNoticeController extends BaseController {


    @Autowired
    private NoticeService noticeService;

    @Autowired
    private ReasonOptionService reasonOptionService;

    @ApiOperation(value = "返回公告列表", notes = "返回公告列表")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getNotice", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject getNotice(@RequestBody @Valid RequestObject<Pageable<NoticePageQueryDto>> requestObject) {
        return success(noticeService.getNotice(requestObject.getData()));
    }

    @ApiOperation(value = "开城巨惠活动配置", notes = "开城巨惠活动配置", consumes = "application/json")
    @RequestMapping(value = "/getopencityconfig", method = RequestMethod.POST)
    public ResponseObject getOpenCityConfig(@RequestBody @Valid RequestObject<String> requestObject){
        String data = requestObject.getData();
        return success(reasonOptionService.getOpenCity(data));
    }
}
