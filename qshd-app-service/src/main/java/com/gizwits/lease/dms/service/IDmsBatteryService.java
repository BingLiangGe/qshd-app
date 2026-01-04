package com.gizwits.lease.dms.service;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.dto.BatteryListDto;
import com.gizwits.lease.dms.dto.BatteryPositionDto;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.dms.dto.IndexDataQueryDto;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * dms电池设备表 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
public interface IDmsBatteryService extends IService<DmsBattery> {

    DmsBattery getBatteryBySno(String sno);
    /**
     * @Author fuzball
     * @Description 通过电池条码查询dms电池信息
     * @Date 2019/12/5 16:07
     * @Param barCode
     * @return
     **/
    DmsBattery getBatteryByBarcode(String barCode);

    /**
     * @Author fuzball
     * @Description 通过机智云主动上报查询电池缓存信息
     * @Date 2019/12/5 16:11
     * @Param batteryMac
     * @return
     **/
    JSONObject getBatteryInfoByGiz(String batteryMac);
    /**
     * 用户领取电池
     * @param deviceDto
     * @return
     */
    boolean getBat(DeviceDto deviceDto);

    /**
     * 扫码枪操作电池出入库
     * @param batteryDto
     */
    List<ScanBatteryResultDto> batteryInOrOutWareHouse(ScanBatteryDto batteryDto);

    /**
     * 分页列表
     */
    Page<BatteryListDto> page(Pageable<BatteryForQueryDto> pageable);


    /**
     * 我的领用电池列表
     * @param pageable
     * @return
     */
    Page<DmsBattery> myBattery(Pageable<BatteryForQueryDto> pageable);

    boolean updateBatteryStatus(CabinetReportBatDto cabinetReportBatDto);

    /**
     * 更新dms电池的在线离线状态
     * @param mac       设备Mac地址
     * @param did       机智云did
     * @param isOnline  在线状态
     * @return
     */
    boolean updateDmsBatteryOnOffLineStatus(String mac, String did, boolean isOnline);

    boolean updateDmsBatteryOnOffLineStatus(String mac, String did, boolean isOnline, JSONObject ky);

    /**
     * 查询电池是否有订单，疑似记录
     * @param kv
     * @param mac
     */

    void findBatteryStatus(JSONObject kv,String mac,String datatime);

    List<BatteryListDto> findCodeByNull();

    boolean updatebarCode(BatteryListDto batteryListDto);


    /**
     * 换电柜上报电池sn 为null 的柜子列表信息
     * @param pageable
     * @return
     */
    Page<UnableToReadSnCabinetListDto> unableToReadBatSnPage(Pageable<UnableToReadSnQueryDto> pageable);


    String generatetBatteryDeviceSno();

    /**
     * 电池批量返厂导入
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException;

    /**
     * 设置电池注销
     * @param batteryForQueryDto
     * @return
     */
    boolean setOff(BatteryForQueryDto batteryForQueryDto);

    /**
     * 获取不在订单中的电池
     * @return
     */
    List<DmsBattery> getNotInOrderBattery();

    void lostBttery() throws ParseException;


    /**
     * 电池首次入库
     * @param batteryDto
     * @return
     */
    List<ScanBatteryResultDto> first(ScanBatteryDto batteryDto);


    /**
     * 总仓返修
     * @param batteryDto
     * @return
     */
    List<ScanBatteryResultDto> totalRework(ScanBatteryDto batteryDto);

    /**
     * 添加电池
     * @param batteryDto
     * @return
     */
    List<ScanBatteryResultDto> addBattery(ScanBatteryDto batteryDto);


    /**
     * 确认入库
     * @param batteryDto
     * @return
     */
    List<ScanBatteryResultDto> confirm(ScanBatteryDto batteryDto);

    /**
     * 分仓返修
     * @param batteryDto
     * @return
     */
    List<ScanBatteryResultDto> subRepair(ScanBatteryDto batteryDto);

    /**
     * 批量导入注销电池
     * @param list
     * @return
     */
    List<ScanBatteryResultDto> batchOff(List<BatteryOffDto> list);


    void  updateBatteryByCabinet2LogInPasswordOpt(BatteryInOutCabinet2UsePasswordOptDto inOutCabinet2UsePasswordOptDto);


    void setDeviceExtCabinetDoorService(DeviceExtCabinetDoorService deviceExtCabinetDoorService);

    /**
     * 根据时间、归属商、地区查询 （入库、BD暂存、换电柜中、订单中、返厂、丢失未注销 ）状态 电池数
     * @param indexDataQueryDto
     * @return
     */
    Integer getCountByCityAndDepotId(IndexDataQueryDto indexDataQueryDto);

    /**
     * 取地区（给下拉框地区）
     * @return
     */
    List<String> getCity();

    /**
     * 活跃电池数
     * @return
     */
    Integer getActiveBattery(IndexDataQueryDto indexDataQueryDto);

    /**
     * 丢失电池数
     * @param indexDataQueryDto
     * @return
     */
    Integer getLoss(IndexDataQueryDto indexDataQueryDto);

    /**
     * 故障电池数
     * @param indexDataQueryDto
     * @return
     */
    Integer getFault(IndexDataQueryDto indexDataQueryDto);

    /**
     * 回收电池数
     * @param indexDataQueryDto
     * @return
     */
    Integer getReclaim(IndexDataQueryDto indexDataQueryDto);

    /**
     * 注销电池数
     * @param indexDataQueryDto
     * @return
     */
    Integer getCancellation(IndexDataQueryDto indexDataQueryDto);


    /**
     * 电池地理分布列表
     * @return
     */
    List<BatteryPositionDto> getBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto);

    List<BatteryPositionDto> getProvinceBatteryGeographyListData(IndexDataQueryDto indexDataQueryDto);

    /**
     * 根据时间查询总电池数
     * @param
     * @return
     */
    Integer getCountBatteryByTime(Date time);

    /**
     * 新增电池数
     * @param time
     * @return
     */
    Integer getAddBattery(String time);

    /**
     * 丢失电池数
     * @param time
     * @return
     */
    Integer getLoseBattery(String time);


    /**
     * 电池详情
     * @param barcode
     * @return
     */
    BatteryDetailDto detail(String barcode);

    /**
     * 获取所有4814电池
     * @return
     */
    List<DmsBattery> battery14();

    /**
     * 我的电池列表，包括补充、返修
     * @param pageable
     * @return
     */
    MyBatteryDto myAllBattery(Pageable<MyBatteryQueryDto> pageable);
}
