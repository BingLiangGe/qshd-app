package com.gizwits.lease.wallet.service;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.trade.entity.TradeBase;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.wallet.dto.WalletPayDto;
import com.gizwits.lease.wallet.entity.RechargeMoney;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletAreaInfo;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 用户钱包表 服务类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-28
 */
public interface UserWalletService extends IService<UserWallet> {

    /**
     * 查询当前用户余额
     * @param userId
     * @param walletType
     * @return
     */
    UserWallet selectUserWallet(Integer userId,Integer walletType);

    /**
     * 查询当前用户余额
     */
    UserWallet selectUserWallet(Integer userId,Integer walletType, String province, String city);

    /**
     * 重载更新
     * @param userId
     * @param fee
     * @param discountMoney
     * @param operatorType
     * @Param tradeNO
     * @return
     */
    UserWallet updateMoney(Integer userId,Double fee,Double discountMoney,Integer operatorType,String tradeNO);

    /**
     * 美团操作退款，更新钱包余额
     * @param userId
     * @param fee
     * @param discountMoney
     * @param operatorType
     * @param chargeOrderNo
     * @return
     */
    UserWallet updateMeituanMoney(Integer userId,Double fee,Double discountMoney,Integer operatorType,String chargeOrderNo);

    void pay(WalletPayDto data);

    void refund(OrderBase orderBase, TradeBase tradeBase);

    List<UserWallet> getAllWallet();

    Collection<UserWalletAreaInfo> groupByArea();

    JSONArray getDelayDepositInfo();



    /**
     * 检查用户是否具有有效的押金和月卡
     * @param user
     * @param deviceCabinet
     * Micheal.chen
     */
    public boolean checkValidDepositeAndTimePackageOrder(User user, Device deviceCabinet);

    /**
     * 判断用户是否存在有效的月卡和押金
     * @param user
     * @param province
     * @param city
     * @return
     */
    public boolean checkValidDepositeAndTimePackageOrderByUser(User user, String province,String city );

    /**
     * 得到用户押金列表(分不同城市)
     * @return
     */
    List<UserWallet> getUserDeposit();

    /**
     * 得到所有充值金额类型
     * @return
     */
    List<RechargeMoney> getBalanceType();
    /**
     * @Author fuzball
     * @Description 查询美团缴费的押金或者租金
     * @Date 2019/12/27 11:27
     * @Param 押金订单号，租金订单号
     * @return
     **/
    UserWalletChargeOrder findValidRefundMeituanDeposit(User user,String mtTradeNo);
}
