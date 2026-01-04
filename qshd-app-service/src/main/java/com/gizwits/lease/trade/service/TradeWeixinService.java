package com.gizwits.lease.trade.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.gizwits.lease.order.dto.PrePayDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.trade.entity.TradeBase;
import com.gizwits.lease.trade.entity.TradeWeixin;
import com.gizwits.lease.user.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;

/**
 * Created by zhl on 2017/6/30.
 */
public interface TradeWeixinService extends IService<TradeWeixin> {


    ResponseObject getWxJsapipayInfo(String orderNo, Double fee, User user, SysUserExt sysUserExt, TradeBase tradeBase);

    /**
     * 微信支付回调处理
     *
     * @param request
     * @param response
     */
    void handleWxPayCallback(HttpServletRequest request, HttpServletResponse response);

    /**
     * 订单执行退款操作
     *
     * @param orderNo
     * @return
     */
    void handleWxRefund(String orderNo);

    /**
     * 微信预支付,跟客户端有关系
     *
     * @param prePayDto
     * @param userBrowserAgentType 用户浏览器类型
     * @return
     */
    ResponseObject prePay(PrePayDto prePayDto, Integer userBrowserAgentType);

    /**
     * 充值卡充值，微信预支付
     * 由于不需要sno参数，prePay(PrePayDto prePayDto, Integer userBrowserAgentType)方法不适用，此方法在其基础上做相应改动
     * @param prePayDto
     * @param userBrowserAgentType
     * @return
     */
    ResponseObject cardRechargePrePay(PrePayDto prePayDto, Integer userBrowserAgentType);

    /**
     只有微信公众号支付
     *
     * @param prePayDto
     * @return
     */

    ResponseObject prePay(PrePayDto prePayDto);


    /**
     * 创建tradeWeixin
     *
     * @param tradeBase
     * @param sysUserExt
     */
    void createTradeWeixin(TradeBase tradeBase, SysUserExt sysUserExt);

    /**
     * 查询订单是否已经支付
     *
     * @param orderNo
     * @return
     */
    boolean queryOrderPayStatus(String orderNo);

    /**
     * 查询订单是否已经支付APP
     *
     * @param orderNo
     * @return
     */
    boolean queryOrderPayStatus2(String orderNo);

    /**
     * 退款，如果抛出异常表示退款失败，否则表示退款成功
     * @param orderBase
     * @param tradeBase
     */
    void refund(OrderBase orderBase, TradeBase tradeBase);

    boolean handleChargeRefund(String chargeOrderNo);

    /**
     * 部分退款
     * @param chargeOrderNo 原商品订单号
     * @param refundFee     退款金额
     * @param isZhaohui     是否找回电池，如果为找回电池部分退款，状态修正为 LOSE_REMAND(12,"丢失归还")
     * @return
     */
    boolean handleChargeRefundPart(String chargeOrderNo, BigDecimal refundFee,boolean isZhaohui);
    /**
     * 月卡退款接口
     * @param orderNo 月卡号
     * @return
     */
    boolean retreatTimePackage(String orderNo);

    /**
     * 线下退款 企业付款到银行卡API，指定退款金额
     * @param meituanRefundChargeOrder
     * @param refundFee  指定退款金额
     * @return
     */
    MeituanRefundChargeOrder offlineRefundmmpaysptrans(MeituanRefundChargeOrder meituanRefundChargeOrder, BigDecimal refundFee);
    /**
     * 线下退款 企业付款到银行卡API
     * @param meituanRefundChargeOrder
     * @return
     */
    MeituanRefundChargeOrder offlineRefundmmpaysptrans(MeituanRefundChargeOrder meituanRefundChargeOrder);

    /**
     * 查询企业付款到银行卡到账结果
     * @param meituanRefundChargeOrder
     */
    MeituanRefundChargeOrder queryOfflineRefundOrderResult(MeituanRefundChargeOrder meituanRefundChargeOrder);

    /**
     * 微信预支付,跟客户端有关系
     *
     * @param prePayDto
     * @param userBrowserAgentType 用户浏览器类型
     * @return
     */
    ResponseObject prePayOfficial(PrePayDto prePayDto, Integer userBrowserAgentType);

    /**
     * 微信支付回调处理
     *
     * @param request
     * @param response
     */
    void handleWxPayCallbackOfficial(HttpServletRequest request, HttpServletResponse response);

    /**
     * 微信预支付
     * @param prePayDto
     * @return
     */
    ResponseObject prePayByType(PrePayDto prePayDto);

}
