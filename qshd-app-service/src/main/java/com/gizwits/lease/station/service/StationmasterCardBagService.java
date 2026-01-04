package com.gizwits.lease.station.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.Stationmaster.entity.StationmasterCardBag;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-12-20
 */
public interface StationmasterCardBagService extends IService<StationmasterCardBag> {

    /** 修改 */
    Boolean updateCard(StationmasterCardBag stationmasterCardBag);

    /** 新增 */
    Boolean addCard(StationmasterCardBag stationmasterCardBag);

    /** 列表 */
    StationmasterCardBag stationmasterExtractList(Integer stationId);
	
}
