package com.gizwits.lease.packages.service;

import com.gizwits.lease.packages.entity.TimePackage;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 包时套餐 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-05-14
 */
@Deprecated
public interface TimePackageService extends IService<TimePackage> {

	List<TimePackage> list();
	
}
