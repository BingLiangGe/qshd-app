package com.gizwits.lease.integral.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.integral.dto.RecordQueryDto;
import com.gizwits.lease.integral.entity.Record;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;


@RestController
@EnableSwagger2
@Api(description = "APP积分")
@RequestMapping("/app/integral")
public class IntegralController extends BaseController {

    @Autowired
    private RecordService recordService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "列表", notes = "列表", consumes = "application/son")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject<List<Record>> list(@RequestBody @Valid RequestObject<RecordQueryDto> requestObject) {
        List<Record> list = recordService.list(requestObject.getData());
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更新", notes = "更新", consumes = "application/son")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public ResponseObject update(@RequestBody @Valid RequestObject<RecordQueryDto> requestObject) {
        Record record = recordService.selectById(requestObject.getData().getRecordId());
        record.setPush(1);
        return success(recordService.updateById(record));
    }


}
