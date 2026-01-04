package com.gizwits.lease.meituan.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.QueryResolverUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.enums.SmsPlatform;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.meituan.dto.*;
import com.gizwits.lease.meituan.dto.offline.*;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.gizwits.lease.meituan.dao.MeituanRefundChargeOrderDao;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrderLog;
import com.gizwits.lease.meituan.entity.MeituanWalletChargeOrder;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderLogService;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.meituan.service.MeituanWalletChargeOrderService;
import com.gizwits.lease.meituan.vo.MeituanRefundChargeOrderVo;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.refund.dto.RefundDepositListDto;
import com.gizwits.lease.trade.service.TradeWeixinService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.util.*;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.qshd.util.kafka.QshdKafkaProducer;
import org.apache.commons.collections.map.HashedMap;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Ref;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-12-26
 */
@Service
public class MeituanRefundChargeOrderServiceImpl extends ServiceImpl<MeituanRefundChargeOrderDao, MeituanRefundChargeOrder> implements MeituanRefundChargeOrderService {

    private static Logger logger = LoggerFactory.getLogger(MeituanRefundChargeOrderService.class);
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;
    @Autowired
    private MeituanWalletChargeOrderService meituanWalletChargeOrderService;
    @Autowired
    private UserWalletService userWalletService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private TimePackageOrderBlockedService timePackageOrderBlockedService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private MeituanPushLogUtil meituanPushLogUtil;
    @Autowired
    private TradeWeixinService tradeWeixinService;
    @Autowired
    private MeituanRefundChargeOrderLogService meituanRefundChargeOrderLogService;

    @Autowired
    private MeituanRefundChargeOrderDao refundChargeOrderDao;

    /**
     * 导出数据
     *
     * @param listQueryDtoPageable
     * @return
     */
    @Override
    public Page<MeituanRefundChargeOrder> getPageExport(Pageable<MeituanRefundListQueryDto> listQueryDtoPageable) {
        //        Integer pagesize = listQueryDtoPageable.getSize();
//        Integer current = listQueryDtoPageable.getCurrent();
//        Integer start = (current - 1) * pagesize;

        Page<MeituanRefundChargeOrder> refundChargeOrderPage = new Page<>();
        Wrapper<MeituanRefundChargeOrder> entityWrapper = new EntityWrapper<>();
//        refundChargeOrderPage.setSize(pagesize);
//        refundChargeOrderPage.setCurrent(current);
        MeituanRefundListQueryDto queryDto=listQueryDtoPageable.getQuery();
        entityWrapper = QueryResolverUtils.parse(queryDto, entityWrapper);
        BeanUtils.copyProperties(listQueryDtoPageable, refundChargeOrderPage);

        return selectPage(refundChargeOrderPage,entityWrapper);
    }

    /**
     * 查询退款订单是否在存在,不存在返回false，存在返回true
     *
     * @param orderVo
     * @return
     */
    @Override
    public boolean judgeRefundOrderIsExsit(MeituanRefundChargeOrderVo orderVo) {
        Wrapper<MeituanRefundChargeOrder> wrapper = new EntityWrapper<>();
        boolean isret =false;
        if(!ParamUtil.isNullOrEmptyOrZero(orderVo.getChargeOrderNo())){
            wrapper.eq("charge_order_no", orderVo.getChargeOrderNo());
            isret =true;
        }
        if(!ParamUtil.isNullOrEmptyOrZero(orderVo.getTradeNo())){
            wrapper.eq("trade_no", orderVo.getTradeNo());
            isret =true;
        }
        if(!ParamUtil.isNullOrEmptyOrZero(orderVo.getTradeNo())){
            wrapper.eq("mt_refund_no", orderVo.getMtRefundNo());
            isret =true;
        }
        if(!isret){
            return false;
        }
        wrapper.last("limit 1");
        MeituanRefundChargeOrder refundChargeOrder = selectOne(wrapper);
        return !ParamUtil.isNullOrEmptyOrZero(refundChargeOrder);
    }

    /**
     * 查询退款订单是否在存在,不存在返回false，存在返回true
     *
     * @param orderVo
     * @return
     */
    @Override
    public MeituanRefundChargeOrder getRefundOrder(MeituanRefundChargeOrderVo orderVo) {
        Wrapper<MeituanRefundChargeOrder> wrapper = new EntityWrapper<>();
        boolean isret =false;
        if(!ParamUtil.isNullOrEmptyOrZero(orderVo.getChargeOrderNo())){
            wrapper.eq("charge_order_no", orderVo.getChargeOrderNo());
            isret =true;
        }
        if(!ParamUtil.isNullOrEmptyOrZero(orderVo.getTradeNo())){
            wrapper.eq("trade_no", orderVo.getTradeNo());
            isret =true;
        }
        if(!ParamUtil.isNullOrEmptyOrZero(orderVo.getTradeNo())){
            wrapper.eq("mt_refund_no", orderVo.getMtRefundNo());
            isret =true;
        }
        if(!isret){
            return null;
        }
        wrapper.last("limit 1");
        MeituanRefundChargeOrder refundChargeOrder = selectOne(wrapper);
        return refundChargeOrder;
    }

    /**
     * @param listQueryDtoPageable
     * @return
     * @Author fuzball
     * @Description 获取美团线下退款申请列表
     * @Date 2020/1/11 13:44
     * @Param
     */
    @Override
    public Page<MeituanRefundChargeOrder> getPage(Pageable<MeituanRefundListQueryDto> listQueryDtoPageable) {
        Page<MeituanRefundChargeOrder> refundChargeOrderPage = new Page<>();
        Wrapper<MeituanRefundChargeOrder> entityWrapper = new EntityWrapper<>();
        MeituanRefundListQueryDto queryDto=listQueryDtoPageable.getQuery();
        entityWrapper = QueryResolverUtils.parse(queryDto, entityWrapper);
        BeanUtils.copyProperties(listQueryDtoPageable, refundChargeOrderPage);

        return selectPage(refundChargeOrderPage,entityWrapper);
    }
    /**
     * @param userId
     * @return
     * @Author fuzball
     * @Description 查看个人已申请退款记录
     * @Date 2020/1/11 13:44
     * @Param
     */
    @Override
    public List<RefundDepositListDto> getApplyOrderList(Integer userId){
       List<RefundDepositListDto> list = refundChargeOrderDao.getApplyOrderList(userId);
        return list;
    }


    /**
     * @return
     * @Author fuzball
     * @Description 财务线下审核美团退款结果
     * @Date 2020/1/11 15:01
     * @Param
     */
    @Override
    public MeituanRefundChargeOrder ApprovalRefundChargeOrder(MeituanbackendRefundApplyDto refundApplyDto, SysUser sysUser) {
        MeituanRefundChargeOrder chargeOrder = selectById(refundApplyDto.getId());
        if(Objects.isNull(chargeOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_NOT_EXIT_ERROR);
        }
        if(RefundStatus.REFUNDED.getCode().equals(refundApplyDto.getApplyStatus())
                ||RefundStatus.NO_PASS.getCode().equals(refundApplyDto.getApplyStatus())
                ){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_AUDIT_CHARGEORDER_NOT_STATUS_ERROR);
        }

        chargeOrder.setBankCode(refundApplyDto.getBankCode());//银行编号
        chargeOrder.setCardBank(refundApplyDto.getCardBank());//银行卡类别   工商银行
        chargeOrder.setCardNum(refundApplyDto.getCardNum());//银行卡号
        chargeOrder.setCardName(refundApplyDto.getCardName());//银行户名
        chargeOrder.setCardPrivnce(refundApplyDto.getCardPrivnce());
        chargeOrder.setCardCity(refundApplyDto.getCardCity());
        chargeOrder.setCardOpenbank(refundApplyDto.getCardOpenbank());//开户行名称

        chargeOrder.setApplyStatus(refundApplyDto.getApplyStatus());
        String applyStatusDesc = RefundStatus.get(refundApplyDto.getApplyStatus()).getMsg();
        chargeOrder.setApplyStatusDesc(applyStatusDesc);

        SimpleDateFormat formattime = new SimpleDateFormat("mmss");// HH:mm:ss
        String refundOrderNo = chargeOrder.getChargeOrderNo()+formattime.format(new Date());
        //设置退款单号
        chargeOrder.setRefundChargeOrderNo(refundOrderNo);

        int mtRefundstatus = RefundStatus.getMtrefundStatus(refundApplyDto.getApplyStatus());
        String mtRefundstatusDesc = RefundMeituanStatus.get(mtRefundstatus).getMsg();
        chargeOrder.setRefundStatus(mtRefundstatus);
        chargeOrder.setRefundStatusDesc(mtRefundstatusDesc);

        chargeOrder.setRemake(refundApplyDto.getRemake());
        chargeOrder.setSysUserId(sysUser.getId());
        chargeOrder.setSysUserName(sysUser.getUsername());
        chargeOrder.setApplyTime(new Date());
        chargeOrder.updateById();
        if(chargeOrder.getApplyStatus().equals(RefundStatus.PASS.getCode())) {
            tradeWeixinService.offlineRefundmmpaysptrans(chargeOrder);
        }
        if(Objects.nonNull(chargeOrder.getMtDriverId())) {
            //发送请求到美团推送
            RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
            findDto.setMtDriverId(chargeOrder.getMtDriverId());
            findDto.setRefundNo(chargeOrder.getMtRefundNo());
            findDto.setTradeNo(chargeOrder.getTradeNo());
            meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);
        }
        return chargeOrder;
    }

    /**
     * @return 返回退款处理结果
     * @Author fuzball
     * @Description 美团侧申请供应商侧退款
     * @Date 2019/12/30 15:33
     * @Param user    用户身份信息
     * @Param infoDto 查询退款结果
     * @Param refundapplyqueryDto 美团提交退款金额数据
     */
    @Override
    public RefundapplyResultDto refundapply(User user, RefundableInfoDto infoDto, RefundapplyqueryDto refundapplyqueryDto) {
        //记录并写入数据，如果有重复数据，更新数据信息，有且仅在退款处理未完成时，处理退款订单需加锁
        String mtDriverId = null;
        if(user.getMtDriverId().equals(infoDto.getMtDriverId()) && user.getMtDriverId().equals(refundapplyqueryDto.getMtDriverId())){
            mtDriverId = user.getMtDriverId();
        }
        if(mtDriverId == null){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_ID_MISMATCH_ERROR);
        }
        redisService.lock(RefundapplyqueryDto.class, refundapplyqueryDto.getMtDriverId(), ()->{
            double totalRefundValue =refundapplyqueryDto.getTotalRefundValue();
            //查询退款返回结果
            List<RefundableInfoDto.RefundItem> ableRefundItemList = infoDto.getRefundItems();
            //美团提交退款申请
            List<RefundapplyqueryDto.refundItems> applyRefundItemList =  refundapplyqueryDto.getRefundItems();

            List<RefundapplyResultDto.refundItems> resultItemList =new ArrayList<>();
            for (RefundapplyqueryDto.refundItems refundItemsApply : applyRefundItemList) {
                //查询user_wallte_charge_order表是否有记录，无记录则直接返回不可退款
                EntityWrapper<UserWalletChargeOrder> chargeOrderEntityWrapper = new EntityWrapper<>();
                chargeOrderEntityWrapper.eq("mt_trade_no", refundItemsApply.getTradeNo()).eq("user_id", user.getId());
                chargeOrderEntityWrapper.last("limit 1");
                UserWalletChargeOrder chargeOrder = userWalletChargeOrderService.selectOne(chargeOrderEntityWrapper);

                boolean isNewRefundData = false;//是否为未录入的数据，判断是否是插入一条数据  默认不插入
                int isRefundable = 0;//默认不可退
                int refundType = 1;//退款类型1 押⾦ 2 租⾦
                if (Objects.nonNull(chargeOrder)) {
                    //写入美团退款申请数据
                    MeituanRefundChargeOrder meituanRefundChargeOrder = null;
                    //查询美团申请记录数据，
                    EntityWrapper<MeituanRefundChargeOrder> entityWrapper = new EntityWrapper<>();
                    entityWrapper.eq("mt_refund_no", refundItemsApply.getRefundNo()).eq("user_id", user.getId()).eq("mt_trade_no", refundItemsApply.getTradeNo());
                    entityWrapper.last("limit 1");
                    meituanRefundChargeOrder = selectOne(entityWrapper);
                    if (Objects.isNull(meituanRefundChargeOrder)) {
                        meituanRefundChargeOrder = new MeituanRefundChargeOrder();
                        meituanRefundChargeOrder.setChargeOrderNo(chargeOrder.getChargeOrderNo());
                        meituanRefundChargeOrder.setCtime(new Date());
                        isNewRefundData = true;
                    }

                    meituanRefundChargeOrder.setMtRefundNo(refundItemsApply.getRefundNo());//退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）
                    meituanRefundChargeOrder.setTradeNo(refundItemsApply.getTradeNo());//美团侧订单号
                    meituanRefundChargeOrder.setIsAll(refundItemsApply.getIsAll());//是否全部退款1 全部退 0 部分退

                    if (chargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {
                        refundType = 1;
                        meituanRefundChargeOrder.setRefundType(1);//退款类型1 押⾦ 2 租⾦
                    } else if (chargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {//月卡
                        refundType = 2;
                        meituanRefundChargeOrder.setRefundType(2);//退款类型1 押⾦ 2 租⾦
                    }
                    meituanRefundChargeOrder.setRefundValue(new BigDecimal(totalRefundValue));//退款金额
                    meituanRefundChargeOrder.setUtime(new Date());//数据更新时间
                    meituanRefundChargeOrder.setMtDriverId(user.getMtDriverId());//美团骑手标识
                    meituanRefundChargeOrder.setUserId(user.getId());//用户ID

                    meituanRefundChargeOrder.setRefundable(isRefundable);//是否可退 1可退 0不可退

                    //遍历查询结果
                    for (RefundableInfoDto.RefundItem ableItem:ableRefundItemList) {
                        if(refundType == ableItem.getRefundType()) {//查询结果类型一致则进入
                            isRefundable = ableItem.getRefundable();//查询结果不可退，则返回也是不可退，以查询结果为准
                            meituanRefundChargeOrder.setRefundable(isRefundable);//是否可退 1可退 0不可退

                            //判断charge_order的订单状态是否已经是5 订单完成,只有此状态才改变可退属性，否则其他状态全部为不可退
                            if (chargeOrder.getStatus().equals(OrderStatus.FINISH.getCode())) {
                                //插入或者更新数据
                                insertOrUpdate(meituanRefundChargeOrder);
                            } else if (isNewRefundData) {
                                insert(meituanRefundChargeOrder);
                            }

                            RefundapplyResultDto.refundItems resultItem = new RefundapplyResultDto.refundItems();
                            //是否全部退款1 全部退 0 部分退
                            resultItem.setIsAll(ableItem.getIsAll());
                            //退款描述
                            resultItem.setDesc(ableItem.getRefundDesc());
                            //是否可退 1可退 0不可退
                            resultItem.setRefundable(isRefundable);
                            //退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）
                            resultItem.setRefundNo(refundItemsApply.getRefundNo());
                            //退款类型1 押⾦ 2 租⾦
                            resultItem.setRefundType(refundType);
                            //美团侧订单号
                            resultItem.setTradeNo(ableItem.getTradeNo());
                            //退款⾦额
                            resultItem.setRefundValue(ableItem.getRefundValue());
                            //添加到集合
                            resultItemList.add(resultItem);
                        }
                    }

                } else {
                    //查询user_wallte_charge_order表数据为空，则直接返回不可退
                }

            }


            RefundapplyResultDto resultDto=null;
            resultDto.setMtDriverId(user.getMtDriverId());
            resultDto.setTotalRefundValue(totalRefundValue);
            resultDto.setRefundItems(resultItemList);
            return resultDto;
        });

        return null;
    }

    /**
     *  美团 - 校验是否可退金额
     * @param user
     * @param offlineApplyDto
     * @return
     */
    private RefundCheckDto checkMeituanIsRefund(User user, RefundOfflineApplyDto offlineApplyDto) {
        List<OrderBase> orderBaseList = orderBaseService.findByUserIdAndStatus(user.getId(), OrderStatus.USING.getCode());
        UserWalletChargeOrder chargeOrder = userWalletService.findValidRefundMeituanDeposit(user, offlineApplyDto.getTradeNo());

        RefundCheckDto checkDto = new RefundCheckDto();
        checkDto.setRefundNo(offlineApplyDto.getRefundNo());
        checkDto.setTradeNo(offlineApplyDto.getTradeNo());
        checkDto.setMtDriverId(offlineApplyDto.getMtDriverId());
        if(user.getStatus().equals(UserStatus.BLACK.getCode())) {
            //TODO 2020-2-28 15:41:39新增判断是否在黑名单
            checkDto.setRefundable(0);//是否可退 1可退 0不可退
            checkDto.setIsAll(0);//是否全部退款1 全部退 0 部分退
            checkDto.setRefundValue(0);//退款⾦额
            if (Objects.nonNull(chargeOrder)) {
                if (chargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {//押金
                    checkDto.setRefundType(1);//1押⾦ 2租⾦
                } else if (chargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {//月卡
                    checkDto.setRefundType(2);//1押⾦ 2租⾦
                }else{
                    checkDto.setRefundType(offlineApplyDto.getRefundType());
                }
                checkDto.setChageOrderNo(chargeOrder.getChargeOrderNo());
            } else {
                logger.error("用户在黑名单，请联系客服处理,绑定美团订单号:{},查询用户可退款信息：{},id:", offlineApplyDto.getTradeNo(), offlineApplyDto.getMtDriverId(), user.getId());
                checkDto.setRefundType(offlineApplyDto.getRefundType());//1押⾦ 2租⾦
            }

            checkDto.setRefundDesc("用户在黑名单，请联系客服处理");

        } else if (Objects.nonNull(orderBaseList)) {
            checkDto.setRefundable(0);//是否可退 1可退 0不可退
            checkDto.setIsAll(0);//是否全部退款1 全部退 0 部分退
            checkDto.setRefundValue(0);//退款⾦额
            if (Objects.nonNull(chargeOrder)) {
                if (chargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {//押金
                    checkDto.setRefundType(1);//1押⾦ 2租⾦
                } else if (chargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {//月卡
                    checkDto.setRefundType(2);//1押⾦ 2租⾦
                }else{
                    checkDto.setRefundType(offlineApplyDto.getRefundType());
                }
                checkDto.setChageOrderNo(chargeOrder.getChargeOrderNo());
            } else {
                logger.error("未查到绑定美团订单号:{},查询用户可退款信息：{},id:", offlineApplyDto.getTradeNo(), offlineApplyDto.getMtDriverId(), user.getId());
                checkDto.setRefundType(offlineApplyDto.getRefundType());//1押⾦ 2租⾦
            }

            checkDto.setRefundDesc("有使用中电池订单，请先归还电池");
        }else {
            //无使用中订单，查询系统押金和租金
            if (Objects.nonNull(chargeOrder)) {
                checkDto.setChageOrderNo(chargeOrder.getChargeOrderNo());
                //TODO 2020-3-4 10:30:58 判断订单状态符合退款条件  订单状态为已退款和退款失败
                if(chargeOrder.getStatus().equals(OrderStatus.FINISH.getCode())|| chargeOrder.getStatus().equals(OrderStatus.REFUND_FAIL.getCode())) {
                    if (chargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {//押金
                        UserWallet userWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), chargeOrder.getProvince(), chargeOrder.getCity());
                        if (userWallet.getMoney().doubleValue() != chargeOrder.getFee().doubleValue()) {
                            logger.info("钱包金额和订单金额不一致，用户id：{},金额：{}", chargeOrder.getUserId(), chargeOrder.getFee());
                        }
                        //SELECT IFNULL(sum(current_amount),0) as overduetotal FROM capital_flow WHERE user_id=47050 and type =17;
                        //SELECT * FROM capital_flow WHERE user_id=47050 and type =17;

                        //查询是否有逾期金额-----2019-12-30 因逾期记录原因，暂不查询逾期，全额退款
                        /*EntityWrapper<CapitalFlow> capitalFlowEntityWrapper = new EntityWrapper<>();
                        capitalFlowEntityWrapper.eq("","");
                        double ovTotal = capitalFlowDao.findUserOverdueTotal(userWallet.getId());*/
                        checkDto.setProvince(chargeOrder.getProvince());
                        checkDto.setCity(chargeOrder.getCity());
                        double refundValue = userWallet.getMoney().doubleValue();
                        if (refundValue > 0) {
                            checkDto.setRefundable(1);//是否可退 1可退 0不可退
                        } else {
                            checkDto.setRefundable(0);//是否可退 1可退 0不可退
                        }
                        checkDto.setIsAll(0);//是否全部退款1 全部退 0 部分退
                        checkDto.setRefundValue(refundValue);//退款⾦额
                        checkDto.setRefundType(1);//1押⾦ 2租⾦
                        String desc = "可退押金:" + refundValue;
                        checkDto.setRefundDesc(desc);
                    } else if (chargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {//月卡
                        double refundValue = 0;
                        int remainderDay = 0;
                        String desc = "";
                        try {
                            //查询是否有冻结记录
                            int blockCardNum = timePackageOrderBlockedService.selectCount(new EntityWrapper<TimePackageBlocked>()
                                    .eq("user_id", chargeOrder.getUserId())
                                    .eq("order_no", chargeOrder.getChargeOrderNo())
                                    .last("limit 1"));
                            if (blockCardNum > 0) {
                                refundValue = 0;
                                remainderDay = 0;
                                desc="月卡有冻结过,";
                            } else {
                                Map<String, Object> mapRefundInfo = timePackageOrderService.retreatTimePackageInfo(chargeOrder.getChargeOrderNo());
                                refundValue = new BigDecimal(mapRefundInfo.get("reFee").toString()).doubleValue();
                                remainderDay = Integer.valueOf(mapRefundInfo.get("remainderDay").toString());
                            }
                            if(chargeOrder.getIsrefund()) {
                                if (refundValue > 0) {
                                    checkDto.setRefundable(1);//是否可退 1可退 0不可退
                                } else {
                                    checkDto.setRefundable(0);//是否可退 1可退 0不可退
                                }
                                desc += "可退金额:" + refundValue + ",剩余有效天数：" + remainderDay;
                            }else{
                                checkDto.setRefundable(0);//是否可退 1可退 0不可退
                                desc += "该订单不可退，城市："+chargeOrder.getCity()+",申请退款金额："+refundValue +",剩余有效天数：" + remainderDay;
                            }
                            checkDto.setIsAll(0);//是否全部退款1 全部退 0 部分退
                            checkDto.setRefundValue(refundValue);//退款⾦额
                            checkDto.setRefundType(2);//1押⾦ 2租⾦

                        } catch (Exception ex) {
                            checkDto.setRefundType(2);//1押⾦ 2租⾦
                            desc = ex.getMessage();
                        }
                        checkDto.setProvince(chargeOrder.getProvince());
                        checkDto.setCity(chargeOrder.getCity());
                        checkDto.setRefundDesc(desc);
                    } else {
                        String desc = "订单类型不匹配";
                        checkDto.setProvince(chargeOrder.getProvince());
                        checkDto.setCity(chargeOrder.getCity());
                        checkDto.setRefundDesc(desc);
                        checkDto.setRefundType(offlineApplyDto.getRefundType());
                    }
                }else{
                    String desc = "用户订单"+OrderStatus.getOrderStatus(chargeOrder.getStatus()).getMsg();
                    checkDto.setProvince(chargeOrder.getProvince());
                    checkDto.setCity(chargeOrder.getCity());
                    checkDto.setRefundDesc(desc);
                    checkDto.setRefundType(offlineApplyDto.getRefundType());
                }
            } else {
                checkDto.setRefundDesc("未查到绑定订单信息");
            }
        }
        return checkDto;
    }


    /**
     * @Author fuzball
     * @Description 美团线下申请退款申请
     * @Date 2020/1/6 10:18
     * @Param
     */
    @Override
    public RefundOfflineResultsyncDto offlinerefundApply(User user, RefundOfflineApplyDto refundOfflineApplyDto) {
        RefundOfflineResultsyncDto resultsyncDto = new RefundOfflineResultsyncDto();
        String lockId= redisService.generateLockId(RefundOfflineApplyDto.class,user.getId() + "_" + refundOfflineApplyDto.getRefundNo());
        boolean islock = redisService.lock(lockId,true,1,1);
        if(!islock) {
            logger.error("重复提交线下申请退款申请，检测【Redis】 获取锁失败：{}", lockId);
            return resultsyncDto;
        }

        User syncUser = user;
        RefundOfflineApplyDto offlineApplyDto = refundOfflineApplyDto;
        //判断用户实名认证是否匹配
        if(Objects.nonNull(user.getAuthenticationType())){
            if(user.getAuthenticationType().equals(1)){
                if(!offlineApplyDto.getCardName().equals(user.getName())){
                    logger.warn("填写的户名{}与实名认证{}不一致", offlineApplyDto.getCardName(), user.getName());
                    LeaseException.throwSystemException(LeaseExceEnums.REFUND_NAME_NOT_PATCH);
                }
            }
        }
        //查询该用户可退信息
        RefundCheckDto checkDto = checkMeituanIsRefund(syncUser, offlineApplyDto);
        logger.warn("查询可退信息={}",checkDto.toString());
        //申请退款，重复申请，更新数值
        EntityWrapper<MeituanRefundChargeOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("trade_no", offlineApplyDto.getTradeNo())
                .eq("mt_refund_no", offlineApplyDto.getRefundNo())
                .eq("mt_driver_id", offlineApplyDto.getMtDriverId()).last("limit 1");

        MeituanRefundChargeOrder meituanRefundChargeOrder = selectOne(wrapper);

        MeituanWalletChargeOrder meituanWalletChargeOrder = meituanWalletChargeOrderService.selectById(offlineApplyDto.getTradeNo());
        if(Objects.isNull(meituanWalletChargeOrder)){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_TRADENO_NOT_EXIT_ERROR);
        }
        if(Objects.isNull(meituanWalletChargeOrder.getPaymentOrderId())){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_PAYMENTORDERID_NOT_EXIT_ERROR);
        }
        logger.error("线下退款申请PaymentOrderId={}",meituanWalletChargeOrder.getPaymentOrderId());
        int isAll = checkDto.getIsAll();
        String mtDriverId = offlineApplyDto.getMtDriverId();
        String refundNo = checkDto.getRefundNo();//退款单号（供应商侧根据此参数进⾏幂等处理，多次请求返回相同的结果）
        String tradeNo = checkDto.getTradeNo();//美团侧订单号
        int type = checkDto.getRefundType();//退款类型1 押⾦ 2 租⾦
        int refundable = checkDto.getRefundable();//是否可退 1可退 0不可退
        BigDecimal refundValue = new BigDecimal(checkDto.getRefundValue());//退款金额
        String refundDesc = checkDto.getRefundDesc();//退款说明，解释
        int mtRefundstatus = 98;//默认是退款失败，可重试
        int deductionStatus=1;// 1为已扣除， 0为未扣除；
        boolean refundOK =false;
        if (Objects.nonNull(meituanRefundChargeOrder)) {
            //不为空，则已存在，比较然后更新数据
            if (!meituanRefundChargeOrder.getUserId().equals(user.getId())) {
                //绑定身份不匹配
                LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_ID_MISMATCH_ERROR);
            }
            //判断是否在审核中
            if (meituanRefundChargeOrder.getApplyStatus() >= RefundStatus.APPLY.getCode()) {
                //判断审核状态大于待审核
                LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_APPLYING_ERROR);
            }
            deductionStatus = meituanRefundChargeOrder.getDeductionStatus();
        } else {
            meituanRefundChargeOrder = new MeituanRefundChargeOrder();
            meituanRefundChargeOrder.setCtime(new Date());
            meituanRefundChargeOrder.setMtDriverId(mtDriverId);
            meituanRefundChargeOrder.setRefundType(checkDto.getRefundType());

            if(checkDto.getRefundType()==1){
                meituanRefundChargeOrder.setRefundTypeDesc("押金");
            }else if(checkDto.getRefundType()==2){
                meituanRefundChargeOrder.setRefundTypeDesc("月卡");
            }
            meituanRefundChargeOrder.setPaymentOrderId(meituanWalletChargeOrder.getPaymentOrderId());
            //线下退款描述
            meituanRefundChargeOrder.setIsOnline(RefundIsOnline.offline.getCode());
            meituanRefundChargeOrder.setIsOnlineDesc(RefundIsOnline.offline.getMsg());

            meituanRefundChargeOrder.setUserId(user.getId());
            meituanRefundChargeOrder.setUserMobile(user.getMobile());
            meituanRefundChargeOrder.setUserNickname(user.getNickname());
            //审批状态描述
            meituanRefundChargeOrder.setApplyStatus(RefundStatus.APPLY.getCode());
            meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.APPLY.getMsg());

            //退款状态描述
            meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.INITIATED.getCode());
            meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.INITIATED.getMsg());

            meituanRefundChargeOrder.setMtRefundNo(offlineApplyDto.getRefundNo());
            meituanRefundChargeOrder.setTradeNo(offlineApplyDto.getTradeNo());
            if(Objects.nonNull(checkDto.getChageOrderNo())) {
                meituanRefundChargeOrder.setChargeOrderNo(checkDto.getChageOrderNo());
            }
            if(Objects.nonNull(checkDto.getProvince())){
                meituanRefundChargeOrder.setProvince(checkDto.getProvince());
            }
            if(Objects.nonNull(checkDto.getCity())){
                meituanRefundChargeOrder.setCity(checkDto.getCity());
            }
            meituanRefundChargeOrder.setChannel("美团");
            meituanRefundChargeOrder.setMtDriverId(offlineApplyDto.getMtDriverId());
            deductionStatus=0;
            //扣除状态    0 未扣除  1  已扣除  避免重复扣除
            meituanRefundChargeOrder.setDeductionStatus(deductionStatus);

        }
        if(deductionStatus==0 && refundable==1) {//未扣除过，且可退，才执行
            logger.warn("申请退款，执行退款扣除操作|deductionStatus={}|refundable={}", deductionStatus, refundable);
            //处理钱了 退款类型 1 押⾦ 2 租⾦
            if (meituanRefundChargeOrder.getRefundType().equals(1)) {
                //押金
                refundOK = userWalletChargeOrderService.refundMeituan(meituanRefundChargeOrder.getChargeOrderNo());

            } else if (meituanRefundChargeOrder.getRefundType().equals(2)) {
                //月卡
                refundOK = timePackageOrderService.refundMeituan(meituanRefundChargeOrder.getChargeOrderNo(), refundValue, refundDesc);
            }
            if (refundOK) {//退款操作更新成功
                logger.warn("申请退款，执行退款success|订单号={}|RefundType={}", meituanRefundChargeOrder.getChargeOrderNo(), meituanRefundChargeOrder.getRefundTypeDesc());
                meituanRefundChargeOrder.setDeductionStatus(1);
            } else {
                logger.warn("申请退款，执行退款失败|订单号={}|RefundType={}", meituanRefundChargeOrder.getChargeOrderNo(), meituanRefundChargeOrder.getRefundTypeDesc());
                if (meituanRefundChargeOrder.getRefundType().equals(1)) {
                    //押金
                    LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_DESIPOT_ERROR);
                } else if (meituanRefundChargeOrder.getRefundType().equals(2)) {
                    //月卡
                    LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_CARD_ERROR);
                }

            }

            SimpleDateFormat formattime = new SimpleDateFormat("mmss");// HH:mm:ss
            String refundOrderNo = meituanRefundChargeOrder.getChargeOrderNo() + formattime.format(new Date());
            //设置退款单号
            meituanRefundChargeOrder.setRefundChargeOrderNo(refundOrderNo);
        }else{
            logger.warn("申请退款，未执行扣款操作|deductionStatus={}|refundable={}",deductionStatus,refundable);
        }
        //更新时间
        meituanRefundChargeOrder.setUtime(new Date());

        //更新金额
        meituanRefundChargeOrder.setRefundValue(refundValue);
        if(Objects.nonNull(refundOfflineApplyDto.getBankCode())){
            meituanRefundChargeOrder.setBankCode(refundOfflineApplyDto.getBankCode());
        }
        //更新是否可退
        meituanRefundChargeOrder.setRefundable(refundable);
        meituanRefundChargeOrder.setIsAll(isAll);
        meituanRefundChargeOrder.setRefundDesc(refundDesc);
        meituanRefundChargeOrder.setCallbackUrl(offlineApplyDto.getCallbackUrl());//回跳url
        meituanRefundChargeOrder.setCardBank(offlineApplyDto.getCardBank());//银行卡类别
        meituanRefundChargeOrder.setCardNum(offlineApplyDto.getCardNum());//银行卡卡号
        meituanRefundChargeOrder.setCardOpenbank(offlineApplyDto.getCardOpenbank());//开户行名称
        meituanRefundChargeOrder.setCardPrivnce(offlineApplyDto.getCardPrivnce());//省
        meituanRefundChargeOrder.setCardCity(offlineApplyDto.getCardCity());//市
        meituanRefundChargeOrder.setCardName(offlineApplyDto.getCardName());//户名
        insertOrUpdate(meituanRefundChargeOrder);


        //返回内容
        RefundOfflineResultsyncDto syncDto = new RefundOfflineResultsyncDto();
        syncDto.setMtDriverId(mtDriverId);
        syncDto.setTradeNo(tradeNo);
        syncDto.setRefundNo(refundNo);
        syncDto.setPaymentOrderId(meituanRefundChargeOrder.getPaymentOrderId());
        syncDto.setRefundDesc(refundDesc);
        syncDto.setRefundValue(refundValue.doubleValue());
        syncDto.setRefundType(type);
        syncDto.setIsAll(isAll);
        mtRefundstatus = RefundStatus.getMtrefundStatus(meituanRefundChargeOrder.getApplyStatus());
        syncDto.setStatus(mtRefundstatus);
        return syncDto;

    }

    /**
     * @Author fuzball
     * @Description 美团线下退款申请结果查询
     * @Date 2020/1/6 10:19
     * @Param
     */
    @Override
    public RefundOfflineResultsyncDto findofflinerefundApplyResult(User user, RefundOfflineResultFindDto resultFindDto) {

        EntityWrapper<MeituanRefundChargeOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("trade_no", resultFindDto.getTradeNo())
                .eq("mt_driver_id", resultFindDto.getMtDriverId());
        if(Objects.nonNull(resultFindDto.getRefundNo())){
            wrapper.eq("mt_refund_no", resultFindDto.getRefundNo());
        }
        wrapper.last("limit 1");
        MeituanRefundChargeOrder meituanRefundChargeOrder = selectOne(wrapper);
        //返回内容
        RefundOfflineResultsyncDto syncDto = new RefundOfflineResultsyncDto();
        int mtRefundstatus = RefundMeituanStatus.FAILED_RETRY.getCode();//默认是退款失败，可重试
        if (Objects.nonNull(meituanRefundChargeOrder)) {
            //不为空，则已存在，比较然后更新数据
            if (!meituanRefundChargeOrder.getUserId().equals(user.getId())) {
                //绑定身份不匹配
                LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_ID_MISMATCH_ERROR);
            }

            syncDto.setMtDriverId(meituanRefundChargeOrder.getMtDriverId());
            syncDto.setTradeNo(meituanRefundChargeOrder.getTradeNo());
            syncDto.setRefundNo(meituanRefundChargeOrder.getMtRefundNo());
            syncDto.setPaymentOrderId(meituanRefundChargeOrder.getPaymentOrderId());
            syncDto.setRefundDesc(meituanRefundChargeOrder.getRefundDesc());
            syncDto.setRefundValue(meituanRefundChargeOrder.getRefundValue().doubleValue());
            syncDto.setRefundType(meituanRefundChargeOrder.getRefundType());
            syncDto.setIsAll(0);
            syncDto.setStatus(meituanRefundChargeOrder.getRefundStatus());
        }else {
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_NOT_EXIT_ERROR);
        }

        return syncDto;
    }

    /**
     * @param queryDto
     * @return
     * @Author fuzball
     * @Description 查询供应商申请退款结果
     * @Date 2020/1/14 16:02
     * @Param
     */
    @Override
    public RefundFindResultDto refundapplyresultquery(User user,RefundapplyResultQueryDto queryDto) {
        String[] refundNolist = queryDto.getRefundNoList().split(",");
        RefundFindResultDto resultDto = new RefundFindResultDto();
        List<RefundFindResultDto.RefundItem> refundItems = new ArrayList<>();
        for(String refundNo:refundNolist){
            RefundFindResultDto.RefundItem  item =new RefundFindResultDto.RefundItem();
            //查询退款的refundNo
            EntityWrapper<MeituanRefundChargeOrder> wrapper = new EntityWrapper<>();
            wrapper.eq("mt_refund_no",refundNo)
                    .eq("user_id",user.getId());
            MeituanRefundChargeOrder meituanRefundChargeOrder = selectOne(wrapper);
            if(Objects.nonNull(meituanRefundChargeOrder)){
                item.setIsAll(meituanRefundChargeOrder.getIsAll());
                item.setDesc(meituanRefundChargeOrder.getRefundDesc());
                item.setRefundable(meituanRefundChargeOrder.getRefundable());
                item.setRefundNo(meituanRefundChargeOrder.getMtRefundNo());
                item.setRefundType(meituanRefundChargeOrder.getRefundType());
                item.setRefundValue(meituanRefundChargeOrder.getRefundValue().doubleValue());
                refundItems.add(item);
            }
        }
        resultDto.setMtDriverId(user.getMtDriverId());
        resultDto.setRefundItemList(refundItems);

        return resultDto;
    }

    /**
     * 处理美团用户丢失扣款插入退款申请记录 不带备注
     * @param user
     * @param mtListResult
     * @param isMtUser
     */
    @Override
    public void insertMtLossRecordrefundResult(User user,List<RefundLossRecordDto> mtListResult,boolean isMtUser) {
        this.insertMtLossRecordrefundResult(user,mtListResult,isMtUser,null);
    }
    /**
     * 处理美团用户丢失扣款插入退款申请记录 带备注
     * @param user
     * @param mtListResult
     * @param isMtUser
     * @param remake
     */
    @Override
    public void insertMtLossRecordrefundResult(User user,List<RefundLossRecordDto> mtListResult,boolean isMtUser,String remake) {
        for (RefundLossRecordDto recordDto:mtListResult){
            MeituanWalletChargeOrder walletChargeOrder = meituanWalletChargeOrderService.selectById(recordDto.getTradeNo());
            if(Objects.nonNull(walletChargeOrder)){
                MeituanRefundChargeOrder meituanRefundChargeOrder = new MeituanRefundChargeOrder();
                meituanRefundChargeOrder.setCtime(new Date());
                meituanRefundChargeOrder.setMtDriverId(walletChargeOrder.getMtDriverId());
                meituanRefundChargeOrder.setRefundType(walletChargeOrder.getType());
                if(walletChargeOrder.getType()==1){
                    meituanRefundChargeOrder.setRefundTypeDesc("押金");
                }else if(walletChargeOrder.getType()==2){
                    meituanRefundChargeOrder.setRefundTypeDesc("月卡");
                }
                meituanRefundChargeOrder.setPaymentOrderId(walletChargeOrder.getPaymentOrderId());
                //线下退款描述
                meituanRefundChargeOrder.setIsOnline(RefundIsOnline.offline.getCode());
                meituanRefundChargeOrder.setIsOnlineDesc(RefundIsOnline.offline.getMsg());

                meituanRefundChargeOrder.setUserId(user.getId());
                meituanRefundChargeOrder.setUserMobile(user.getMobile());
                meituanRefundChargeOrder.setUserNickname(user.getNickname());
                //审批状态描述
                meituanRefundChargeOrder.setApplyStatus(RefundStatus.PASS.getCode());
                meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.PASS.getMsg());

                //退款状态描述
                meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.LOSS_SUCCESS.getCode());
                meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.LOSS_SUCCESS.getMsg());

                meituanRefundChargeOrder.setTradeNo(walletChargeOrder.getTradeNo());
                if(Objects.nonNull(recordDto.getChargeOrderNo())) {
                    meituanRefundChargeOrder.setChargeOrderNo(recordDto.getChargeOrderNo());
                }
                if(Objects.nonNull(recordDto.getProvince())){
                    meituanRefundChargeOrder.setProvince(recordDto.getProvince());
                }
                if(Objects.nonNull(recordDto.getCity())){
                    meituanRefundChargeOrder.setCity(recordDto.getCity());
                }
                meituanRefundChargeOrder.setChannel("美团丢失");
                int deductionStatus=1;
                //扣除状态    0 未扣除  1  已扣除  避免重复扣除
                meituanRefundChargeOrder.setDeductionStatus(deductionStatus);

                //用户是否已离职后，操作的丢失 是否已离职  0 未离职   1  已离职
                if(isMtUser){
                    meituanRefundChargeOrder.setIsQuitJob(1);
                }else {
                    meituanRefundChargeOrder.setIsQuitJob(0);
                }
                int refundable = 0;//是否可退 1可退 0不可退
                String refundableDesc = "不可退";
                BigDecimal refundValue = recordDto.getFee();//退款金额
                String refundDesc = "电池丢失扣款:"+recordDto.getFee().doubleValue();//退款说明，解释
                //更新金额
                meituanRefundChargeOrder.setRefundValue(refundValue);
                //更新是否可退
                meituanRefundChargeOrder.setRefundable(refundable);
                meituanRefundChargeOrder.setRefundableDesc(refundableDesc);
                meituanRefundChargeOrder.setIsAll(0);
                meituanRefundChargeOrder.setRefundDesc(refundDesc);
                if(remake!=null) {
                    meituanRefundChargeOrder.setRemake(remake);
                }
                //丢失操作是无以下银行部分信息的
                /*meituanRefundChargeOrder.setCallbackUrl(offlineApplyDto.getCallbackUrl());//回跳url
                meituanRefundChargeOrder.setCardBank(offlineApplyDto.getCardBank());//银行卡类别
                meituanRefundChargeOrder.setCardNum(offlineApplyDto.getCardNum());//银行卡卡号
                meituanRefundChargeOrder.setCardOpenbank(offlineApplyDto.getCardOpenbank());//开户行名称
                meituanRefundChargeOrder.setCardPrivnce(offlineApplyDto.getCardPrivnce());//省
                meituanRefundChargeOrder.setCardCity(offlineApplyDto.getCardCity());//市
                meituanRefundChargeOrder.setCardName(offlineApplyDto.getCardName());//户名*/

                try {
                    insertOrUpdate(meituanRefundChargeOrder);

                    //下发消息到主动推送
                    //发送请求到美团推送
                    RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                    findDto.setMtDriverId(meituanRefundChargeOrder.getMtDriverId());
                    findDto.setTradeNo(meituanRefundChargeOrder.getTradeNo());
                    meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);
                }catch (Exception ex){
                    logger.error("美团用户电池丢失扣款异常={}",ex);
                }

            }

        }
    }

    /**
     * 插入线下退款日志
     *
     * @param log
     * @return
     */
    @Override
    public boolean insertOfflineRefundDatalog(MeituanRefundChargeOrderLog log) {
        return meituanRefundChargeOrderLogService.insert(log);
    }

    /**
     * 定时任务 自动审核并提交退款
     */
    @Override
    public void automaticAuditRefundOrder() {
        SimpleDateFormat formatUtime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss
        System.out.println("====自动审核处理退款开始===="+formatUtime.format(new Date()));
        //查询待审核，且可退款订单
        EntityWrapper<MeituanRefundChargeOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("apply_status", RefundStatus.APPLY.getCode())
                .eq("refundable",1)
                .isNotNull("refund_charge_order_no")
                .last("limit 5");
        List<MeituanRefundChargeOrder> list = selectList(wrapper);
        if(!CommonUtil.isNullOrEmpty(list)) {
            for (MeituanRefundChargeOrder chargeOrder : list) {
                String lockId = redisService.generateLockId(MeituanRefundChargeOrder.class, chargeOrder.getId());
                boolean islock = redisService.lock(lockId, true);
                if (!islock) {
                    logger.error("自动审核申请退款，检测【Redis】 获取锁失败：{},跳出循环", lockId);
                    continue;
                } else {
                    if (RefundStatus.REFUNDED.getCode().equals(chargeOrder.getApplyStatus())
                            || RefundStatus.NO_PASS.getCode().equals(chargeOrder.getApplyStatus())) {
                        logger.error("自动审核申请退款,状态不匹配={},跳出循环", RefundStatus.get(chargeOrder.getApplyStatus()),lockId);
                        continue;
                    }

                    System.out.println("订单=" + chargeOrder.getChargeOrderNo()
                            + "|用户ID=" + chargeOrder.getUserId()
                            + "|是否美团用户=" + (Objects.isNull(chargeOrder.getMtDriverId()) ? true : false)
                            + "|户名=" + chargeOrder.getCardName()
                            + "|银行编号=" + chargeOrder.getBankCode()
                            + "|银行名称=" + chargeOrder.getCardBank()
                    );
                    MeituanRefundChargeOrder resultchargeOrder=null;
                    if(Objects.nonNull(chargeOrder.getBankCode())){
                        chargeOrder.setApplyStatus(RefundStatus.PASS.getCode());
                        chargeOrder.setApplyStatusDesc(RefundStatus.PASS.getMsg());
                        int mtRefundstatus = RefundStatus.getMtrefundStatus(RefundStatus.PASS.getCode());
                        String mtRefundstatusDesc = RefundMeituanStatus.get(mtRefundstatus).getMsg();
                        chargeOrder.setRefundStatus(mtRefundstatus);
                        chargeOrder.setRefundStatusDesc(mtRefundstatusDesc);
                        chargeOrder.setSysUserName("系统审核提交");
                        chargeOrder.setApplyTime(new Date());
                        chargeOrder.updateById();
                        if (chargeOrder.getApplyStatus().equals(RefundStatus.PASS.getCode())) {
                            resultchargeOrder =  tradeWeixinService.offlineRefundmmpaysptrans(chargeOrder);
                        }
                        if(Objects.nonNull(resultchargeOrder)) {
                            if (Objects.nonNull(resultchargeOrder.getMtDriverId()) && Objects.nonNull(resultchargeOrder.getMtRefundNo())) {
                                //发送请求到美团推送
                                RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                                findDto.setMtDriverId(resultchargeOrder.getMtDriverId());
                                findDto.setRefundNo(resultchargeOrder.getMtRefundNo());
                                findDto.setTradeNo(resultchargeOrder.getTradeNo());
                                meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);

                            }
                        }
                    }else{
                        System.out.println("未填写银行编号="+chargeOrder.getChargeOrderNo());
                        chargeOrder.setApplyStatus(RefundStatus.NO_PASS.getCode());
                        chargeOrder.setApplyStatusDesc(RefundStatus.NO_PASS.getMsg());
                        chargeOrder.setReason("未填写银行编号");
                        chargeOrder.setSysUserName("系统审核提交");
                        chargeOrder.setApplyTime(new Date());
                        chargeOrder.updateById();
                    }

                    //发送短信
                    //缓存判断，存储格式 标识+退款订单号  存储时间24小时
                    if(Objects.nonNull(resultchargeOrder)) {
                        if(Objects.nonNull(resultchargeOrder.getRefundChargeOrderNo())) {
                            String result = redisService.getRefundeResult(resultchargeOrder.getRefundChargeOrderNo());
                            if (Objects.isNull(result)) {
                                //如果为空，则短信已发送过期了，重新发送
                                try {
                                    String sendTxt = "";
                                    if (resultchargeOrder.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())) {
                                        //已退款
                                        sendTxt = "尊敬的" + resultchargeOrder.getCardName() + "用户：用户：您的退款申请已成功，感谢您对骑士换电的支持。";
                                    } else if (resultchargeOrder.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())) {
                                        //退款失败
                                        sendTxt = "尊敬的" + resultchargeOrder.getCardName() + "用户：您的退款申请失败，请您打开骑士换电App或小程序查询详细信息，查询方法：骑士换电-钱包-退款记录，感谢您对骑士换电的支持。";
                                    }
                                    if (sendTxt.length() > 3) {
                                        sendRefundResultToUser(resultchargeOrder.getUserMobile(), sendTxt);
                                    }
                                } catch (Exception e) {
                                    System.out.println("短信发送失败|"
                                            + resultchargeOrder.getUserMobile()
                                            + "|" + resultchargeOrder.getCardName()
                                            + "|" + resultchargeOrder.getRefundChargeOrderNo()
                                    );

                                }
                            }
                        }
                    }
                }
            }
        }
        System.out.println("====自动审核处理退款结束===="+formatUtime.format(new Date()));
    }

    /**
     * 定时任务 订单退款处理结果，查询昨日提交订单退款结果，并更正订单状态
     */
    @Override
    public void automaticQueryRefundOrderResult() {
        //查询待审核，且可退款订单
        SimpleDateFormat formatUtime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss

        System.out.println("====自动查询退款结果开始===="+formatUtime.format(new Date()));
        Calendar fromDate = Calendar.getInstance();
        Calendar utimeDate = Calendar.getInstance();
        fromDate.add(Calendar.DATE, -1);//取24点
        utimeDate.add(Calendar.HOUR_OF_DAY, -1);//取24点


        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd 00:00:00");
        SimpleDateFormat sdfend = new SimpleDateFormat("yyyy-MM-dd 23:59:59");
        String startTime = sdf.format(fromDate.getTime());
        String endTime = sdfend.format(fromDate.getTime());
        String utime = formatUtime.format(utimeDate.getTime());
        System.out.println("自动查询退款 startTime="+startTime+"|endTime="+endTime+"|utime="+utime);
        List<MeituanRefundChargeOrder> list = refundChargeOrderDao.findlistTo5(startTime,endTime,utime);

        if(!CommonUtil.isNullOrEmpty(list)) {
            for (MeituanRefundChargeOrder chargeOrder : list) {
                String lockId = redisService.generateLockId(MeituanRefundChargeOrder.class, chargeOrder.getId());
                boolean islock = redisService.lock(lockId, true);
                if (!islock) {
                    logger.error("定时查询退款结果，检测【Redis】 获取锁失败：{},跳出循环", lockId);
                    continue;
                } else {
                    if (RefundStatus.REFUNDED.getCode().equals(chargeOrder.getApplyStatus())
                            || RefundStatus.NO_PASS.getCode().equals(chargeOrder.getApplyStatus())) {
                        logger.error("定时查询退款结果，状态不匹配={},跳出循环", RefundStatus.get(chargeOrder.getApplyStatus()),lockId);
                        continue;
                    }

                    System.out.println("订单=" + chargeOrder.getChargeOrderNo()
                            + "|用户ID=" + chargeOrder.getUserId()
                            + "|是否美团用户=" + (Objects.isNull(chargeOrder.getMtDriverId()) ? true : false)
                            + "|户名=" + chargeOrder.getCardName()
                            + "|银行编号=" + chargeOrder.getBankCode()
                            + "|银行名称=" + chargeOrder.getCardBank()
                    );
                    MeituanRefundChargeOrder refundChargeOrderResult = tradeWeixinService.queryOfflineRefundOrderResult(chargeOrder);
                    if(Objects.nonNull(refundChargeOrderResult)) {
                        if (Objects.nonNull(refundChargeOrderResult.getMtDriverId())&& Objects.nonNull(refundChargeOrderResult.getMtDriverId())) {
                            if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())) {
                                //发送请求到美团推送
                                RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                                findDto.setMtDriverId(chargeOrder.getMtDriverId());
                                findDto.setRefundNo(chargeOrder.getMtRefundNo());
                                findDto.setTradeNo(chargeOrder.getTradeNo());
                                meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);
                            }
                        }
                    }

                    //发送短信
                    //缓存判断，存储格式 标识+退款订单号  存储时间24小时
                    if(Objects.nonNull(refundChargeOrderResult.getRefundChargeOrderNo())) {
                        String result = redisService.getRefundeResult(refundChargeOrderResult.getRefundChargeOrderNo());
                        if (Objects.isNull(result)) {
                            //如果为空，则短信已发送过期了，重新发送
                            try {
                                String sendTxt = "";
                                if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())){
                                    //已退款
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName()  +"用户：用户：您的退款申请已成功，感谢您对骑士换电的支持。";
                                }else if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())){
                                    //退款失败
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName() +"用户：您的退款申请失败，请您打开骑士换电App或小程序查询详细信息，查询方法：骑士换电-钱包-退款记录，感谢您对骑士换电的支持。";
                                }
                                if(sendTxt.length()>3) {
                                    sendRefundResultToUser(refundChargeOrderResult.getUserMobile(), sendTxt);
                                }
                            } catch (Exception e) {
                                System.out.println("短信发送失败|"
                                        + refundChargeOrderResult.getUserMobile()
                                        + "|" + refundChargeOrderResult.getCardName()
                                        + "|" + refundChargeOrderResult.getRefundChargeOrderNo()
                                );

                            }
                        }
                    }
                }
            }
        }
        System.out.println("====自动查询退款结果结束===="+formatUtime.format(new Date()));
    }

    /**
     * 线下退款-退款结果发送短信
     * @param mobileNum  发送的手机号
     * @param thawText   发送的内容
     */
    private void sendRefundResultToUser(String mobileNum,String thawText) {
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();
        logger.info("线下退款短信发送：{}",thawText);
        //String thawText = "尊敬的"+ userName +"用户：您的退款申请有结果了，"+resaon+"，感谢您对骑士换电的支持。";
        Map<String, String> params = new HashedMap();
        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)){
            thawText = "【骑士换电】" + thawText;
            SmsApi.sendSms(apiKey, thawText,mobileNum,params);
        }else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)){
            SmsUtils.sendSms(apiKey, thawText,mobileNum,params);
        }else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)){
            YunXinSmsUtils.sendSms(thawText, mobileNum, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            RuoFengSmsUtils.sendSms(thawText, mobileNum, params);
        }
    }

    /**
     * 定时任务 历史订单退款处理结果，查询 历史提交订单退款结果，并更正订单状态
     */
    @Override
    public void automaticQueryRefundOrderToCtimeResult() {
        SimpleDateFormat formatUtime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss
        System.out.println("====自动查询历史订单退款结果开始===="+formatUtime.format(new Date()));
        Calendar utimeDate = Calendar.getInstance();
        utimeDate.add(Calendar.HOUR_OF_DAY, -1);//取24点
        //查询待审核，且可退款订单

        String utime = formatUtime.format(utimeDate.getTime());
        System.out.println("自动查询历史订单退款 utime="+utime);
        List<MeituanRefundChargeOrder> list = refundChargeOrderDao.findlistCtimeTo5(utime);

        if(!CommonUtil.isNullOrEmpty(list)) {
            for (MeituanRefundChargeOrder chargeOrder : list) {
                String lockId = redisService.generateLockId(MeituanRefundChargeOrder.class, chargeOrder.getId());
                boolean islock = redisService.lock(lockId, true);
                if (!islock) {
                    logger.error("定时查询历史提交退款结果，检测【Redis】 获取锁失败：{},跳出循环", lockId);
                    continue;
                } else {
                    if (RefundStatus.REFUNDED.getCode().equals(chargeOrder.getApplyStatus())
                            || RefundStatus.NO_PASS.getCode().equals(chargeOrder.getApplyStatus())) {
                        logger.error("定时查询历史提交退款结果，状态不匹配={},跳出循环", RefundStatus.get(chargeOrder.getApplyStatus()),lockId);
                        continue;
                    }

                    System.out.println("历史提交订单=" + chargeOrder.getChargeOrderNo()
                            + "|用户ID=" + chargeOrder.getUserId()
                            + "|是否美团用户=" + (Objects.isNull(chargeOrder.getMtDriverId()) ? true : false)
                            + "|户名=" + chargeOrder.getCardName()
                            + "|银行编号=" + chargeOrder.getBankCode()
                            + "|银行名称=" + chargeOrder.getCardBank()
                    );
                    MeituanRefundChargeOrder refundChargeOrderResult = tradeWeixinService.queryOfflineRefundOrderResult(chargeOrder);
                    if(Objects.nonNull(refundChargeOrderResult)) {
                        if (Objects.nonNull(refundChargeOrderResult.getMtDriverId())&& Objects.nonNull(refundChargeOrderResult.getMtDriverId())) {
                            if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())) {
                                //发送请求到美团推送
                                RefundOfflineResultFindDto findDto = new RefundOfflineResultFindDto();
                                findDto.setMtDriverId(chargeOrder.getMtDriverId());
                                findDto.setRefundNo(chargeOrder.getMtRefundNo());
                                findDto.setTradeNo(chargeOrder.getTradeNo());
                                meituanPushLogUtil.meituanOfflinerefundresultsync(findDto);
                            }
                        }
                    }
                    //发送短信
                    //缓存判断，存储格式 标识+退款订单号  存储时间24小时
                    if(Objects.nonNull(refundChargeOrderResult.getRefundChargeOrderNo())) {
                        String result = redisService.getRefundeResult(refundChargeOrderResult.getRefundChargeOrderNo());
                        if (Objects.isNull(result)) {
                            //如果为空，则短信已发送过期了，重新发送
                            try {
                                String sendTxt = "";
                                if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.REFUNDED.getCode())){
                                    //已退款
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName()  +"用户：用户：您的退款申请已成功，感谢您对骑士换电的支持。";
                                }else if(refundChargeOrderResult.getApplyStatus().equals(RefundStatus.NO_PASS.getCode())){
                                    //退款失败
                                    sendTxt="尊敬的"+ refundChargeOrderResult.getCardName() +"用户：您的退款申请失败，请您打开骑士换电App或小程序查询详细信息，查询方法：骑士换电-钱包-退款记录，感谢您对骑士换电的支持。";
                                }
                                if(sendTxt.length()>3) {
                                    sendRefundResultToUser(refundChargeOrderResult.getUserMobile(), sendTxt);
                                }
                            } catch (Exception e) {
                                System.out.println("短信发送失败|"
                                        + refundChargeOrderResult.getUserMobile()
                                        + "|" + refundChargeOrderResult.getCardName()
                                        + "|" + refundChargeOrderResult.getRefundChargeOrderNo()
                                );

                            }
                        }
                    }
                }
            }
        }
        System.out.println("====自动查询历史订单退款结果结束===="+formatUtime.format(new Date()));
    }
}
