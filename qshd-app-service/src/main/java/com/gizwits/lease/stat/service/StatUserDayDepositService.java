package com.gizwits.lease.stat.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.stat.dto.StatHistoryDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositListDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositQueryDto;
import com.gizwits.lease.stat.entity.StatUserDayDeposit;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 用户每日/周押金租金统计 服务类
 * </p>
 *
 * @author fuzball
 * @since 2018-10-19
 */
public interface StatUserDayDepositService extends IService<StatUserDayDeposit> {


    //获取昨天的统计结果
    StatHistoryDto getYesterday();
    //获取上周的统计结果
    StatHistoryDto getLastWeek();
    //获取上个月的统计结果
    StatHistoryDto getLastMonth();

    Page<StatUserDayDespositListDto> getStatUserDayList(Pageable<StatUserDayDespositQueryDto> pageable);

    /**-------------------每日数据推送----------------------------------------------------**/
    /**
     * 净新增押金总数
     **/
    StatUserDayDeposit userDayDeposit(StatUserDayDeposit dayDeposit, StatUserDayDespositQueryDto queryDto);

    /**
     * 获取新增押金用户ID list
     *
     * @param queryDto
     * @return
     */
    List<Integer> getGeneralUserDepositNewUserIdList(StatUserDayDespositQueryDto queryDto);

    /**
     * 获取企业新增押金用户ID list
     *
     * @param queryDto
     * @return
     */
    List<Integer> getCompanyUserDepositNewUserIdList(StatUserDayDespositQueryDto queryDto);

    /**
     * 一般净新增押金 企业+一般用户
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getGeneralUserDepositNetNew(StatUserDayDespositQueryDto queryDto);

    /**
     * 企业净新增押金
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getCompanyUserDepositNetNew(StatUserDayDespositQueryDto queryDto);

    /**
     * 获取一般用户押金用户数
     *
     * @param data
     * @param city
     * @param province
     * @return
     */
    StatUserDayDespositDto getGeneralUserDeposit(String data, String city, String province);

    /**
     * 获取企业累计押金用户数
     *
     * @param data
     * @param city
     * @param province
     * @return
     */
    StatUserDayDespositDto getCoompanyUserDeposit(String data, String city, String province);

    /**
     * 新增一般用户押金总数
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getGeneralUserDepositNew(StatUserDayDespositQueryDto queryDto);

    /**
     * 新增企业用户押金总数
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getCompanyUserDepositNew(StatUserDayDespositQueryDto queryDto);

    /**
     * 一般用户退回押金总数
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getGeneralUserDepositRefund(StatUserDayDespositQueryDto queryDto);

    /**
     * 企业用户退回押金总数
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getCompanyUserDepositRefund(StatUserDayDespositQueryDto queryDto);

    /**
     * 有效月租总用户数（去除同一个用户多张同地区月卡）
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getGeneralUserTimePackManCount(StatUserDayDespositQueryDto queryDto);

    /**
     * 新增有效月租总数
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getGeneralUserTimePackNewCount(StatUserDayDespositQueryDto queryDto);

    /**
     * 首次缴有效月租总数
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getGeneralUserTimePackNetNewCount(StatUserDayDespositQueryDto queryDto);

    /**----------------新统计---------每天23:59:59秒---**/
    /**
     * 获取有效月卡总数(包含未付费) status=2 and active_status>=0  包括未激活的卡
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getUserActivationCardTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 有效付费月卡总数(有效付费月卡总数，只有自费和企业代缴的  status=2 and active_status>=0 and fee>1) 包括未激活的卡
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getUserActivationCardPayTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 获取已激活的月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getUserActiveCardUsedTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getUserActiveCardUsedPayTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 今日新增月卡总数，包含自费，企业，包含已退款的等等    pay_time=今天 and status>1
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardPurchaseTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 今日新增付费购买月卡总数，包含自费，企业，包含已退款的等等    pay_time=今天 and status>1 and fee>1
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardPurchasePayTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 今日退款月卡总数，包含自费，企业等等    refund_time=今天 and status=7
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardRefundTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 今日退款扣除月卡总数，包含自费，优惠券,企业等等    refund_time=昨天 and status=9
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardLossTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 今日到期月卡总数，包含自费，优惠券，企业等等    valid_time=今天 and status=2
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardExpireTotal(StatUserDayDespositQueryDto queryDto);
    /**
     * 2日内到期月卡总数，包含自费，优惠券，企业等等
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardExpireTwoTotal(StatUserDayDespositQueryDto queryDto);
    /**
     * 3日内到期月卡总数，包含自费，优惠券，企业等等
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardExpireThreeTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 今日过期且今日续费用户数
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardExpireRenewOneTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 2日内过期且今日续费用户数
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardExpireRenewTwoTotal(StatUserDayDespositQueryDto queryDto);

    /**
     * 3日内过期且今日续费用户数
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardExpireRenewThreeTotal(StatUserDayDespositQueryDto queryDto);
    /**
     * 根据传入Day得到该城市
     *
     * @param queryDto
     * @return
     */
    StatUserDayDespositDto getDayTimepackCardLossTotalByDay(StatUserDayDespositQueryDto queryDto);

}
