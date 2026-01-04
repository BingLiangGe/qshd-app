package com.gizwits.lease.wallet.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.refund.dto.RefundDepositListDto;
import com.gizwits.lease.wallet.dto.ActivityPaymentDto;
import com.gizwits.lease.wallet.dto.DepositListDto;
import com.gizwits.lease.wallet.dto.DepositQueryDto;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  * 用户钱包充值单表 Mapper 接口
 * </p>
 *
 * @author yinhui
 * @since 2017-07-31
 */
public interface UserWalletChargeOrderDao extends BaseMapper<UserWalletChargeOrder> {

    List<DepositListDto> listDeposit(DepositQueryDto depositQueryDto);

    Integer countNum(DepositQueryDto depositQueryDto);

    /**
     * 所有用户押金总和
     * @return
     */
    Integer getCountAll();

    /**
     * 所有用户押金总和
     * @return
     */
    Integer getCountAllByCityAndMerchantId(@Param("city") String city, @Param("merchantId") Integer merchantId,  @Param("type") Integer type);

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
     * 活动支付列表
     * @return
     */
    List<ActivityPaymentDto> getActivityPayment(Pageable<ActivityPaymentDto> pageable,ActivityPaymentDto dto);

    /**
     * 获取可以退款的押金订单
     * @param userId
     */
    List<RefundDepositListDto> findRefundDepositList(@Param("userId") Integer userId,@Param("province")String province,@Param("city")String city);

}