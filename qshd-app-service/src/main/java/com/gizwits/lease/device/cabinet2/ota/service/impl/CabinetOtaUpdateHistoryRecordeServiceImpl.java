package com.gizwits.lease.device.cabinet2.ota.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.cabinet2ota.dao.CabinetOtaUpdateHistoryRecordeDao;
import com.gizwits.lease.device.cabinet2.ota.dto.Cabinet2UpdateHistoryQueryDto;
import com.gizwits.lease.device.cabinet2.ota.dto.CabinetOtaUpdateHistoryListDto;
import com.gizwits.lease.device.cabinet2.ota.entity.CabinetOtaUpdateHistoryRecorde;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaPackage;
import com.gizwits.lease.device.cabinet2.ota.service.CabinetOtaUpdateHistoryRecordeService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.device.cabinet2.ota.service.OtaPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 柜子升级的历史记录 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-07-25
 */
@Service
public class CabinetOtaUpdateHistoryRecordeServiceImpl extends ServiceImpl<CabinetOtaUpdateHistoryRecordeDao, CabinetOtaUpdateHistoryRecorde> implements CabinetOtaUpdateHistoryRecordeService {

    @Autowired
    OtaPackageService otaPackageService;

    @Override
    public Page<CabinetOtaUpdateHistoryListDto> pageList(Pageable<Cabinet2UpdateHistoryQueryDto> pageable) {
        Cabinet2UpdateHistoryQueryDto queryDto = pageable.getQuery ();
        String cabinetSno =queryDto.getCabinet_sno ();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }


        Integer current = pageable.getCurrent ();
        Integer pageSize = pageable.getSize ();

        EntityWrapper<CabinetOtaUpdateHistoryRecorde> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("cabinet_sno", queryDto.getCabinet_sno ())
                .orderBy ("ctime",false);

        Page<CabinetOtaUpdateHistoryRecorde> page = new Page<> ();
        page.setSize (pageSize);
        page.setCurrent (current);

        List<CabinetOtaUpdateHistoryListDto> recordsUpdateHistory= new ArrayList<> ();
        Page<CabinetOtaUpdateHistoryRecorde> result =  selectPage (page,entityWrapper);
        for (int i = 0; i <result.getRecords ().size () ; i++) {
            CabinetOtaUpdateHistoryRecorde updateHistoryRecorde = result.getRecords ().get (i);
            OtaPackage otaPackage = otaPackageService.getOtaPackageById (updateHistoryRecorde.getOtaPackageId ());

            CabinetOtaUpdateHistoryListDto cabinetOtaUpdateHistoryListDto = new CabinetOtaUpdateHistoryListDto ();
            cabinetOtaUpdateHistoryListDto.setCabinet_sno (cabinetSno);
            cabinetOtaUpdateHistoryListDto.setCtime (updateHistoryRecorde.getCtime ());
            cabinetOtaUpdateHistoryListDto.setVersion (updateHistoryRecorde.getCabinetApkVersion ());
            cabinetOtaUpdateHistoryListDto.setContent (otaPackage.getContent ());
            recordsUpdateHistory.add (cabinetOtaUpdateHistoryListDto);
        }

        Page<CabinetOtaUpdateHistoryListDto> resultUpdateHistory = new Page<> ();
        resultUpdateHistory.setRecords (recordsUpdateHistory);
        resultUpdateHistory.setSize (pageSize);
        resultUpdateHistory.setCurrent (current);
        resultUpdateHistory.setTotal (result.getTotal ());

        return  resultUpdateHistory;
    }


}
