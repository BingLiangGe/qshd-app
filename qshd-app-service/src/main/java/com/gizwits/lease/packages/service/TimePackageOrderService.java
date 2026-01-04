package com.gizwits.lease.packages.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.coupon.dto.CouponApprovalDto;
import com.gizwits.lease.coupon.dto.ReceiveCouponActiveDto;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 包时套餐订单 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-05-16
 */
public interface TimePackageOrderService extends IService<TimePackageOrder> {

	String add(TimePackageChargeOrderAddDto dto);

	/**
	 * 开城活动创建订单
	 * @param dto
	 * @return
	 */
	ResponseObject<String> addOpenCity(OpenCityPackageAddDto dto);

	/**
	 * 通用活动买一送一创建订单
	 * @param activeDto
	 * @param user
	 * @return
	 */
	String addBuyOneActiveChargeOrder(ReceiveCouponActiveDto activeDto, User user);

	UserWalletChargeOrder add2(TimePackageChargeOrderAddDto dto);

	/**
	 * @Author fuzball
	 * @Description 双11 ,购买抵扣券
	 * @Date 2019/11/4 15:22
	 * @Param dto
	 * @return 返回待付款订单号
	 **/
	String addCoupon(CouponApprovalDto dto);

	/**
	 * @Author fuzball
	 * @Description 双11活动专用
	 * @Date 2019/11/4 20:18
	 * @Param
	 * @return
	 **/
	String add1111(String city,BigDecimal fee,Integer package_nums);

	/**
	 * 双11支付购买抵扣券
	 * @return
	 */
	boolean generateCouponData(UserWalletChargeOrder userWalletChargeOrder, String reason);

	/**
	 * 双11月卡活动统计
	 * 双12修改增加参数
	 * @return
	 */
	Integer getTotal111(BigDecimal fee,Integer package_nums);

	UserWalletChargeOrder getUser1111(User user,BigDecimal fee,Integer package_nums,boolean iscoupon);


	Map<String, Object> prePay(String orderNo, Integer payType,String cabinetSno,String couponKey);

	/**
	 * @Author fuzball
	 * @Description
	 * @Date 2019/11/4 16:54
	 * @Param 双11 ,购买抵扣券预生成订单
	 * @return
	 **/
	Map<String, Object> prePayCoupon(String orderNo, Integer payType);

	/**
	 * 开城活动
	 * @param orderNo
	 * @param payType
	 * @return
	 */
	Map<String, Object> prePayActivity(String orderNo, Integer payType);

	/**
	 * 买一送一活动
	 * @param orderNo
	 * @param payType
	 * @return
	 */
	Map<String, Object> prePayBuyOneActivity(String orderNo, Integer payType);

    /**
     * 开城活动 公众号 支付
     * @param orderNo
     * @param payType
     * @return
     */
    Map<String, Object> prePayActivityOfficial(String orderNo, Integer payType);


	void finishPay(String orderNo);

	List<TimePackageOrder> getValidOrderList(Integer userId);

	/**
	 * micheal.chen
	 * 获取用户有效的月卡，包括激活使用和未使用的月卡,所有城市
	 * @param userId
	 * @return
	 */
	List<TimePackageOrder> getUserValidOrderList(Integer userId);

	/**
	 * 获取用户指定城市有效的月卡，包括激活使用和未使用的月卡
	 * @param userId
	 * @param province
	 * @param city
	 * @return
	 */
	List<TimePackageOrder> getUserValidOrderListByCity(Integer userId, String province, String city);

	/**
	 * 获取用户指定多张月卡信息
	 * @param chargeOrderNOS
	 * @param userID
	 * @return
	 */
	List<TimePackageOrder> getTimePackOrderListTOorderNos(String[] chargeOrderNOS, Integer userID);

	TimePackageOrder getValidOrder(Integer userId, String province, String city);

	void invalidateOrder(Integer userId, String province, String city);

	void present(Integer userId, Integer days, String province, String city);
	/**
	 * 插入月租卡-企业代缴专用
	 * @param fee
	 * @param userId
	 * @param days
	 * @param province
	 * @param city
	 * @param unit 天，月，年
	 */
	String presentToCompany(BigDecimal fee, Integer userId, Integer days, String province, String city, String unit);

	/**
	 * 更新月租卡-企业代缴专用
	 * @param fee
	 * @param userId
	 * @param days
	 * @param province
	 * @param city
	 * @param unit    天，月，年
	 * @param oldTimePackOrder 旧订单
	 */
	String presentToCompany(BigDecimal fee,Integer userId, Integer days, String province, String city,String unit,TimePackageOrder oldTimePackOrder);


	/**
	 * 插入月租卡-优惠券专用
	 * @param userId
	 * @param days
	 * @param province
	 * @param city
	 * @param unit 天，月，年
	 */
	String presentToCoupon(Integer userId, Integer days, String province, String city,String unit);

	/**
	 * 更新月租卡-优惠券专用
	 * @param userId
	 * @param days
	 * @param province
	 * @param city
	 * @param unit    天，月，年
	 * @param oldTimePackOrder 旧订单
	 */
	String presentToCoupon(Integer userId, Integer days, String province, String city,String unit,TimePackageOrder oldTimePackOrder);

	boolean isFirstUse(User user);

	Page<TimePackageOrderDto> list(Pageable<TimePackageOrderQueryDto> pageable);

	Page<TimePackageOrderDto> getAgentTimePackageOrderList(Pageable<TimePackageOrderQueryDto> pageable);


	/**
	 * 获取企业用户的有效的月卡数据
	 * @param userId
	 * @return
	 */
	List<TimePackageOrder> getCompanyUserValidTPOrderByUserId(Integer userId);

	/**
	 * 获取最近一个有效的数据
	 * @param userId
	 * @return
	 */
	TimePackageOrder getCompanyUserValidTPOrderForFirst(Integer userId);
	/**
	 * 获取企业用户指定月租订单数据
	 * @param orderNo
	 * @return
	 */
	TimePackageOrder getCompanyUserValidTPOrderToOrderNo(String orderNo);

	/**
	 * 总租金
	 * @return
	 */
	Integer getTotalRent();

	/**
	 * 今日新增租金用户数
	 * @return
	 */
	Integer getRentIncreaseToday();

	/**
	 * 每个用户支付已完成的月卡数
	 * @return
	 */
	List<Integer> selectCount();

	/**
	 * 查询每个用户的有效月卡
	 * @return
	 */
	List<TimePackageOrder> getTimePackageOrderList(Integer userId);

	/**
	 * 取所有有有效月卡的用户id
	 * @return
	 */
	List<Integer> getUserId();

	/**
	 * 根据月卡订单号查询月卡
	 * @param orderNo
	 * @return
	 */
	TimePackageOrder getTimePackageOrder(String orderNo);

	/**
	 * 连续月卡用户列表
	 * @return
	 */
	Page<ContinuityUserPackageDto> getContinuousUserList(Pageable<ContinuityUserPackageQueryDto> pageable);

	/**
	 * 设置月卡冻结/解冻
	 * @param isBlocked  0 解冻  1 冻结
	 * @param province  省
	 * @param city  市
	 * @return
	 */
	String setFrozenOrThaw(Integer isBlocked,String province,String city);

	/**
	 * 获取活动剩余次数，活动天数
	 * @param province
	 * @param city
	 * @return
	 */
	Map<String,Integer> getNumber(String city);

	/**
	 *  冻结月卡返月卡卷
	 * @param userId
	 * @param days
	 * @param province
	 * @param city
	 * @param unit    天，月，年
	 * @param oldTimePackOrder 旧订单
	 * @return
	 */
	String presentToBlocked(Integer userId, Integer days, String province, String city, String unit, TimePackageOrder oldTimePackOrder);

	/**
	 * 用户退租
	 * @param orderNo
	 * @return
	 */
	boolean retreatTimePackage(String orderNo);

	/**
	 * 用户退租信息
	 * @param orderNo
	 * @return
	 */
	Map<String, Object> retreatTimePackageInfo(String orderNo);

	/**
	 * 查询月卡有效期天数
	 * @param orderNo
	 * @return
	 */
	Integer findTimePackageremainderDay(String orderNo);
	/**
	 * 美团退租月卡
	 * @param orderNo
	 * @return
	 */
	boolean refundMeituan(String orderNo,BigDecimal refundValue,String desc);
    /**
     * 计算一张已使用月卡退款价格
     * @param validTime 月卡有效时间
     * @param num 月卡天数
     * @param fee 月卡费用
     * @return
     */
    BigDecimal countMomey(Date validTime, int num, BigDecimal fee);

	/**
	 * 已退月卡列表
	 * @param pageable
	 * @return
	 */
	Page<TimePackageRetiredDto> retiredTimePackageOrder(Pageable<TimePackageRetiredQueryDto> pageable);

	/**
	 * 解冻月卡发送短信
	 * @param mobileNum
	 */
	void sendThawTimePackage(String mobileNum,String userName,Date blockedValidTime);

	/**
	 * 获取用户使用中的月卡
	 * @param userId
	 * @return
	 */
	TimePackageOrder getUsingTimePackageOrderByArea(Integer userId, String province, String city);

	/**
	 * 获取用户未激活的月卡
	 * @param userId
	 * @param province
	 * @param city
	 * @return
	 */
	TimePackageOrder getInActivatedOrderByArea(Integer userId, String province, String city);

	/**
	 * 创建新的月卡
	 * @param chargeOrderNo 月卡订单号
	 * @param userId 用户id
	 * @param bindCabinetSno 绑定站点
	 * @param fee 费用
	 * @param dayNums 天数
	 * @param unit 单位
	 * @param province 省
	 * @param city 城市
	 * @param payType 支付类型
	 * @param timePackageOrderFromType 支付来源，自费，企业代缴，优惠券
     * @param timePackageOrderFromName 支付来源名称，自费，企业代缴，优惠券
	 * @param isRefund
	 * @param openCityType 开城活动
	 * @param buyOneActiveId 买一送一活动ID
	 * @param giveType 赠送类型 0 非赠送 1 赠送
	 */
    public TimePackageOrder createNewTimePackageCard(String chargeOrderNo, Integer userId, String bindCabinetSno, BigDecimal fee, Integer dayNums,
													 String unit, String province, String city,Integer payType, Integer timePackageOrderFromType, String timePackageOrderFromName,
													 boolean isRefund, Integer openCityType,Integer buyOneActiveId, Integer giveType);


	/**
	 * 获取所有未激活的月卡
	 *
	 */
	List<TimePackageOrder> getAllInActivatedTimePackageOrder();

	/**
	 * 小程序获取用户当前地区月卡
	 * @param city
	 * @return
	 */
	List<TimePackageOrderList> getTimePackageOrderList(String city);

    /**
     * 查询冻结月卡
     *
     * @param userId
     * @param province
     * @param city
     * @return
     */
    TimePackageOrder getFreezeTimePackageOrderByArea(Integer userId, String province, String city);

    /**
     * 通用激活月卡方法
     *
     * @param userId
     * @param province
     * @param city
     * @return
     */
    Boolean activationTimePackageOrder(Integer userId, String province, String city);

	/**
	 * 根据用户id查询所以月卡(优惠券除外)
	 * @param userId
	 * @return
	 */
	List<TimePackageOrder> getTimePackageOrderAll(Integer userId);


	/**
	 * 根据用户id查询最新月卡
	 * @param userId
	 * @return
	 */
	TimePackageOrder getNewTimePackageOrder(Integer userId);

	/**
	 * 根据省、市查询有月卡/押金用户id
	 * @param city
	 * @param province
	 * @return
	 */
	List<Integer> getUserIdByCity(String city,String province);

	/**
	 * 激活、冻结月卡
	 * @param userId
	 * @param province
	 * @param city
	 * @return
	 */
	TimePackageOrder getTimePackageOrder(Integer userId, String province, String city);

}
