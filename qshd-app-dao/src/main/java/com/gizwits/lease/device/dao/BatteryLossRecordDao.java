package com.gizwits.lease.device.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.BatteryLossRecord;
import com.gizwits.lease.device.entity.dto.DeviceLoseQueryDto;
import com.gizwits.lease.device.vo.BatteryLossRecordVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 丢失电池Dao
 */
public interface BatteryLossRecordDao extends BaseMapper<BatteryLossRecord> {

    List<BatteryLossRecordVo> listPage(Pageable pageable, DeviceLoseQueryDto deviceLoseQueryDto);

    Integer getListCount(DeviceLoseQueryDto deviceLoseQueryDto);
    /**
     *
     * @param orderNo
     * @return
     */
    BatteryLossRecordVo selectBatteryLossRecordToOrderNo(@Param("orderNo") String orderNo);
}
