package com.gizwits.lease.meituan.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.course.service.CourseEnterService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author jw
 * @since 2020-04-29
 */
@RestController
@RequestMapping("/meituan/courseEnter")
public class MeituanCourseEnterController extends BaseController {

    @Autowired
    private CourseEnterService courseEnterService;

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取教程入口 ")
    @PostMapping(value = "/getCourseEnter")
    public ResponseObject getCourseEnter(){
        return success(courseEnterService.getCourseEnter());
    }
	
}
