package com.gizwits.lease.station.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.station.dto.*;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.baomidou.mybatisplus.service.IService;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-05-27
 */
public interface StationmasterActivityService extends IService<StationmasterActivity> {

    /**
     * 活动列表
     * @param pageable
     * @return
     */
    Page<StationmasterActivity> list(Pageable<StationUserQueryDto> pageable);

    /**
     * 活动创建
     * @param dto
     * @return
     */
    Boolean add(ActivityDto dto);

    /**
     * 活动审批
     * @param dto
     * @return
     */
    Boolean approval(ActivityDto dto);

    /**
     * 根据地区、时间查询活动 (包括已结束的活动)
     * @param ciyt
     * @param time
     * @return
     */
    StationmasterActivity getActivityByCityAndTime(String ciyt, Date time);

    /**
     * 根据地区、时间查询活动 (不包含已结束的活动)
     * @param ciyt
     * @param time
     * @return
     */
    StationmasterActivity getActivityBy(String ciyt, Date time);

    /**
     * 活动列表/活动审批列表
     * @param pageable
     * @return
     */
    Page<ActivityDetailDto> detailList(Pageable<StationUserQueryDto> pageable);

    /**
     * 查询发布中的活动和地区
     * @return
     */
    List<ActivityTimeAndCityDto> getActivitys();

    /**
     * 站长对应地区的活动列表
     * @return
     */
    Page<ActivityTimeAndCityDto> getActivityList(Pageable<ActivityDetailsQueryDto> pageable);

    /**
     * 根据id查询活动
     * @param id
     * @return
     */
    StationmasterActivity getActivityById(Integer id);

    /**
     * 单个活动状态变更
     */
    void updatActivtyStatus(StationmasterActivity activity);

    /**
     * 取地区返利状态不为已结束的活动
     * @return
     */
    List<StationmasterActivity> getCanRebateActivity(String city);

    /**
     * 根据地区、返利状态查询活动 (不包含已结束的活动)
     * @param ciyt
     * @return
     */
    StationmasterActivity getActivityByCityAndTimeAndRebateStatus(String ciyt, Date invitationTime);

}
