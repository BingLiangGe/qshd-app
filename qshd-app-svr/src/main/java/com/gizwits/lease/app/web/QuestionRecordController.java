package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.course.entity.dto.CourseRecordDetailDto;
import com.gizwits.lease.course.entity.dto.CourseRecordDto;
import com.gizwits.lease.course.entity.dto.CourseRecordQueryDto;
import com.gizwits.lease.course.service.CourseRecordService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.questionrecord.service.QuestionRecordService;
import com.gizwits.lease.setting.dto.ChargeSettingListDto;
import com.gizwits.lease.setting.dto.ChargeSettingQueryDto;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @Title: QuestionRecordController
 * @Description: 客服问题类型Controller
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/6 17:42
 */

@RestController
@RequestMapping("/app/question/questionRecord")
public class QuestionRecordController extends BaseController {

    @Autowired
    private QuestionRecordService questionRecordService;

    @Autowired
    private CourseRecordService courseRecordService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取所有问题类型列表", notes = "问题类型列表", consumes = "application/json")
    @RequestMapping(value = "/listType", method = RequestMethod.POST)
    public ResponseObject listAllType() {
        return success(questionRecordService.getAllQuestion());
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "", notes = "根据类型查询对应的内容", consumes = "application/json")
    @RequestMapping(value = "/getContentByQuestionId", method = RequestMethod.POST)
    public ResponseObject getContentByQuestionId(@RequestBody @Valid RequestObject<Integer> requestObject) {
        Integer id = requestObject.getData();
        if (Objects.isNull(id)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        return success(courseRecordService.getContentByQuestionId(id));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "", notes = "根据传入的用户ID获取对应的信息 ", consumes = "application/json")
    @RequestMapping(value = "/getUdeskCustomInfoByUserId", method = RequestMethod.POST)
    public ResponseObject getUdeskCustomInfoByUserId(@RequestBody @Valid RequestObject<Integer> requestObject) {
        Integer userId = requestObject.getData();
        if (Objects.isNull(userId)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        return success(questionRecordService.getUdeskCustomInfoByUserId(userId));
    }

}
