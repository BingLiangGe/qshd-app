package com.gizwits.lease.leasecar.service;

import com.gizwits.lease.leasecar.dto.BindCarDTO;
import com.gizwits.lease.leasecar.dto.CreateLeaseCarOrderDTO;
import com.gizwits.lease.leasecar.dto.GetLeaseCarSetMealDTO;
import com.gizwits.lease.leasecar.vo.LeaseCarContractVO;
import com.gizwits.lease.leasecar.vo.LeaseCarModelVO;

import java.util.List;
import java.util.Map;

/**
 * 车电租赁
 *
 * @author Bruce
 * @email tiancaiboshuai@163.com
 * @date 2020-08-07 11:06:59
 */
public interface LeaseCarService {

    /**
     * 根据所属城市 获取车电套餐信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 15:05
     * @param dto
     * @return java.lang.String
     **/
    String getLeaseCarSetMeal(GetLeaseCarSetMealDTO dto);



    /**
     * 根据所属城市 获取车电套餐列表
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 16:07
     * @param dto
     * @return java.util.List<com.gizwits.lease.leasecar.vo.LeaseCarModelVO>
     **/
    List<LeaseCarModelVO> queryLeaseCarDetailsList(GetLeaseCarSetMealDTO dto);


    /**
     * 获取车辆详情
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/07 17:09
     * @param carId
     * @return com.gizwits.lease.leasecar.vo.LeaseCarModelVO
     **/
    LeaseCarModelVO queryLeaseCarDetails(Integer carId);


    /**
     * 获取我的租约信息
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 15:09
     * @return com.gizwits.lease.leasecar.vo.LeaseCarContractVO
     **/
    LeaseCarContractVO getMyLeaseCarContract();


    /**
     * 检查当前用户的车电租赁状态
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/13 19:33
     * @return int 0=无车电租赁、1=有车电租赁、2=有车电租赁、且已逾期
     **/
    int checkLeaseCarContractStatus();


    /**
     * 创建租车订单【返回订单号】
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/10 11:01
     * @param dto
     * @return java.lang.String
     **/
    String createLeaseCarOrder(CreateLeaseCarOrderDTO dto);


    /**
     * 第三方预支付 by 微信 支付宝
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 09:53
     * @param userWalletChargeOrderNo
     * @param payType
     * @return java.util.Map<java.lang.String,java.lang.Object>
     **/
    Map<String, Object> prePay(String userWalletChargeOrderNo, Integer payType);


    /**
     * 车电租赁 第三方支付回调通知
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 11:05
     * @param userWalletChargeOrderNo
     * @param tradeNo
     * @param notifySource
     * @return boolean
     **/
    boolean payNotify(String userWalletChargeOrderNo, String tradeNo, String notifySource);



    /**
     * 绑定车辆（临时过渡接口）
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/08/11 16:00
     * @param dto
     * @return java.lang.String
     **/
    String bindCar(BindCarDTO dto);



}

