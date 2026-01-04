package com.gizwits.lease.station.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.Stationmaster.entity.StationmasterCardBag;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.station.dao.StationmasterCardBagDao;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.station.service.StationmasterCardBagService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-12-20
 */
@Service
public class StationmasterCardBagServiceImpl extends ServiceImpl<StationmasterCardBagDao, StationmasterCardBag> implements StationmasterCardBagService {

    @Autowired
    private StationUserService stationUserService;
    @Override
    public Boolean updateCard(StationmasterCardBag stationmasterCardBag) {
        StationUser currentUser = stationUserService.getCurrentUser();
        StationmasterCardBag oldCard = selectOne(new EntityWrapper<StationmasterCardBag>().eq("station_id", currentUser.getId()).last("limit 1"));
        stationmasterCardBag.setId(oldCard.getId());
        stationmasterCardBag.setUtime(new Date());
        stationmasterCardBag.setUtime(new Date());
        return updateById(stationmasterCardBag);
    }

    @Override
    public Boolean addCard(StationmasterCardBag stationmasterCardBag) {
        StationUser currentUser = stationUserService.getCurrentUser();
        stationmasterCardBag.setName(currentUser.getName());
        stationmasterCardBag.setIsDeleted(0);
        stationmasterCardBag.setStationId(currentUser.getId());
        Date nowDate = new Date();
        stationmasterCardBag.setCtime(nowDate);
        stationmasterCardBag.setUtime(nowDate);
        return insert(stationmasterCardBag);
    }

    @Override
    public StationmasterCardBag stationmasterExtractList(Integer stationId) {
        StationmasterCardBag scb = selectOne(new EntityWrapper<StationmasterCardBag>().eq("station_id", stationId).eq("is_deleted", 0));
        return  scb;
    }
}
