package com.gizwits.lease.app.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.course.entity.CourseRecord;
import com.gizwits.lease.course.entity.dto.CourseRecordDetailDto;
import com.gizwits.lease.course.service.CourseRecordService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Objects;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author jw
 * @since 2020-05-06
 */
@RestController
@RequestMapping("/app/courseRecord")
public class CourseRecordController extends BaseController {

    @Autowired
    private CourseRecordService courseRecordService;

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取置顶教程问题 ")
    @PostMapping(value = "/getTopCourseRecord")
    public ResponseObject getTopCourseRecord(@RequestBody @Valid RequestObject<Integer> requestObject){
        Integer type = requestObject.getData();
        if(Objects.isNull(type)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        return success(courseRecordService.getTopCourseRecord(type));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "分页列表", notes = "分页列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<Page<CourseRecord>> list(@RequestBody @Valid RequestObject<Pageable<CourseRecord>> requestObject) {
        Pageable<CourseRecord> courseRecordPageable = requestObject.getData();
        Page<CourseRecord> page = courseRecordService.getCourseRecordList(courseRecordPageable);
        return success(page);
    }

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取教程问题详情")
    @PostMapping(value = "/getCourseRecordDetail")
    public ResponseObject getCourseRecordDetail(@RequestBody @Valid RequestObject<Integer> requestObject){
        Integer id = requestObject.getData();
        if(Objects.isNull(id)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        return success(courseRecordService.getCourseRecordDetail(id));
    }

    @ApiImplicitParam(paramType = "header",name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更新教程问题的状态")
    @PostMapping(value = "/updateCourseRecordStatus")
    public ResponseObject updateCourseRecordStatus(@RequestBody @Valid RequestObject<CourseRecordDetailDto> requestObject){
        Integer id = requestObject.getData().getId();

        if(Objects.isNull(id)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        courseRecordService.updateCourseRecordStatus(requestObject.getData());
        return success();
    }
	
}
