package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.battery.dto.BatteryDoubltLossQueryDto;
import com.gizwits.lease.device.entity.BatteryDoubtLoss;
import com.gizwits.lease.device.dao.BatteryDoubtLossDao;
import com.gizwits.lease.device.service.BatteryDoubtLossService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.stat.dto.StatUserDayDespositListDto;
import com.gizwits.lease.stat.dto.StatUserDayDespositQueryDto;
import com.gizwits.lease.util.PageUtil;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 电池疑似丢失记录列表 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-01-22
 */
@Service
public class BatteryDoubtLossServiceImpl extends ServiceImpl<BatteryDoubtLossDao, BatteryDoubtLoss> implements BatteryDoubtLossService {

    @Autowired
    private BatteryDoubtLossDao batteryDoubtLossDao;

    /**
     * 电池疑似丢失分页列表
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<BatteryDoubtLoss> batteryDoubtLossList(Pageable<BatteryDoubltLossQueryDto> pageable) {
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        BatteryDoubltLossQueryDto batteryDoubltLossQueryDto = pageable.getQuery();
        List<BatteryDoubtLoss> list = batteryDoubtLossDao.batteryDoubtLossList(pageable, batteryDoubltLossQueryDto);

        Page<BatteryDoubtLoss> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        return page;
    }
}
