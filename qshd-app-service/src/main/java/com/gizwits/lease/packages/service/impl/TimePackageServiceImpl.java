package com.gizwits.lease.packages.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.entity.TimePackage;
import com.gizwits.lease.packages.dao.TimePackageDao;
import com.gizwits.lease.packages.service.TimePackageService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 包时套餐 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-05-14
 */
@Service
@Deprecated
public class TimePackageServiceImpl extends ServiceImpl<TimePackageDao, TimePackage> implements TimePackageService {

	@Autowired
	private UserService userService;

	@Override
	public List<TimePackage> list() {
		User user = userService.getCurrentUser();
		Wrapper<TimePackage> wrapper = new EntityWrapper<TimePackage>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
				.orderBy("fee").orderBy("days", false).orderBy("ctime");
		if (StringUtils.isBlank(user.getCity())) {
			LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_CITY);
		}
		wrapper.like("city", user.getCity().replace("市", ""));
		return baseMapper.selectList(wrapper);
	}
}
