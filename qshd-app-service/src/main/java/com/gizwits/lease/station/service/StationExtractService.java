package com.gizwits.lease.station.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.station.dto.StationExtractApprovalDto;
import com.gizwits.lease.station.dto.StationExtractDto;
import com.gizwits.lease.station.dto.StationUserQueryDto;
import com.gizwits.lease.station.dto.StationmasterExtractDto;
import com.gizwits.lease.station.entity.StationExtract;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.xls.bean.DataImportResult;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.IOException;
import java.io.InputStream;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-06-03
 */
public interface StationExtractService extends IService<StationExtract> {


    /**
     * 提现申请列表
     * @param pageable
     * @return
     */
    Page<StationExtractDto> list(Pageable<StationUserQueryDto> pageable);

    /**
     * 财务操作为已处理
     * @param dto
     * @return
     */
    Boolean handle(StationExtractApprovalDto dto);

    /**
     * 根据站长id、活动id取 待审核、已通过 的 提现记录
     * @param userId
     * @param activityId
     * @return
     */
    StationExtract getStationExtractByUserAndActivityId(Integer userId,Integer activityId);

    /**
     * 根据站长id、活动id取 全部 提现记录
     * @param userId
     * @param activityId
     * @return
     */
    StationExtract getStationExtracts(Integer userId,Integer activityId);

    /**
     * 站长提现列表
     * @param pageable
     * @return
     */
    Page<StationmasterExtractDto> stationmasterExtractList(Pageable<StationUserQueryDto> pageable);


    /**
     * 导入 站长提现状态为已处理
     * @param is
     * @return
     * @throws IOException
     * @throws InvalidFormatException
     */
    DataImportResult importExtractHandle(InputStream is) throws IOException, InvalidFormatException;

}
