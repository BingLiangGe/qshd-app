package com.gizwits.lease.order.service;

import com.gizwits.lease.order.dto.OrderLogDto;
import com.gizwits.lease.order.entity.OrderBaseCommandLog;
import com.baomidou.mybatisplus.service.IService;

import java.util.Date;

/**
 * <p>
 * 订单表command，用户操作日志 服务类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-05
 */
public interface IOrderBaseCommandLogService extends IService<OrderBaseCommandLog> {
    /**
     * 根据类型自动匹配
     * @param type          上报 or 下发 类型 借/还 操作   1 借出电池  2 还电池  3 PIN码 借出电池  4 PIN码 归还电池   5 PIN码校验   6 柜子离线缓存上报借订单  7 柜子离线缓存上报还订单
     * @param isOffLine     离线数据
     * @param errCode       错误码
     * @param supplement    补充内容
     * @param dataInfo      原始数据
     * @param cursn         插入电池条码
     * @param from          来源
     */
    void savaCommandLog(String orderNo, String orderTypeName, String cabinetMac, Integer cabinetDoor,
                        String barCode, Integer type, boolean isOffLine, String errCode, String supplement, String dataInfo,String cursn,Integer from);

    /**
     * 自定义存储的日志内容
     *
     * @param orderNo       订单号
     * @param orderTypeName 指令类型  扫码换电，扫码借电，PIN码换电
     * @param cabinetMac    柜子Mac
     * @param cabinetDoor   仓门
     * @param barCode       错误码
     * @param type          上报 or 下发 类型 借/还 操作   1 借出电池  2 还电池  3 PIN码 借出电池  4 PIN码 归还电池   5 PIN码校验   6 柜子离线缓存上报借订单  7 柜子离线缓存上报还订单
     * @param errCode       错误码
     * @param message       自定义错误内容
     * @param dataInfo      原始数据
     * @param from          来源
     */
    void savaCommandLog(String orderNo, String orderTypeName, String cabinetMac, Integer cabinetDoor,
                        String barCode, Integer type, String errCode, String message, String dataInfo,String cursn, Integer from);

    /**
     * logMessage 记录，返回匹配后的日志消息
     *
     * @param isBorrow   借/还  电池
     * @param cabinetMac 柜子Mac
     * @param index      仓门
     * @param resultType 错误码
     * @param dateTime
     * @param supplement 补充内容
     * @param isOffLine
     * @return
     */
    String recordReasonMessage(boolean isBorrow, String cabinetMac, Integer index, Integer resultType, String dateTime, String supplement, boolean isOffLine);


    public boolean saveOrderLog(OrderLogDto orderLogDto);

}
