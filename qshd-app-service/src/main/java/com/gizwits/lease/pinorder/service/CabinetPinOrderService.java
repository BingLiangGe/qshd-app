package com.gizwits.lease.pinorder.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.pinkey.entity.CabinetPinKey;
import com.gizwits.lease.pinorder.entity.CabinetPinOrder;
import com.gizwits.lease.pinorder.entity.dto.*;
import io.swagger.models.auth.In;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author micheal
 * @since 2018-12-05
 */
public interface CabinetPinOrderService extends IService<CabinetPinOrder> {

    /**
     *  根据mac、pinKey 返回 DeviceBatteryResDto
     * @param mac
     * @param pinKey
     * @return
     */
    CheckPinOrderBarSnDto getCabinetPinOrderByMacAndKey(String mac, Integer pinKey);



    /**
     * 柜子上线同步pin订单
     * @param cabinetPinOrderListDto
     */
    void reportPinOrderListResult(CabinetPinOrderListDto  cabinetPinOrderListDto);

    /**
     * 根据柜子上报的pinKey 完善订单信息
     * @param cabinetMac
     * @param pinKey
     * @return
     */
    CabinetPinOrder getCabinetPinOrder(String cabinetMac,Integer pinKey);

    CabinetPinOrder getCabinetPinOrderByOrderNo(String cabinetMac,String borrowNo) ;


    /**
     * 根据用户id 获取用户最近一次pin 码领用的记录信息
     * @param user_id
     * @return
     */
     CabinetPinOrder getUserAlreadyUsedLastCabinetPinOrderByUserId(Integer user_id);

    /**
     * 根据用户id获取用户最后一个pin 码的领用记录
     * 用户用户换电过程的时候调用是否需要校验电池条码
     * @param user_id
     * @return
     */
    CabinetPinOrder getUserAlreadyUsedLastCabinetPinCodeOrderByUserId(Integer user_id);



    Page<PinOrderListPageDto> getPinOrderListPage(Pageable<PinOrderQueryDto> pinOrderPageQueryDto);

//    PinKeyResultResponseDto reportPinkeyExChangeResult(PinKeyResultDto pinKeyResultDto);

    /**
     * 在线PIN码换电，更新订单结果和已消费
     */
    void UpdatePinOrderOnlineResult(Device device, Integer pinkey, BoliweiCtrlResponseParam param, String remandOrderNo, String borrowOrderNO);


    /**
     * 根据用户归还的订单号获取用户已经领用的二维码或者pin 码订单
     * @param returnOrderNo
     * @return
     */
    CabinetPinOrder getUserAlreadyUsedPinOrderByRetrunOrderNo(String returnOrderNo);

    /**
     * 根据归还的订单号获取已经消费的二维码
     * @param returnOrderNo
     * @return
     */
    CabinetPinOrder getUserConsumedPinOrderByRetrunOrderNo(String returnOrderNo);

    CabinetPinOrder getPinOrderByRetrunOrderNo(String returnOrderNo,Integer userId);

    CabinetPinOrder getPinCodeOrderByPinCodeId(Integer pinCodeId);



    /**
     * 获取已经消费的pin 码订单记录
     * @param cabinetMac
     * @param pinKey
     * @return
     */
     CabinetPinOrder getConsumedCabinetPinOrder(String cabinetMac, Integer pinKey);
}
