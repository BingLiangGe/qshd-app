package com.gizwits.lease.activity.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordDto;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordQuery;
import com.gizwits.lease.activity.dto.ImportLogisticsNumberDto;
import com.gizwits.lease.activity.entity.ActivityLotteryRecord;
import com.gizwits.lease.activity.dao.ActivityLotteryRecordDao;
import com.gizwits.lease.activity.entity.ActivityReceivingAddress;
import com.gizwits.lease.activity.service.ActivityLotteryRecordService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.activity.service.ActivityReceivingAddressService;
import com.gizwits.lease.coupon.dto.CouponDataDetailDto;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.Enterprise;
import com.gizwits.lease.electricvehicle.service.impl.ElectricVehicleServiceImpl;
import com.gizwits.lease.enums.GrantType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 抽奖记录 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-11-04
 */
@Service
public class ActivityLotteryRecordServiceImpl extends ServiceImpl<ActivityLotteryRecordDao, ActivityLotteryRecord> implements ActivityLotteryRecordService {

    @Autowired
    private ActivityLotteryRecordDao activityLotteryRecordDao;

    @Autowired
    private ActivityReceivingAddressService activityReceivingAddressService;

    @Override
    public Page<ActivityLotteryRecordDto> getPage(Pageable<ActivityLotteryRecordQuery> pageable) {
        int size = pageable.getSize();
        int current = pageable.getCurrent();

        List<ActivityLotteryRecordDto> list = activityLotteryRecordDao.getPage(pageable, pageable.getQuery());
        for(ActivityLotteryRecordDto dto : list){
            dto.setGrantStatus(GrantType.getDesc((Integer) dto.getGrantStatus()));
            String addressee = dto.getAddressee();
            String mobile = dto.getMobile();
            String province = dto.getProvince();
            String city = dto.getCity();
            String address = dto.getAddress();
            String receiptDetails = "";
            if(Objects.nonNull(addressee)){
                receiptDetails += addressee;
            }
            if(Objects.nonNull(mobile)){
                receiptDetails += mobile;
            }
            if(Objects.nonNull(province)){
                receiptDetails += province;
            }
            if(Objects.nonNull(city)){
                receiptDetails += city;
            }
            if(Objects.nonNull(address)){
                receiptDetails += address;
            }
            dto.setReceiptDetails(receiptDetails);
        }
        Page<ActivityLotteryRecordDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        if(size != 10){
            page.setCurrent(current);
            page.setSize(size);
        }

        return page;
    }

    @Override
    public Boolean updateNumber(ActivityLotteryRecord ActivityLotteryRecord) {
        Integer i = activityLotteryRecordDao.updateNumber(ActivityLotteryRecord);
        if(i > 0){
            return true;
        }
        return false;
    }


    @Override
    public DataImportResult importLogisticsNumber(InputStream is) throws IOException, InvalidFormatException {
        ActivityLotteryRecordServiceImpl.LogisticsNumberImport logisticsNumberImport = new ActivityLotteryRecordServiceImpl.LogisticsNumberImport(is);
        logisticsNumberImport.read();
        return logisticsNumberImport.getResults();
    }



    private class LogisticsNumberImport extends SimpleDataImport {

        public LogisticsNumberImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("logistics_number", xlsFile, ImportLogisticsNumberDto.class);
        }

        public LogisticsNumberImport(File xlsFile) throws IOException, InvalidFormatException {
            super("logistics_number", xlsFile, ImportLogisticsNumberDto.class);
        }

        public LogisticsNumberImport(String xlsFile) throws IOException, InvalidFormatException {
            super("logistics_number", xlsFile, ImportLogisticsNumberDto.class);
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
            ImportLogisticsNumberDto dto = (ImportLogisticsNumberDto) bean;
            Integer userId = dto.getUserId();
            if(Objects.isNull(userId)){
                addError(dto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("userId"), DataImportErrorWithTemplateItem.NULL_VALUE_ERROR), rowIdx + 1);
                return;
            }
            //根据用户id查询，没有则抛异常
            ActivityLotteryRecord activityLotteryRecord = selectOne(new EntityWrapper<ActivityLotteryRecord>().
                    eq("user_id", userId)
            );
            if(Objects.isNull(activityLotteryRecord)){
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR,",第" + rowIdx + 1 + "行，无此用户抽奖记录，请修正后重新导入");
            }
            activityLotteryRecord.setLogisticsNumber(dto.getLogisticsNumber());
            Integer integer = activityLotteryRecordDao.updateNumber(activityLotteryRecord);

        }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }



}
