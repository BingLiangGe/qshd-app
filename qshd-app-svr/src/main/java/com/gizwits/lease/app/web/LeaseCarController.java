package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.leasecar.dto.BindCarDTO;
import com.gizwits.lease.leasecar.dto.CreateLeaseCarOrderDTO;
import com.gizwits.lease.leasecar.dto.GetLeaseCarSetMealDTO;
import com.gizwits.lease.leasecar.service.LeaseCarService;
import io.swagger.annotations.ApiImplicitParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


/**
 * 车电租赁
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-07 11:06:59
 */
@RestController
@RequestMapping("/app/leasecar")
public class LeaseCarController extends BaseController {

    @Autowired
    private LeaseCarService leaseCarService;


    /**
     * 根据所属城市 获取车电套餐信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 17:16
     **/
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getLeaseCarSetMeal", method = RequestMethod.POST)
    public ResponseObject getLeaseCarSetMeal(@RequestBody @Valid RequestObject<GetLeaseCarSetMealDTO> requestObject){
        return success(leaseCarService.getLeaseCarSetMeal(requestObject.getData()));
    }


    /**
     * 根据所属城市 获取车电套餐列表
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 17:16
     **/
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/queryLeaseCarDetailsList", method = RequestMethod.POST)
    public ResponseObject queryLeaseCarDetailsList(@RequestBody @Valid RequestObject<GetLeaseCarSetMealDTO> requestObject){
        return success(leaseCarService.queryLeaseCarDetailsList(requestObject.getData()));
    }


    /**
     * 获取车辆详情
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 17:16
     **/
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/queryLeaseCarDetails", method = RequestMethod.POST)
    public ResponseObject queryLeaseCarDetails(@RequestBody @Valid RequestObject<Integer> requestObject){
        return success(leaseCarService.queryLeaseCarDetails(requestObject.getData()));
    }


    /**
     * 获取我的租约信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 17:16
     **/
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getMyLeaseCarContract", method = RequestMethod.POST)
    public ResponseObject getMyLeaseCarContract(){
        return success(leaseCarService.getMyLeaseCarContract());
    }


    /**
     * 检查当前用户的车电租赁状态
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 17:16
     * @return int 0=无车电租赁、1=有车电租赁、2=有车电租赁、且已逾期
     **/
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/checkLeaseCarContractStatus", method = RequestMethod.POST)
    public ResponseObject checkLeaseCarContractStatus(){
        return success(leaseCarService.checkLeaseCarContractStatus());
    }


    /**
     * 创建租车订单【返回订单号】
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 17:16
     **/
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/createLeaseCarOrder", method = RequestMethod.POST)
    public ResponseObject createLeaseCarOrder(@RequestBody @Valid RequestObject<CreateLeaseCarOrderDTO> requestObject){
        return success(leaseCarService.createLeaseCarOrder(requestObject.getData()));
    }


    /**
     * 绑定车辆（临时过渡接口）-- TODO 无需登录
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 17:16
     **/
    @RequestMapping(value = "/bindCar", method = RequestMethod.POST)
    public ResponseObject bindCar(@RequestBody @Valid BindCarDTO dto){
        return success(leaseCarService.bindCar(dto));
    }


}
