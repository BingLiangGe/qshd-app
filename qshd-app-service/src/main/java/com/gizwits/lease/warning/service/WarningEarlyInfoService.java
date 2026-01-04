package com.gizwits.lease.warning.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.common.aliyun.AliyunPhoneCallNoticeResponse;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.warning.dto.WarningEarlyBatteryMsgdto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoLevelDto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoListDto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoQueryDto;
import com.gizwits.lease.warning.entity.WarningEarlyConfig;
import com.gizwits.lease.warning.entity.WarningEarlyInfo;

import java.util.List;

/**
 * <p>
 * 预警信息记录 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
public interface WarningEarlyInfoService extends IService<WarningEarlyInfo> {
    /**
     * 预警记录列表
     *
     * @param pageable
     * @return
     */
    Page<WarningEarlyInfoListDto> list(Pageable<WarningEarlyInfoQueryDto> pageable);

    Page<WarningEarlyInfoListDto> listExport(Pageable<WarningEarlyInfoQueryDto> pageable);
    /**
     * 计算不同类型预警总数
     *
     * @param pageable
     * @return
     */
    List<WarningEarlyInfoLevelDto> getLevelNum(Pageable<WarningEarlyInfoQueryDto> pageable);

    /**
     * 更新配置项下预警数量统计
     *
     * @param id
     */
    void updateByWarningCount(Integer id);
    /**
     * 预警通知
     *
     * @param batteryMsgdto
     * @return
     */
    void findWarningBatteryToDmsUser(WarningEarlyBatteryMsgdto batteryMsgdto);

    /**
     * 机智云上报预警通知
     *
     * @param jsonData 机智云上报原始数据
     */
    void findWarningBatteryGziwitsToDmsUser(JSONObject jsonData);
    /**
     * 查找有无预警信息
     *
     * @param sn
     * @param parameter  参数标识
     * @param msgStatus
     * @return
     */
    WarningEarlyInfo findWarningToDevice(String sn, String parameter, List<Integer> msgStatus);


    WarningEarlyInfo getCabinetResponsible(WarningEarlyBatteryMsgdto batteryMsgdto, OrderBase usingOrder, WarningEarlyInfo warningEarlyInfo);

    String sendToMobile(String inFormUserMobile, WarningEarlyInfo earlyInfo);

    String sendToDingTalk(WarningEarlyInfo earlyInfo, WarningEarlyConfig earlyConfig, String parameter);



    /**
     * 拨打语音电话To阿里云
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/5/7 20:39
     * @Param [earlyInfo, calledNumber 被叫号码, warning 预警名称，如：电池温度过高]
     * @return com.gizwits.lease.common.aliyun.AliyunPhoneCallNoticeResponse
     **/
    AliyunPhoneCallNoticeResponse callPhoneToAliyun(WarningEarlyInfo earlyInfo,
                                                    String calledNumber, String warning);

}
