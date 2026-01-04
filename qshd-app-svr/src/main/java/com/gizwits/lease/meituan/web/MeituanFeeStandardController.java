package com.gizwits.lease.meituan.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.fee.dto.FeeStandardAreaDto;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.wallet.dto.DepositOrderQuery;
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

/**
 * <p>
 * APP收费模式 前端控制器
 * </p>
 *
 */
@RestController
@EnableSwagger2
@Api(description = "收费标准")
@RequestMapping("/meituan/feeStandard")
public class MeituanFeeStandardController extends BaseController {

    @Autowired
    private FeeStandardService feeStandardService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "收费城市月卡列表", notes = "收费城市月卡列表", consumes = "application/son")
    @RequestMapping(value = "/byArea", method = RequestMethod.POST)
    public ResponseObject byArea(@RequestBody @Valid RequestObject<FeeStandardAreaDto> requestObject) {
        return success(feeStandardService.detail(requestObject.getData().getProvince(), requestObject.getData().getCity()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "收费城市押金列表", notes = "收费城市押金列表", consumes = "application/son")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject list() {
        return success(feeStandardService.selectList(new EntityWrapper<FeeStandard>().eq("is_deleted",false)));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "通过ID查找押金列表（包括延缴押金）", notes = "通过ID查找押金列表（包括延缴押金）", consumes = "application/son")
    @RequestMapping(value = "/byFeeStandardId", method = RequestMethod.POST)
    public ResponseObject byFeeStandardId(@RequestBody @Valid RequestObject<DepositOrderQuery> requestObject) {
        return success(feeStandardService.byFeeStandardId(requestObject.getData()));
    }

}
