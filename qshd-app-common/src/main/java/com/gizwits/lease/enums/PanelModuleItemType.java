package com.gizwits.lease.enums;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Enum - 面板模块中的项
 *
 * @author lilh
 * @date 2017/7/15 15:31
 */
public enum PanelModuleItemType implements Serializable {


    //======== 数据展示 ========
    // 设备分析
    CURRENT_DEVICE_TOTAL_NUMBER(1, "当前设备总数", "/stat/statDeviceOrderWidget/device"),
    YESTERDAY_DEVICE_NEW_ADD_NUMBER(2, "昨日设备新增数", "/stat/statDeviceOrderWidget/device"),
    YESTERDAY_DEVICE_ORDER_RATE(3, "昨日设备订单率", "/stat/statDeviceOrderWidget/device"),
    CURRENT_DEVICE_FAULT_NUMBER(4, "当前故障设备数", "/stat/statDeviceOrderWidget/device"),
    LEASE_DEVICE_NUMBER(42, "租赁设备台数", "/stat/statDeviceOrderWidget/device"),

    DEVICE_ONLINE_RATE(33, "设备在线率", "/stat/statDeviceOrderWidget/device"),
    DEVICE_ACTIVATED_RATE(34, "设备活跃率", "/stat/statDeviceOrderWidget/device"),
    TODAY_DEVICE_ACTIVATED_NUMBER(35, "今日激活设备数", "/stat/statDeviceOrderWidget/device"),

    CURRENT_FAULT_DEVICE_RATE(37, "当前设备故障率", "/stat/statDeviceOrderWidget/device"),
    CURRENT_ALERT_DEVICE_NUMBER(38, "当前报警设备数", "/stat/statDeviceOrderWidget/device"),
    CURRENT_ALERT_DEVICE_RATE(39, "当前设备报警率", "/stat/statDeviceOrderWidget/device"),

    NUMBER_OF_ONLINE_STATIONS(52,"在线站点数","stat/statDeviceOrderWidget/getNumberOfOnlineStations"),
    PUNCH_CARD_TODAY(53,"今日打卡电池数","stat/statDeviceOrderWidget/getDaySignCount"),
    TOTAL_STATION(56,"总站点数","/stat/statDeviceOrderWidget/getGeneralSite"),
    TOTAL_BATTERY(57,"总电池数","/stat/statDeviceOrderWidget/getTotalBattery"),

    //用户分析
    CURRENT_USER_TOTAL_NUMBER(5, "当前用户总人数", "/stat/statUserWidget/user"),
    YESTERDAY_USER_INCREMENT_RATE(6, "昨日用户增长率", "/stat/statUserWidget/user"),
    YESTERDAY_ACTIVE_USER_TOTAL_NUMBER(7, "昨日活跃用户数", "/stat/statUserWidget/user"),
    YESTERDAY_ACTIVE_USER_RATE(8, "昨日用户活跃率", "/stat/statUserWidget/user"),

    YESTERDAY_USER_INCREMENT_NUMBER(36, "昨日新增用户数", "/stat/statUserWidget/user"),
    LEASE_USER_INCREMENT_NUMBER(40, "新增租赁人数", "/stat/statUserWidget/user"),
    LEASE_USER_TOTAL_NUMBER(41, "累计租赁人数", "/stat/statUserWidget/user"),
    TOTAL_RENT_USER(50,"用户","/stat/statUserWidget/getTotalRent"),
    TOTAL_DEPOSIT_USER(54,"总押金用户","/stat/statUserWidget/getCountAll"),

    //订单分析
    TODAY_ORDER_TOTAL_NUMBER(9, "今日订单数", "/stat/statDeviceOrderWidget/order"),
    YESTERDAY_ORDER_TOTAL_NUMBER(10, "昨日订单数", "/stat/statDeviceOrderWidget/order"),
    YESTERDAY_ORDER_INCREMENT_RATE(11, "昨日订单增长率", "/stat/statDeviceOrderWidget/order"),
    CURRENT_MONTH_ORDER_TOTAL_NUMBER(12, "本月订单数", "/stat/statDeviceOrderWidget/order"),
    ORDER_TODAY(51,"今日订单数","/stat/statDeviceOrderWidget/getOrderDayCount"),
    GENERAL_ORDER(55,"总订单","/stat/statDeviceOrderWidget/getOrderAllCount"),

    //告警分析
    CURRENT_DEVICE_ALARM_TOTAL_NUMBER(13, "当前设备告警数", "/stat/statDeviceOrderWidget/alarm"),
    TODAY_NEW_ADD_ALARM_RECORD(14, "今日新增告警记录", "/stat/statDeviceOrderWidget/alarm"),
    CURRENT_DEVICE_ALARM_RATE(15, "当前设备故障率", "/stat/statDeviceOrderWidget/alarm"),

    //分润分析
    TODAY_SHARE_BENEFIT_SHEET_NUMBER(31, "今日分润账单数", "/stat/statDeviceOrderWidget/share"),
    TODAY_SHARE_BENEFIT_AMOUNT(32, "今日分润金额", "/stat/statDeviceOrderWidget/share"),

    //======= 图表展示 ==========
    //设备分析
    DEVICE_REGION_DISTRIBUTION(16, "设备地区分布", "/stat/statDeviceLocation/deviceDitribution"),
    DEVICE_REGION_DISTRIBUTION_RANK(17, "设备地区分布排行", "/stat/statDeviceLocation/deviceRank"),
    NEW_ADD_DEVICE_ONLINE_TREND(18, "新增设备上线趋势", "/stat/statDeviceTrend/newActivatedTrend"),
    DEVICE_ACTIVE_TREND(19, "设备活跃趋势", "/stat/statDeviceTrend/activeTrend"),
    DEVICE_ORDER_RATE_TREND(20, "设备订单率趋势", "/stat/statDeviceTrend/usePercentTrend"),
    DEVICE_USE_PERIOD_ANALYZE(21, "设备使用时段分析", "/stat/statDeviceHour"),

    //用户分析
    USER_REGION_DISTRIBUTION(22, "用户地区分布", "/stat/statUserLocation/userDitribution"),
    USER_REGION_DISTRIBUTION_RANK(23, "用户地区分布排行", "/stat/statUserLocation/userRank"),
    USER_GENDER_RATE(24, "用户性别占比", "/stat/statUserTrend/sex"),
    USER_USE_NUMBER_RATE(25, "使用次数占比", "/stat/statUserTrend/times"),
    NEW_ADD_USER_TREND(26, "新增用户趋势", "/stat/statUserTrend/newTrend"),
    ACTIVE_USER_TREND(27, "活跃用户趋势", "/stat/statUserTrend/activeTrend"),
    USER_TOTAL_NUMBER_TREND(28, "用户总数趋势", "/stat/statUserTrend/totalTrend"),


    //订单分析
    ORDER_AMOUNT(29, "订金金额", "/stat/statOrder/analysis"),
    ORDER_TOTAL_NUMBER(30, "订单数量", "/stat/statOrder/analysis"),

    //代理商
    TODAY_ORDER_NUMBER(63, "本日订单数", "/stat/statDeviceOrderWidget/agent/data"),
    TODAY_INCOME(64, "本日收入", "/stat/statDeviceOrderWidget/agent/data"),
    MONTH_ORDER_NUMBER(65, "本月订单数", "/stat/statDeviceOrderWidget/agent/data"),
    MONTH_INCOME(66, "本月收入", "/stat/statDeviceOrderWidget/agent/data"),
    ONLINE_CABINET_NUMBER(67, "在线站点数/总站点数", "/stat/statDeviceOrderWidget/agent/data"),
    MONTHLY_SERVICE_NUMBER(68, "本日交租用户", "/stat/statDeviceOrderWidget/agent/data"),
    DAILY_RENTAL_USER(69, "服务人数", "/stat/statDeviceOrderWidget/agent/data"),
    RENT_RELEASE_USER_TODAY(70, "本日退租用户", "/stat/statDeviceOrderWidget/agent/data")


    ;
    private static final long serialVersionUID = 1L;

    /**
     * 看板id
     */
    private Integer code;

    /**
     * 看板描述
     */
    private String desc;

    /**
     * 根据uri判断该用户是否有该看板的权限
     */
    private String uri;

    private static Map<Integer, String> map = new HashMap<>();
    private static Map<Integer, String> code2uri = new HashMap<>();

    static {
        for (PanelModuleItemType item : PanelModuleItemType.values()){
            map.put(item.getCode(), item.getDesc());
            code2uri.put(item.getCode(), item.getUri());
        }
    }

    PanelModuleItemType(Integer code, String desc, String uri) {
        this.code = code;
        this.desc = desc;
        this.uri = uri;
    }

    public static String getDesc(Integer code) {
        return map.get(code);
    }

    public static String getUri(Integer code) {
        return code2uri.get(code);
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }
}
