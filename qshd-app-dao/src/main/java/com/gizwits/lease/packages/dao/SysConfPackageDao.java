package com.gizwits.lease.packages.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.packages.dto.SysConfPackageQueryDto;
import com.gizwits.lease.packages.dto.SysConfPackageUpdateDto;
import com.gizwits.lease.packages.dto.TimePackageOrderQueryDto;
import com.gizwits.lease.packages.entity.SysConfPackage;
import com.gizwits.lease.packages.entity.TimePackage;

import java.util.List;

/**
 * <p>
  * 冻结月卡配置 Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2018-12-26
 */
public interface SysConfPackageDao extends BaseMapper<SysConfPackage> {

    /**
     * 冻结月卡分页
     * @param sysConfPackageQueryDto
     * @return
     */
    List<SysConfPackageUpdateDto> pageList(Pageable<SysConfPackageQueryDto> pageable,SysConfPackageQueryDto queryDto);

}