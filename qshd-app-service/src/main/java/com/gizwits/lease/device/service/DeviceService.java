package com.gizwits.lease.device.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.vo.BatchDevicePageDto;
import com.gizwits.lease.device.vo.BatchDeviceWebSocketVo;
import com.gizwits.lease.device.vo.CabinetDoorVo;
import com.gizwits.lease.device.vo.DeviceBatteryReportVo;
import com.gizwits.lease.device.vo.DevicePageDto;
import com.gizwits.lease.device.vo.DeviceWebSocketVo;
import com.gizwits.lease.dms.device.dto.BatteryInOutCabinetResultDto;
import com.gizwits.lease.dms.device.dto.CabinetDeviceQueryDto;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.manager.dto.OperatorAllotDeviceDto;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.model.dto.DeviceHistoricalTrackDto;
import com.gizwits.lease.order.dto.OffLineOrderResultDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBatteryBase;
import com.gizwits.lease.product.dto.ProductServiceDetailForDeviceDto;
import com.gizwits.lease.product.entity.Product;
import org.apache.ibatis.annotations.Param;


/**
 * <p>
 * 设备表 服务类
 * </p>
 *
 * @author zhl
 * @since 2017-07-11
 */
public interface DeviceService extends IService<Device> {

    /**
     * 根据设备ID查询设备归属的微信运营信息
     */
    SysUserExt getWxConfigByDeviceId(String deviceId);

    /**
     * 检查设备是否投入运营
     */
    boolean checkDeviceIsInOperator(String deviceId);

    /**
     * 获取设备直接运营商的SysUserid
     */
    Integer getDeviceOperatorSysuserid(String deviceId);

    /**
     * 统计一个产品所拥有的设备数
     */
    Integer countDeviceByProductId(Integer productId);

    Integer countLeaseDeviceByProductId(Integer productId);

    /**
     * 通过设备序列号找到产品id
     */
    List<Integer> getProductIdByDeviceSno(List<String> snos);

    /**
     * 通过设备序列号查询投放点id
     */
    List<Integer> getDeviceLaunchAreaIdIdByDeviceSno(List<String> snos);

    /**
     * 统计一个投放点的设备数
     */
    Integer countDeviceByDeviceLaunchAreaId(Integer deviceLaunchAreaId);

    /**
     * 根据Mac和ProductKey获取设备信息
     */
    Device getDeviceByMacAndPk(String mac, String productKey);

    Device insertFromReport(String mac, String productKey);

    /**
     * 从机智云获取坐标
     */
    DeviceAddressModel getDeviceAddressByGizwitsAPI(String productKey, String did, String mac);


    /**
     * 根据设备上报数据点调用高德接口获取地址及经纬度
     * @param productKey
     * @param mac
     * @param networkType 通信类型
     * @return
     */
    DeviceAddressModel getDeviceAddressByGD(String productKey, String mac, String networkType);

    /**
     * 更新设备的在线状态
     */
    boolean updateDeviceOnOffLineStatus(String mac, String productKey, String did, boolean isOnline);


    /**
     * 设备控制
     */
    boolean remoteDeviceControl(String deviceId, String name, Object value);

    boolean remoteDeviceControl(String deviceId, JSONObject attrs);

    /**
     * 根据订单内容,下发指令
     */
    boolean remoteDeviceControlByOrder(OrderBase orderBase);

    /**
     * 获取设备的实时数据点状态
     */
    String getDeviceNowTimeStatus(String deviceId);

    /**
     * 下发设备状态查询指令
     * @param deviceId
     * @param username
     * @return
     */
    boolean sendDeviceStatusQueryCommand(String deviceId, String username);


    /**
     * 通过设备sno查询设备信息
     */
    Device getDeviceInfoBySno(String deviceSno);

    /**
     * 通过产品id查询设备序列号
     */
    List<String> getSnosByProductId(List<Integer> productId);

    /**
     * 统计一个收费模式的设备数
     */
    Integer countByServiceId(Integer serviceId);

    /**
     * 根据产品id查询投放点id
     */
    List<Integer> getDeviceLaunchAreaIdByProductId(Integer productId);

    /**
     * 添加设备
     */
    void addDevice(DeviceAddDto deviceAddDto);

    Device createQrcodeAndAuthDevice(Device device, Product product, SysUser currentUser, DeviceQrcodeService.QrcodeListener qrcodeListener);

    String getSno();

    /**
     * 判断设备序列号是否存在
     */
    boolean judgeMacIsExsit(String mac);


    /**
     * 详情
     */
    DeviceForDetailDto detail(String id);

    /**
     * 管理端查询设备详情
     */
    ManageDeviceDetailDto getDeviceDetail(String sno);

    /**
     * 更新
     */
    boolean update(DeviceForUpdateDto dto);

    /**
     * 分页查询列表
     */
    Page<DeviceShowDto> listPage(Pageable<DeviceQueryDto> pageable);

    /**
     * 管理端查询设备列表
     */
    Page<DeviceShowDto> getListForManage(SysUser sysUser, Pageable<DeviceQueryDto> pageable);

    /**
     * 管理端查询设备总数
     */
    int getDeviceCountForManage(SysUser sysUser);

    Page<DeviceShowDto> currentListPage(Pageable<DeviceQueryDto> pageable, Integer type);

    String resolveOwner(Integer ownerId);


    /**
     * 批量删除设备
     */
    String deleteDevice(List<String> snos);


    boolean generateShareSheet(List<Device> devices, Boolean isForceAssign);

    List<Device> listDeviceByOperatorId(List<Integer> operatorIds);


    DeviceWebSocketVo getInfoForControlDevice(DevicePageDto data);

    /**
     * 设备授权结果
     *
     * @return 返回0时成功，其他都是失败
     */
    int deviceAuthResult(Device device, SysUserExt sysUserExt);

    BatchDeviceWebSocketVo getInfoForControlBatchDevice(BatchDevicePageDto data);

    /**
     * 设备组中的设备
     */
    List<DeviceShowDto> getDeviceByGroupId(Integer groupId);

    /*
     * 根据openid获取使用中的订单含有的sno
     * @param openid
     * @return
     */
    String getSnoByOpenid(String openid);

    void checkDeviceIsRenting(String sno,boolean canRent);

    Boolean checkDeviceIfUsedByOpenid(Device device, String openId);

    DeviceWebSocketVo getInfoForControlDevice2(DevicePageDto data);

    /**
     * 设备分配运营商
     */
    List<String> deviceAllotOperator(OperatorAllotDeviceDto operatorAllotDeviceDto);

    /**
     * 判断设备是否分配
     */
    boolean judgeSnoIsAllot(Device device);

    /**
     * 麻将机设备详情
     */
    MJDeviceDetailDto deviceDetailForMahjong(String sno);

    List<String> deviceDeleteLaunchArea(DeviceWithLaunchArea deviceWithLaunchArea);

    /***
     * 投放点解除设备
     * @param deviceWithLaunchArea
     * @return
     */
    List<String> deviceWithLaunchArea(DeviceWithLaunchArea deviceWithLaunchArea);

    List<String> getFireFailSnos(ListDeviceForFireDto dto);

    void sendCallOutToManage(Device device);

    Device locationDeviceAddress(String productKey, String mac);

    Device getDeviceByQrcode(String qrcode);

    DeviceForDetailDto detailForApp(String id);

    Device getDeviceByMac(String mac);

    Device selectById(String sno);

    List<DeviceProductShowDto> show(String sno);

    void updateLockFlag(String sno, Integer abnormalTimes, Boolean lock);

    void assingModeOrArea(DeviceAssignDto deviceAssignDto);

    List<DeviceDistanceDto> findByPosition(DevicePositionQueryDto queryDto);

    JSONObject getCurrentStatusBySno(String sno);

    ProductServiceDetailForDeviceDto resolveServiceMode(Integer serviceId);

    /**
     * 获取异常同步信息的设备
     * 
     * @return
     */
	List<DeviceBatteryReportVo> getUncontrolledBatteryReport(int timeCacheMillis, Map<String, String> params);

	List<OrderBatteryBase> getBatteryInUserOrder();

	List<CabinetDoorVo> getRedisCabinetBoorsAndSno(int timeCacheMillis);

	List<Device> getDeviceList(Integer productId);

	List<DeviceBatteryReportVo> getControlledBatteryReport(int timeCacheMillis, Map<String, String> params);

	List<Device> getAllOnLineCabinetDevice();
    /**
     * 总站点
     * @return
     */
    Integer getGeneralSite();

    /**
     * 总电池
     * @return
     */
    Integer getTotalBattery();

    /**
     *在线站点数
     * @return
     */
    Integer getNumberOfOnlineStations();

    /**
     * 根据did 和productKey 获取电池定位 基于Gps
     * @param device
     * @return
     */
    DeviceAddressModel getLocationByGps(Device device);

    /**
     * 根据 did 和productKey 获取电池定位 基于Lbs
     * @param device
     * @return
     */
    DeviceAddressModel getLocationByLbs(Device device);

    /**
     * 根据 电池 did 和productKey和productSecret 获取电池轨迹定位
     * @param device
     * @return
     */
    List<DeviceHistoricalTrackDto> getTrajectoryLocation(Device device,Long showTime);


    //=====================dms service==================
    Device getCabinetDeviceByMac(String cabinetMac);

    Device getCabinetDeviceByCabinetSno(String cabinetSno);

    /**
     *  小程序打开仓门
     * @param deviceDto
     * @return
     */
    DeviceDto openCabinet (DeviceDto deviceDto);

    /**
     * 查看仓门是否禁用
     * @param deviceDto
     * @return
     */
    DeviceDto doorInspection(DeviceDto deviceDto);

    /**
     *  运维人员放入电池到柜子里面和从柜子里面取出电池
     * @param batteryInOutCabinetResultDto
     * @return
     */
    boolean reportBatteryInOutCabinetResult(BatteryInOutCabinetResultDto batteryInOutCabinetResultDto);

    /**
     * 2.0 柜子
     * 运维人员放入电池到柜子里面和从柜子里面取出电池
     * @param offLineOrderResultDto
     * @return
     */
     void syncCabinet2ReportCtrlBatteryResult(OffLineOrderResultDto offLineOrderResultDto);

    /**
     * 小程序验证放电是否成功
     * @param deviceDto
     * @return
     */
    VerificationDto verificationDischarge(DeviceDto deviceDto);

    /**
     * 根据sno 获得柜子仓门数目
     * @param deviceDto
     * @return
     */
    List<DoorDto> getDoor(DeviceDto deviceDto);

    /**
     *根据区域获取电柜列表
     */
    List<Device> getCabinetDeviceByArea(CabinetDeviceQueryDto cabinetDeviceQueryDto);
    /**
     * 柜子下发密码
     * @param device
     * @param password
     * @return
     */
    boolean sendPassword(Device device, String password);


    /**
     * 获取所有的android 设备
     * @return
     */
    List<Device> getAllOnLineAndroidCabinetDevice();

    boolean updateAndroidCabinetOnOffLineStatusByMac(String mac,boolean isOnline);

    List<Device> getAllAndroidCabinetDevice();


    List<Device> getAndroidCabinetDeviceByCity(String city);

     Integer getAndroidCabinetCount(); //2.0柜子总数
     Integer getAndroidCabinetUpdateSuccessCount(Integer versionCode);  //完成升级数量

    /**
     * 柜子下发同步时间utc
     * @param device
     * @return
     */
    boolean sendCabinetSyncUtc(Device device);

    Device getlastDeletedCabinetDeviceByMac(String mac);

    /**
     * 检查柜子是否进行仓门编码
     * @param cabinetMac
     */
    void checkCabinet2DoorCodingStatus(String cabinetMac);


    /**
     * 根据柜子Mac，获取设备一些位置等信息
     *
     * @param cabinetMac
     * @return
     */
    DeviceExtCabinetDto getCabinetDeviceInfo(String cabinetMac);

    /**
     * 根据柜子sno查询柜子地址
     * @param sno
     * @return
     */
    String getCabinetCityBySno(String sno);


    /**
     * 根据电池条码获取电池的电量
     * @param barcode
     * @return
     */
    String getBatterySocByBarCode(String barcode);

    /**
     * 各城市电柜位置分布
     * @param indexDataQueryDto
     * @return
     */
    List<GeographyPositionDto> getCabinetGeographyData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 站点最近的一个站点
     * @param dto
     * @return
     */
    LatelyDeviceDto latelyCabinet(String sno);

}
