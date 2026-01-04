package com.gizwits.lease.meituan.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.version.entity.AppVersion;
import com.gizwits.lease.version.service.AppVersionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * app版本记录表 前端控制器
 * </p>
 *
 * @author chwang
 * @since 2018-01-23
 */
@RestController
@EnableSwagger2
@Api(description = "app版本接口")
@RequestMapping("/meituan/appVersion")
public class MeituanAppVersionController extends BaseController {

    @Autowired
    private AppVersionService appVersionService;

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "最新app版本 ")
    @PostMapping(value = "/newVersion")
    public ResponseObject newVersion(@RequestBody @Valid RequestObject<String> requestObject){
//        String appVersion = requestObject.getData();
//        // 的到当前版本
//        AppVersion appv = appVersionService.selectOne(new EntityWrapper<AppVersion>().eq("version",appVersion));
//
//        if(Objects.nonNull(appv)){
//// 查询大于当前版本的版本列表
//            List<AppVersion> list = appVersionService.selectList(new EntityWrapper<AppVersion>()
//                    .gt("id",appv.getId())
//                    .eq("is_deleted",0)
//                    .orderBy("ctime",false));
//            boolean isCompulsory = false;
//            // 循环验证是否有强制更新版本
//            for(AppVersion av : list){
//                // 如果有 设置返回为强制更新
//                if(av.isCompulsory()){
//                    isCompulsory =  true;
//                    continue;
//                }
//            }
//            if(!list.isEmpty()){
//                // 得到最新一条版本信息
//                appv = list.get(0);
//                if(isCompulsory){
//                    appv.setCompulsory(isCompulsory);
//                }
//            }
//        }
//
//        return success(appv);
        String params = requestObject.getData();
        if(StringUtils.isEmpty(params)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        String[] param = params.split(",");

        String version = null;
        Integer type = 1;
        if(param.length<2){
            version = param[0];
        }else{
            version = param[0];
            type = Integer.valueOf(param[1]);
        }
        List<AppVersion> list = appVersionService.selectList(new EntityWrapper<AppVersion>()
                .gt("version", version)
                .eq("is_deleted",0)
                .eq("type",type)
                .orderBy("version", false));
        if(!list.isEmpty()){
            return success(list.get(0));
        }else{
            return success();
        }
    }

}
