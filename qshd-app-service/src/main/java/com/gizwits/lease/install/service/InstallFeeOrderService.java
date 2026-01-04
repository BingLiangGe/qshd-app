package com.gizwits.lease.install.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.install.dto.InstallFeeOrderAddDto;
import com.gizwits.lease.install.dto.InstallFeeOrderDetailDto;
import com.gizwits.lease.install.dto.InstallFeeOrderListDto;
import com.gizwits.lease.install.dto.InstallFeeOrderQueryDto;
import com.gizwits.lease.install.entity.InstallFeeOrder;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 初装费订单 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-04-16
 */
public interface InstallFeeOrderService extends IService<InstallFeeOrder> {
	String add(InstallFeeOrderAddDto dto);

	void changeStatus(InstallFeeOrder order, OrderStatus orderStatus);

	InstallFeeOrderDetailDto detail(String orderNo);

	Page<InstallFeeOrderListDto> list(Pageable<InstallFeeOrderQueryDto> pageable);

	InstallFeeOrder getOrderByUserIdAndSno(Integer userId, String sno, OrderStatus status);
}
