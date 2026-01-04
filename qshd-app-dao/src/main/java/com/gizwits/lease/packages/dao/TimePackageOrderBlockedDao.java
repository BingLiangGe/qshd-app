package com.gizwits.lease.packages.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  * 包时套餐冻结 Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2018-12-28
 */
public interface TimePackageOrderBlockedDao extends BaseMapper<TimePackageBlocked> {

    /**
     * 活动详情分页
     * @param sysConfPackageDetailQueryDto
     * @return
     */
    List<SysConfPackageDetailDto> detailPageList(Pageable<SysConfPackageDetailQueryDto> pageable,SysConfPackageDetailQueryDto sysConfPackageDetailQueryDto);


}