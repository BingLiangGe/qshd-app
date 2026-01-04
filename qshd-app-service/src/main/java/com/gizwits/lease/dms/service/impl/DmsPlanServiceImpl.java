package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dao.DmsPlanImgMapper;
import com.gizwits.lease.dms.dao.DmsPlanMapper;
import com.gizwits.lease.dms.device.dto.PlanQueryDto;
import com.gizwits.lease.dms.device.dto.PlanReturnDto;
import com.gizwits.lease.dms.device.entity.DmsPlan;
import com.gizwits.lease.dms.device.entity.DmsPlanImg;
import com.gizwits.lease.dms.device.entity.DmsSupplier;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.service.IDmsPlanImgService;
import com.gizwits.lease.dms.service.IDmsPlanService;
import com.gizwits.lease.dms.service.IDmsSupplierService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 *dms 采购计划 实现类
 */
@Service
public class DmsPlanServiceImpl extends ServiceImpl<DmsPlanMapper,DmsPlan> implements IDmsPlanService {

    @Autowired
    DmsPlanMapper dmsPlanMapper;

    @Autowired
    IDmsPlanImgService dmsPlanImgService;

    @Autowired
    private IDmsSupplierService dmsSupplierService;

    @Autowired
    private IDmsUserService dmsUserService;

    @Override
    public Page<PlanReturnDto> list(Pageable<PlanQueryDto> queryPageable) {
        PlanQueryDto planQueryDto = queryPageable.getQuery();
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        if(dmsUser.getTerminal().equals(TerminalEnums.WEB.getCode())){
            if(Objects.isNull(planQueryDto)){
                planQueryDto = new PlanQueryDto();
            }
            planQueryDto.setDepoId(dmsUser.getDepotId());
        }
        List<PlanReturnDto> list = dmsPlanMapper.list(planQueryDto);
        for(PlanReturnDto planReturnDto : list){
            DmsSupplier dmsSupplier = dmsSupplierService.selectById(planReturnDto.getSupplierId());
            if(Objects.nonNull(dmsSupplier)){
                planReturnDto.setAbbreviation(dmsSupplier.getAbbreviation());
            }
            List<DmsPlanImg> imgList =  dmsPlanImgService.selectList(new EntityWrapper<DmsPlanImg>()
                    .eq("plan_id",planReturnDto.getId())
                    .eq("is_deleted", IsTrueEnum.FALSE.getCode()).eq("type",0));
            if(imgList.size() > 0){
                planReturnDto.setImgList(imgList);
            }
        }
        return PageUtil.buildPageData(queryPageable,list,list.size());
    }
}
