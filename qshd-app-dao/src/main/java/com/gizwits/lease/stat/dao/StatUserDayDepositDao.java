package com.gizwits.lease.stat.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.stat.dto.*;
import com.gizwits.lease.stat.entity.StatUserDayDeposit;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
  * 用户每日/周押金租金统计 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-10-19
 */
public interface StatUserDayDepositDao extends BaseMapper<StatUserDayDeposit> {
    //押金总数
    StatUserDayDespositDto getGeneralUserDepositCount(@Param("data") String data,@Param("city") String city,@Param("province") String province);
    //企业押金总数
    StatUserDayDespositDto getCompanyUserDepositCount(@Param("data") String data,@Param("city") String city,@Param("province") String province);

    //新增押金
    StatUserDayDespositDto getGeneralUserDepositNewCount( StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //净新增押金
    StatUserDayDespositDto getGeneralUserDepositNetNewCount( StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //新增押金用户ID list
    List<Integer> getGeneralUserDepositNewUserIdList(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //企业新增押金
    StatUserDayDespositDto getCompanyUserDepositNewCount(StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //企业净新增押金
    StatUserDayDespositDto getCompanyUserDepositNetNewCount( StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //企业新增押金用户ID list
    List<Integer> getCompanyUserDepositNewUserIdList(StatUserDayDespositQueryDto statUserDayDespositQueryDto);


    //退回押金
    StatUserDayDespositDto getGeneralUserDepositRefundCount( StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //退回押金
    StatUserDayDespositDto getGeneralUserDepositRefundCountByCityAndMerchantId(@Param("date") Date date, @Param("city") String city, @Param("merchantId") Integer merchantId, @Param("type") Integer type);

    //企业退回押金
    StatUserDayDespositDto getCompanyUserDepositRefundCount(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //企业退回押金
    StatUserDayDespositDto getCompanyUserDepositRefundCountByCityAndMerchantId(@Param("date") Date date, @Param("city") String city, @Param("merchantId") Integer merchantId, @Param("type") Integer type);

    //有效月租总人数数
    StatUserDayDespositDto getGeneralUserTimePackManCount( StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //净新增有效月租总数
    StatUserDayDespositDto getGeneralUserTimePackNetNewCount(StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //新增有效月租总数
    StatUserDayDespositDto getGeneralUserTimePackNewCount(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //获取昨天的统计结果
    StatHistoryDto getYesterday();
    //获取固定日期统计结果
    StatHistoryDto getDepositByCityAndMerchantId(@Param("date") Date date, @Param("city") String city, @Param("merchantId") Integer merchantId, @Param("type") Integer type);
    //获取昨天的统计结果---月卡
    StatHistoryCardDto getYesterdayCard();
    //获取固定日期统计结果---月卡
    StatHistoryCardDto getCardByCityAndMerchantId(@Param("date") Date date, @Param("city") String city, @Param("merchantId") Integer merchantId, @Param("type") Integer type);
    //获取上周的统计结果
    StatHistoryDto getLastWeek();
    //获取上周的统计结果---月卡
    StatHistoryCardDto getLastWeekCard();
    //获取上个月的统计结果
    StatHistoryDto getLastMonth();
    //获取上个月的统计结果---月卡
    StatHistoryCardDto getLastMonthCard();

    //获取前天的租金统计结果
    Integer getDayBeforeYesterday();
    //获取前天的租金统计结果---月卡
    Integer getDayBeforeYesterdayCard();
    //获取上上周的租金统计结果
    Integer getWeekBeforeLast();
    //获取上上周的租金统计结果---月卡
    Integer getWeekBeforeLastCard();
    //获取上个月的租金统计结果
    Integer getMonthBeforeLast();
    //获取上个月的租金统计结果---月卡
    Integer getMonthBeforeLastCard();

    //导出统计数据 和分页列表
    List<StatUserDayDespositListDto> getStatUserDayDespositList(Pageable pageable, @Param("query") StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //获取指定城市的数据
    List<StatUserDayDespositListDto> getStatUserDayDespositListToCity(Pageable pageable, @Param("query") StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    /**
     * 根据时间查询在租用户
     * @param dateStr
     * @return
     */
    List<RentUserCountDto> getRentUser(@Param("dateStr")String dateStr);

    //获取有效月卡总数(包含未付费) status=2 and active_status>0
    StatUserDayDespositDto getUserActivationCardTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //获取有效付费月卡总数(有效付费月卡总数，只有自费和企业代缴的  status=2 and active_status>0 and fee>1)
    StatUserDayDespositDto getUserActivationCardPayTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //获取已激活的月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0
    StatUserDayDespositDto getUserActiveCardUsedTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
    StatUserDayDespositDto getUserActiveCardUsedPayTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //今日新增月卡总数，包含自费,优惠券，企业,包含今日购买又退款的等等    pay_time=今天 and status>1
    StatUserDayDespositDto getDayTimepackCardPurchaseTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //今日新增付费购买月卡总数，包含自费，企业，包含今日购买又退款的等等    pay_time=今天 and status>1 and fee>1
    StatUserDayDespositDto getDayTimepackCardPurchasePayTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //今日退款月卡总数，包含自费，企业等等    refund_time=今天 and status=7
    StatUserDayDespositDto getDayTimepackCardRefundTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //今日丢失月卡总数，包含自费，优惠券,企业等等    utime=今天 and status=9
    StatUserDayDespositDto getDayTimepackCardLossTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //明日到期月卡总数，包含自费，优惠券，企业等等    valid_time=明天 and status=2
    StatUserDayDespositDto getDayTimepackCardExpireTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //2日内到期月卡总数，包含自费，优惠券，企业等等
    StatUserDayDespositDto getDayTimepackCardExpireTwoTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //3日内到期月卡总数，包含自费，优惠券，企业等等
    StatUserDayDespositDto getDayTimepackCardExpireThreeTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //今日过期且今日续费用户数
    StatUserDayDespositDto getDayTimepackCardExpireRenewOneTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //2日内过期且今日续费用户数
    StatUserDayDespositDto getDayTimepackCardExpireRenewTwoTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);
    //3日内过期且今日续费用户数
    StatUserDayDespositDto getDayTimepackCardExpireRenewThreeTotal(StatUserDayDespositQueryDto statUserDayDespositQueryDto);

    //根据传入日期得到改城市退费总数
    StatUserDayDespositDto getDayTimepackCardLossTotalByDay(StatUserDayDespositQueryDto statUserDayDespositQueryDto);
}
