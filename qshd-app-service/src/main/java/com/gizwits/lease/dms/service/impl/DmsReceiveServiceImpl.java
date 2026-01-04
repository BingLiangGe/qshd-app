package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.dms.dao.DmsBatchListMapper;
import com.gizwits.lease.dms.dao.DmsReceiveMapper;
import com.gizwits.lease.dms.device.dto.DmsReceiveQueryDto;
import com.gizwits.lease.dms.device.dto.DmsReceiveReturnDto;
import com.gizwits.lease.dms.device.entity.*;
import com.gizwits.lease.dms.service.*;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.enums.BatchListType;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.enums.OutStockStatus;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 入库记录实现类
 */
@Service
public class DmsReceiveServiceImpl extends ServiceImpl<DmsReceiveMapper,DmsReceive> implements IDmsReceiveService {

    @Autowired
    DmsReceiveMapper dmsReceiveMapper;

    @Autowired
    IDmsPlanImgService dmsPlanImgService;

    @Autowired
    IDmsUserService dmsUserService;

    @Autowired
    private DmsBatchListMapper dmsBatchListMapper;

    @Autowired
    private IDmsSupplierService dmsSupplierService;

    @Autowired
    private IDmsDepotService dmsDepotService;

    @Override
    public Page<DmsReceiveReturnDto> pageList(Pageable<DmsReceiveQueryDto> pageable) {
        DmsReceiveQueryDto dmsReceiveQueryDto = pageable.getQuery();

        EntityWrapper<DmsReceive> entityWrapper = new EntityWrapper<DmsReceive>();

        DmsUser userOperator = dmsUserService.getCurrentUser();
        if(userOperator.getDepotId() != null){
            entityWrapper.eq("depot_id",userOperator.getDepotId());
        }
        if(dmsReceiveQueryDto.getBatch() != null){
            entityWrapper.like("batch",dmsReceiveQueryDto.getBatch());
        }
        if(dmsReceiveQueryDto.getUserName() != null){
            entityWrapper.like("user_name",dmsReceiveQueryDto.getUserName());
        }
        if(dmsReceiveQueryDto.getType() != null){
            entityWrapper.eq("type",dmsReceiveQueryDto.getType());
        }
        if(dmsReceiveQueryDto.getStatus() != null){
            entityWrapper.eq("status",dmsReceiveQueryDto.getStatus());
        }
        if(dmsReceiveQueryDto.getSupplierId() != null){
            entityWrapper.eq("supplier_id",dmsReceiveQueryDto.getSupplierId());
        }
        if(dmsReceiveQueryDto.getStartTime() != null){
            entityWrapper.ge("ctime",dmsReceiveQueryDto.getStartTime());
        }
        if(dmsReceiveQueryDto.getEndTime() != null){
            entityWrapper.le("ctime",dmsReceiveQueryDto.getEndTime());
        }
        entityWrapper.orderBy("ctime",false);
        pageable.setOrderByField("ctime");
        pageable.setAsc(false);
        Page<DmsReceive> dmsReceivePage = new Page<>();
        BeanUtils.copyProperties(pageable, dmsReceivePage);
        dmsReceivePage = selectPage(dmsReceivePage,entityWrapper);
        List<DmsReceive> records = dmsReceivePage.getRecords();
        List<DmsReceiveReturnDto> receiveReturnDtos = new ArrayList<>();
        if(!ParamUtil.isNullOrEmptyOrZero(records)){
            for(DmsReceive receive : records){
                DmsReceiveReturnDto dmsReceiveReturnDto = new DmsReceiveReturnDto();
                BeanUtils.copyProperties(receive, dmsReceiveReturnDto);
                if(dmsReceiveReturnDto.getSupplierId() != null){
                    DmsSupplier supplier = dmsSupplierService.selectById(dmsReceiveReturnDto.getSupplierId());
                    dmsReceiveReturnDto.setAbbreviation(supplier.getAbbreviation());
                }
                DmsDepot dmsDepot = dmsDepotService.selectById(receive.getDepotId());
                if(Objects.nonNull(dmsDepot)){
                    dmsReceiveReturnDto.setDepotName(dmsDepot.getDepotName());
                }

                List<DmsPlanImg> imgList =  dmsPlanImgService.selectList(new EntityWrapper<DmsPlanImg>()
                        .eq("plan_id",receive.getId())
                        .eq("is_deleted", IsTrueEnum.FALSE.getCode()).eq("type",1));
                if(imgList.size() > 0){
                    dmsReceiveReturnDto.setImgList(imgList);
                }
                List<DmsBatchList> lifeRecords = dmsBatchListMapper.selectList(new EntityWrapper<DmsBatchList>()
                        .eq("batch",receive.getBatch())
                        .eq("out_status", OutStockStatus.CONFIRMED.getCode())
                        .eq("depot_id",userOperator.getDepotId()));
                if(lifeRecords.size() > 0){
                    dmsReceiveReturnDto.setOutgoingNumber(lifeRecords.size());
                    receive.setStockNum(receive.getStockNum()-lifeRecords.size());
                    dmsReceiveReturnDto.setStockNum(receive.getStockNum());
//                dmsReceiveMapper.updateById(receive);
                }
                receiveReturnDtos.add(dmsReceiveReturnDto);
            }
        }
        return PageUtil.buildPageData(pageable,receiveReturnDtos,dmsReceivePage.getTotal());
    }
}
