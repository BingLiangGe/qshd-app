package com.gizwits.lease.meituan.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.meituan.dto.PaymentInfoSyncDto;
import com.gizwits.lease.meituan.dto.PaymentInfoSyncResultQueryDto;
import com.gizwits.lease.meituan.entity.MeituanWalletChargeOrder;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
public interface MeituanWalletChargeOrderService extends IService<MeituanWalletChargeOrder> {
    /**
     * ⽤户缴费信息推送
     * @param paymentInfoSyncDto
     */
    ResponseObject paymentInfoSync(PaymentInfoSyncDto paymentInfoSyncDto);
    /**
     * 缴费信息结果查询
     * @param paymentInfoSyncResultQueryDto
     */
    ResponseObject paymentInfoSyncResultQuery(PaymentInfoSyncResultQueryDto paymentInfoSyncResultQueryDto);
    /**
     * 查询⽤户已购买押⾦/租⾦订单列表
     * @param requestJsonObject
     */
    ResponseObject queryTradeOrderList(JSONObject requestJsonObject);
	
}
