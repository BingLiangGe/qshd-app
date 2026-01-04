package com.gizwits.lease.work.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.device.entity.dto.DeviceMaintainerDto;
import com.gizwits.lease.work.dto.WorkOrderCountDto;
import com.gizwits.lease.work.dto.WorkOrderHandlerDto;
import com.gizwits.lease.work.dto.WorkOrderLaunchAreaDto;
import com.gizwits.lease.work.entity.WorkOrder;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  * 工单 Mapper 接口
 * </p>
 *
 * @author Joke
 * @since 2017-10-19
 */
public interface WorkOrderDao extends BaseMapper<WorkOrder> {
	List<WorkOrderHandlerDto> selectAgentHandler(Pageable pageable, @Param("sysUserIds") List<Integer> sysUserIds);
	List<WorkOrderHandlerDto> selectOperatorHandler(Pageable pageable, @Param("sysUserIds") List<Integer> sysUserIds);
	List<WorkOrderLaunchAreaDto> selectLaunchArea(Pageable pageable, @Param("sysUserIds") List<Integer> sysUserIds);
	List<SysUser> selectMaintainer(@Param("roleId")Integer roleId, @Param("keyword")String keyword);
	WorkOrderCountDto appCount(@Param("maintainerId") Integer maintainerId);
}