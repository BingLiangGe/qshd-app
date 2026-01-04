package com.gizwits.lease.order.service.impl;

import com.gizwits.lease.boliwei.qshd.BoliweiCtrlBrAParam;
import com.gizwits.lease.device.dto.DeviceCommandLogDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.CommandLogType;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.dto.OrderLogDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBaseCommandLog;
import com.gizwits.lease.order.dao.OrderBaseCommandLogDao;
import com.gizwits.lease.order.service.IOrderBaseCommandLogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.CabinetControlLogUtil;
import com.gizwits.lease.utils.CabinetVersionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;


/**
 * <p>
 * 订单表command，用户操作日志 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-05
 */
@Slf4j
@Service
public class OrderBaseCommandLogServiceImpl extends ServiceImpl<OrderBaseCommandLogDao, OrderBaseCommandLog> implements IOrderBaseCommandLogService {

    @Autowired
    private CabinetControlLogUtil cabinetControlLogUtil;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private OrderBaseService orderBaseService;



    /**
     * 根据类型自动匹配
     *
     * @param orderNo       订单号
     * @param orderTypeName 指令类型  扫码换电，扫码借电，PIN码换电
     * @param cabinetMac    柜子Mac
     * @param cabinetDoor   仓门
     * @param barCode       错误码
     * @param type          上报 or 下发 类型 借/还 操作   1 借出电池  2 还电池  3 PIN码 借出电池  4 PIN码 归还电池   5 PIN码校验   6 柜子离线缓存上报借订单  7 柜子离线缓存上报还订单
     * @param errCode       错误码
     * @param supplement    补充内容
     * @param dataInfo      原始数据
     * @param isOffLine     离线数据
     */
    @Override
    public void savaCommandLog(String orderNo, String orderTypeName, String cabinetMac, Integer cabinetDoor, String barCode, Integer type, boolean isOffLine, String errCode, String supplement, String dataInfo,String cursn, Integer from) {
        try {
            Date time = new Date();
            String dateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(time);
            boolean isBorrow = false;
            if (type.equals(1) || type.equals(3)) {//对应 1 借出电池  2 还电池  3 PIN码 借出电池  4 PIN码 归还电池   5 PIN码校验
                isBorrow = true;
            }
            String message = recordReasonMessage(
                    isBorrow,
                    cabinetMac,
                    cabinetDoor,
                    Objects.isNull(errCode) ? null : Integer.valueOf(errCode.trim()),
                    dateTime,
                    supplement,
                    isOffLine);
            savaCommandLog(orderNo, orderTypeName, cabinetMac, cabinetDoor, barCode, type, errCode, message, dataInfo,cursn, from);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            log.error("日志自动匹配异常：{}", ex.getMessage());
        }

    }

    /**
     * 自定义存储的日志内容
     * @param orderNo       订单号
     * @param orderTypeName 指令类型  扫码换电，扫码借电，PIN码换电
     * @param cabinetMac    柜子Mac
     * @param cabinetDoor   仓门
     * @param barCode       错误码
     * @param type          上报 or 下发 类型 借/还 操作   1 借出电池  2 还电池  3 PIN码 借出电池  4 PIN码 归还电池   5 PIN码校验   6 柜子离线缓存上报借订单  7 柜子离线缓存上报还订单
     * @param errCode       错误码
     * @param message       自定义错误内容
     */
    @Override
    public void savaCommandLog(String orderNo, String orderTypeName, String cabinetMac, Integer cabinetDoor, String barCode, Integer type, String errCode, String message, String dataInfo,String cursn,Integer from) {
        try {
            OrderBaseCommandLog commandLog = new OrderBaseCommandLog();
            commandLog.setCtime(new Date());
            if (orderNo.length() > 19) {
                orderNo = BoliweiUtil.parseCtrlNumber(orderNo);
            }
            commandLog.setOrderNo(orderNo);
            commandLog.setOrderType(orderTypeName);
            commandLog.setCabinetMac(cabinetMac);
            commandLog.setCabinetDoor(cabinetDoor);
            commandLog.setBarCode(barCode);
            commandLog.setType(type);
            commandLog.setErrCode(errCode);
            commandLog.setMessage(message);
            commandLog.setDataInfo(dataInfo);
            commandLog.setCursn(cursn);
            insert(commandLog);

            // 推送柜子指令消息
            OrderLogDto dto = new OrderLogDto();
            BeanUtils.copyProperties(commandLog, dto);
            dto.setLogType(commandLog.getOrderType());
            pushCabinetControl(dto);

        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            log.error("日志自定义异常：{}", ex.getMessage());
        }

    }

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
    public String recordReasonMessage(boolean isBorrow, String cabinetMac, Integer index, Integer resultType, String dateTime, String supplement, boolean isOffLine) {
        String message = "";
        String offLine = "";
        if (isOffLine) {
            offLine = "离线结果";
        }
        try {
            if (isBorrow) {
                if (!Objects.isNull(resultType)) {
                    if (!OrderAbnormalReason.UNKNOW_STATUS.getCode().equals(resultType)) {
                        message = supplement + "，" + dateTime + offLine + "借电 : [" + cabinetMac + "] : " + index + " 号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(resultType);
                    } else if (OrderAbnormalReason.UNKNOW_STATUS.getCode().equals(resultType)) {
                        message = supplement + "，" + dateTime + offLine + "未知的状态";
                    }
                } else {
                    message = supplement + "，" + dateTime + offLine;
                }
            } else {
                if (!Objects.isNull(resultType)) {
                    if (!OrderAbnormalReason.UNKNOW_STATUS.getCode().equals(resultType)) {
                        message = supplement + "，" + dateTime + offLine + "还电 : [" + cabinetMac + "] : " + index + "号仓 " + OrderAbnormalReason.orderAbnormalReasonDescription(resultType);
                    } else if (OrderAbnormalReason.UNKNOW_STATUS.getCode().equals(resultType)) {
                        message = supplement + "，" + dateTime + offLine + "未知的状态";
                    }
                } else {
                    message = supplement + "，" + dateTime + offLine;
                }
            }
            if (message.length() >= 200) {
                message = message.substring(message.length() - 200, message.length());
            }
        } catch (Exception ex) {
            log.error("日志错误码异常：{}", ex.getMessage());
        }

        return message;

    }

    @Override
    public boolean saveOrderLog(OrderLogDto orderLogDto) {

        String cabinetMac = orderLogDto.getCabinetMac ();
        String orderNo = orderLogDto.getOrderNo ();
        String barCode=orderLogDto.getBarCode ();
        Integer doorNo = orderLogDto.getDoorNo ();
        String logType = orderLogDto.getLogType ();
        String errorCode=orderLogDto.getResultType ().toString ();

        if (orderNo.length() > 19) {
            orderNo = BoliweiUtil.parseCtrlNumber(orderNo);
        }

        OrderBaseCommandLog orderLog =new OrderBaseCommandLog ();
        orderLog.setCabinetMac (cabinetMac);
        orderLog.setOrderNo (orderNo);
        orderLog.setBarCode (barCode);
        orderLog.setCabinetDoor (doorNo);
        orderLog.setOrderType (logType);
        orderLog.setErrCode (errorCode);
        orderLog.setCtime (new Date ());

        // 推送柜子指令消息
        pushCabinetControl(orderLogDto);

        return insert (orderLog);
    }

    @Async
    public void pushCabinetControl(OrderLogDto commandLog){
        DeviceCommandLogDto dto = new DeviceCommandLogDto();
        BeanUtils.copyProperties(commandLog, dto);
        dto.setOrderType(commandLog.getLogType());
        dto.setCtime(new Date());
        if(Objects.isNull(dto.getFrom())){
            Device device = deviceService.getDeviceByMac(dto.getCabinetMac());
            if(Objects.nonNull(device)){
                boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
                if(isNewCabinet){
                    dto.setCabinetType(2);
                } else {
                    dto.setCabinetType(1);
                }
            }

            if(Objects.isNull(dto.getUserId()) && Objects.nonNull(dto.getOrderNo())){
                OrderBase orderBase = orderBaseService.getOrderBaseByOrderNo(dto.getOrderNo());
                if(Objects.nonNull(orderBase)){
                    dto.setUserId(orderBase.getUserId());
                }
            }
        }
        cabinetControlLogUtil.cabinetControlLog(dto);

    }


}
