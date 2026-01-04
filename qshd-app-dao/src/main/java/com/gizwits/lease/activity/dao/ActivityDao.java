package com.gizwits.lease.activity.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordDto;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordQuery;
import com.gizwits.lease.activity.entity.Activity;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;

import java.util.List;

/**
 * @author jw
 * @since 2020-02-13
 */
public interface ActivityDao extends BaseMapper<Activity> {

}