package com.gizwits.lease.stat.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.stat.dto.*;
import com.gizwits.lease.stat.entity.StatUserDayDeposit;
import com.gizwits.lease.stat.dao.StatUserDayDepositDao;
import com.gizwits.lease.stat.service.StatUserDayDepositService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 用户每日/周押金租金统计 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-10-19
 */
@Slf4j
@Service
public class StatUserDayDepositServiceImpl extends ServiceImpl<StatUserDayDepositDao, StatUserDayDeposit> implements StatUserDayDepositService {

    @Autowired
    private StatUserDayDepositDao statUserDayDepositDao;

    @Autowired
    FeeStandardService feeStandardService;

    @Autowired
    StatUserDayDepositDao dayDepositDao;

    @Override
    public StatHistoryDto getYesterday() {
        StatHistoryDto statHistoryDto = statUserDayDepositDao.getYesterday();
        StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getYesterdayCard();
        log.warn("昨日:{}",JSONObject.toJSONString(statHistoryDtoCard));
        if(statHistoryDto == null){
            statHistoryDto = new StatHistoryDto();
        }else{
            statHistoryDto.setDepositNetNewCount(
                    statHistoryDto.getDepositNewCount()-statHistoryDto.getDepositLossCount());

        }
        if(statHistoryDtoCard != null) {
            log.warn("getDay:{}",statUserDayDepositDao.getDayBeforeYesterdayCard());
            //今日已激活的月卡总数
            Integer userActiveCardUsedTotal = Objects.isNull(statHistoryDtoCard.getUserActiveCardUsedTotal()) ? 0 : statHistoryDtoCard.getUserActiveCardUsedTotal();
            //今日已激活的付费月卡总数
            Integer userActiveCardUsedPayTotal = Objects.isNull(statHistoryDtoCard.getUserActiveCardUsedPayTotal()) ? 0 : statHistoryDtoCard.getUserActiveCardUsedPayTotal();
            //今日已退款月卡总数
            Integer dayTimepackCardRefundTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardRefundTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardRefundTotal();
            //今日已丢失扣款月卡总数
            Integer dayTimepackCardLossTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardLossTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardLossTotal();
            //明日到期月卡总数
            Integer dayTimepackCardExpireTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardExpireTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardExpireTotal();
            //今日新增月卡总数
            Integer dayTimepackCardPurchaseTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardPurchaseTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardPurchaseTotal();
            //今日新增付费月卡总数
            Integer dayTimepackCardPurchasePayTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardPurchasePayTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardPurchasePayTotal();

            Integer cardTotal = userActiveCardUsedTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;//激活月卡总数(含当日退款丢失)
            Integer cardPayTotal = userActiveCardUsedPayTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;//激活付费月卡总数(含当日退款丢失)
            Integer dayBeforeCard = statUserDayDepositDao.getDayBeforeYesterdayCard() == null ? 0 : statUserDayDepositDao.getDayBeforeYesterdayCard();
            statHistoryDto.setMonthRentNetNewCount(dayBeforeCard - cardTotal );//monthRentNewCount新增租金用户
            statHistoryDto.setMonthRentCount(cardTotal);//monthRentCount总租金用户
            statHistoryDto.setMonthRentNewCount(dayTimepackCardPurchaseTotal);//monthRentNetNewCount净新增租金用户
        }
        return statHistoryDto;
    }

    @Override
    public StatHistoryDto getLastWeek() {
        StatHistoryDto statHistoryDto = statUserDayDepositDao.getLastWeek();
        StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getLastWeekCard();
        log.warn("上周:{}",JSONObject.toJSONString(statHistoryDtoCard));
        if(statHistoryDto != null){
            statHistoryDto.setDepositNetNewCount(
                    statHistoryDto.getDepositNewCount()-statHistoryDto.getDepositLossCount());

        }else{
            statHistoryDto = new StatHistoryDto();
        }
        if(statHistoryDtoCard != null) {
            log.warn("getWeek:{}",statUserDayDepositDao.getWeekBeforeLastCard());
            //今日已激活的月卡总数
            Integer userActiveCardUsedTotal = Objects.isNull(statHistoryDtoCard.getUserActiveCardUsedTotal()) ? 0 : statHistoryDtoCard.getUserActiveCardUsedTotal();
            //今日已激活的付费月卡总数
            Integer userActiveCardUsedPayTotal = Objects.isNull(statHistoryDtoCard.getUserActiveCardUsedPayTotal()) ? 0 : statHistoryDtoCard.getUserActiveCardUsedPayTotal();
            //今日已退款月卡总数
            Integer dayTimepackCardRefundTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardRefundTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardRefundTotal();
            //今日已丢失扣款月卡总数
            Integer dayTimepackCardLossTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardLossTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardLossTotal();
            //明日到期月卡总数
            Integer dayTimepackCardExpireTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardExpireTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardExpireTotal();
            //今日新增月卡总数
            Integer dayTimepackCardPurchaseTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardPurchaseTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardPurchaseTotal();
            //今日新增付费月卡总数
            Integer dayTimepackCardPurchasePayTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardPurchasePayTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardPurchasePayTotal();

            Integer cardTotal = userActiveCardUsedTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;//激活月卡总数(含当日退款丢失)
            Integer cardPayTotal = userActiveCardUsedPayTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;//激活付费月卡总数(含当日退款丢失)
            Integer weekBeforeCard = statUserDayDepositDao.getWeekBeforeLastCard() == null ? 0 : statUserDayDepositDao.getWeekBeforeLastCard();
            statHistoryDto.setMonthRentNetNewCount(weekBeforeCard - cardTotal);//monthRentNewCount新增租金用户
            statHistoryDto.setMonthRentCount(cardTotal);//monthRentCount总租金用户
            statHistoryDto.setMonthRentNewCount(dayTimepackCardPurchaseTotal);//monthRentNetNewCount净新增租金用户
        }
        return statHistoryDto;
    }

    @Override
    public StatHistoryDto getLastMonth() {
        StatHistoryDto statHistoryDto = statUserDayDepositDao.getLastMonth();
        StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getLastMonthCard();
        log.warn("月份:{}",JSONObject.toJSONString(statHistoryDtoCard));
        if(statHistoryDto != null){
            statHistoryDto.setDepositNetNewCount(
                    statHistoryDto.getDepositNewCount()-statHistoryDto.getDepositLossCount());

        }else {
            statHistoryDto = new StatHistoryDto();
        }
        if(statHistoryDtoCard != null) {
            log.warn("getMonth:{}",statUserDayDepositDao.getMonthBeforeLastCard());
            //今日已激活的月卡总数
            Integer userActiveCardUsedTotal = Objects.isNull(statHistoryDtoCard.getUserActiveCardUsedTotal()) ? 0 : statHistoryDtoCard.getUserActiveCardUsedTotal();
            //今日已激活的付费月卡总数
            Integer userActiveCardUsedPayTotal = Objects.isNull(statHistoryDtoCard.getUserActiveCardUsedPayTotal()) ? 0 : statHistoryDtoCard.getUserActiveCardUsedPayTotal();
            //今日已退款月卡总数
            Integer dayTimepackCardRefundTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardRefundTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardRefundTotal();
            //今日已丢失扣款月卡总数
            Integer dayTimepackCardLossTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardLossTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardLossTotal();
            //明日到期月卡总数
            Integer dayTimepackCardExpireTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardExpireTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardExpireTotal();
            //今日新增月卡总数
            Integer dayTimepackCardPurchaseTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardPurchaseTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardPurchaseTotal();
            //今日新增付费月卡总数
            Integer dayTimepackCardPurchasePayTotal = Objects.isNull(statHistoryDtoCard.getDayTimepackCardPurchasePayTotal()) ? 0 : statHistoryDtoCard.getDayTimepackCardPurchasePayTotal();

            Integer cardTotal = userActiveCardUsedTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;//激活月卡总数(含当日退款丢失)
            Integer cardPayTotal = userActiveCardUsedPayTotal + dayTimepackCardRefundTotal + dayTimepackCardLossTotal;//激活付费月卡总数(含当日退款丢失)
            Integer monthBeforeCard = statUserDayDepositDao.getMonthBeforeLastCard() == null ? 0 : statUserDayDepositDao.getMonthBeforeLastCard();

            statHistoryDto.setMonthRentNetNewCount(monthBeforeCard - cardTotal );//monthRentNewCount新增租金用户
            statHistoryDto.setMonthRentCount(cardTotal);//monthRentCount总租金用户
            statHistoryDto.setMonthRentNewCount(dayTimepackCardPurchaseTotal);//monthRentNetNewCount净新增租金用户
        }
        return statHistoryDto;
    }

    @Override
    public Page<StatUserDayDespositListDto> getStatUserDayList(Pageable<StatUserDayDespositQueryDto> pageable) {
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        StatUserDayDespositQueryDto userDayDespositQueryDto = pageable.getQuery();
        List<StatUserDayDespositListDto> list = statUserDayDepositDao.getStatUserDayDespositList(pageable, userDayDespositQueryDto);

        Page<StatUserDayDespositListDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        return page;
    }

    /**
     * 净新增押金总数
     **/
    @Override
    public StatUserDayDeposit userDayDeposit(StatUserDayDeposit dayDeposit, StatUserDayDespositQueryDto queryDto) {
        int Count = 0;
        StatUserDayDeposit statUserDayDeposit = dayDeposit;
        StatUserDayDespositQueryDto dayDespositQueryDto = queryDto;
        log.info("原统计数据====>{}", JSONObject.toJSONString(statUserDayDeposit));
        List<Integer> listUserIds = getGeneralUserDepositNewUserIdList(dayDespositQueryDto);
        List<Integer> listCompanyUserIds = getCompanyUserDepositNewUserIdList(dayDespositQueryDto);
        StatUserDayDespositDto dto = new StatUserDayDespositDto();
        if (listUserIds.size() > 0) {
            dayDespositQueryDto.setUserIds(listUserIds);
            //统计一般净新增押金
            dto = getGeneralUserDepositNetNew(dayDespositQueryDto);
            Count = dto.getNum();
            statUserDayDeposit.setDepositNetNewCount(Count);
            log.info("统计一般用户净新增押金====>{}", Count);


        } else {
            log.info("获取新增押金用户ID list====>{}", listUserIds);

            statUserDayDeposit.setDepositNetNewCount(Count);
            log.info("无新增用户，统计一般用户净新增押金====>{}", Count);
        }
        if (listCompanyUserIds.size() > 0) {
            //统计企业净新增
            dayDespositQueryDto.setUserIds(listCompanyUserIds);
            dto = getCompanyUserDepositNetNew(dayDespositQueryDto);
            Count = statUserDayDeposit.getDepositNetNewCount() + dto.getNum(); //累计一般用户+企业 净新增押金总数
            statUserDayDeposit.setDepositNetNewCount(Count);
            log.info("统计企业净新增押金====>{}，累计总净新增押金：{}", dto.getNum(), Count);

        } else {
            log.info("企业新增押金用户ID userIds====>{}", listCompanyUserIds);
            log.info("无新增企业用户，统计企业净新增租金====>{}", Count);
        }
        return statUserDayDeposit;
    }


    /**
     * 获取新增押金用户ID list
     *
     * @param queryDto
     * @return
     */
    @Override
    public List<Integer> getGeneralUserDepositNewUserIdList(StatUserDayDespositQueryDto queryDto) {
        List<Integer> list = dayDepositDao.getGeneralUserDepositNewUserIdList(queryDto);
        log.info("List userIds====>{},开始时间：{},结束时间:{},城市：{}", list, queryDto.getStartTime(), queryDto.getEndTime(), queryDto.getCity());
        return list;
    }

    /**
     * 获取企业新增押金用户ID list
     *
     * @param queryDto
     * @return
     */
    @Override
    public List<Integer> getCompanyUserDepositNewUserIdList(StatUserDayDespositQueryDto queryDto) {
        List<Integer> list = dayDepositDao.getCompanyUserDepositNewUserIdList(queryDto);
        log.info("企业List userIds====>{},开始时间：{},结束时间:{},城市：{}", list, queryDto.getStartTime(), queryDto.getEndTime(), queryDto.getCity());
        return list;
    }

    /**
     * 一般净新增押金 企业+一般用户
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getGeneralUserDepositNetNew(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getGeneralUserDepositNetNewCount(queryDto);
        log.info("净新增押金数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 企业净新增押金
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getCompanyUserDepositNetNew(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getCompanyUserDepositNetNewCount(queryDto);
        log.info("企业净新增押金数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 获取一般用户押金用户数
     *
     * @param data
     * @param city
     * @param province
     * @return
     */
    @Override
    public StatUserDayDespositDto getGeneralUserDeposit(String data, String city, String province) {
        StatUserDayDespositDto dto = dayDepositDao.getGeneralUserDepositCount(data, city, province);//获取一般用户累积押金
        log.info("查询一般用户押金数：{},{},{}", dto.getNum(), dto.getCity(), data);
        return dto;
    }

    /**
     * 获取企业累计押金用户数
     *
     * @param data
     * @param city
     * @param province
     * @return
     */
    @Override
    public StatUserDayDespositDto getCoompanyUserDeposit(String data, String city, String province) {
        StatUserDayDespositDto dto = dayDepositDao.getCompanyUserDepositCount(data, city, province);//获取企业用户累积押金
        log.info("查询企业用户押金数：{},{},{}", dto.getNum(), dto.getCity(), data);
        return dto;
    }

    /**
     * 新增一般用户押金总数
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getGeneralUserDepositNew(StatUserDayDespositQueryDto queryDto) {

        StatUserDayDespositDto dto = dayDepositDao.getGeneralUserDepositNewCount(queryDto);//新增一般用户押金总数
        log.info("新增一般用户押金数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 新增企业用户押金总数
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getCompanyUserDepositNew(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getCompanyUserDepositNewCount(queryDto);//新增企业用户押金总数
        log.info("新增企业用户押金总数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 一般用户退回押金总数
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getGeneralUserDepositRefund(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getGeneralUserDepositRefundCount(queryDto);//一般用户退回押金总数
        log.info("一般用户退回押金数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 企业用户退回押金总数
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getCompanyUserDepositRefund(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getCompanyUserDepositRefundCount(queryDto);//企业用户退回押金总数
        log.info("企业用户退回押金数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 有效付费月卡总数(有效付费月卡总数，只有自费和企业代缴的  status=2 and active_status>=0 and fee>1) 包括未激活的卡
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getUserActivationCardPayTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getUserActivationCardPayTotal(queryDto);
        log.info("有效<付费>月卡总数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 获取已激活的月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getUserActiveCardUsedTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getUserActiveCardUsedTotal(queryDto);
        log.info("已激活的月卡总数（包含自费，企业，优惠券等等）：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 已激活的付费月卡总数（包含自费，企业，优惠券等等）  status=2 and active_status>0 and fee>1
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getUserActiveCardUsedPayTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getUserActiveCardUsedPayTotal(queryDto);
        log.info("已激活的<付费>月卡总数（包含自费，企业，优惠券等等）：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 今日新增月卡总数，包含自费，企业，包含已退款的等等    pay_time=今天 and status>1
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardPurchaseTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardPurchaseTotal(queryDto);
        log.info("今日新增月卡总数，包含自费，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 今日新增付费购买月卡总数，包含自费，企业等等    pay_time=今天 and status>1 and fee>1
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardPurchasePayTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardPurchasePayTotal(queryDto);
        log.info("今日新增<付费>购买月卡总数，包含自费，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 今日退款月卡总数，包含自费，企业等等    refund_time=今天 and status=7
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardRefundTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardRefundTotal(queryDto);
        log.info("今日退款月卡总数，包含自费，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 今日退款扣除月卡总数，包含自费，企业等等    refund_time=昨天 and status=9
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardLossTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardLossTotal(queryDto);
        log.info("今日丢失扣除月卡总数，包含自费，优惠券,企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 今日到期月卡总数，包含自费，优惠券，企业等等    valid_time=今天 and status=2
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardExpireTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardExpireTotal(queryDto);
        log.info("今日到期月卡总数，包含自费，优惠券，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 2日内到期月卡总数，包含自费，优惠券，企业等等
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardExpireTwoTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardExpireTwoTotal(queryDto);
        log.info("2日内到期月卡总数，包含自费，优惠券，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 3日内到期月卡总数，包含自费，优惠券，企业等等
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardExpireThreeTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardExpireThreeTotal(queryDto);
        log.info("3日内到期月卡总数，包含自费，优惠券，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * TODO 2020-4-20 新增今日过期且今日续费用户数
     * 例如 2020-04-17  到期用户，在 2020-04-17 当日有激活新月卡，为 1日内续费
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardExpireRenewOneTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardExpireRenewOneTotal(queryDto);
        log.info("今日过期且今日续费用户总数，包含自费，优惠券，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }
    /**
     * TODO 2020-4-20 新增2日内过期且今日续费用户数
     * 例如 2020-04-16  到期用户，在 2020-04-17 当日有激活新月卡，为 2日内续费
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardExpireRenewTwoTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardExpireRenewTwoTotal(queryDto);
        log.info("2日内过期且今日续费用户数总数，包含自费，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }
    /**
     * TODO 2020-4-20 新增3日内过期且今日续费用户数
     * 例如 2020-04-15  到期用户，在 2020-04-17 当日有激活新月卡，为 3日内续费
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getDayTimepackCardExpireRenewThreeTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardExpireRenewThreeTotal(queryDto);
        log.info("3日内过期且今日续费用户数总数，包含自费，企业等等：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    @Override
    public StatUserDayDespositDto getDayTimepackCardLossTotalByDay(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getDayTimepackCardLossTotalByDay(queryDto);
        log.info("{}日内退款数,城市{},总数{}", queryDto.getDayNum(), queryDto.getCity(), dto.getNum());
        return dto;
    }

    /**
     * 有效月租总用户数（去除同一个用户多张同地区月卡）
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getGeneralUserTimePackManCount(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getGeneralUserTimePackManCount(queryDto);
        log.info("有效月租总人数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 新增有效月租总数
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getGeneralUserTimePackNewCount(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getGeneralUserTimePackNewCount(queryDto);
        log.info("新增有效月租总数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 首次缴有效月租总数
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getGeneralUserTimePackNetNewCount(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getGeneralUserTimePackNetNewCount(queryDto);
        log.info("首次缴有效月租总数：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }

    /**
     * 获取有效月卡总数(包含未付费) status=2 and active_status>=0  包括未激活的卡
     *
     * @param queryDto
     * @return
     */
    @Override
    public StatUserDayDespositDto getUserActivationCardTotal(StatUserDayDespositQueryDto queryDto) {
        StatUserDayDespositDto dto = dayDepositDao.getUserActivationCardTotal(queryDto);
        log.info("获取有效月卡总数(包含未激活)：{},{}，开始时间：{},结束时间：{}", dto.getNum(), dto.getCity(), queryDto.getStartTime(), queryDto.getEndTime());
        return dto;
    }
}
