package com.gizwits.lease.cabinet.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.cabinet.dto.CabinetGoOnlineSyncDto;
import com.gizwits.lease.cabinet.dto.CabinetPasswordSyncDto;
import com.gizwits.lease.cabinet.entity.CabinetPassword;
import com.gizwits.lease.device.entity.Device;

import java.util.HashSet;

/**
 * <p>
 * 生产柜子登陆密码的表 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-05-17
 */
public interface CabinetPasswordService extends IService<CabinetPassword> {

     /**
      * 柜子获取柜子的登陆密码列表，一次性获取50个密码
      * @param cabinetPasswordSyncDto
      * @return
      */
     HashSet<String> getCabinetPasswordList(CabinetPasswordSyncDto cabinetPasswordSyncDto);

     /**
      * 首次上线2.0柜子录入系统并返回初始密码
      */
     String firstCabinetGoOnline(CabinetGoOnlineSyncDto cabinetGoOnlineSyncDto);
     /**
      * 获取柜子的未领用的密码数据
      * @param cabinetMac
      * @return
      */
     int getRemainderPasswordCount(String cabinetMac);

     /**
      * 小程序扫码柜子获取柜子的登陆密码
      * @param sno
      * @return
      */
      String getCabinetLoginPassword(String sno);

     /**
      * BD小程序扫码柜子获取柜子的登陆密码
      * @param sno
      * @return
      */
     JSONObject getCabinetLoginPassword2(String sno);

     /**
      * BD小程序完成巡检
      * @param jsonObject
      */
     void getCabinetLoginPasswordFinish(JSONObject jsonObject);

     String sendCabinetLoginPassword(Device device, int type);

}
