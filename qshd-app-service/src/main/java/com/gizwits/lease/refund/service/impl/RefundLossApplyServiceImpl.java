package com.gizwits.lease.refund.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.QueryResolverUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.entity.CompanyWallet;
import com.gizwits.lease.company.entity.CompanyWalletChargeOrder;
import com.gizwits.lease.company.entity.CompanyWalletUseRecord;
import com.gizwits.lease.company.service.CompanyWalletChargeOrderService;
import com.gizwits.lease.company.service.CompanyWalletService;
import com.gizwits.lease.company.service.CompanyWalletUseRecordService;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.coupon.dto.CouponCardRemandDto;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.device.dao.BatteryLossRecordDao;
import com.gizwits.lease.device.entity.BatteryLossRecord;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.service.BatteryLossRecordService;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.vo.BatteryLossRecordVo;
import com.gizwits.lease.enums.BatteryLogType;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.CouponType;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.refund.dto.BatteryLossRecordApplyDto;
import com.gizwits.lease.refund.dto.LossAuditDto;
import com.gizwits.lease.refund.entity.RefundLossApply;
import com.gizwits.lease.refund.dao.RefundLossApplyDao;
import com.gizwits.lease.refund.dto.RefundLossApplyQueryDto;
import com.gizwits.lease.refund.entity.RefundLossApplyImg;
import com.gizwits.lease.refund.service.RefundLossApplyImgService;
import com.gizwits.lease.refund.service.RefundLossApplyService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.BatteryLogUtil;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.wallet.service.UserWalletUseRecordService;
import com.sun.corba.se.spi.ior.ObjectKey;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 电池丢失找回退款审核 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-07-17
 */
@Service
@Slf4j
public class RefundLossApplyServiceImpl extends ServiceImpl<RefundLossApplyDao, RefundLossApply> implements RefundLossApplyService {

    @Autowired
    private BatteryLogUtil batteryLogUtil;

    @Autowired
    private BatteryLossRecordService batteryLossRecordService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private CompanyWalletUseRecordService companyWalletUseRecordService;
    @Autowired
    private CompanyWalletChargeOrderService companyWalletChargeOrderService;
    @Autowired
    private CompanyWalletService companyWalletService;
    @Autowired
    private CouponService couponService;
    @Autowired
    private CouponDataService couponDataService;
    @Autowired
    private UserWalletService userWalletService;
    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;
    @Autowired
    private RefundLossApplyImgService refundLossApplyImgService;
    @Autowired
    private FeeStandardService feeStandardService;

    /**
     * 丢失恢复申请页面
     *
     * @param orderNo
     * @return
     */
    @Override
    public BatteryLossRecordVo lossRecord(String orderNo) {
        BatteryLossRecordVo vo = batteryLossRecordService.selectBatteryLossRecordToOrderNo(orderNo);
        if(Objects.isNull(vo)){
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_NOT_DATA);
        }
        String[] orderNos = null;
        BigDecimal remainderCompanyMoney = new BigDecimal(0d);
        Map<String, Integer> cardDayInfo = new HashMap<>();
        int remainderDay = 0;
        remainderCompanyMoney = new BigDecimal(0d);
        int card_day_selfpay = 0;//自费
        int card_day_companypay = 0;//企业
        int card_day_coupon = 0;//优惠券
        int card_day_blocked = 0;//冻结返还
        if (Objects.nonNull(vo.getOrderNos())) {
            if (vo.getOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                orderNos = vo.getOrderNos().substring(0, vo.getOrderNos().length() - 1).split(",");
            } else {
                orderNos = vo.getOrderNos().split(",");
            }
            //审批退回状态 状态：1待审核，2审核通过，3审核不通过，4已退款
            int auditstatus = Objects.isNull(vo.getAuditStatus()) ? 0 : vo.getAuditStatus();

            //查询每一个月租订单号的的有效期以及计算剩余天数
            if (auditstatus != RefundStatus.PASS.getCode() && auditstatus != RefundStatus.REFUNDED.getCode()) {
                List<TimePackageOrder> timePackageOrderList = this.getTimePackOrderList(orderNos, vo.getUserId());
                for (TimePackageOrder timePackageOrder : timePackageOrderList) {
                    if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                        //判断是否有激活到期时间，如果没有，则返回整数金额，和月卡天数
                        if (Objects.nonNull(timePackageOrder.getValidTime())) {
                            //月卡剩余有效天数
                            Integer Remainingday = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
                            BigDecimal remain = new BigDecimal((timePackageOrder.getFee().doubleValue() - ((timePackageOrder.getNum() - Remainingday) * 12)));
                            remainderCompanyMoney = remainderCompanyMoney.add(remain.doubleValue() > 0 ? remain : new BigDecimal(0d));

                            card_day_companypay += Remainingday > 0 ? 0 : remainderDay;
                        } else {
                            //月卡剩余有效天数
                            BigDecimal remain = timePackageOrder.getFee();
                            remainderCompanyMoney = remainderCompanyMoney.add(remain.doubleValue() > 0 ? remain : new BigDecimal(0d));

                            card_day_companypay += timePackageOrder.getNum();
                        }

                    } else {
                        if (Objects.nonNull(timePackageOrder.getValidTime())) {
                            int t_num = TimeUtils.dayDiff(new Date(), timePackageOrder.getValidTime());
                            if (t_num > 0) {
                                //月卡剩余有效天数
                                remainderDay += t_num;

                                if (timePackageOrder.getFormType().equals(TimePackOrderFromType.SELFPAY.getType())) {
                                    card_day_selfpay += t_num;
                                } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.BLOCKED.getType())) {
                                    card_day_blocked += t_num;
                                } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COUPON.getType())) {
                                    card_day_coupon += t_num;
                                }
                            }


                        } else {
                            //月卡剩余有效天数
                            remainderDay += timePackageOrder.getNum();

                            if (timePackageOrder.getFormType().equals(TimePackOrderFromType.SELFPAY.getType())) {
                                card_day_selfpay += timePackageOrder.getNum();
                            } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.BLOCKED.getType())) {
                                card_day_blocked += timePackageOrder.getNum();
                            } else if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COUPON.getType())) {
                                card_day_coupon += timePackageOrder.getNum();
                            }
                        }

                        remainderCompanyMoney.add(new BigDecimal(0d));
                    }

                }
            }

            cardDayInfo.put(TimePackOrderFromType.SELFPAY.getTypeName(), card_day_selfpay);//个人自费
            cardDayInfo.put(TimePackOrderFromType.COMPANYPAY.getTypeName(), card_day_companypay);//企业代缴
            cardDayInfo.put(TimePackOrderFromType.COUPON.getTypeName(), card_day_coupon);//优惠券
            cardDayInfo.put(TimePackOrderFromType.BLOCKED.getTypeName(), card_day_blocked);//冻结月卡返卷

            vo.setRemainderDay(remainderDay);
            vo.setRemainderCompanyMoney(remainderCompanyMoney);
            vo.setRemainderDayInfo(JSONObject.toJSONString(cardDayInfo));
        }
        String city = null;
        String province = null;
        if (Objects.isNull(vo.getProvince()) || Objects.isNull(vo.getCity())) {
            //如果没有城市信息，就进行补填
            OrderBase orderBase = orderBaseService.selectById(vo.getOrderNo());
            //投放地点id
            Integer launchAreaId = orderBase.getLaunchAreaId();
            DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(launchAreaId);
            //获得投放城市
            city = deviceLaunchArea.getCity();
            province = deviceLaunchArea.getProvince();

        } else {
            city = vo.getCity();
            province = vo.getProvince();
        }
        RefundLossApply refundLossApply = new RefundLossApply();
        refundLossApply.setUserId(vo.getUserId());
        refundLossApply.setCity(city);
        refundLossApply.setProvince(province);
        refundLossApply.setOrderNos(vo.getOrderNos());
        //计算逾期天数和金额，并返回
        refundLossApply = this.getOverdueInfo(refundLossApply);

        vo.setOverdueDay(refundLossApply.getOverdueDay());
        vo.setOverdueFee(refundLossApply.getOverdueFee());
        return vo;
    }

    /**
     * 丢失找回申请
     *
     * @param lossRecordVo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundLossApply applyLossRetrieve(BatteryLossRecordApplyDto lossRecordVo) {
        SysUser sysUser = sysUserService.getCurrentUser();
        //根据申请，生成审核单号
        if (Objects.isNull(lossRecordVo.getId())) {
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_NOT_ID);
        }
        BatteryLossRecord batteryLossRecord = batteryLossRecordService.selectById(lossRecordVo.getId());
        if (Objects.isNull(batteryLossRecord)) {
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_BATTERY_NOT_DATA);
        }
        if (Objects.isNull(lossRecordVo.getBarCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_NOT_SN);
        }
        if (Objects.nonNull(batteryLossRecord.getAuditStatus())) {
            if (batteryLossRecord.getAuditStatus().equals(RefundStatus.APPLY.getCode())) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_WAIT);
            } else if (batteryLossRecord.getAuditStatus().equals(RefundStatus.REFUNDED.getCode())) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_REFUNDED);
            }
        }
        String city = null;
        String province = null;
        if (Objects.isNull(batteryLossRecord.getProvince()) || Objects.isNull(batteryLossRecord.getCity())) {
            //如果没有城市信息，就进行补填
            OrderBase orderBase = orderBaseService.selectById(batteryLossRecord.getOrderNo());
            //投放地点id
            Integer launchAreaId = orderBase.getLaunchAreaId();
            DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.selectById(launchAreaId);
            //获得投放城市
            city = deviceLaunchArea.getCity();
            province = deviceLaunchArea.getProvince();

        } else {
            city = batteryLossRecord.getCity();
            province = batteryLossRecord.getProvince();
        }


        Date time = new Date();
        String lossRefund_no = LeaseUtil.generateOrderNo(TradeOrderType.REFUND_LOSS.getCode());
        RefundLossApply refundLossApply = new RefundLossApply();

        refundLossApply.setRefundNo(lossRefund_no);
        refundLossApply.setBarCode(batteryLossRecord.getSno());//电池条码
        refundLossApply.setStatus(RefundStatus.APPLY.getCode());
        refundLossApply.setLossRecordId(lossRecordVo.getId());
        refundLossApply.setAmount(new BigDecimal(batteryLossRecord.getDeposit()));//原来要退回的押金或者保证金
        refundLossApply.setCompanyFee(lossRecordVo.getRemainderCompanyMoney());//要退回的企业余额
        refundLossApply.setCardDay(lossRecordVo.getRemainderDay());//找回可补偿剩余天数
        refundLossApply.setCardDayInfo(lossRecordVo.getRemainderDayInfo());//找回可补偿剩余天数明细

        refundLossApply.setUserId(batteryLossRecord.getUserId());
        refundLossApply.setUserMobile(lossRecordVo.getUserMobile());
        refundLossApply.setUserNickname(lossRecordVo.getUserName());
        //refundLossApply.setUserRealName(lossRecordVo.re);真实姓名
        refundLossApply.setRefundReason(lossRecordVo.getRefundReason());//申请退款原因
        refundLossApply.setCtime(time);
        refundLossApply.setUtime(time);
        refundLossApply.setSysUserId(sysUser.getId());
        refundLossApply.setSysUserName(sysUser.getUsername());
        refundLossApply.setDepositOrderNos(batteryLossRecord.getDepositOrderNos());//扣除的个人押金订单号
        refundLossApply.setDepositCompanyOrderNos(batteryLossRecord.getDepositComapanyOrderNos());//扣除的企业保证金流水号
        refundLossApply.setOrderNos(batteryLossRecord.getOrderNos());//扣除租金卡号的orderNo
        refundLossApply.setOrderNo(batteryLossRecord.getOrderNo());//租借的订单号
        refundLossApply.setCompanyId(batteryLossRecord.getCompanyId());
        refundLossApply.setCompanyName(batteryLossRecord.getCompanyName());
        if (Objects.isNull(province) || Objects.isNull(city)) {
            LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_CITY);
        }
        refundLossApply.setProvince(province);
        refundLossApply.setCity(city);
        //计算逾期天数和金额，并返回
        refundLossApply = this.getOverdueInfo(refundLossApply);
        BigDecimal refundableAmount = new BigDecimal(0);
        //计算最终实际返还的押金或者保证金        押金-逾期金额 = 最终返还押金/保证金
        if(refundLossApply.getAmount().compareTo(refundLossApply.getOverdueFee())>=0) {
            refundableAmount = refundLossApply.getAmount().subtract(refundLossApply.getOverdueFee());
        }
        refundLossApply.setRefundableAmount(refundableAmount);
        refundLossApply.setFinalRefundFee(refundableAmount);//申请时候，应退金额等同于实际金额
        //更新月卡应退金额
        this.upTimePackOrderRefundFee(refundLossApply);
        if (insert(refundLossApply)) {
            batteryLossRecord.setAuditRefundNo(lossRefund_no);
            batteryLossRecord.setAuditStatus(RefundStatus.APPLY.getCode());
            batteryLossRecord.setAuditTime(time);

            batteryLossRecordService.updateById(batteryLossRecord);

            return refundLossApply;
        }
        return null;
    }

    /**
     * 审核丢失找回
     *
     * @param lossAuditDto
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundLossApply lossAuditRetrieve(LossAuditDto lossAuditDto) {
        SysUser sysUser = sysUserService.getCurrentUser();
        RefundLossApply refundLossApply = selectById(lossAuditDto.getId());
        if (Objects.isNull(refundLossApply)) {
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_NOT_DATA);
        }
        BatteryLossRecord batteryLossRecord = batteryLossRecordService.selectById(refundLossApply.getLossRecordId());
        if (Objects.isNull(batteryLossRecord)) {
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_BATTERY_NOT_DATA);
        }
        //实际退款金额，押金或者保证金
        refundLossApply.setFinalRefundFee(lossAuditDto.getFinalRefundFee());
        if (lossAuditDto.getFinalRefundFee().compareTo(refundLossApply.getAmount()) > 0) {
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_FINALREFUNDFEE_EXCEED_ERROR);
        }
        OrderBase orderBase = orderBaseService.selectById(refundLossApply.getOrderNo());
        if (Objects.isNull(orderBase)) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        //审核原因
        refundLossApply.setAuditReason(lossAuditDto.getAuditReason());
        refundLossApply.setAuditorSysId(sysUser.getId());
        refundLossApply.setAuditorSysName(sysUser.getUsername());
        refundLossApply.setAuditTime(new Date());
        if (Objects.nonNull(lossAuditDto.getStatus())) {
            if (lossAuditDto.getStatus().equals(RefundStatus.APPLY.getCode())) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_AUDIT_ERROR);
            }
            if (refundLossApply.getStatus().equals(lossAuditDto.getStatus())) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_DATA_ERROR);
            }
        }

        if (Objects.nonNull(lossAuditDto.getCompanyFee())) {
            if (lossAuditDto.getCompanyFee().compareTo(refundLossApply.getCompanyFee()) > 0) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_COMPANYFEE_EXCEED_ERROR);
            }
            refundLossApply.setCompanyFee(lossAuditDto.getCompanyFee());
        }
        if (Objects.nonNull(lossAuditDto.getCardDay())) {
            if (lossAuditDto.getCardDay() > refundLossApply.getCardDay()) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_CARDDAY_EXCEED_ERROR);
            }
            refundLossApply.setCardDay(lossAuditDto.getCardDay());
        }
        if (Objects.nonNull(lossAuditDto.getUserId())) {
            refundLossApply.setUserId(lossAuditDto.getUserId());
        }
        if (Objects.nonNull(lossAuditDto.getUserMobile())) {
            refundLossApply.setUserMobile(lossAuditDto.getUserMobile());
        }
        if (Objects.nonNull(lossAuditDto.getUserNickname())) {
            refundLossApply.setUserNickname(lossAuditDto.getUserNickname());
        }
        if (Objects.nonNull(lossAuditDto.getUserRealName())) {
            refundLossApply.setUserRealName(lossAuditDto.getUserRealName());
        }
        if (Objects.nonNull(lossAuditDto.getAuditReason())) {
            refundLossApply.setAuditReason(lossAuditDto.getAuditReason());
        }
        if (lossAuditDto.getStatus().equals(RefundStatus.PASS.getCode())) {
            batteryLossRecord.setStatus(1);
            batteryLossRecord.setAuditStatus(RefundStatus.PASS.getCode());
            batteryLossRecord.setRetrieveTime(new Date());
            refundLossApply.setStatus(RefundStatus.PASS.getCode());

            //先返月卡优惠券，再返押金，避免月卡过程中异常导致押金已退回，数据被回滚
            if (Objects.nonNull(refundLossApply.getCompanyFee())) {
                if (refundLossApply.getCompanyFee().doubleValue() > 0) {
                    remandCompanyWalletBalence(refundLossApply, sysUser);//退还企业月卡余额
                }
            }
            if (Objects.nonNull(refundLossApply.getCardDay())) {
                if (refundLossApply.getCardDay() > 0) {
                    //退回个人优惠券
                    remandUserTimepackOrderCardCoupon(refundLossApply, sysUser);
                }
            }

            if (Objects.nonNull(refundLossApply.getDepositCompanyOrderNos())) {
                //企业用户
                remandCompanyWalletDeposit(refundLossApply, sysUser);//退还企业保证金
            } else {
                //个人用户
                remandUserWallet(refundLossApply, sysUser);

            }
            orderBase.setOrderStatus(OrderStatus.LOSE_REMAND.getCode());
            orderBaseService.updateById(orderBase);
            refundLossApply.setRefunderSysId(sysUser.getId());
            refundLossApply.setRefunderSysName(sysUser.getUsername());
            refundLossApply.setRefundTime(new Date());

            // 添加电池恢复日志log
            Map<String,Object> map = new HashMap<>();
            map.put("barCode",refundLossApply.getBarCode());
            map.put("user_id",orderBase.getUserId());
            map.put("user_name",sysUser.getUsername());
            map.put("order_no",orderBase.getOrderNo());
            batteryLogUtil.createBatteryLog(BatteryLogType.RECOVERY.getCode(),map);

        } else if (lossAuditDto.getStatus().equals(RefundStatus.NO_PASS.getCode())) {
            refundLossApply.setStatus(RefundStatus.NO_PASS.getCode());
            batteryLossRecord.setAuditStatus(RefundStatus.NO_PASS.getCode());
            //更新该次提交的图片全部为已删除
            refundLossApplyImgService.updateAllIsdeleteToLossId(refundLossApply.getLossRecordId(), true);
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_AUDIT_ERROR);
        }
        updateById(refundLossApply);
        batteryLossRecordService.updateById(batteryLossRecord);

        return refundLossApply;

    }

    @Override
    public Page<RefundLossApply> applyRetrieveList(Pageable<RefundLossApplyQueryDto> pageable) {
        RefundLossApplyQueryDto dto = pageable.getQuery();
        Wrapper<RefundLossApply> wrapper = new EntityWrapper();
        wrapper = QueryResolverUtils.parse(dto, wrapper);
        Page<RefundLossApply> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        /*for(RefundLossImgDto lossImgDto : page.getRecords()){
            DmsSupplier dmsSupplier = dmsSupplierService.selectById(planReturnDto.getSupplierId());
            if(Objects.nonNull(dmsSupplier)){
                planReturnDto.setAbbreviation(dmsSupplier.getAbbreviation());
            }
            List<DmsPlanImg> imgList =  dmsPlanImgService.selectList(new EntityWrapper<DmsPlanImg>()
                    .eq("plan_id",planReturnDto.getId())
                    .eq("is_deleted", IsTrueEnum.FALSE.getCode()).eq("type",0));
            if(imgList.size() > 0){
                planReturnDto.setImgList(imgList);
            }
        }*/
        return page;
    }

    /**
     * 审核通过，恢复个人押金,并退款
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean remandUserWallet(RefundLossApply refundLossApply, SysUser sysUser) {
        /**
         * 1、查询个人押金订单
         * 2、生成对应天数的优惠券到账户上
         */
        Integer userID = refundLossApply.getUserId();
        String[] depositOrderNos = null;
        BigDecimal finalRefundFee = new BigDecimal(0d);//实际要退回的押金或者保证金
        boolean isRefundOK = false;
        if (Objects.nonNull(refundLossApply.getDepositOrderNos())) {
            if (refundLossApply.getDepositOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                depositOrderNos = refundLossApply.getDepositOrderNos().substring(0, refundLossApply.getDepositOrderNos().length() - 1).split(",");
            } else {
                depositOrderNos = refundLossApply.getDepositOrderNos().split(",");
            }
            log.warn("审核通过，恢复个人押金,并退款chargeOrder:{}", depositOrderNos);
            //查询每一个押金订单号,恢复订单状态为订单完成
            String order = depositOrderNos[0];
            //for (String order : depositOrderNos) {
            Wrapper<UserWalletChargeOrder> chargeOrderWrapper = new EntityWrapper<>();
            chargeOrderWrapper.eq("charge_order_no", order)
                    .eq("user_id", userID);
            UserWalletChargeOrder userWalletChargeOrder = userWalletChargeOrderService.selectOne(chargeOrderWrapper);
            if (Objects.isNull(userWalletChargeOrder)) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_NOT_USER_CHARGEORDER_ERROR);
            }
            if (userWalletChargeOrder.getStatus().equals(OrderStatus.LOSE.getCode())) {
                if (Objects.nonNull(refundLossApply.getFinalRefundFee())) {
                    finalRefundFee = refundLossApply.getFinalRefundFee();
                }
                if (finalRefundFee.compareTo(new BigDecimal(userWalletChargeOrder.getFee())) > 0) {
                    LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_FINALREFUNDFEE_EXCEED_ERROR);
                }
                userWalletChargeOrder.setStatus(OrderStatus.FINISH.getCode());
                if (!userWalletChargeOrderService.updateById(userWalletChargeOrder)) {
                    LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_UPDATE_DEPOSIT_STATUS_ERROR);
                }
                //更新用户钱包金额
                UserWallet userWallet = userWalletService.selectUserWallet(userID, WalletEnum.DEPOSIT.getCode(), refundLossApply.getProvince(), refundLossApply.getCity());
                if (Objects.isNull(userWallet)) {
                    LeaseException.throwSystemException(LeaseExceEnums.WALLET_NOT_EXIST);
                }
                Double userDeposit = userWallet.getMoney();

                if (finalRefundFee.doubleValue() > 0d) {//实际要退回的押金大于0
                    userDeposit = userDeposit + finalRefundFee.doubleValue();
                    userWallet.setMoney(userDeposit);
                    if (!userWalletService.updateById(userWallet)) {//更新个人钱包
                        LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_UPDATE_WALLET_STATUS_ERROR);
                    }
                    //设置支付订单为完成，然后执行部分或者完全退款
                    isRefundOK = userWalletChargeOrderService.refundPart(userWalletChargeOrder.getChargeOrderNo(), finalRefundFee, true);
                    if (isRefundOK == false) {
                        log.error("退回失败：{}", order);
                        LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
                    }
                    // 添加个人资金流水
                    DateForFeeUtil.createFlow(2, 1, 1, 1, new BigDecimal(0),
                            finalRefundFee, userID,
                            CapitalFlowType.BATTERY_RECOVERY_DEDUCTION_MONTHLY_CARD_REVOCATION.getCode(), false, 1);

                    // 如果有逾期 记录逾期资金流水
                    if (refundLossApply.getOverdueFee().doubleValue() > 0) {
                        DateForFeeUtil.createFlow(2, 2, 2, 1, new BigDecimal(0),
                                refundLossApply.getOverdueFee(), userID,
                                CapitalFlowType.BATTERIES_RECEIVE_OVERDUE_DEDUCTIONS.getCode(), false, 1);
                    }
                } else {
                    //如果退回金额为0，则逾期过长，押金已全额扣光，押金不做实际退回。仅清空金额

                    //设置支付订单为完成，然后执行部分或者完全退款
                    isRefundOK = userWalletChargeOrderService.refundPart(userWalletChargeOrder.getChargeOrderNo(), finalRefundFee, true);
                    if (isRefundOK == false) {
                        log.error("退回失败：{}", order);
                        LeaseException.throwSystemException(LeaseExceEnums.ORDER_REFUND_FAIL);
                    }

                    //添加扣除所有退回押金流水
                    DateForFeeUtil.createFlow(2, 2, 2, 1, new BigDecimal(0),
                            finalRefundFee, userID,
                            CapitalFlowType.BATTERIES_RECEIVE_OVERDUE_DEDUCTIONS.getCode(), false, 1);
                }
            } else {
                //押金订单状态非丢失状态
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_CHARGEORDER_NOT_STATUS_ERROR);
            }
            //}

        }
        if (isRefundOK) {
            return true;
        }
        LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_AUDIT_ERROR);
        return false;
    }

    /**
     * 审核通过，发放个人优惠券
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean remandUserTimepackOrderCardCoupon(RefundLossApply refundLossApply, SysUser sysUser) {
        /**
         * 1、查询个人押金订单
         * 2、生成对应天数的优惠券到账户上
         */

        Integer userID = refundLossApply.getUserId();
        Integer companyId = refundLossApply.getCompanyId();
        String[] chargeOrderNOS = null;
        CouponCardRemandDto cardRemandDto = new CouponCardRemandDto();
        cardRemandDto.setCouponId(88);
        cardRemandDto.setUserId(userID);
        cardRemandDto.setProvince(refundLossApply.getProvince());
        cardRemandDto.setCity(refundLossApply.getCity());
        cardRemandDto.setNum(refundLossApply.getCardDay());
        CouponKey couponKey = couponService.generateRemandCard(cardRemandDto);
        log.warn("审核通过，发放给ID<{},{}>个人优惠券：{}天,城市：{}", userID, refundLossApply.getUserNickname(), couponKey.getNum(), couponKey.getCity());
        couponDataService.generateCouponData(couponKey, "电池找回，剩下月卡天数补偿", sysUser.getUsername());

        if (Objects.nonNull(refundLossApply.getOrderNos())) {
            if (refundLossApply.getOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                chargeOrderNOS = refundLossApply.getOrderNos().substring(0, refundLossApply.getOrderNos().length() - 1).split(",");
            } else {
                chargeOrderNOS = refundLossApply.getOrderNos().split(",");
            }
            log.warn("恢复个人扣除月卡部分订单状态chargeOrderNOS:{}", chargeOrderNOS);
            //查询每一个月租订单号
            List<TimePackageOrder> timePackageOrderList = this.getTimePackOrderList(chargeOrderNOS, userID);
            for (TimePackageOrder timePackageOrder : timePackageOrderList) {

                if (!timePackageOrder.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                    //非企业月卡部分
                    timePackageOrder.setStatus(OrderStatus.LOSE_REMAND.getCode());
                    timePackageOrderService.updateById(timePackageOrder);
                }
            }

        }

        BigDecimal fee = new BigDecimal(0);
        if (couponKey.getType().equals(CouponType.IMMEDIATE.getCode())) {
            BigDecimal dayFee = DateForFeeUtil.dateFee(couponKey.getCity());
            fee = dayFee.multiply(new BigDecimal(couponKey.getNum()));
        } else {
            fee = new BigDecimal(couponKey.getFree());
        }
        DateForFeeUtil.createFlow(1, 1, 1, 1, fee,
                new BigDecimal(0), couponKey.getUserId(),
                CapitalFlowType.BATTERY_RECOVERY_DEDUCTION_MONTHLY_CARD_REVOCATION.getCode(), false, 1);
        return true;
    }

    /**
     * 恢复企业保证金，插入找回流水，增加企业押金
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean remandCompanyWalletDeposit(RefundLossApply refundLossApply, SysUser sysUser) {
        /**
         * 1、查询企业保证金
         * 2、恢复保证金金额  --- 极端情况：财务恢复时候，客服点击了丢失。先后处理问题。使用mysql语句自动处理
         * 2、插入一条恢复流水
         * 3、恢复
         */
        Integer userID = refundLossApply.getUserId();
        Integer companyId = refundLossApply.getCompanyId();
        String[] recordOderNOS = null;
        boolean isRefundOK = false;
        if (Objects.nonNull(refundLossApply.getDepositCompanyOrderNos())) {
            if (refundLossApply.getDepositCompanyOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                recordOderNOS = refundLossApply.getDepositCompanyOrderNos().substring(0, refundLossApply.getDepositCompanyOrderNos().length() - 1).split(",");
            } else {
                recordOderNOS = refundLossApply.getDepositCompanyOrderNos().split(",");
            }
            log.warn("恢复企业保证金，插入找回流水，增加企业押金recordOderNOS:{}", recordOderNOS);
            //更新企业钱包保证金
            CompanyWallet companyWallet = companyWalletService.selectCompanyWallet(companyId, WalletEnum.DEPOSIT.getCode(), refundLossApply.getProvince(), refundLossApply.getCity());
            if (Objects.isNull(companyWallet)) {
                LeaseException.throwSystemException(LeaseExceEnums.WALLET_NOT_EXIST);
            }
            Double companyDeposit = refundLossApply.getFinalRefundFee().doubleValue();//取得审批填写的实际退回押金金额
            Double companyDepositUp = companyDeposit + companyWallet.getMoney();//退回金额加上钱包金额
            companyWallet.setMoney(companyDepositUp);
            isRefundOK = companyWalletService.updateById(companyWallet);//更新企业钱包
            //查询每一个押金订单号
            String order = recordOderNOS[0];
            //for (String order : recordOderNOS) {
            Wrapper<CompanyWalletUseRecord> chargeOrderWrapper = new EntityWrapper<>();
            chargeOrderWrapper.eq("trade_no", order)
                    .eq("operation_type", CompanyUserPayType.DEDUCT_THE_DEPOSIT.getCode())
                    .eq("user_id", userID);
            CompanyWalletUseRecord companyWalletUseRecord = companyWalletUseRecordService.selectOne(chargeOrderWrapper);
            if (Objects.isNull(companyWalletUseRecord)) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_NOT_COMPANY_CHARGEORDER_ERROR);
            }
            if (refundLossApply.getFinalRefundFee().compareTo(new BigDecimal(companyWalletUseRecord.getFee())) > 0) {
                LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_FINALREFUNDFEE_EXCEED_ERROR);
            }
            //插入一条找回电池退还保证金流水
            companyWalletUseRecordService.insertCompanyUserWalletUseRecord(
                    companyWallet,
                    companyDeposit,
                    CompanyUserPayType.DEDUCT_THE_DEPOSIT_RETURN.getCode(),
                    companyWalletUseRecord.getTradeNo(),
                    userID,
                    sysUser.getId(),
                    sysUser.getUsername(),
                    0d
            );
            // 插入资金流水
            DateForFeeUtil.createFlow(2, 1, 1, 2, new BigDecimal(0),
                    new BigDecimal(companyDeposit), companyWallet.getCompanyId(),
                    CapitalFlowType.BATTERY_RECOVERY_DEDUCTION_MONTHLY_CARD_REVOCATION.getCode(), false, 1);

            // 如果有逾期 扣除逾期金额
            if (refundLossApply.getOverdueFee().doubleValue() > 0) {
                // 插入资金流水
                DateForFeeUtil.createFlow(2, 2, 2, 2, new BigDecimal(0),
                        new BigDecimal(companyDeposit), companyWallet.getCompanyId(),
                        CapitalFlowType.BATTERIES_RECEIVE_OVERDUE_DEDUCTIONS.getCode(), false, 1);
            }
        }
        if (isRefundOK) {
            return true;
        }
        LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_AUDIT_ERROR);
        return false;
    }

    /**
     * 恢复企业扣除月卡部分余额
     *
     * @param refundLossApply
     * @param sysUser
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean remandCompanyWalletBalence(RefundLossApply refundLossApply, SysUser sysUser) {
        /**
         * 1、查询企业余额
         * 2、恢复扣除余额  --- 极端情况：财务恢复时候，客服点击了丢失。先后处理问题。使用mysql语句自动处理
         * 2、插入一条恢复流水
         * 3、恢复
         */
        Integer userID = refundLossApply.getUserId();
        Integer companyId = refundLossApply.getCompanyId();
        String[] chargeOrderNOS = null;
        boolean isRefundOK = false;
        if (Objects.nonNull(refundLossApply.getOrderNos())) {
            if (refundLossApply.getOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                chargeOrderNOS = refundLossApply.getOrderNos().substring(0, refundLossApply.getOrderNos().length() - 1).split(",");
            } else {
                chargeOrderNOS = refundLossApply.getOrderNos().split(",");
            }
            log.warn("恢复企业扣除月卡部分余额chargeOrderNOS:{}", chargeOrderNOS);


            //查询每一个月租订单号
            List<TimePackageOrder> timePackageOrderList = this.getTimePackOrderList(chargeOrderNOS, userID);
            for (TimePackageOrder timePackageOrder : timePackageOrderList) {
                if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                    timePackageOrder.setStatus(OrderStatus.LOSE_REMAND.getCode());
                    timePackageOrderService.updateById(timePackageOrder);

                    //查询企业订单记录
                    CompanyWalletChargeOrder companyWalletChargeOrder = companyWalletChargeOrderService.selectChargeOrder(timePackageOrder.getOrderNo());
                    if(Objects.isNull(companyWalletChargeOrder)){
                        LeaseException.throwSystemException(LeaseExceEnums.LOSS_AUDIT_NOT_COMPANY_CHARGEORDER_ERROR);
                    }
                    //更新企业钱包余额
                    CompanyWallet companyWallet = companyWalletService.selectCompanyWallet(companyId, companyWalletChargeOrder.getWalletType());
                    if (Objects.isNull(companyWallet)) {
                        LeaseException.throwSystemException(LeaseExceEnums.WALLET_NOT_EXIST);
                    }
                    Double companyBalance = timePackageOrder.getRefundFee().doubleValue();//取得月卡计算的退回金额
                    Double companyBalanceUp = companyBalance + companyWallet.getMoney();//退回金额加上钱包金额
                    companyWallet.setMoney(companyBalanceUp);
                    isRefundOK = companyWalletService.updateById(companyWallet);//更新企业钱包

                    //插入一条找回电池退还余额流水
                    companyWalletUseRecordService.insertCompanyUserWalletUseRecord(
                            companyWallet,
                            timePackageOrder.getRefundFee().doubleValue(),
                            CompanyUserPayType.DEDUCT_THE_BALENCE_RETURN.getCode(),
                            timePackageOrder.getOrderNo(),
                            userID,
                            sysUser.getId(),
                            sysUser.getUsername(),
                            0d
                    );
                    // 插入资金流水
                    DateForFeeUtil.createFlow(2, 1, 1, 2, new BigDecimal(0),
                            timePackageOrder.getRefundFee(), companyWallet.getCompanyId(),
                            CapitalFlowType.BATTERY_RECOVERY_DEDUCTION_MONTHLY_CARD_REVOCATION.getCode(), false, 1);

                    // 如果有逾期 扣除逾期金额
                    if (refundLossApply.getOverdueFee().doubleValue() > 0) {
                        DateForFeeUtil.createFlow(2, 2, 2, 2, new BigDecimal(0),
                                refundLossApply.getOverdueFee(), companyWallet.getCompanyId(),
                                CapitalFlowType.BATTERY_RECOVERY_DEDUCTION_MONTHLY_CARD_REVOCATION.getCode(), false, 1);
                    }
                } else {
                    //个人部分，未处理

                }
            }
            if (isRefundOK) {
                return true;
            }
        }
        LeaseException.throwSystemException(LeaseExceEnums.LOSS_APPLY_AUDIT_ERROR);
        return false;

    }

    /**
     * 获取逾期信息
     *
     * @param refundLossApply
     * @return
     */
    public RefundLossApply getOverdueInfo(RefundLossApply refundLossApply) {
        String city = refundLossApply.getCity();
        String province = refundLossApply.getProvince();
        Integer userID = refundLossApply.getUserId();
        BigDecimal beOverdueFee = new BigDecimal(8d);//逾期金额
        Integer beOverdueNub = 3;//宽限的逾期天数
        BigDecimal overdueFee = new BigDecimal(0d);//实际扣除的逾期金额
        Integer overdueDay = 0;//实际逾期的天数
        String[] chargeOrderNOS = null;
        Date validTime = null;//月卡到期时间
        Integer cardDay = 0;//等待计算的月卡到期天数
        //查询押金缴费配置
        FeeStandard feeStandard = feeStandardService.getFeeStandard(city);
        if (Objects.nonNull(feeStandard)) {
            beOverdueFee = feeStandard.getBeOverdueFee();
            beOverdueNub = feeStandard.getBeOverdueNub();
        }
        //循环查询月卡，计算累积天数，加上宽限的天数，得到最终的逾期时间，然后计算出实际逾期天数
        if (Objects.nonNull(refundLossApply.getOrderNos())) {
            if (refundLossApply.getOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                chargeOrderNOS = refundLossApply.getOrderNos().substring(0, refundLossApply.getOrderNos().length() - 1).split(",");
            } else {
                chargeOrderNOS = refundLossApply.getOrderNos().split(",");
            }
            List<TimePackageOrder> timePackageOrderList = this.getTimePackOrderList(chargeOrderNOS, userID);
            //查询每一个押金订单号
            for (TimePackageOrder timePackageOrder : timePackageOrderList) {

                if (Objects.isNull(timePackageOrder.getValidTime())) {
                    cardDay += timePackageOrder.getNum();
                } else {
                    if (Objects.isNull(validTime)) {
                        if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                            validTime = timePackageOrder.getValidTime();
                        } else {
                            //个人部分
                            validTime = timePackageOrder.getValidTime();
                        }
                    } else {
                        if (timePackageOrder.getValidTime().after(validTime)) {
                            validTime = timePackageOrder.getValidTime();
                        }
                    }
                }
            }
            if (cardDay > 0) {
                validTime = DateUtil.addDay(validTime, cardDay);
            }
            if (Objects.nonNull(validTime)) {
                validTime = DateUtil.addDay(validTime, beOverdueNub);
                if (validTime.before(new Date())) {
                    //计算逾期天数
                    overdueDay = TimeUtils.dayDiff2(validTime,new Date());
                    //计算逾期金额
                    overdueFee = beOverdueFee.multiply(new BigDecimal(overdueDay));
                }
            }
        }

        refundLossApply.setOverdueFee(overdueFee);
        refundLossApply.setOverdueDay(overdueDay);

        return refundLossApply;
    }

    /**
     * 更新每张月卡的实际返还金额，为可退和不可退金额提前计算好。
     *
     * @param refundLossApply
     * @return
     */
    public RefundLossApply upTimePackOrderRefundFee(RefundLossApply refundLossApply) {
        Integer userID = refundLossApply.getUserId();
        BigDecimal companyFee = Objects.isNull(refundLossApply.getCompanyFee()) ? BigDecimal.valueOf(0):refundLossApply.getCompanyFee() ;//总共退回的企业金额
        String[] chargeOrderNOS = null;
        //循环查询月卡，计算累积天数，加上宽限的天数，得到最终的逾期时间，然后计算出实际逾期天数
        if (Objects.nonNull(refundLossApply.getOrderNos())) {
            if (refundLossApply.getOrderNos().endsWith(",")) {//判断最后一位是不是逗号
                chargeOrderNOS = refundLossApply.getOrderNos().substring(0, refundLossApply.getOrderNos().length() - 1).split(",");
            } else {
                chargeOrderNOS = refundLossApply.getOrderNos().split(",");
            }

            List<TimePackageOrder> timePackageOrderList = this.getTimePackOrderList(chargeOrderNOS, userID);
            //查询每一个押金订单号
            for (TimePackageOrder timePackageOrder : timePackageOrderList) {
                BigDecimal refundfee = BigDecimal.valueOf(0);
                if (timePackageOrder.getFormType().equals(TimePackOrderFromType.COMPANYPAY.getType())) {
                    if (companyFee.compareTo(timePackageOrder.getFee()) >= 0) {
                        //可以退金额足够支付月卡金额
                        refundfee = timePackageOrder.getFee();
                    } else {
                        //可以退的金额不足支付月卡金额,则剩余金额直接赋值为应退金额
                        refundfee = companyFee;
                    }
                    companyFee = companyFee.subtract(refundfee);
                    log.warn("月卡{},退款金额为：{},总剩余{}", timePackageOrder.getOrderNo(), refundfee, companyFee);
                    timePackageOrder.setRefundFee(refundfee);
                    timePackageOrder.setRefundTime(new Date());
                }
            }
            timePackageOrderService.updateBatchById(timePackageOrderList);
        }

        return refundLossApply;
    }

    /**
     * 获取用户指定多张月卡信息
     *
     * @param chargeOrderNOS
     * @param userID
     * @return
     */
    public List<TimePackageOrder> getTimePackOrderList(String[] chargeOrderNOS, Integer userID) {
        Wrapper<TimePackageOrder> packageOrderWrapper = new EntityWrapper<>();
        packageOrderWrapper.in("order_no", chargeOrderNOS)
                .eq("user_id", userID)
                .orderBy("valid_time", true).orderBy("pay_time", true);
        List<TimePackageOrder> timePackageOrderList = timePackageOrderService.selectList(packageOrderWrapper);
        return timePackageOrderList;
    }
}
