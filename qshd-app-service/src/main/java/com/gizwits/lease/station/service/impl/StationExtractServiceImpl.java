package com.gizwits.lease.station.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.activity.dto.ImportLogisticsNumberDto;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.gizwits.lease.activity.service.impl.ActivityLotteryRecordServiceImpl;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.ExtractType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.notice.dto.NoticePageDto;
import com.gizwits.lease.station.dto.*;
import com.gizwits.lease.station.entity.StationExtract;
import com.gizwits.lease.station.dao.StationExtractDao;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationExtractService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.util.DateForFeeUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-06-03
 */
@Service
public class StationExtractServiceImpl extends ServiceImpl<StationExtractDao, StationExtract> implements StationExtractService {

    @Autowired
    private StationUserService stationUserService;

    @Autowired
    private StationExtractDao stationExtractDao;

    @Override
    public Page<StationExtractDto> list(Pageable<StationUserQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        StationUserQueryDto query = pageable.getQuery();
        List<StationExtractDto> list = stationExtractDao.list(pageable, query);
        Page<StationExtractDto> extractPage = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        if(size != 10){
            extractPage.setSize(size);
            extractPage.setCurrent(current);
        }
        return extractPage;
    }

    @Override
    public Boolean handle(StationExtractApprovalDto dto) {
        if(Objects.isNull(dto)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Integer status = dto.getStatus();
        EntityWrapper<StationExtract> wrapper = new EntityWrapper<>();
        wrapper.eq("id",dto.getId());
        StationExtract stationExtract = selectOne(wrapper);
        StationUser user = stationUserService.getUserById(stationExtract.getStationId());
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        if(Objects.isNull(stationExtract)){
            LeaseException.throwSystemException(LeaseExceEnums.APPLY_DO_NOT_EXIS);
        }
        Date nowDate = new Date();
        if(StationExtractApprovalDto.AGREE.equals(status)){ // 同意
            stationExtract.setStatus(ExtractType.HANDLE.getCode());
            stationExtract.setOperationTime(nowDate);
            stationExtract.setUtime(nowDate);
            //添加流水
            DateForFeeUtil.createFlow(2,2,2,3,
                    new BigDecimal(0),stationExtract.getPreTaxMoney(),stationExtract.getStationId(),
                    CapitalFlowType.STATION_MASTER_CASH.getCode(),false,1);
        } else {
            BigDecimal preTaxMoney = stationExtract.getPreTaxMoney();
            //返还站长金额（减已提现金额，加未提现金额）
            BigDecimal historicalRebate = user.getHistoricalRebate();
            historicalRebate = historicalRebate.subtract(preTaxMoney);
            user.setHistoricalRebate(historicalRebate);
            BigDecimal rebate = user.getRebate();
            rebate = rebate.add(preTaxMoney);
            user.setRebate(rebate);
            user.updateById();
            stationExtract.setStatus(ExtractType.REFUSE.getCode());
            stationExtract.setOperationTime(nowDate);
            stationExtract.setUtime(nowDate);
            stationExtract.setRefuseReason(dto.getRefuseReason());
        }
        return stationExtract.updateById();
    }

    @Override
    public StationExtract getStationExtractByUserAndActivityId(Integer userId, Integer activityId) {
        EntityWrapper<StationExtract> wrapper = new EntityWrapper<>();
        wrapper.eq("station_id",userId);
        wrapper.eq("activity_id",activityId);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(ExtractType.NO_HANDLE.getCode());
        list.add(ExtractType.HANDLE.getCode());
        wrapper.in("status",list);
        return selectOne(wrapper);
    }

    @Override
    public StationExtract getStationExtracts(Integer userId, Integer activityId) {
        EntityWrapper<StationExtract> wrapper = new EntityWrapper<>();
        wrapper.eq("station_id",userId);
        wrapper.eq("activity_id",activityId);
        wrapper.orderBy("apply_time",false);
        return selectOne(wrapper);
    }

    @Override
    public Page<StationmasterExtractDto> stationmasterExtractList(Pageable<StationUserQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        List<StationmasterExtractDto> list = stationExtractDao.stationmasterExtractList(pageable, pageable.getQuery());
        Page<StationmasterExtractDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        if(size != 10){
            page.setSize(size);
            page.setCurrent(current);
        }
        return page;
    }



    @Override
    public DataImportResult importExtractHandle(InputStream is) throws IOException, InvalidFormatException {
        StationExtractServiceImpl.ExtractHandleImport logisticsNumberImport = new StationExtractServiceImpl.ExtractHandleImport(is);
        logisticsNumberImport.read();
        return logisticsNumberImport.getResults();
    }



    private class ExtractHandleImport extends SimpleDataImport {

        public ExtractHandleImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("extract_handle", xlsFile, ImportExtractHandleDto.class);
        }

        public ExtractHandleImport(File xlsFile) throws IOException, InvalidFormatException {
            super("extract_handle", xlsFile, ImportExtractHandleDto.class);
        }

        public ExtractHandleImport(String xlsFile) throws IOException, InvalidFormatException {
            super("extract_handle", xlsFile, ImportExtractHandleDto.class);
        }

        @Override
        protected Object getValue(DataImportTemplateItem item, Class type, Object content, MutableObject secValue) {
            if (item == null || type == null) return null;
            Object val = super.getValue(item, type, content, secValue);
            if (val != null) return val;
            return content;
        }

        @Override
        protected void doImport(Object bean, int rowIdx) {
            ImportExtractHandleDto dto = (ImportExtractHandleDto) bean;
            Integer id = dto.getId();
            Integer stationId = dto.getStationId();
            //校验上传数据
            if(Objects.isNull(id)){
                addError(dto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("id"), DataImportErrorWithTemplateItem.NULL_VALUE_ERROR), rowIdx + 1);
                return;
            }
            if( Objects.isNull(stationId)){
                addError(dto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("stationId"), DataImportErrorWithTemplateItem.NULL_VALUE_ERROR), rowIdx + 1);
                return;
            }
            // 校验数据库中数据，不存在抛异常
            StationExtract stationExtract = selectOne(new EntityWrapper<StationExtract>()
                    .eq("id", id).eq("station_id",stationId)
            );
            if(Objects.isNull(stationExtract)){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR,",第" + rowIdx + 1 + "行无此此站长提现数据，请修正后重新导入");
            }
            stationExtract.setStatus(ExtractType.HANDLE.getCode());
            Date nowDate = new Date();
            stationExtract.setOperationTime(nowDate);
            stationExtract.setUtime(nowDate);
            updateById(stationExtract);

        }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }


}
