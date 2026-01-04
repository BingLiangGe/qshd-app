package com.gizwits.lease.meituan.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.activity.service.ActivityService;
import com.gizwits.lease.version.entity.AppVersion;
import com.gizwits.lease.version.service.AppVersionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @author jw
 * @since 2020-02-13
 */
@RestController
@EnableSwagger2
@Api(description = "热门活动接口")
@RequestMapping("/meituan/activity")
public class MeituanActivityController extends BaseController {

    @Autowired
    ActivityService activityService;

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "查询所有热门活动 ")
    @PostMapping(value = "/list")
    public ResponseObject list(){
        return success(activityService.getAllActivity());
    }



}
