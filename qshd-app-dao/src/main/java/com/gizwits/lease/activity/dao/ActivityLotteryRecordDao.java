package com.gizwits.lease.activity.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordDto;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordQuery;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.activity.entity.ActivityReceivingAddress;

import java.util.List;

/**
 * <p>
  * 抽奖记录 Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-11-04
 */
public interface ActivityLotteryRecordDao extends BaseMapper<ActivityLotteryRecord> {


   List<ActivityLotteryRecordDto> getPage(Pageable<ActivityLotteryRecordQuery> pageable, ActivityLotteryRecordQuery query);

   /**
    * 更新发货状态 发货单号，如果后期还有其它活动，可以加一个时间来批量修改
    * @param ActivityLotteryRecord
    * @return
    */
   Integer updateNumber(ActivityLotteryRecord ActivityLotteryRecord);

}