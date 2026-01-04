package com.gizwits.lease.packages.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.user.entity.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 月卡冻结 服务类
 * </p>
 *
 * @author zsy
 * @since 2018-12-28
 */
public interface TimePackageOrderBlockedService extends IService<TimePackageBlocked> {

	/**
	 * 查询冻结月卡活动对应的冻结月卡
	 * @param userId
	 * @param city
	 * @return
	 */
	TimePackageBlocked getTimePackageBlocked(Integer userId,String city);

	/**
	 * 查询冻结月卡的次数
	 * @param userId
	 * @param activityId
	 * @param city
	 * @return
	 */
	Integer getCount(Integer userId,Integer activityId,String city);

	/**
	 * 根据用户id、冻结状态查询
	 * @param userId
	 * @param
	 * @return
	 */
	TimePackageBlocked getBlocked(Integer userId,String province,String city);


}
