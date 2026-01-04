package com.gizwits.lease.sharebenefit.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.sharebenefit.dao.ShareBenefitRecordDao;
import com.gizwits.lease.sharebenefit.entity.ShareBenefitRecord;
import com.gizwits.lease.sharebenefit.entity.dto.ShareBenefitRecordQueryDto;
import com.gizwits.lease.sharebenefit.service.ShareBenefitRecordService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jw
 * @since 2020-04-28
 */
@Service
public class ShareBenefitRecordServiceImpl extends ServiceImpl<ShareBenefitRecordDao, ShareBenefitRecord> implements ShareBenefitRecordService {

    @Override
    public Page<ShareBenefitRecord> getShareBenefitRecordList(Pageable<ShareBenefitRecordQueryDto> shareBenefitRecordQueryDtoPageable) {
        if(shareBenefitRecordQueryDtoPageable.getCurrent() < 1){
            shareBenefitRecordQueryDtoPageable.setCurrent(1);
        }
        Page<ShareBenefitRecord> page = new Page<ShareBenefitRecord>();
        page.setCurrent(shareBenefitRecordQueryDtoPageable.getCurrent());
        page.setSize(shareBenefitRecordQueryDtoPageable.getSize());

        //查询条件
        EntityWrapper<ShareBenefitRecord> wrapper = new EntityWrapper<ShareBenefitRecord>();
        ShareBenefitRecordQueryDto query = shareBenefitRecordQueryDtoPageable.getQuery();
        if(Objects.nonNull(query)){
            if(StringUtils.isNotEmpty(query.getChargeOrderNo())){
                wrapper.eq("charge_order_no", query.getChargeOrderNo());
            }
            if(Objects.nonNull(query.getDealTimeBegin()) && Objects.nonNull(query.getDealTimeEnd())){
                wrapper.between("deal_time", query.getDealTimeBegin(), query.getDealTimeEnd());
            }
            if(Objects.nonNull(query.getOrderType())){
                wrapper.eq("order_type", query.getOrderType());
            }
            if(Objects.nonNull(query.getType())){
                wrapper.eq("type", query.getType());
            }
            if(Objects.nonNull(query.getStationUserId())){
                wrapper.eq("station_user_id", query.getStationUserId());
            }
            if(Objects.nonNull(query.getUserId())){
                wrapper.eq("user_id", query.getUserId());
            }
        }
        wrapper.orderBy("ctime",false);

        Page<ShareBenefitRecord> pageList = selectPage(page, wrapper);
        return pageList;
    }
}
