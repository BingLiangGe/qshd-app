package com.gizwits.lease.device.web;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.dto.DeviceStatusLogDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.IDeviceStatusLogService;
import com.gizwits.lease.device.vo.DeviceStatusLogVo;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.util.EventUtil;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

/**
 * 设备状态日志管理列表
 * 
 * @author chendegui
 *
 */
@Api(value = "/app/status/log", description = "设备状态日志管理列表")
//@RequestMapping(value = BaseController.API_VERSION_V1)
@RestController
public class DeviceStatusLogController extends BaseController {
	@Autowired
	IDeviceStatusLogService deviceStatusLogService;
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private OrderBaseService orderBaseService;
	
	@Autowired
	private EventUtil event;

	// 添加设备状态日志
	@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
	@RequestMapping(value = "/app/status/log/add", method = { RequestMethod.POST })
	@ApiOperation(value = "添加设备状态日志", httpMethod = "POST", notes = "添加设备状态日志") //, response = DataVo.class
	public ResponseObject<DeviceStatusLogDto> add(@ApiParam(required = true, name = "product_id", value = "所属产品") @RequestParam(value = "product_id", required = true) Integer productId,
			@ApiParam(required = true, name = "sno", value = "设备序列号") @RequestParam(value = "sno", required = true) String sno,
			@ApiParam(required = true, name = "mac", value = "MAC地址") @RequestParam(value = "mac", required = true) String mac,
			@ApiParam(required = true, name = "bar_code", value = "设备条码") @RequestParam(value = "bar_code", required = true) String barCode,
			@ApiParam(required = true, name = "status", value = "设备状态") @RequestParam(value = "status", required = true) Integer status,
			@ApiParam(required = true, name = "remark", value = "备注") @RequestParam(value = "remark", required = true) String remark) {
		DeviceStatusLogDto dto = new DeviceStatusLogDto();
		dto.setLogId(0);
		dto.setProductId(productId);
		dto.setSno(sno);
		dto.setMac(mac);
		dto.setBarCode(barCode);
		dto.setStatusNew(status);
		SimpleDateFormat aDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		dto.setCreateTime(aDate.format(new Date()));
		dto.setRemark(remark);
		deviceStatusLogService.insertDto(dto);
		return success(dto);
	}

	// 修改设备状态日志
	@RequestMapping(value = "/app/status/log/edit", method = { RequestMethod.PUT })
	@ApiOperation(value = "修改设备状态日志", httpMethod = "PUT", notes = "修改设备状态日志") // , response = DataVo.class
	public ResponseObject<DeviceStatusLogDto> edit(@ApiParam(required = true, name = "log_id", value = "主键ID") @RequestParam(value = "log_id", required = true) Integer logId,
			@ApiParam(required = false, name = "product_id", value = "所属产品") @RequestParam(value = "product_id", required = false) Integer productId,
			@ApiParam(required = false, name = "sno", value = "设备序列号") @RequestParam(value = "sno", required = false) String sno,
			@ApiParam(required = false, name = "mac", value = "MAC地址") @RequestParam(value = "mac", required = false) String mac,
			@ApiParam(required = false, name = "bar_code", value = "设备条码") @RequestParam(value = "bar_code", required = false) String barCode,
			@ApiParam(required = false, name = "status", value = "设备状态") @RequestParam(value = "status", required = false) Integer status,
			@ApiParam(required = false, name = "create_time", value = "创建时间") @RequestParam(value = "create_time", required = false) String createTime,
			@ApiParam(required = false, name = "remark", value = "备注") @RequestParam(value = "remark", required = false) String remark) {
		DeviceStatusLogDto dto = deviceStatusLogService.read(logId);
		if (null == dto) {
			throw new SystemException("501", "没有查询到设备状态日志:" + logId);
		}
		dto.setLogId(logId);
		dto.setProductId(productId);
		dto.setSno(sno);
		dto.setMac(mac);
		dto.setBarCode(barCode);
		dto.setStatusNew(status);
		dto.setCreateTime(createTime);
		dto.setRemark(remark);
		deviceStatusLogService.update(dto);
		// 返回一个最新的对象
		dto = deviceStatusLogService.read(dto.getLogId());
		return success(dto);
	}

	// 删除设备状态日志
	@RequestMapping(value = "/app/status/log/delete", method = { RequestMethod.POST })
	@ApiOperation(value = "删除设备状态日志", httpMethod = "POST", notes = "删除设备状态日志") //, response = DataVo.class
	public ResponseObject<Integer> delete(@ApiParam(required = true, name = "ids", value = "唯一标识,多个用逗号分隔") @RequestParam(value = "ids", required = true) String ids) {
		int delete = deviceStatusLogService.delete(ids);
		return success(delete);
	}

	// 读取一行
	@RequestMapping(value = "/app/status/log/read", method = { RequestMethod.GET })
	@ApiOperation(value = "读取一行", httpMethod = "GET", notes = "读取一行") //, response = DataVo.class
	public ResponseObject<DeviceStatusLogVo> read(@ApiParam(required = true, name = "log_id", value = "主键ID") @RequestParam(value = "log_id", required = true) Integer logId) {
		DeviceStatusLogDto dto = deviceStatusLogService.read(logId);
		return success(deviceStatusLogService.toVo(dto));
	}

	// 读取多行(为了下拉选择树)
	@RequestMapping(value = "/app/status/log/readList", method = { RequestMethod.GET })
	@ApiOperation(value = "为了下拉选择菜单", httpMethod = "GET", notes = "默认读取顶层用户名") //, response = DataVo.class
	public ResponseObject<List<DeviceStatusLogVo>> readDeviceStatusLogListByParams(@ApiParam(required = false, name = "log_id", value = "主键ID") @RequestParam(value = "log_id", required = false) Integer logId,
			@ApiParam(required = false, name = "product_id", value = "所属产品") @RequestParam(value = "product_id", required = false) Integer productId,
			@ApiParam(required = false, name = "sno", value = "设备序列号") @RequestParam(value = "sno", required = false) String sno,
			@ApiParam(required = false, name = "mac", value = "MAC地址") @RequestParam(value = "mac", required = false) String mac,
			@ApiParam(required = false, name = "bar_code", value = "设备条码") @RequestParam(value = "bar_code", required = false) String barCode,
			@ApiParam(required = false, name = "status", value = "设备状态") @RequestParam(value = "status", required = false) Integer status,
			@ApiParam(required = false, name = "create_time", value = "创建时间") @RequestParam(value = "create_time", required = false) String createTime,
			@ApiParam(required = false, name = "remark", value = "备注") @RequestParam(value = "remark", required = false) String remark) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("logId", logId);
		params.put("productId", productId);
		params.put("sno", sno);
		params.put("mac", mac);
		params.put("barCode", barCode);
		params.put("status", status);
		params.put("createTime", createTime);
		params.put("remark", remark);
		List<DeviceStatusLogDto> dtos = deviceStatusLogService.readDeviceStatusLogDtoListByParams(params);
		return success(deviceStatusLogService.toVo(dtos));
	}

	// 设备状态日志的分页列表
	@RequestMapping(value = "/app/status/log/page", method = { RequestMethod.POST })
	@ApiOperation(value = "设备状态日志的分页列表", httpMethod = "POST", notes = "设备状态日志的分页列表") //, response = DataVo.class
	public Page<DeviceStatusLogVo> page(@ApiParam(required = false, name = "log_id", value = "主键ID") @RequestParam(value = "log_id", required = false) Integer logId,
			@ApiParam(required = false, name = "product_id", value = "所属产品") @RequestParam(value = "product_id", required = false) Integer productId,
			@ApiParam(required = false, name = "sno", value = "设备序列号") @RequestParam(value = "sno", required = false) String sno,
			@ApiParam(required = false, name = "mac", value = "MAC地址") @RequestParam(value = "mac", required = false) String mac,
			@ApiParam(required = false, name = "bar_code", value = "设备条码") @RequestParam(value = "bar_code", required = false) String barCode,
			@ApiParam(required = false, name = "status", value = "设备状态") @RequestParam(value = "status", required = false) Integer status,
			@ApiParam(required = false, name = "create_time", value = "创建时间") @RequestParam(value = "create_time", required = false) String createTime,
			@ApiParam(required = false, name = "remark", value = "备注") @RequestParam(value = "remark", required = false) String remark,
			@ApiParam(required = false, name = "pageNum", value = "页码", defaultValue = "1") @RequestParam(value = "pageNum", required = false) Integer pageNum,
			@ApiParam(required = false, name = "pageSize", value = "每页多少行记录", defaultValue = "30") @RequestParam(value = "pageSize", required = false) Integer pageSize) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("logId", logId);
		params.put("productId", productId);
		params.put("sno", sno);
		params.put("mac", mac);
		params.put("barCode", barCode);
		params.put("status", status);
		params.put("createTime", createTime);
		params.put("remark", remark);
		params.put("pageNum", pageNum);
		params.put("pageSize", pageSize);
		return deviceStatusLogService.getPageByParams(params);
	}
	
	@RequestMapping(value = "/app/status/log/test1", method = { RequestMethod.POST })
	@ApiOperation(value = "测试发送通知", httpMethod = "POST", notes = "测试发送通知") //, response = DataVo.class
	public ResponseObject test1() {
		List<Device> list = deviceService.getDeviceList(36);
		for(Device device : list){
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "1测试备注");
			device.setStatus(0);
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "2测试备注");
			device.setStatus(1);
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "3测试备注");
			device.setStatus(2);
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "4测试备注");
			device.setStatus(3);
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "5测试备注");
			device.setStatus(4);
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "6测试备注");
			device.setStatus(5);
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "7测试备注");
			device.setStatus(6);
			event.publish(device, EventDeviceStatusTypeEnum.MACHINE_REPORT, "8测试备注");
			break;
	//		event.publish("00000225884996804392", EventDeviceStatusTypeEnum.USER_OPERATION, DeviceStatusEnum.FINISH, "1备注哈！");
	//		event.publish("00000225884996804392", EventDeviceStatusTypeEnum.USER_OPERATION, DeviceStatusEnum.FREE, "2备注哈！");
	//		event.publish("00000225884996804392", EventDeviceStatusTypeEnum.MACHINE_REPORT, DeviceStatusEnum.ORDER_ACTIVATION, "3备注哈！");
	//		event.publish("00000225884996804392", EventDeviceStatusTypeEnum.MACHINE_REPORT, DeviceStatusEnum.ORDER_ACTIVATION, "4备注哈！");
	//		event.publish("00000225884996804392", EventDeviceStatusTypeEnum.MACHINE_REPORT, DeviceStatusEnum.FAULT, "5备注哈！");
	//		event.publish("00000225884996804392", EventDeviceStatusTypeEnum.MACHINE_REPORT, DeviceStatusEnum.FAULT, "5备注哈！");
		}
		
		OrderBase order = orderBaseService.getOrderBaseByOrderNo("1015362923388591868");
		event.publish(order, EventDeviceStatusTypeEnum.MACHINE_REPORT, "1测试备注");
		event.publish(order, OrderStatus.ABNORMAL.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "2测试备注");
		event.publish(order, OrderStatus.EXPIRE.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "3测试备注");
		event.publish(order, OrderStatus.INIT.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "4测试备注");
		event.publish(order, OrderStatus.PAYING.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "5测试备注");
		event.publish(order, OrderStatus.PAYED.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "6测试备注");
		event.publish(order, OrderStatus.FAIL.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "7测试备注");
		event.publish(order, OrderStatus.USING.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "8测试备注");
		event.publish(order, OrderStatus.FINISH.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "9测试备注");
		event.publish(order, OrderStatus.REFUNDING.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "10测试备注");
		event.publish(order, OrderStatus.REFUNDED.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "11测试备注");
		event.publish(order, OrderStatus.REFUND_FAIL.getCode(), EventDeviceStatusTypeEnum.MACHINE_REPORT, "12测试备注");
		return success();
	}

	// 调整顺序
	//	@RequestMapping(value = "/device/status/log/order", method = { RequestMethod.PUT })
	//	@ApiOperation(value = "调整顺序", httpMethod = "PUT", notes = "调整顺序") //, response = DataVo.class
	//	public DataVo order(
	//			@ApiParam(required = true, name = "ids", value = "唯一ID,多个id, 请以逗号分隔") @RequestParam(value = "ids", required = true) String ids,
	//			@ApiParam(required = true, name = "order", value = "状态顺序") @RequestParam(value = "order", required = true) Integer order) {
	//		DataVo result = new DataVo();
	//		deviceStatusLogService.modifyState(ids, order);
	//		result.setCode(CodeEnum.SUCCESS);
	//		return result;
	//	}

}