package com.gizwits.lease.activity.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordDto;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordQuery;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.activity.entity.ActivityReceivingAddress;
import com.gizwits.lease.coupon.dto.CouponModelDto;
import com.gizwits.lease.coupon.dto.CouponQueryDto;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.IOException;
import java.io.InputStream;

/**
 * <p>
 * 抽奖记录 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-11-04
 */
public interface ActivityLotteryRecordService extends IService<ActivityLotteryRecord> {


    /**
     * 抽奖记录
     * @param pageable
     * @return
     */
    Page<ActivityLotteryRecordDto> getPage(Pageable<ActivityLotteryRecordQuery> pageable);

    /**
     * 更新物流单号
     * @param activityLotteryRecord
     * @return
     */
    Boolean updateNumber(ActivityLotteryRecord activityLotteryRecord);

    /**
     * 导入 物流编号
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importLogisticsNumber(InputStream is) throws IOException, InvalidFormatException;


}
