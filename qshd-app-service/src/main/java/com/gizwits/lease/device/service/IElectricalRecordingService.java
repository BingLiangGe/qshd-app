package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.ElectricalRecording;

/**
 * 用电结算记录Service接口
 */
public interface IElectricalRecordingService extends IService<ElectricalRecording> {

    /**
     * 获取统计记录
     * @param pageable
     * @return
     */
    Page<ElectricalRecording> getStatisticalRecords(Pageable<ElectricalRecording> pageable);

    /**
     * 保存记录
     * @param electricalRecording
     * @return
     */
    ElectricalRecording saveElectricalRecording(ElectricalRecording electricalRecording);
}
