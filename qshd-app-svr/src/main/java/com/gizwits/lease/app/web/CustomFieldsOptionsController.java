package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.customfieldsoptions.service.CustomFieldsOptionsService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Title: CustomFieldsOptionsController
 * @Description: Udesk自定义问题类型
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/16 14:13
 */
@RestController
@RequestMapping("/app/udesk/customfields")
public class CustomFieldsOptionsController extends BaseController {
    @Autowired
    private CustomFieldsOptionsService customFieldsOptionsService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取Udesk所问题类型列表", notes = "问题类型列表", consumes = "application/json")
    @RequestMapping(value = "/listAllCustomType", method = RequestMethod.POST)
    public ResponseObject listAllCustomType() {
        return success(customFieldsOptionsService.getAllCustomType());
    }

}
