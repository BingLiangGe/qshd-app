package com.gizwits.lease.wallet.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.order.dto.ChargeOrderDto;
import com.gizwits.lease.order.dto.DepositOrderDto;
import com.gizwits.lease.refund.dto.RefundOfflineDto;
import com.gizwits.lease.refund.dto.RefundOfflineUpdateDto;
import com.gizwits.lease.wallet.dto.*;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;

import java.math.BigDecimal;

/**
 * <p>
 * 用户钱包充值单表 服务类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-31
 */
public interface UserWalletChargeOrderService extends IService<UserWalletChargeOrder> {
    /**
     * 创建充值订单
     * @param chargeOrderDto
     * @return
     */
    UserWalletChargeOrder createRechargeOrder(ChargeOrderDto chargeOrderDto);

    UserWalletChargeOrder createDepositOrder(DepositOrderDto depositOrderDto, Integer serviceType);

    UserWalletChargeOrder createDepositOrderByFree(DepositOrderDto depositOrderDto, Integer serviceType);

    JSONObject queryOverdue();

    UserWalletChargeOrder createOverdueOrder(DepositOrderDto depositOrderDto);

    void updateChargeOrderStatus(String chargeOrderNo, Integer toStatus);


    void refundDepositeApply(RefundDepositeOrderDto dto);

    /**
     * 更新充值单
     * @param totalFee
     * @return
     */
    Boolean checkAndUpdateChargeOrder(Double totalFee, String orderNo, Integer payType, String tradeNo);

    void updateChargeOrderStatus(UserWalletChargeOrder userWalletChargeOrder, Integer toStatus);

    /**
     * 充值单列表
     * @param pageable
     * @return
     */
    Page<UserWalletChargeListDto> list(Pageable<UserWalletChargeOrderQueryDto> pageable);

    /**
     * 押金列表
     * @param pageable
     * @return
     */
    Page<DepositListDto> listDeposit(Pageable<DepositQueryDto> pageable);

    /**
     * 押金详情
     * @param chargeOrderNo
     * @return
     */
    DepositListDto depositDetail(String chargeOrderNo);

    /**
     * 退款页面
     * @param chargeOrderNo
     * @return
     */
    RefundDto refundInfo(String chargeOrderNo);

    /**
     * 退款
     * @param chargeOrder
     * @return
     */
    boolean refund(String chargeOrder);

    /**
     * 美团退款押金处理
     * @param chargeOrder
     * @return
     */
    boolean refundMeituan(String chargeOrder);
    /**
     * 订单部分退款
     * @param chargeOrder  退还原订单号
     * @param refundFee    退还金额
     * @param isZhaohui    是否找回电池，如果为找回电池部分退款，状态会修正为 LOSE_REMAND(12,"丢失归还")
     * @return
     */
    boolean refundPart(String chargeOrder, BigDecimal refundFee,boolean isZhaohui);

    /**
     * 所有用户押金总和
     * @return
     */
    Integer getCountAll();

    /**
     * 有押无租用户数
     * @return
     */
    Integer getThereIsNoRent();

    /**
     * 今日新增押金用户数
     * @return
     */
    Integer getNewDepositUsersToday();

    /**
     * 今日退押金用户数
     */
    Integer getUserRefundToday();

    /**
     *
     * @param pageable
     * @return
     */
    Page<ActivityPaymentDto> getActivityPayment(Pageable<ActivityPaymentDto> pageable);

    /**
     * 线下退款申请
     * @param refundOfflineDto
     * @return
     */
    JSONObject refundOrderOffline(RefundOfflineDto refundOfflineDto);

    /**
     * 退款失败，用户重新提交更新银行信息
     * @param refundOfflineUpdateDto
     * @return
     */
    JSONObject refundOrderOfflineupdate(RefundOfflineUpdateDto refundOfflineUpdateDto);

    /**
     * 查询押金线下退款申请所需信息
     * @param chargeOrderNo
     * @return
     */
    JSONObject queryOrderOffline(String chargeOrderNo);

    /**
     * 获取用户城市可退款的押金订单列表
     * @return
     */
    JSONObject getdesipotorderRefundList(String province,String city);

    /**
     * 查看已提交过的退款申请订单列表
     * @return
     */
    JSONObject getApplyorderRefundList();

    /**
     * 建延缴押金服务费订单
     * @return
     */
    UserWalletChargeOrder delayDepositService(DepositOrderQuery depositOrderQuery);
}
