package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.dao.OperationRecordDao;
import com.gizwits.lease.device.entity.OperationRecord;
import com.gizwits.lease.device.entity.OperationRecordLog;
import com.gizwits.lease.device.entity.dto.OperationRecordDto;
import com.gizwits.lease.device.entity.dto.OperationRecordResultDto;
import com.gizwits.lease.device.service.IOperationRecordService;
import com.gizwits.lease.device.service.OperationRecordLogService;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OperationRecordServiceImpl extends ServiceImpl<OperationRecordDao,OperationRecord> implements IOperationRecordService {

    @Autowired
    private OperationRecordDao operationRecordDao;

    @Autowired
    private OperationRecordLogService operationRecordLogService;


    @Override
    public Page<OperationRecordResultDto> listPage(Pageable<OperationRecordDto> pageable) {
        OperationRecordDto operationRecordDto = pageable.getQuery();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        operationRecordDto.setPagesize(pagesize);
        operationRecordDto.setStart(start);
        List<OperationRecord> list  = operationRecordDao.listPage(operationRecordDto);
        List<OperationRecordResultDto> list2  = new ArrayList<OperationRecordResultDto>();
        for(OperationRecord operationRecord:list){
            OperationRecordResultDto operationRecordResultDto = new OperationRecordResultDto();
            BeanUtils.copyProperties(operationRecord, operationRecordResultDto);
            List<OperationRecordLog> beforeOperationRecordLogs = operationRecordLogService.selectList(new EntityWrapper<OperationRecordLog>().eq("type", 0).eq("operation_record_id", operationRecord.getId()));
            operationRecordResultDto.setBeforeOperationRecordLog(beforeOperationRecordLogs);
            List<OperationRecordLog> afterOperationRecordLogs = operationRecordLogService.selectList(new EntityWrapper<OperationRecordLog>().eq("type", 1).eq("operation_record_id", operationRecord.getId()));
            operationRecordResultDto.setAfterOperationRecordLog(afterOperationRecordLogs);
            list2.add(operationRecordResultDto);
        }
        Integer total = operationRecordDao.getListCount(operationRecordDto);
        Page<OperationRecordResultDto> result = new Page<>();
        result.setRecords(list2);
        return PageUtil.buildPageData(pageable,list2,total);
    }

    @Override
    public Integer getFault(String time) {
        List<OperationRecord> list = operationRecordDao.getFault(time);
        int i = 0;
        for(OperationRecord operationRecord : list){
            //故障电池原因
            //"放电口异常（接触不良、烧坏、脱落、有异常）","骑行过程断电","在车上不通电","外壳破裂","电池起包","续航短","压差大","电芯温度高",
            // "充电异常/不充电","充电口有异物/生锈","放电口防水圈异常","检测不到电池","电池泡水"
            String reason = operationRecord.getReason();
            boolean contains1 = reason.contains("放电口异常（接触不良、烧坏、脱落、有异常）");
            if(contains1){
                i++;
                continue;
            }
            boolean contains2 = reason.contains("骑行过程断电");
            if(contains2){
                i++;
                continue;
            }
            boolean contains13 = reason.contains("在车上不通电");
            if(contains13){
                i++;
                continue;
            }
            boolean contains3 = reason.contains("外壳破裂");
            if(contains3){
                i++;
                continue;
            }
            boolean contains4 = reason.contains("电池起包");
            if(contains4){
                i++;
                continue;
            }
            boolean contains5 = reason.contains("续航短");
            if(contains5){
                i++;
                continue;
            }
            boolean contains6 = reason.contains("压差大");
            if(contains6){
                i++;
                continue;
            }
            boolean contains7 = reason.contains("电芯温度高");
            if(contains7){
                i++;
                continue;
            }

            boolean contains8 = reason.contains("充电异常/不充电");
            if(contains8){
                i++;
                continue;
            }
            boolean contains9 = reason.contains("充电口有异物/生锈");
            if(contains9){
                i++;
                continue;
            }
            boolean contains10 = reason.contains("放电口防水圈异常");
            if(contains10){
                i++;
                continue;
            }
            boolean contains11 = reason.contains("检测不到电池");
            if(contains11){
                i++;
                continue;
            }
            boolean contains12 = reason.contains("电池泡水");
            if(contains12){
                i++;
                continue;
            }
            boolean contains14 = reason.contains("预警电池禁仓");
            if(contains14){
                i++;
                continue;
            }
            boolean contains15 = reason.contains("预警电池关闭充电");
            if(contains15){
                i++;
                continue;
            }

        }
        return i;
    }

}
