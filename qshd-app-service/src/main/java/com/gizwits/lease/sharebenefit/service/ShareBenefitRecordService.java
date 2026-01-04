package com.gizwits.lease.sharebenefit.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.sharebenefit.entity.ShareBenefitRecord;
import com.gizwits.lease.sharebenefit.entity.dto.ShareBenefitRecordQueryDto;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author jw
 * @since 2020-04-28
 */
public interface ShareBenefitRecordService extends IService<ShareBenefitRecord> {

    Page<ShareBenefitRecord> getShareBenefitRecordList(Pageable<ShareBenefitRecordQueryDto> shareBenefitRecordQueryDtoPageable);
	
}
