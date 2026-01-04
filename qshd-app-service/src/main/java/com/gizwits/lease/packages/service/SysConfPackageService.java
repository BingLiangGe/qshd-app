package com.gizwits.lease.packages.service;


import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;

import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.SysConfPackage;


/**
 * <p>
 * 冻结月卡配置 服务类
 * </p>
 *
 * @author zsy
 * @since 2018-12-26
 */
public interface SysConfPackageService extends IService<SysConfPackage> {

	/**
	 * 根据市区查询冻结活动
	 * @return
	 */
	SysConfPackage getSysConfPackage(String city);

	/**
	 * 新增冻结月卡配置
	 * @param sysConfPackage
	 */
	boolean addSysConfPackage(SysConfPackageDto sysConfPackage);

	/**
	 * 修改冻结月卡配置
	 * @param sysConfPackage
	 */
	boolean updateSysConfPackage(SysConfPackageUpdateDto sysConfPackage);

	/**
	 * 删除冻结月卡配置
	 * @param id
	 */
	boolean deleteSysConfPackage(Integer id);

	/**
	 * 分页
	 * @param pageable
	 * @return
	 */
	Page<SysConfPackageUpdateDto> pageList(Pageable<SysConfPackageQueryDto> pageable);


	/**
	 * 月卡冻结活动详情分页
	 * @param pageable
	 * @return
	 */
	Page<SysConfPackageDetailDto> detailPageList(Pageable<SysConfPackageDetailQueryDto> pageable);

	/**
	 * 查询用户id、城市查询冻结活动
	 * @param userId
	 * @param city
	 * @return
	 */
	SysConfPackage getSysConfPackageByUser(Integer userId,String city);

}
