package com.gizwits.lease.sharebenefit.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.sharebenefit.entity.ShareBenefitInviter;
import com.gizwits.lease.station.entity.StationUser;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author jw
 * @since 2020-03-17
 */
public interface ShareBenefitInviterService extends IService<ShareBenefitInviter> {

    /**
     * 插入站长拉新分润邀请关系
     * @param stationUser
     * @param inviteeId
     */
    void insertShareBenefitInviter(StationUser stationUser, Integer inviteeId);

    /**
     * 删除站长拉新分润邀请关系
     * @param inviteeId
     */
    void deleteShareBenefitInviter(Integer inviteeId);
	
}
