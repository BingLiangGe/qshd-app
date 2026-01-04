package com.gizwits.lease.dms.service.impl;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.dms.dao.DmsCabinetReportExcpMapper;
import com.gizwits.lease.dms.device.dto.UnableToReadSnCabinetListDto;
import com.gizwits.lease.dms.device.dto.UnableToReadSnQueryDto;
import com.gizwits.lease.dms.device.entity.DmsCabinetReportExcp;
import com.gizwits.lease.dms.service.IDmsCabinetReportExcpService;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-25
 */
@Service
public class DmsCabinetReportExcpServiceImpl extends ServiceImpl<DmsCabinetReportExcpMapper, DmsCabinetReportExcp> implements IDmsCabinetReportExcpService {

    @Override
    public DmsCabinetReportExcp getCurrentDayReoprtNullBarCode(String cabinetMac, Integer door) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//        String currenDay=  sdf.format(new Date());
        EntityWrapper<DmsCabinetReportExcp> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac",cabinetMac)
                .eq("cabinet_door",door)
                ;
        DmsCabinetReportExcp  cabinetReportExcp= selectOne(entityWrapper);
        return cabinetReportExcp;
    }


}
