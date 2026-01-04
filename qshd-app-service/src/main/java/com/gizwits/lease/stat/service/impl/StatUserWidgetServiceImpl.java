package com.gizwits.lease.stat.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.company.dao.CompanyUserDao;
import com.gizwits.lease.company.dao.CompanyWalletChargeOrderDao;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.device.dao.DeviceBatteryDao;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.dms.dto.IndexDataQueryDto;
import com.gizwits.lease.dms.dto.IndexDropDownBoxDto;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.doc.dao.DocDao;
import com.gizwits.lease.doc.dao.DocTypeDao;
import com.gizwits.lease.doc.entity.Doc;
import com.gizwits.lease.doc.entity.DocType;
import com.gizwits.lease.enums.PanelModuleItemType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.panel.service.PersonalPanelService;
import com.gizwits.lease.stat.dao.StatUserDayDepositDao;
import com.gizwits.lease.stat.dao.StatUserTrendDao;
import com.gizwits.lease.stat.dao.StatUserWidgetDao;
import com.gizwits.lease.stat.dto.StatHistoryCardDto;
import com.gizwits.lease.stat.dto.StatHistoryDto;
import com.gizwits.lease.stat.dto.StatUserTrendDto;
import com.gizwits.lease.stat.entity.StatUserTrend;
import com.gizwits.lease.stat.entity.StatUserWidget;
import com.gizwits.lease.stat.service.StatUserWidgetService;
import com.gizwits.lease.stat.vo.StatUserWidgetVo;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.wallet.dao.UserWalletChargeOrderDao;
import com.gizwits.lease.warning.dao.WarningEarlyConfigDao;
import com.gizwits.lease.warning.dao.WarningEarlyInfoDao;
import com.gizwits.lease.warning.entity.WarningEarlyConfig;
import com.gizwits.lease.warning.entity.WarningEarlyInfo;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 设备订单看板数据统计表 服务实现类
 * </p>
 *
 * @author gagi
 * @since 2017-07-18
 */
@Service
public class StatUserWidgetServiceImpl extends ServiceImpl<StatUserWidgetDao, StatUserWidget> implements StatUserWidgetService {
    @Autowired
    private UserDao userDao;
    @Autowired
    private StatUserWidgetDao statUserWidgetDao;
    @Autowired
    private PersonalPanelService personalPanelService;

    protected static Logger logger = LoggerFactory.getLogger("USER_LOGGER");

    @Autowired
    private StatUserTrendDao statUserTrendDao;

    @Autowired
    TimePackageOrderDao timePackageOrderDao;

    @Autowired
    private UserWalletChargeOrderDao userWalletChargeOrderDao;

    @Autowired
    private CompanyWalletChargeOrderDao companyWalletChargeOrderDao;

    @Autowired
    private StatUserDayDepositDao statUserDayDepositDao;

    @Autowired
    private OrderBaseDao orderBaseDao;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
    private DeviceBatteryDao deviceBatteryDao;

    @Autowired
    FeeStandardService feeStandardService;

    @Autowired
    WarningEarlyConfigDao warningEarlyConfigDao;

    @Autowired
    WarningEarlyInfoDao warningEarlyInfoDao;

    @Autowired
    DocTypeDao docTypeDao;

    @Autowired
    DocDao docDao;

    @Autowired
    CompanyUserDao companyUserDao;

    // private static ExecutorService executorService = Executors.newFixedThreadPool(3);

    /**
     * 指标说明：
     * 累计用户总数：统计用户总数；（去重）
     * 新增用户人数：统计新增用户数量；（去重）
     * 新增租赁人数：昨日新增使用过租赁服务的用户数；（去重）
     * 累计租赁人数：统计所有使用过租赁服务的用户总数；（去重）
     */
    @Override
    public void setDataForWidget(Date today) {
        Calendar c = Calendar.getInstance();
        c.setTime(today);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DAY_OF_YEAR, -1);
        Date yesterday = c.getTime();
//        Date now = new Date();
        Date before7Days = DateKit.addDate(today, -7);
        List<Integer> idList = userDao.getDiffSysUserId();
//        ExecutorService executorService = Executors.newFixedThreadPool(10);
        //用户看板整合
        for (int i = 0; i < idList.size(); ++i) {
            final int index = i;
            // executorService.execute(() -> {
                try {
                    StatUserWidget statUserWidget = new StatUserWidget();
                    Integer sysUserId = idList.get(index);

                    // 累计用户总数：统计用户总数；（去重）
                    Integer totalCount = userDao.getTotal(sysUserId);
                    // // 活跃用户：7天内至少授权微信公众号过1次 or 7天内至少下单过1次的用户
                    Integer activeCount = userDao.getActive(sysUserId, before7Days, today);
                    // 新增用户人数：统计新增用户数量；（去重）
                    Integer newCount = userDao.getNewByDate(sysUserId, yesterday);
                    // 新增租赁人数：昨日新增使用过租赁服务的用户数；（去重）
                    Integer orderedCount = userDao.getOrderedCount(sysUserId);
                    // 累计租赁人数：统计所有使用过租赁服务的用户总数；（去重）
                    Integer newOrderedCount = userDao.getNewOrderedCount(sysUserId, yesterday);
                    statUserWidget.setTotalCount(totalCount == null ? 0 : totalCount);
                    statUserWidget.setActiveCount(activeCount == null ? 0 : activeCount);
                    statUserWidget.setNewCount(newCount == null ? 0 : newCount);
                    statUserWidget.setOrderedCount(orderedCount == null ? 0 : orderedCount);
                    statUserWidget.setNewOrderedCount(newOrderedCount == null ? 0 : newOrderedCount);
                    statUserWidget.setUtime(today);
                    statUserWidget.setSysUserId(sysUserId);
                    updatePersonalPanelRealTime(statUserWidget);
                    //如果修改不成功，则需要添加
                    if (statUserWidgetDao.updateByUtimeAndSysUserId(statUserWidget) == 0) {
                        statUserWidget.setCtime(today);
                        statUserWidgetDao.insert(statUserWidget);
//                        updatePersonalPanelNotRealTime(statUserWidget);
                    }
                } catch (Exception e) {
                    logger.warn("===================用户：" + idList.get(index) + "导入到stat_user_widget表失败,原因如下：" + e);
                }
            // });
        }
    }

    private void updatePersonalPanelNotRealTime(StatUserWidget widget) {
        personalPanelService.updateDataItemValue(widget.getSysUserId(), PanelModuleItemType.YESTERDAY_USER_INCREMENT_RATE.getCode(), String.valueOf(widget.getNewPercent()), null);
        personalPanelService.updateDataItemValue(widget.getSysUserId(), PanelModuleItemType.YESTERDAY_ACTIVE_USER_RATE.getCode(), String.valueOf(widget.getActivePercent()), null);
        personalPanelService.updateDataItemValue(widget.getSysUserId(), PanelModuleItemType.YESTERDAY_USER_INCREMENT_NUMBER.getCode(), String.valueOf(widget.getNewCount()), null);
    }

    private void updatePersonalPanelRealTime(StatUserWidget widget) {
        personalPanelService.updateDataItemValue(widget.getSysUserId(), PanelModuleItemType.CURRENT_USER_TOTAL_NUMBER.getCode(), String.valueOf(widget.getTotalCount()), null);
        personalPanelService.updateDataItemValue(widget.getSysUserId(), PanelModuleItemType.YESTERDAY_ACTIVE_USER_TOTAL_NUMBER
		        .getCode(), String.valueOf(widget.getActiveCount()), null);
    }

    @Override
    public StatUserWidgetVo widget(SysUser currentUser, List<Integer> ids) {
        if (!Objects.nonNull(currentUser)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        Date now = new Date();
        Date yesterday = DateKit.addDate(now, -1);
        StatUserWidget yesterdayW = statUserWidgetDao.widgetByIds(ids, now);
        StatUserWidgetVo statUserWidgetVo;
        if (!Objects.isNull(yesterdayW)) {
            statUserWidgetVo = new StatUserWidgetVo(yesterdayW.getTotalCount(), yesterdayW.getNewCount(), yesterdayW.getOrderedCount(), yesterdayW.getNewOrderedCount());
            double yesterdayActivePercent = 0;
            StatUserTrendDto statUserTrendDto = new StatUserTrendDto();
            statUserTrendDto.setFromDate(yesterday);
            statUserTrendDto.setToDate(yesterday);
            StatUserTrend statUserTrend = statUserTrendDao.getWidgetActiveAndTotal(ids, statUserTrendDto);
            if (!ParamUtil.isNullOrEmptyOrZero(statUserTrend)) {
                statUserWidgetVo.setActiveCount(statUserTrend.getActiveCount());
                statUserWidgetVo.setNewCount(statUserTrend.getNewCount());

                yesterdayActivePercent =
                        ParamUtil.isNullOrZero(statUserTrend.getTotalCount()) ? 0 : (double) statUserTrend.getActiveCount() / statUserTrend.getTotalCount();
                yesterdayActivePercent =
                        BigDecimal.valueOf(yesterdayActivePercent).setScale(4, BigDecimal.ROUND_HALF_UP)
                                .doubleValue();
                statUserWidgetVo.setActivePercent(yesterdayActivePercent);
                statUserWidgetVo.setTotalCount(statUserTrend.getTotalCount());
            } else {
//                int beforeYesterdayTotalCount = yesterdayW.getTotalCount() - yesterdayW.getNewCount();
//                yesterdayNewPercent =
//                        ParamUtil.isNullOrZero(beforeYesterdayTotalCount) ? 0 : (double) yesterdayW.getNewCount() / beforeYesterdayTotalCount;
//                yesterdayNewPercent =
//                        BigDecimal.valueOf(yesterdayNewPercent).setScale(4, BigDecimal.ROUND_HALF_UP)
//                                .doubleValue();
                yesterdayActivePercent =
                        ParamUtil.isNullOrZero(yesterdayW.getTotalCount()) ? 0 : (double) yesterdayW.getActiveCount() / yesterdayW.getTotalCount();
                yesterdayActivePercent =
                        BigDecimal.valueOf(yesterdayActivePercent).setScale(4, BigDecimal.ROUND_HALF_UP)
                                .doubleValue();
                statUserWidgetVo.setActiveCount(yesterdayW.getActiveCount());
                statUserWidgetVo.setActivePercent(yesterdayActivePercent);
                statUserWidgetVo.setNewCount(yesterdayW.getNewCount());
            }
//             double yesterdayNewPercent = 0;


        } else {
            logger.warn("请查看stat_user_widget中，当前用户：" + currentUser.getId() + "日期为：" + DateKit.getTimestampString(now) + "是否含有数据");
            statUserWidgetVo = new StatUserWidgetVo();
        }
        return statUserWidgetVo;
    }

    @Override
    public JSONObject getDashBordFirst(IndexDataQueryDto indexDataQueryDto) {

        String city = indexDataQueryDto.getCity();
        if(StringUtils.isEmpty(city)){
            indexDataQueryDto.setCity(null);
        }
        //商户类型 0 供货商（供货商/租赁商） 1 代理商  2 运营商（目前没有）
        Integer type = indexDataQueryDto.getType();
        Integer merchantId = indexDataQueryDto.getMerchantId();
        Date endTime = indexDataQueryDto.getEndTime();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        if(Objects.isNull(endTime)){
            calendar.setTime(new Date());
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR,+1);
        }else{
            calendar.setTime(endTime);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR,+1);
        }
        List<Date> dateList = new ArrayList<Date>();
        for(int i=0;i<7;i++){
            calendar.add(Calendar.DAY_OF_YEAR,-1);
            Date date = calendar.getTime();
            if(i==0){
                endTime = date;
            }
            dateList.add(date);
        }

        //关于用户数据
        JSONObject dataUser = new JSONObject();
        //在租用户数   总在租用户
        int userTimepack = 0;
        //新增租金用户
        int userTimepackAdd = 0;
        //在租同比%
        int userTimepackRatio = 0;
        //在租同比%类型 1 升 0 降
        int userTimepackRatioType = 0;
        //总在押用户
        int userDeposit = 0;
        //新增押金用户
        int userDepositAdd = 0;

        //关于订单数据
        JSONObject dataOrder = new JSONObject();
        //换电订单数   累计订单总数
        int allOrder = 0;
        //换电订单数同比
        int allOrderRatio = 0;
        //换电订单数同比类型 1 升 0 降
        int allOrderRatioType = 0;
        //有效订单数（订单时间大于10分钟）
        int validOrder = 0;
        //无效/异常订单
        int invalidOrder = 0;
        //新增有效订单
        int validOrderAdd = 0;
        //新增无效订单
        int invalidOrderAdd = 0;

        //关于电池数据
        JSONObject dataBattery = new JSONObject();
        //流通电池数
        int validBattery = 0;
        //流通电池数同比
        int validBatteryRatio = 0;
        //流通电池数同比类型 1 升 0 降
        int validBatteryRatioType = 0;
        //累计电池总数
        int allBattery = 0;
        //可用电池数
        int enableBattery = 0;
        //故障电池数
        int faultBattery = 0;
        //累计丢失电池数
        int loseBattery = 0;
        //累计注销电池数
        int logoutBattery = 0;

        //关于换电柜数据
        JSONObject dataCabinet = new JSONObject();
        //换电柜数（点亮柜子）
        int validCabinet = 0;
        //累计总数
        int allCabinet = 0;
        //存量电柜资产
        int stockCabinet = 0;
        //累计注销电柜
        int logoutCabinet = 0;
        //正常电柜数（在线）
        int normalCabinet = 0;
        //故障电柜数（离线）
        int faultCabinet = 0;

        //列表
        JSONArray userTimepackList = new JSONArray();
        JSONArray allOrderList = new JSONArray();
        JSONArray validBatteryList = new JSONArray();
        JSONArray validCabinetList = new JSONArray();

        //查endTime数据
        //判断时间是或否为当天
        if(simpleDateFormat.format(endTime).equals(simpleDateFormat.format(new Date()))){
            userTimepack = timePackageOrderDao.getTotalRentByCityAndMerchantId(city, merchantId, type);
            userDeposit = userWalletChargeOrderDao.getCountAllByCityAndMerchantId(city, merchantId, type) + companyWalletChargeOrderDao.getCompanyWalletChargeOrderListAllCountByCityAndMerchantId(city, merchantId, type);
        }else{
            StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getCardByCityAndMerchantId(endTime, city, merchantId, type);
            if(Objects.nonNull(statHistoryDtoCard)){
                userTimepack = statHistoryDtoCard.getUserActivationCardTotal();
            }
            StatHistoryDto statHistoryDto = statUserDayDepositDao.getDepositByCityAndMerchantId(endTime, city, merchantId, type);
            if(Objects.nonNull(statHistoryDto)){
                userDeposit = statHistoryDto.getDepositCount();
            }
        }

        allOrder = orderBaseDao.getOrderDayCountByCityAndMerchantId(endTime, city, merchantId, type);
        validOrder = orderBaseDao.getValidOrderDayCountByCityAndMerchantId(endTime, city, merchantId, type);
        invalidOrder = orderBaseDao.getInvalidOrderDayCountByCityAndMerchantId(endTime, city, merchantId, type);

        validBattery = dmsBatteryService.getActiveBattery(indexDataQueryDto);
        validBatteryRatio = 1;
        validBatteryRatioType = 1;
        allBattery = dmsBatteryService.getCountByCityAndDepotId(indexDataQueryDto);
        faultBattery = dmsBatteryService.getFault(indexDataQueryDto);
        loseBattery = dmsBatteryService.getLoss(indexDataQueryDto);
        logoutBattery = dmsBatteryService.getCancellation(indexDataQueryDto);
        enableBattery = allBattery-faultBattery-loseBattery-logoutBattery;

        validCabinet = deviceDao.getGeneralSite();
        allCabinet = deviceDao.getAllSite();
        stockCabinet = allCabinet - validCabinet;
        logoutCabinet = deviceDao.getDeleteSite();
        normalCabinet = deviceDao.getNumberOfOnlineStations();
        faultCabinet= deviceDao.getNumberOfOfflineStations();

        //查endTime前一天数据
        Calendar calendar1 = Calendar.getInstance();
        calendar1.setTime(endTime);
        calendar1.add(Calendar.DAY_OF_YEAR,-1);
        Date beforeOne = calendar1.getTime();
        Integer userTimepackBefore = 0;
        Integer userDepositBefore = 0;
        Integer allOrderBefore = 0;
        Integer validOrderBefore = 0;
        Integer invalidOrderBefore = 0;
        Integer validBatteryBefore = 0;
        Integer validCabinetBefore = 0;
        //判断时间是或否为当天
        if(simpleDateFormat.format(beforeOne).equals(simpleDateFormat.format(new Date()))){
            userTimepackBefore = timePackageOrderDao.getTotalRentByCityAndMerchantId(city, merchantId, type);
            userDepositBefore = userWalletChargeOrderDao.getCountAllByCityAndMerchantId(city, merchantId, type) + companyWalletChargeOrderDao.getCompanyWalletChargeOrderListAllCountByCityAndMerchantId(city, merchantId, type);
        }else{
            StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getCardByCityAndMerchantId(beforeOne, city, merchantId, type);
            if(Objects.nonNull(statHistoryDtoCard)){
                userTimepackBefore = statHistoryDtoCard.getUserActivationCardTotal();
            }
            StatHistoryDto statHistoryDto = statUserDayDepositDao.getDepositByCityAndMerchantId(beforeOne, city, merchantId, type);
            if(Objects.nonNull(statHistoryDto)){
                userDepositBefore = statHistoryDto.getDepositCount();
            }
        }

        if(userTimepack>=userTimepackBefore){
            userTimepackAdd = userTimepack-userTimepackBefore;
            //升
            userTimepackRatioType = 1;
            if(userTimepackBefore>0){
                Double doubleValue = new BigDecimal((float)userTimepackAdd/userTimepackBefore).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                doubleValue = (doubleValue * 100);
                userTimepackRatio = doubleValue.intValue();
            }
        }else{
            if(userTimepackBefore>0){
                Double doubleValue = new BigDecimal((float)(userTimepackBefore-userTimepack)/userTimepackBefore).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                doubleValue = (doubleValue * 100);
                userTimepackRatio = doubleValue.intValue();
            }
        }
        if(userDeposit>=userDepositBefore){
            userDepositAdd = userDeposit-userDepositBefore;
        }

        allOrderBefore = orderBaseDao.getOrderDayCountByCityAndMerchantId(beforeOne, city, merchantId, type);
        if(allOrder>=allOrderBefore){
            Integer allOrderAdd = allOrder-allOrderBefore;
            //升
            allOrderRatioType = 1;
            if(allOrderBefore>0){
                Double doubleValue = new BigDecimal((float)allOrderAdd/allOrderBefore).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                doubleValue = (doubleValue * 100);
                allOrderRatio = doubleValue.intValue();
            }
        }else{
            if(allOrderBefore>0){
                Double doubleValue = new BigDecimal((float)(allOrderBefore-allOrder)/allOrderBefore).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                doubleValue = (doubleValue * 100);
                allOrderRatio = doubleValue.intValue();
            }
        }
        validOrderBefore = orderBaseDao.getValidOrderDayCountByCityAndMerchantId(beforeOne, city, merchantId, type);
        if(validOrder>=validOrderBefore){
            validOrderAdd = validOrder-validOrderBefore;
        }
        invalidOrderBefore = orderBaseDao.getInvalidOrderDayCountByCityAndMerchantId(beforeOne, city, merchantId, type);
        if(invalidOrder>=invalidOrderBefore){
            invalidOrderAdd = invalidOrder-invalidOrderBefore;
        }

        for(Date date:dateList){
            int userTimepackCount = 0;
            int allOrderCount = 0;
            int validBatteryCount = 0;
            int validCabinetCount = 0;
            String time = simpleDateFormat.format(date);
            //判断时间是或否为当天
            if(simpleDateFormat.format(date).equals(simpleDateFormat.format(new Date()))){
                userTimepackCount = timePackageOrderDao.getTotalRentByCityAndMerchantId(city, merchantId, type);
                validBatteryCount = 1;
                validCabinetCount = 1;
            }else{
                StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getCardByCityAndMerchantId(date, city, merchantId, type);
                if(Objects.nonNull(statHistoryDtoCard)){
                    userTimepackCount = statHistoryDtoCard.getUserActivationCardTotal();
                }
                validBatteryCount = 0;
                validCabinetCount = 0;
            }
            allOrderCount = orderBaseDao.getOrderDayCountByCityAndMerchantId(date, city, merchantId, type);
            //关于用户数据
            JSONObject userTimepackListJsonObject = new JSONObject();
            userTimepackListJsonObject.put("time", time);
            userTimepackListJsonObject.put("count", userTimepackCount);
            userTimepackList.add(userTimepackListJsonObject);

            //关于订单数据
            JSONObject allOrderListJsonObject = new JSONObject();
            allOrderListJsonObject.put("time", time);
            allOrderListJsonObject.put("count", allOrderCount);
            allOrderList.add(allOrderListJsonObject);

            //关于电池数据
            JSONObject validBatteryListJsonObject = new JSONObject();
            validBatteryListJsonObject.put("time", time);
            validBatteryListJsonObject.put("count", validBatteryCount);
            validBatteryList.add(validBatteryListJsonObject);

            //关于换电柜数据
            JSONObject validCabinetListJsonObject = new JSONObject();
            validCabinetListJsonObject.put("time", time);
            validCabinetListJsonObject.put("count", validCabinetCount);
            validCabinetList.add(validCabinetListJsonObject);
        }

        //关于用户数据
        //在租用户数   总在租用户
        dataUser.put("userTimepack", userTimepack);
        //新增租金用户
        dataUser.put("userTimepackAdd", userTimepackAdd);
        //在租同比%
        dataUser.put("userTimepackRatio", userTimepackRatio);
        //在租同比%类型 1 升 0 降
        dataUser.put("userTimepackRatioType", userTimepackRatioType);
        //总在押用户
        dataUser.put("userDeposit", userDeposit);
        //新增押金用户
        dataUser.put("userDepositAdd", userDepositAdd);
        dataUser.put("userTimepackList", userTimepackList);

        //关于订单数据
        //换电订单数   累计订单总数
        dataOrder.put("allOrder", allOrder);
        //换电订单数同比
        dataOrder.put("allOrderRatio", allOrderRatio);
        //换电订单数同比类型 1 升 0 降
        dataOrder.put("allOrderRatioType", allOrderRatioType);
        //有效订单数（订单时间大于10分钟）
        dataOrder.put("validOrder", validOrder);
        //无效/异常订单
        dataOrder.put("invalidOrder", invalidOrder);
        //新增有效订单
        dataOrder.put("validOrderAdd", validOrderAdd);
        //新增无效订单
        dataOrder.put("invalidOrderAdd", invalidOrderAdd);
        dataOrder.put("allOrderList", allOrderList);

        //关于电池数据
        //流通电池数
        dataBattery.put("validBattery", validBattery);
        //流通电池数同比
        dataBattery.put("validBatteryRatio", validBatteryRatio);
        //流通电池数同比类型 1 升 0 降
        dataBattery.put("validBatteryRatioType", validBatteryRatioType);
        //累计电池总数
        dataBattery.put("allBattery", allBattery);
        //可用电池数
        dataBattery.put("enableBattery", enableBattery);
        //故障电池数
        dataBattery.put("faultBattery", faultBattery);
        //累计丢失电池数
        dataBattery.put("loseBattery", loseBattery);
        //累计注销电池数
        dataBattery.put("logoutBattery", logoutBattery);
        dataBattery.put("validBatteryList", validBatteryList);

        //关于换电柜数据
        //换电柜数（点亮柜子）
        dataCabinet.put("validCabinet", validCabinet);
        //累计总数
        dataCabinet.put("allCabinet", allCabinet);
        //存量电柜资产
        dataCabinet.put("stockCabinet", stockCabinet);
        //累计注销电柜
        dataCabinet.put("logoutCabinet", logoutCabinet);
        //正常电柜数（在线）
        dataCabinet.put("normalCabinet", normalCabinet);
        //故障电柜数（离线）
        dataCabinet.put("faultCabinet", faultCabinet);
        dataCabinet.put("validCabinetList", validCabinetList);

        //数据主体
        JSONObject dataBody = new JSONObject();
        dataBody.put("dataUser", dataUser);
        dataBody.put("dataOrder", dataOrder);
        dataBody.put("dataBattery", dataBattery);
        dataBody.put("dataCabinet", dataCabinet);
        return dataBody;
    }

    @Override
    public JSONObject getDashBordSecond(IndexDataQueryDto indexDataQueryDto) {
        String city = indexDataQueryDto.getCity();
        //商户类型 0 供货商（供货商/租赁商） 1 代理商  2 运营商（目前没有）
        Integer type = indexDataQueryDto.getType();
        Integer merchantId = indexDataQueryDto.getMerchantId();
        Date endTime = indexDataQueryDto.getEndTime();
        Date beginTime = indexDataQueryDto.getBeginTime();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List<Date> dateList = new ArrayList<Date>();
        Integer count = 0;

        //处理时间间隔
        Calendar calendar = Calendar.getInstance();
        if(Objects.isNull(endTime)){
            calendar.setTime(new Date());
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR,+1);
            count = 7;
            for(int i=0;i<count;i++){
                calendar.add(Calendar.DAY_OF_YEAR,-1);
                Date date = calendar.getTime();
                dateList.add(date);
            }
        }else {
            calendar.setTime(endTime);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR, +1);
            if (Objects.isNull(beginTime)) {
                count = 7;
                for (int i = 0; i < count; i++) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1);
                    Date date = calendar.getTime();
                    dateList.add(date);
                }
            }else{
                Calendar calendarBegin = Calendar.getInstance();
                calendarBegin.setTime(beginTime);
                calendarBegin.set(Calendar.HOUR_OF_DAY, 0);
                calendarBegin.set(Calendar.MINUTE, 0);
                calendarBegin.set(Calendar.SECOND, 0);
                beginTime = calendarBegin.getTime();
                Long endLong = endTime.getTime();
                Long beginLong = beginTime.getTime();
                Long countL = (endLong-beginLong) / (1000 * 60 * 60 * 24);
                count = countL.intValue()+1;
                for (int i = 0; i < count; i++) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1);
                    Date date = calendar.getTime();
                    dateList.add(date);
                }
            }
        }

        List<JSONObject> userDataList = new ArrayList<JSONObject>();
        List<JSONObject> orderDataList = new ArrayList<JSONObject>();
        for(Date date:dateList){
            Calendar calendarCompare = Calendar.getInstance();
            calendarCompare.setTime(date);
            calendarCompare.add(Calendar.DAY_OF_YEAR, 0-count);
            Date dateCompare = calendarCompare.getTime();

            int userDepositCount = 0;
            int userDepositCountCompare = 0;
            int userDepositCountRatio = 0;
            //1 升 0 降
            int userDepositCountRatioType = 0;

            int userTimepackCount = 0;
            int userTimepackCountCompare = 0;
            int userTimepackCountRatio = 0;
            //1 升 0 降
            int userTimepackCountRatioType = 0;

            int userLossCount = 0;
            int userLossCountCompare = 0;
            int userLossCountRatio = 0;
            //1 升 0 降
            int userLossCountRatioType = 0;

            //判断时间是或否为当天
            if(simpleDateFormat.format(date).equals(simpleDateFormat.format(new Date()))){
                userTimepackCount = timePackageOrderDao.getTotalRentByCityAndMerchantId(city, merchantId, type);
                userDepositCount = userWalletChargeOrderDao.getCountAllByCityAndMerchantId(city, merchantId, type) + companyWalletChargeOrderDao.getCompanyWalletChargeOrderListAllCountByCityAndMerchantId(city, merchantId, type);
                userLossCount = statUserDayDepositDao.getGeneralUserDepositRefundCountByCityAndMerchantId(date, city, merchantId, type).getNum() + statUserDayDepositDao.getCompanyUserDepositRefundCountByCityAndMerchantId(date, city, merchantId, type).getNum();
            }else{
                StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getCardByCityAndMerchantId(date, city, merchantId, type);
                if(Objects.nonNull(statHistoryDtoCard)){
                    userTimepackCount = statHistoryDtoCard.getUserActivationCardTotal();
                }
                StatHistoryDto statHistoryDto = statUserDayDepositDao.getDepositByCityAndMerchantId(date, city, merchantId, type);
                if(Objects.nonNull(statHistoryDto)){
                    userDepositCount = statHistoryDto.getDepositCount();
                    userLossCount = statHistoryDto.getDepositLossCount();
                }
            }
            //判断时间是或否为当天
            if(simpleDateFormat.format(dateCompare).equals(simpleDateFormat.format(new Date()))){
                userTimepackCountCompare = timePackageOrderDao.getTotalRentByCityAndMerchantId(city, merchantId, type);
                userDepositCountCompare = userWalletChargeOrderDao.getCountAllByCityAndMerchantId(city, merchantId, type) + companyWalletChargeOrderDao.getCompanyWalletChargeOrderListAllCountByCityAndMerchantId(city, merchantId, type);
                userLossCountCompare = statUserDayDepositDao.getGeneralUserDepositRefundCountByCityAndMerchantId(dateCompare, city, merchantId, type).getNum() + statUserDayDepositDao.getCompanyUserDepositRefundCountByCityAndMerchantId(dateCompare, city, merchantId, type).getNum();

            }else{
                StatHistoryCardDto statHistoryDtoCard = statUserDayDepositDao.getCardByCityAndMerchantId(dateCompare, city, merchantId, type);
                if(Objects.nonNull(statHistoryDtoCard)){
                    userTimepackCountCompare = statHistoryDtoCard.getUserActivationCardTotal();
                }
                StatHistoryDto statHistoryDto = statUserDayDepositDao.getDepositByCityAndMerchantId(dateCompare, city, merchantId, type);
                if(Objects.nonNull(statHistoryDto)){
                    userDepositCountCompare = statHistoryDto.getDepositCount();
                    userLossCountCompare = statHistoryDto.getDepositLossCount();
                }
            }

            if(userDepositCount>=userDepositCountCompare){
                Integer userDepositCountAdd = userDepositCount-userDepositCountCompare;
                //升
                userDepositCountRatioType = 1;
                if(userDepositCountCompare>0){
                    Double doubleValue = new BigDecimal((float)userDepositCountAdd/userDepositCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    userDepositCountRatio = doubleValue.intValue();
                }
            }else{
                if(userDepositCountCompare>0){
                    Double doubleValue = new BigDecimal((float)(userDepositCountCompare-userDepositCount)/userDepositCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    userDepositCountRatio = doubleValue.intValue();
                }
            }

            if(userTimepackCount>=userTimepackCountCompare){
                Integer userTimepackCountAdd = userTimepackCount-userTimepackCountCompare;
                //升
                userTimepackCountRatioType = 1;
                if(userTimepackCountCompare>0){
                    Double doubleValue = new BigDecimal((float)userTimepackCountAdd/userTimepackCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    userTimepackCountRatio = doubleValue.intValue();
                }
            }else{
                if(userTimepackCountCompare>0){
                    Double doubleValue = new BigDecimal((float)(userTimepackCountCompare-userTimepackCount)/userTimepackCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    userTimepackCountRatio = doubleValue.intValue();
                }
            }

            if(userLossCount>=userLossCountCompare){
                Integer userLossCountAdd = userLossCount-userLossCountCompare;
                //升
                userLossCountRatioType = 1;
                if(userLossCountCompare>0){
                    Double doubleValue = new BigDecimal((float)userLossCountAdd/userLossCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    userLossCountRatio = doubleValue.intValue();
                }
            }else{
                if(userLossCountCompare>0){
                    Double doubleValue = new BigDecimal((float)(userLossCountCompare-userLossCount)/userLossCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    userLossCountRatio = doubleValue.intValue();
                }
            }

            int orderCount = orderBaseDao.getOrderDayCountByCityAndMerchantId(date, city, merchantId, type);
            int orderCountCompare = orderBaseDao.getOrderDayCountByCityAndMerchantId(dateCompare, city, merchantId, type);
            int orderCountRatio = 0;
            //1 升 0 降
            int orderCountRatioType = 0;

            if(orderCount>=orderCountCompare){
                Integer orderCountAdd = orderCount-orderCountCompare;
                //升
                orderCountRatioType = 1;
                if(orderCountCompare>0){
                    Double doubleValue = new BigDecimal((float)orderCountAdd/orderCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    orderCountRatio = doubleValue.intValue();
                }
            }else{
                if(orderCountCompare>0){
                    Double doubleValue = new BigDecimal((float)(orderCountCompare-orderCount)/orderCountCompare).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    doubleValue = (doubleValue * 100);
                    orderCountRatio = doubleValue.intValue();
                }
            }

            String time = simpleDateFormat.format(date);
            String timeCompare = simpleDateFormat.format(dateCompare);

            JSONObject userJsonObject = new JSONObject();
            userJsonObject.put("time", time);
            userJsonObject.put("timeCompare", timeCompare);
            userJsonObject.put("userDepositCount", userDepositCount);
            userJsonObject.put("userDepositCountRatio", userDepositCountRatio);
            userJsonObject.put("userDepositCountRatioType",userDepositCountRatioType);
            userJsonObject.put("userTimepackCount", userTimepackCount);
            userJsonObject.put("userTimepackCountRatio", userTimepackCountRatio);
            userJsonObject.put("userTimepackCountRatioType",userTimepackCountRatioType);
            userJsonObject.put("userLossCount", userLossCount);
            userJsonObject.put("userLossCountRatio", userLossCountRatio);
            userJsonObject.put("userLossCountRatioType",userLossCountRatioType);
            userDataList.add(userJsonObject);

            JSONObject orderJsonObject = new JSONObject();
            orderJsonObject.put("time", time);
            orderJsonObject.put("timeCompare", timeCompare);
            orderJsonObject.put("orderCount", orderCount);
            orderJsonObject.put("orderCountRatio", orderCountRatio);
            orderJsonObject.put("orderCountRatioType", orderCountRatioType);
            orderDataList.add(orderJsonObject);

        }

        JSONObject userJsonObject = new JSONObject();
        userJsonObject.put("title", "用户");
        userJsonObject.put("dayCount", count);
        userJsonObject.put("userDataCount", userDataList.get(0).get("userTimepackCount"));
        userJsonObject.put("userDataCountRatio", userDataList.get(0).get("userTimepackCountRatio"));
        userJsonObject.put("userDataCountRatioType", userDataList.get(0).get("userTimepackCountRatioType"));
        userJsonObject.put("userDataList", userDataList);

        JSONObject orderJsonObject = new JSONObject();
        orderJsonObject.put("title", "订单");
        orderJsonObject.put("dayCount", count);
        orderJsonObject.put("orderDataCount", orderDataList.get(0).get("orderCount"));
        orderJsonObject.put("orderDataCountRatio", orderDataList.get(0).get("orderCountRatio"));
        orderJsonObject.put("orderDataCountRatioType", orderDataList.get(0).get("orderCountRatioType"));
        orderJsonObject.put("orderDataList", orderDataList);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userData", userJsonObject);
        jsonObject.put("orderData", orderJsonObject);
        return jsonObject;
    }

    @Override
    public HashMap<String, Object> dropdownBox() {
        //city  地区 //dto  商家
        HashMap<String,Object> map = new HashMap<>();
        EntityWrapper<FeeStandard> wrapper = new EntityWrapper<>();
        wrapper.eq("is_deleted", false);
        List<FeeStandard> feeStandardList = feeStandardService.selectList(wrapper);
        List<String> citys = new ArrayList<String>();
        for(FeeStandard feeStandard:feeStandardList){
            citys.add(feeStandard.getCity());
        }
        // 代理商、运营商、boliwei账号、供应商、租赁商
        List<IndexDropDownBoxDto> list = deviceBatteryDao.getAgentAndOperator();
        map.put("city",citys);
        map.put("dto",list);
        return map;
    }

    @Override
    public JSONArray getDashBordThird(IndexDataQueryDto indexDataQueryDto) {
        String city = indexDataQueryDto.getCity();
        //商户类型 0 供货商（供货商/租赁商） 1 代理商  2 运营商（目前没有）
        Integer type = indexDataQueryDto.getType();
        Integer merchantId = indexDataQueryDto.getMerchantId();
        Date endTime = indexDataQueryDto.getEndTime();
        Date beginTime = indexDataQueryDto.getBeginTime();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List<Date> dateList = new ArrayList<Date>();
        Integer count = 0;

        //处理时间间隔
        Calendar calendar = Calendar.getInstance();
        if(Objects.isNull(endTime)){
            calendar.setTime(new Date());
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR,+1);
            count = 7;
            for(int i=0;i<count;i++){
                calendar.add(Calendar.DAY_OF_YEAR,-1);
                Date date = calendar.getTime();
                dateList.add(date);
            }
        }else {
            calendar.setTime(endTime);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR, +1);
            if (Objects.isNull(beginTime)) {
                count = 7;
                for (int i = 0; i < count; i++) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1);
                    Date date = calendar.getTime();
                    dateList.add(date);
                }
            }else{
                Calendar calendarBegin = Calendar.getInstance();
                calendarBegin.setTime(beginTime);
                calendarBegin.set(Calendar.HOUR_OF_DAY, 0);
                calendarBegin.set(Calendar.MINUTE, 0);
                calendarBegin.set(Calendar.SECOND, 0);
                beginTime = calendarBegin.getTime();
                Long endLong = endTime.getTime();
                Long beginLong = beginTime.getTime();
                Long countL = (endLong-beginLong) / (1000 * 60 * 60 * 24);
                count = countL.intValue()+1;
                for (int i = 0; i < count; i++) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1);
                    Date date = calendar.getTime();
                    dateList.add(date);
                }
            }
        }

        List<String> strings = new ArrayList<String>();
        strings.add("其他");
        strings.add("车行");
        strings.add("叮咚买菜");
        strings.add("饿了么");
        strings.add("每日优鲜");
        strings.add("美团外卖");
        JSONArray jsonArrayPlatform = new JSONArray();
        EntityWrapper<CompanyUser> entityWrapper = new EntityWrapper<CompanyUser>();
        entityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        if(StringUtils.isNotEmpty(city)){
            entityWrapper.eq("city", city);
        }
        Integer companyUserNum = companyUserDao.selectCount(entityWrapper);
        for(int i=0;i<strings.size();i++){
            JSONObject jsonObjectPlatform = new JSONObject();
            jsonObjectPlatform.put("title", strings.get(i));
            Integer num = companyUserDao.getCompanyUserNumByCityAndPlatform(city,i);
            BigDecimal bigDecimal = new BigDecimal(num+"").divide(new BigDecimal(companyUserNum+""),4,BigDecimal.ROUND_HALF_UP);
            jsonObjectPlatform.put("data", (bigDecimal.multiply(new BigDecimal("100")).setScale(2,BigDecimal.ROUND_HALF_UP)));
            jsonObjectPlatform.put("dataRatio", 0);
            jsonObjectPlatform.put("dataRatioType", 1);

            jsonArrayPlatform.add(jsonObjectPlatform);
        }

        Integer userNum =  userDao.selectCount(new EntityWrapper<User>().eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        JSONObject jsonObjectUserType1 = new JSONObject();
        jsonObjectUserType1.put("title", "老用户");
        Integer oldUserNum = userDao.getOldUser();
        BigDecimal bigDecimalOld = new BigDecimal(oldUserNum+"").divide(new BigDecimal(userNum+""),4,BigDecimal.ROUND_HALF_UP);
        jsonObjectUserType1.put("data", (bigDecimalOld.multiply(new BigDecimal("100")).setScale(2,BigDecimal.ROUND_HALF_UP)));
        jsonObjectUserType1.put("dataRatio", 0);
        jsonObjectUserType1.put("dataRatioType", 1);

        JSONObject jsonObjectUserType2 = new JSONObject();
        jsonObjectUserType2.put("title", "新用户");
        Integer newUserNum = userDao.getNewUser();
        BigDecimal bigDecimalNew = new BigDecimal(newUserNum+"").divide(new BigDecimal(userNum+""),4,BigDecimal.ROUND_HALF_UP);
        jsonObjectUserType2.put("data", (bigDecimalNew.multiply(new BigDecimal("100")).setScale(2,BigDecimal.ROUND_HALF_UP)));
        jsonObjectUserType2.put("dataRatio", 0);
        jsonObjectUserType2.put("dataRatioType", 1);

        JSONArray jsonArrayUserType = new JSONArray();
        jsonArrayUserType.add(jsonObjectUserType1);
        jsonArrayUserType.add(jsonObjectUserType2);

        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper = new EntityWrapper<TimePackageOrder>();
        timePackageOrderEntityWrapper.eq("active_status", 1);
        if(StringUtils.isNotEmpty(city)){
            timePackageOrderEntityWrapper.eq("city", city);
        }
        Integer timePackageOrderNum = timePackageOrderDao.selectCount(timePackageOrderEntityWrapper);
        JSONObject jsonObjectUserPayType1 = new JSONObject();
        jsonObjectUserPayType1.put("title", "付费用户");
        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper1 = new EntityWrapper<TimePackageOrder>();
        timePackageOrderEntityWrapper1.eq("active_status", 1);
        timePackageOrderEntityWrapper1.ne("form_type", 1);
        if(StringUtils.isNotEmpty(city)){
            timePackageOrderEntityWrapper1.eq("city", city);
        }
        Integer timePackageOrderNum1 = timePackageOrderDao.selectCount(timePackageOrderEntityWrapper1);
        BigDecimal bigDecimalTimePackageOrder1 = new BigDecimal(timePackageOrderNum1+"").divide(new BigDecimal(timePackageOrderNum+""),4,BigDecimal.ROUND_HALF_UP);
        jsonObjectUserPayType1.put("data", (bigDecimalTimePackageOrder1.multiply(new BigDecimal("100")).setScale(2,BigDecimal.ROUND_HALF_UP)));
        jsonObjectUserPayType1.put("dataRatio", 0);
        jsonObjectUserPayType1.put("dataRatioType", 1);

        JSONObject jsonObjectUserPayType2 = new JSONObject();
        jsonObjectUserPayType2.put("title", "优惠券用户");
        EntityWrapper<TimePackageOrder> timePackageOrderEntityWrapper2 = new EntityWrapper<TimePackageOrder>();
        timePackageOrderEntityWrapper2.eq("active_status", 1);
        timePackageOrderEntityWrapper2.eq("form_type", 1);
        if(StringUtils.isNotEmpty(city)){
            timePackageOrderEntityWrapper2.eq("city", city);
        }
        Integer timePackageOrderNum2 = timePackageOrderDao.selectCount(timePackageOrderEntityWrapper2);
        BigDecimal bigDecimalTimePackageOrder2 = new BigDecimal(timePackageOrderNum2+"").divide(new BigDecimal(timePackageOrderNum+""),4,BigDecimal.ROUND_HALF_UP);
        jsonObjectUserPayType2.put("data", (bigDecimalTimePackageOrder2.multiply(new BigDecimal("100")).setScale(2,BigDecimal.ROUND_HALF_UP)));
        jsonObjectUserPayType2.put("dataRatio", 0);
        jsonObjectUserPayType2.put("dataRatioType", 1);

        JSONArray jsonArrayUserPayType = new JSONArray();
        jsonArrayUserPayType.add(jsonObjectUserPayType1);
        jsonArrayUserPayType.add(jsonObjectUserPayType2);

        JSONArray jsonArray = new JSONArray();
        jsonArray.add(jsonArrayPlatform);
        jsonArray.add(jsonArrayUserType);
        jsonArray.add(jsonArrayUserPayType);
        return jsonArray;
    }

    @Override
    public JSONObject getDashBordFourth(IndexDataQueryDto indexDataQueryDto) {
        String city = indexDataQueryDto.getCity();
        //商户类型 0 供货商（供货商/租赁商） 1 代理商  2 运营商（目前没有）
        Integer type = indexDataQueryDto.getType();
        Integer merchantId = indexDataQueryDto.getMerchantId();
        Date endTime = indexDataQueryDto.getEndTime();
        Date beginTime = indexDataQueryDto.getBeginTime();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        List<Date> dateList = new ArrayList<Date>();
        Integer count = 0;

        //处理时间间隔
        Calendar calendar = Calendar.getInstance();
        if(Objects.isNull(endTime)){
            calendar.setTime(new Date());
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR,+1);
            count = 7;
            for(int i=0;i<count;i++){
                calendar.add(Calendar.DAY_OF_YEAR,-1);
                Date date = calendar.getTime();
                dateList.add(date);
            }
        }else {
            calendar.setTime(endTime);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.add(Calendar.DAY_OF_YEAR, +1);
            if (Objects.isNull(beginTime)) {
                count = 7;
                for (int i = 0; i < count; i++) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1);
                    Date date = calendar.getTime();
                    dateList.add(date);
                }
            }else{
                Calendar calendarBegin = Calendar.getInstance();
                calendarBegin.setTime(beginTime);
                calendarBegin.set(Calendar.HOUR_OF_DAY, 0);
                calendarBegin.set(Calendar.MINUTE, 0);
                calendarBegin.set(Calendar.SECOND, 0);
                beginTime = calendarBegin.getTime();
                Long endLong = endTime.getTime();
                Long beginLong = beginTime.getTime();
                Long countL = (endLong-beginLong) / (1000 * 60 * 60 * 24);
                count = countL.intValue()+1;
                for (int i = 0; i < count; i++) {
                    calendar.add(Calendar.DAY_OF_YEAR, -1);
                    Date date = calendar.getTime();
                    dateList.add(date);
                }
            }
        }

        JSONArray jsonArrayDoc = new JSONArray();
        JSONArray jsonArrayWarning = new JSONArray();
        for(Date date:dateList){
            String time = simpleDateFormat.format(date);
            Calendar calendarCompare = Calendar.getInstance();
            calendarCompare.setTime(date);
            calendarCompare.add(Calendar.DAY_OF_YEAR, 1);
            Date dateCompare = calendarCompare.getTime();
            //工单
            JSONArray jsonArray = new JSONArray();
            List<DocType> docTypes = docTypeDao.selectList(new EntityWrapper<DocType>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            for(DocType docType:docTypes){
                EntityWrapper<Doc> docEntityWrapper = new EntityWrapper<Doc>();
                docEntityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
                docEntityWrapper.eq("doc_type", docType.getId());
                docEntityWrapper.between("ctime", date, dateCompare);
                Integer docNum = docDao.selectCount(docEntityWrapper);

                JSONObject jsonObjectData = new JSONObject();
                jsonObjectData.put("dateName", docType.getName());
                jsonObjectData.put("dateCount", docNum);
                jsonArray.add(jsonObjectData);
            }

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("time", time);
            jsonObject.put("dateList", jsonArray);

            //预警
            JSONArray jsonArray1 = new JSONArray();
            List<WarningEarlyConfig> earlyConfigs = warningEarlyConfigDao.selectList(new EntityWrapper<WarningEarlyConfig>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            for(WarningEarlyConfig warningEarlyConfig:earlyConfigs){
                EntityWrapper<WarningEarlyInfo> warningEarlyInfoEntityWrapper = new EntityWrapper<WarningEarlyInfo>();
                warningEarlyInfoEntityWrapper.eq("warning_id", warningEarlyConfig.getId());
                warningEarlyInfoEntityWrapper.between("ctime", date, dateCompare);
                if(StringUtils.isNotEmpty(city)){
                    warningEarlyInfoEntityWrapper.eq("city", city);
                }
                Integer warningEarlyInfoNum = warningEarlyInfoDao.selectCount(warningEarlyInfoEntityWrapper);
                JSONObject jsonObjectData1 = new JSONObject();
                jsonObjectData1.put("dateName", warningEarlyConfig.getWarningName());
                jsonObjectData1.put("dateCount", warningEarlyInfoNum);
                jsonArray1.add(jsonObjectData1);
            }

            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("time", time);
            jsonObject1.put("dateList", jsonArray1);

            jsonArrayDoc.add(jsonObject);
            jsonArrayWarning.add(jsonObject1);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("doc", jsonArrayDoc);
        jsonObject.put("warning", jsonArrayWarning);
        return jsonObject;
    }
}
