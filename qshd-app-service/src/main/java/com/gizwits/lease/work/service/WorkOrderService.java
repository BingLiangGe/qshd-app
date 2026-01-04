package com.gizwits.lease.work.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.DeviceMaintainerDto;
import com.gizwits.lease.model.DeleteDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.work.dto.*;
import com.gizwits.lease.work.entity.WorkOrder;
import com.baomidou.mybatisplus.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 工单 服务类
 * </p>
 *
 * @author Joke
 * @since 2017-10-19
 */
public interface WorkOrderService extends IService<WorkOrder> {

	// 获取上门时间
	List<WorkDateDto> getWorkDate(String workOrderId);
	// 检查多个mac是否同一投放点
	WorkOrderOperationInfo checkMac(String mac);
	// 处理人列表
	Page<WorkOrderHandlerDto> handlerList(Pageable<WorkOrderHandlerListDto> pageable);
	// 投放点列表
	Page<WorkOrderLaunchAreaDto>  launchAreaList(Pageable<WorkOrderLaunchAreaListDto> pageable);
	// 维护人列表
	List<DeviceMaintainerDto> maintainerList(WorkOrderMaintainerListDto dto);

	/** 后台手工添加工单*/
	void manualAdd(WorkOrderManualAddDto dto, List<MultipartFile> files);
	/** 用户端上报工单*/
	void appReport(WorkOrderAppReportDto dto, List<MultipartFile> files, Integer userBrowserAgentType);
	/** 告警转化为工单*/
	void transform(WorkOrderTransformDto dto);
	/** 订单异常工单*/
	void fromAbnormalOrder(OrderBase orderBase);
	/** 删除工单*/
	DeleteDto delete(List<String> ids);

	void edit(WorkOrderEditDto dto, List<MultipartFile> files);

	/** 修改工单详情（待受理、受理中、待处理状态）*/
	void edit(WorkOrderEditDto dto);
	/** 后台受理工单（待受理 -> 受理中）*/
	void accept(String id);
	/** 后台批量分配维修人员（受理中 -> 待处理）*/
	void allot(WorkOrderAllotDto dto);
	/** 管理端开始处理工单（待处理 -> 处理中）*/
	void process(String id);
	/** 管理端扫码关联设备（处理中状态）*/
	void scan(WorkOrderScanDto dto);
	/** 管理端完成工单（处理中 -> 已完成）*/
	void complete(String id);
	/** 管理端转移工单（待处理、处理中）*/
	void transferMaintainer(WorkOrderTransferDto dto);
	/** 后台关闭工单*/
	void close(String id);
	/** 后台工单列表*/
	Page<WorkOrderListDto> list(Pageable<WorkOrderQueryDto> pageable);
	/** 后台工单详情*/
	WorkOrderDetailDto detail(String id);
	/** 管理端工单列表*/
	Page<WorkOrderListDto> appList(Pageable<WorkOrderQueryDto> pageable);
	/** 管理端工单详情*/
	WorkOrderDetailDto appDetail(String id);
	/** 管理端工单数量统计*/
	WorkOrderCountDto appCount();
	/**更新工单状态*/
	void  updateStatus(WorkOrderUpdateDto dto);

    void insertWorkOrder(Date ctime);
}
