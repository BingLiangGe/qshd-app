package com.gizwits.lease.order.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;

import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.device.cabinet2.OfflineQrCodeOrderListDto;
import com.gizwits.lease.device.cabinet2.OrderCtrlResultData;
import com.gizwits.lease.device.cabinet2.WidgetQrCodeDto;
import com.gizwits.lease.device.cabinet2.pin.dto.PinOrderResultDto;
import com.gizwits.lease.device.cabinet2.pin.dto.PinOrderSyncResultDto;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.vo.DeviceUsingVo;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.order.dto.*;


import com.gizwits.lease.order.dto.OrderAppDetailDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.order.dto.OrderDetailDto;
import com.gizwits.lease.order.dto.OrderListDto;
import com.gizwits.lease.order.dto.OrderQueryByMobileDto;
import com.gizwits.lease.order.dto.OrderQueryDto;
import com.gizwits.lease.order.dto.PageOrderAppList;
import com.gizwits.lease.order.dto.PayOrderDto;
import com.gizwits.lease.order.dto.WXOrderListDto;
import com.gizwits.lease.order.dto.WXOrderQueryDto;


import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBatteryBase;
import com.gizwits.lease.order.entity.dto.EarlyEndDto;
import com.gizwits.lease.order.vo.AppOrderDetailVo;
import com.gizwits.lease.order.vo.AppOrderVo;
import com.gizwits.lease.order.vo.DoorOrderListVo;
import com.gizwits.lease.user.entity.User;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-30
 */
public interface OrderBaseService extends IService<OrderBase> {

	/**
	 * app获取pin码
	 * @param orderDto
	 * @return
	 */
	Integer getPinKey(AppUsingOrderDto orderDto, Integer fromType);

	OrderBase getOrderBaseByTradeNo(String tradeNo);

	OrderBase getDeviceLastUsingOrder(String deviceId);

	/**
	 * 获取设备最近的一个异常 或 支付完成的 订单
	 * @param userId  用户ID
	 * @return
	 */
	OrderBase getDeviceLastErrOrder(Integer userId);

	OrderBase getDeviceLastOrderByStatus(String deviceId, Integer status);

	OrderBase getOrderBaseByOrderNo(String orderNo);

	/**
	 * 分页信息
	 * @param orderQueryDto
	 * @return
	 */
	Page<OrderListDto> getOrderListDtoPage( OrderQueryDto orderQueryDto) ;

	Page<OrderListDto> getOrderListDtoPageForBattery(OrderQueryDto orderQueryDto);

    /**
     * 订单导出使用，屏蔽了旧订单电池条码的循环查询，引起数据无法导出
     *
     * @param orderQueryDto
     * @return
     */
    Page<OrderListDto> getOrderListDtoPageForBatteryExport(OrderQueryDto orderQueryDto);
	/**
	 * micheal add
	 * 获取app 的订单列表信息
	 * @param orderQueryDto
	 * @return
	 */
	Page<OrderListDto> getAppOrderListDtoPage( OrderQueryDto orderQueryDto) ;

	/**
	 * 分页信息
	 * @param orderQueryDto
	 * @return
	 */
	PageOrderAppList<OrderListDto> getOrderAppListDtoPage(OrderQueryDto orderQueryDto);

	/**
	 * 获得订单详情信息
	 * @param orderBase
	 * @return
	 */
	OrderDetailDto orderDetail(OrderBase orderBase);

	/**
	 * 获得订单详情信息
	 * @param orderBase
	 * @return
	 */
	OrderAppDetailDto orderAppDetail(OrderBase orderBase);

	/**
	 * 查找待分润的的订单
	 * @param sno
	 * @param lastExecuteTime
	 * @return
	 */
	List<OrderBase> getReadyForShareBenefit(String sno,Date lastExecuteTime);

	/** 改变订单的状态
	 * @param orderBase
	 * @param status
	 * @return
     */
	void updateOrderStatusAndHandle(OrderBase orderBase, Integer status);

	/**
	 * 改变订单的状态
	 * @param orderNo
	 * @param status
	 * @return
	 */
	void updateOrderStatusAndHandle(String orderNo, Integer status);

/*	*
	*微信订单列表
	 * @param pageable
	 * @return
	 */
	Page<WXOrderListDto> getWXOrderListPage(Pageable<WXOrderQueryDto> pageable);

	/**
	 * 支付失败后的显示订单数据
	 * @param deviceSno
	 * @return
	 */
	WXOrderListDto getWxPayingOrder(String deviceSno);

	/**
	 * 删除用户页面展示的订单
	 * @param orderNos
	 */
	void deleteUserShowOrder(List<String> orderNos);

    Map<String, Object> checkBeforeOrder(String sno, Integer userBrowserAgentType);

    /**
	 * 根据用户端串过来的dto创建订单
	 * @param orderDto
	 * @param userBrowserAgentType 用户浏览器类型
	 * @return orderBase实体
     */
    @Deprecated
	AppOrderVo createOrder(PayOrderDto orderDto, Integer userBrowserAgentType);

	AppOrderVo createOrderForBoliwei(PayOrderDto payOrderDto);

    AppOrderVo createOrder(User user, PayOrderDto payOrderDto, Integer userBrowserAgentType);

    OrderBase createOrderForChargeCard(String cardNum, Device device);
	/**
	 * 根据openid查询当前的订单号和设备
	 * @param openid
	 * @return
     */
	AppOrderVo getUsingOrderByUserIdentify(String openid);


    @Transactional
    void earlyEnd(EarlyEndDto earlyEndDto);

    List<OrderBase> findByUserIdAndStatus(Integer userId, Integer orderStatus);

    void resolveLeaseMessage(OrderBase orderBase);

    /**
	 * 用户订单
	 * @param pageable
	 * @return
	 */
	Page<WXOrderListDto> WxOrderListPage(Pageable<OrderQueryByMobileDto> pageable);

	/**
	 * 检查设备和订单,是否满足下单和支付的条件
     * @return
     */
//	Map<String, Object> checkBeforeOrder(String sno,Integer userBrowserAgentType, String userIdentify,String mobile);


	Boolean checkAndUpdateConsumeOrder(String orderNo, Double totalFee);

	/**
	 * 获取使用中的订单，下单成功后获取的订单
	 * @return
     */
	AppOrderVo getForAppOrder(AppUsingOrderDto orderDto);

	/**
	 * 获取使用中订单列表
	 * @param listDto
	 * @return
	 */
	List<AppOrderVo> getForAppOrderList(AppOrderListDto listDto);


	OrderBase getUsingOrderByOpenid(String sno, String openid);

	/**
	 * 移动用户端订单详情
	 * @param orderNo
	 * @return
     */
	AppOrderDetailVo getOrderDetailForApp(String orderNo);

	/**
	 * 获取用户使用中的设备
	 * @param openid
	 * @return
     */
	List<DeviceUsingVo> getUsingDeviceList(String openid);

	AppOrderVo getOrderDetail(String orderNo);
	AppOrderVo judgeOrder(String orderNo);

	void checkNeedClockCorrect(Device device, String productKey);
	boolean handleNeedClockCorrect(String productKey, Device device, JSONObject realTimeData);

	/**
	 * 处理异常订单
	 */
	void handleAbnormalOrder(OrderBase orderBase, OrderAbnormalReason reason);

	/**
	 * 更新订单卡券优惠金额
	 */
	void updateAmountByCardDiscount(String orderNo, String cardId, String cardCode, BigDecimal cardDiscount);

	/**
	 * 撤销卡券优惠
	 */
	void removeCardDiscount(OrderBase orderBase);

	List<OrderBatteryBase> getDeviceBatteryList(Integer orderStatus);

	/**
	 * 新的订单流程借电池创建新订单
	 * @param cabinetDevice
	 * @param currentUser
	 * @param fromType
	 * @return
	 */
	public AppOrderVo borrowBatteryOnCabinet(Device cabinetDevice,User currentUser,Integer fromType);

	/**
	 * 新的订单流程，更换电池更新订单
	 * @param cabinetDevice
	 * @param currentUser
	 * @return
	 */
	 AppOrderVo changeBatteryOnCabinet(Device cabinetDevice,User currentUser,String orderNo,Integer fromType);

	/**
	 * 新的订单流程归还电池结束订单
	 * @param cabinetDevice
	 * @param currentUser
	 */
	 OrderBase remandBatteryFinshOrder(Device  cabinetDevice,User currentUser,String orderNo);


	/**
	 * 换电的时候根据上个订单号查询用户新创建的订单
	 * @param renewOrderNo
	 * @return
	 */
	public OrderBase getNextBorrowCreateOrder(String renewOrderNo, User user);

	/**
	 * 创建新的订单
	 * @param cabinetDevice
	 * @param currentUser
	 * @return
	 */
	public OrderBase createOrderBase(Device cabinetDevice,User currentUser);

	/**
	 * 手动结束订单
	 * @param orderBase
	 * @param reason   手动结束订单的原因
	 */
	public void finshOrderBySystemUser(OrderBase orderBase,SysUser sysUser,String reason);

    /**
     * 恢复手动结束的订单
     *
     * @param orderBase
	 * @param reason   手动恢复订单的原因
     */
    void restoreOrderBySystemUser(OrderBase orderBase, SysUser sysUser,String reason);

	public OrderBase getLastCreateOrder(User currentUser);

	/**
	 * 获得当天已完成订单数量
	 * @return
	 */
	Integer getOrderDayCount();

	/**
	 * 获得所有已完成订单
	 * @return
	 */
	Integer getOrderAllCount();


	/**
	 *
	 * @param command
	 * @param index
	 * @param type
	 * @param originReason
	 * @return
	 */
	String recordAbnormalReason(String command,String cabinetMac,Integer index,Integer type,String originReason,boolean isOffLine);

	public String recordOrderAbnormalReason(String cabinetMac ,Integer index, Integer resultType,String originReason);

	 OrderBase getRunOrderByBarCode(String barCode);

	/**
	 *小程序调用生成对应的二维码 和用户扫码二维码之后是否在柜子端消费的结果
	 * @param widgetQrCodeDto requestQrCodeType 0:代表借电，1:代表换电，2:代表还电  >>>>当前项目只支持1换电！！
	 * @param option getQrCode 代表获取二维码字符串，getSanQrCodeResult 代表获取用户扫码成功与否的结果
	 * @return
	 */
	 public String qrCodeOrder(WidgetQrCodeDto widgetQrCodeDto, String option);

	OrderBase getUsingOrderByUserId(Integer userId);

	/**
	 * 查询用户指定订单
	 * @param userId
	 * @param orderNo
	 * @return
	 */
	OrderBase getUsingOrderByUserId(Integer userId,String orderNo);
	@Deprecated
	AppOrderVo returnBattery(String returnCabinetSno, boolean readyToBorrowNextBattery);

	/**
	 * 1.0 柜子订单业务
	 */
	void borrowOrderSuccess(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber);


	OrderBase remandOrderSuccessPIN(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber, boolean isRemanEX);

	void remandOrderSuccess(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber, boolean isRemandEx);

	void  syncOffLineOrder(OffLineOrderResultDto offLineOrderResultDto);

	OrderBase remandForUncheckBarSnOrderSuccessPIN(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam, String ctrlNumber);

	void remandForUncheckBarSnOrderSuccess(Device device, BoliweiCtrlResponseParam boliweiCtrlResponseParam,String ctrlNumber);

	/**
	 * 偷盗电池用户拉黑
	 * @param ctrlNumber       订单号
	 * @param prohibitBarCode  电池条码
	 */
	void remandStealBarSnOrderInBlock(String ctrlNumber,String prohibitBarCode);
	/**
	 * 获得所有进行中的订单
	 * @return
	 */
	void handOrderBase() throws IOException;

	/**
	 * 根据电池条码查询最新的一个订单
	 * @param barCode
	 * @return
	 */
	OrderBase getOrderBaseByBarCode(String barCode);


	//2.0 柜子订单业务流程

	/**
	 * 柜子上报借订单结果同步
	 * @param cabinetDevice
	 * @param orderCtrlResultData
	 */
   void	borrowOrderReport(Device cabinetDevice , OrderCtrlResultData orderCtrlResultData) throws IOException;

	/**
	 * 柜子上报还订单结果上报
	 * @param cabinetDevice
	 * @param orderCtrlResultData
	 */
	void  remandOrderReport(Device cabinetDevice , OrderCtrlResultData orderCtrlResultData);


	/**
	 * 柜子上报二维码订单结果
	 * @param cabinetDevice
	 * @param cabinetAndrProtocol
	 */
	void qrCodeOrderReport(Device cabinetDevice , CabinetAndrProtocol cabinetAndrProtocol );


	/**
	 * 柜子通过http 上报pin 码订单结果同步
	 * @param pinOrderResultDto
	 * @return
	 */
	PinOrderSyncResultDto pinCodeOrderSyncToCabinet2(PinOrderResultDto pinOrderResultDto);

	/**
	 * 2.0 柜子同步离线二维码订单结果
	 * @param qrCodeOrderListDto
	 * @return
	 */
	boolean syncOfflineQrCodeOrderForCabinet2(OfflineQrCodeOrderListDto qrCodeOrderListDto);

	/**
	 * 2.0 的柜子通过netty 上报结果失败的时候通过http 进行结果上报
	 * @param offLineOrderResultDto
	 */
	void  syncCabinet2OrderResult(OffLineOrderResultDto offLineOrderResultDto);

	/**
	 *
	 * 2.0 柜子【借】电业务
	 * @param cabinetDevice
	 * @param currentUser
	 * @param fromType  (渠道)来源类型  0 小程序 1 app 2 美团
	 * @return
	 */
	AppOrderVo borrowOrderOnCabinet2(Device cabinetDevice,User currentUser,Integer fromType);

	/**
	 * 2.0 柜子【换】电业务
	 * @param cabinetDevice
	 * @param currentUser
	 * @return
	 */
	AppOrderVo changeBatteryOnCabinet2(Device cabinetDevice,User currentUser,String orderNo, Integer fromType);

	/**
	 * 2.0 柜子【还】电业务
	 * @param cabinetDevice
	 * @param currentUser
	 * @return
	 */
	AppOrderVo returnBatteryOnCabinet2(Device cabinetDevice,User currentUser,String orderNo);

	/**
	 * 运营人员结束订单的时候，小程序还在继续轮询订单状态，此时需要修改小程序轮询到的状态
	 * @param orderBase
	 */
	void sysUserFinshOrderBaseForWidgetAppPollingStatus(OrderBase orderBase);

	Page<DoorOrderListVo> getDoorOrderPage(Pageable<DoorOrderQueryDto> pageable);


	List<MeituanUserOrderResultDto> getMeiTuanUserOrderList(MeituanOrderQueryDto orderQueryDto);

	MeituanUserOrderResultDto getMeiTuanUserUsingOrder(MeituanOrderQueryDto orderQueryDto);

	/**
	 * 手动借电,换电，还电
	 * @param addOrderBaseDto
	 * @return
	 */
	boolean addOrderBase(AddOrderBaseDto addOrderBaseDto);

	Integer getCityUseOrder(String city, Integer userId);

}
