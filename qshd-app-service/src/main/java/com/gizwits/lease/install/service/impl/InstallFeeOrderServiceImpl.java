package com.gizwits.lease.install.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.constant.PayType;
import com.gizwits.lease.constant.TradeOrderType;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.install.dao.InstallFeeOrderDao;
import com.gizwits.lease.install.dto.InstallFeeOrderAddDto;
import com.gizwits.lease.install.dto.InstallFeeOrderDetailDto;
import com.gizwits.lease.install.dto.InstallFeeOrderListDto;
import com.gizwits.lease.install.dto.InstallFeeOrderQueryDto;
import com.gizwits.lease.install.entity.InstallFeeOrder;
import com.gizwits.lease.install.entity.InstallFeeRule;
import com.gizwits.lease.install.service.InstallFeeOrderService;
import com.gizwits.lease.install.service.InstallFeeRuleService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 初装费订单 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-04-16
 */
@Slf4j
@Service
public class InstallFeeOrderServiceImpl extends ServiceImpl<InstallFeeOrderDao, InstallFeeOrder> implements InstallFeeOrderService {

	@Autowired
	private InstallFeeRuleService installFeeRuleService;
	@Autowired
	private DeviceService deviceService;
	@Autowired
	private ProductService productService;
	@Autowired
	private UserService userService;
	@Autowired
	private RedisService redisService;

	@Override
	public String add(InstallFeeOrderAddDto dto) {
		Device device = deviceService.selectById(dto.getSno());
		if(device == null) LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
		InstallFeeRule rule = installFeeRuleService.getRuleByDevice(device);
		if(rule == null) LeaseException.throwSystemException(LeaseExceEnums.INSTALL_FEE_NO_RULE);
		InstallFeeOrder forSave = new InstallFeeOrder();
		forSave.setOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.INSTALL_FEE.getCode()));
		forSave.setSno(device.getSno());
		forSave.setMac(device.getMac());
		forSave.setRuleId(rule.getId());
		forSave.setProductId(rule.getProductId());
		forSave.setFee(rule.getFee());
		forSave.setStatus(OrderStatus.INIT.getCode());
		forSave.setUserId(dto.getUser().getId());
		forSave.setSysUserId(device.getOwnerId());
		insert(forSave);
		return forSave.getOrderNo();
	}

	@Override
	public void changeStatus(InstallFeeOrder order, OrderStatus orderStatus) {
		if (order == null) LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
		if(order.getStatus().equals(orderStatus.getCode()))return;
		redisService.lock(order.getClass(), order.getOrderNo(), () -> {
			boolean canChange = false;
			switch (orderStatus) {
				case PAYING:
					canChange = order.getStatus().equals(OrderStatus.INIT.getCode());
					break;
				case PAYED:
					canChange = order.getStatus().equals(OrderStatus.PAYING.getCode());
					break;
			}
			if(!canChange) {
				log.error("初装费订单不能从{}状态变为{}状态", OrderStatus.getOrderStatus(order.getStatus()).getMsg()
						, orderStatus.getMsg());
				return null;
			}
			InstallFeeOrder forUpdate = new InstallFeeOrder();
			forUpdate.setOrderNo(order.getOrderNo());
			forUpdate.setStatus(orderStatus.getCode());
			forUpdate.setUtime(new Date());
			updateById(forUpdate);
			return null;
		});
	}

	@Override
	public InstallFeeOrderDetailDto detail(String orderNo) {
		InstallFeeOrder order = selectById(orderNo);
		InstallFeeOrderDetailDto dto = new InstallFeeOrderDetailDto();
		BeanUtils.copyProperties(order, dto);
		Device device = deviceService.selectById(dto.getSno());
		dto.setDeviceName(device.getName());
		InstallFeeRule rule = installFeeRuleService.selectById(dto.getRuleId());
		dto.setRuleName(rule.getName());
		Product product = productService.selectById(dto.getProductId());
		dto.setProductName(product.getName());
		User user = userService.selectById(dto.getUserId());
		dto.setUserName(user.getNickname());
		dto.setStatusDesc(OrderStatus.getMsg(dto.getStatus()));
		dto.setPayTypeDesc(PayType.getName(dto.getPayType()));
		return dto;
	}

	@Override
	public Page<InstallFeeOrderListDto> list(Pageable<InstallFeeOrderQueryDto> pageable) {
		List<InstallFeeOrderListDto> list = baseMapper.list(pageable, pageable.getQuery());
		for (InstallFeeOrderListDto dto : list) {
			dto.setStatusDesc(OrderStatus.getMsg(dto.getStatus()));
			dto.setPayTypeDesc(PayType.getName(dto.getPayType()));
		}
		Page<InstallFeeOrderListDto> page = new Page<>();
		BeanUtils.copyProperties(pageable, page);
		page.setRecords(list);
		return page;
	}

	@Override
	public InstallFeeOrder getOrderByUserIdAndSno(Integer userId, String sno, OrderStatus status) {
		return selectOne(new EntityWrapper<InstallFeeOrder>().eq("del", 0).eq("user_id", userId)
				.eq("sno", sno).eq("status", status.getCode()));
	}
}
