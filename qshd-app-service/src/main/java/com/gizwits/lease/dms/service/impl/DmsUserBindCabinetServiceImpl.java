package com.gizwits.lease.dms.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.boliwei.BoliweiHeartAParam;
import com.gizwits.lease.device.dao.DeviceExtCabinetDoorDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.dao.DmsUserBindCabinetMapper;
import com.gizwits.lease.dms.device.dto.DmsUserBindCabinetDto;
import com.gizwits.lease.dms.service.IDmsUserBindCabinetService;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.SpecialProduct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-19
 */
@Service
public class DmsUserBindCabinetServiceImpl extends ServiceImpl<DmsUserBindCabinetMapper, DmsUserBindCabinet> implements IDmsUserBindCabinetService {

    @Autowired
    private DmsUserBindCabinetMapper dmsUserBindCabinetMapper;

    @Autowired
    private RedisService redisService;

    @Autowired
    private DeviceExtCabinetDoorDao deviceExtCabinetDoorDao;

    @Autowired
    private DeviceService deviceService;



    @Override
    public List<DmsUserBindCabinet> getUserBindCabinetRecordByUserId(Integer userId) {
        EntityWrapper<DmsUserBindCabinet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id",userId)
                    .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());

        List<DmsUserBindCabinet> userBindCabinets = selectList(entityWrapper);
        return userBindCabinets;
    }

    @Override
    public DmsUserBindCabinet getUserBindCabinetRecordByCabinetSno(String CabinetSno) {
        EntityWrapper<DmsUserBindCabinet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_sno",CabinetSno)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        DmsUserBindCabinet userBindCabinet= selectOne(entityWrapper);
        return userBindCabinet;
    }

    @Override
    public DmsUserBindCabinet getUserBindCabinetRecordByCabinetMac(String cabinetMac) {
        EntityWrapper<DmsUserBindCabinet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac",cabinetMac)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        DmsUserBindCabinet userBindCabinet= selectOne(entityWrapper);
        return userBindCabinet;
    }

    @Override
    public boolean unBindCabinetByUserId(Integer userId) {
        EntityWrapper<DmsUserBindCabinet> entityWrapper  = new EntityWrapper<>();
        entityWrapper.eq("user_id",userId)
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        List<DmsUserBindCabinet> userBindCabinets = selectList(entityWrapper);
        for (DmsUserBindCabinet bindCabinet: userBindCabinets) {
            bindCabinet.setIsDeleted(DeleteStatus.DELETED.getCode());
        }

        if (userBindCabinets.size()==0){
            return  false;
        }

        return updateBatchById(userBindCabinets);
    }

    @Override
    public Page<DmsUserBindCabinetDto> myCabinet(Pageable<DmsUserBindCabinetDto> pageable) {
        DmsUserBindCabinetDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        queryDto.setBegin((pageable.getCurrent() - 1) * pageable.getSize());
        queryDto.setPageSize(pageable.getSize());

        EntityWrapper<DmsUserBindCabinet> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",pageable.getQuery().getUserId())
                .eq("is_deleted", IsTrueEnum.FALSE.getCode());

        if(Objects.nonNull(queryDto.getProvince())){
            wrapper.eq("cabinet_province", queryDto.getProvince());
        }
        if(Objects.nonNull(queryDto.getCity())){
            wrapper.eq("cabinet_city", queryDto.getCity());
        }
        if(Objects.nonNull(queryDto.getArea())){
            wrapper.eq("area", queryDto.getArea());
        }
        if(Objects.nonNull(queryDto.getName())){
            wrapper.like("cabinet_name", queryDto.getName());
        }

        List<DmsUserBindCabinet> list = dmsUserBindCabinetMapper.selectPage(pageable, wrapper);

        List<DmsUserBindCabinetDto> dmsUserBindCabinetDtos = new ArrayList<>();

        // 得到可还可借 是否禁用
        for(DmsUserBindCabinet dmsUserBindCabinet : list){
            DmsUserBindCabinetDto dmsUserBindCabinetDto = new DmsUserBindCabinetDto();
            JSONObject status = redisService.getDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, dmsUserBindCabinet.getCabinetMac());
            if (status != null) {
                BoliweiHeartAParam heartAParam = status.toJavaObject(BoliweiHeartAParam.class);
                dmsUserBindCabinetDto.setBatterys(heartAParam.getBat_sum());
                dmsUserBindCabinetDto.setRepayAvail(heartAParam.getRemand_avail());
            }
            dmsUserBindCabinetDto.setName(dmsUserBindCabinet.getCabinetName());
            Integer doorEnable = deviceExtCabinetDoorDao.selectCount(new EntityWrapper<DeviceExtCabinetDoor>().eq("door_enable",1)
                            .eq("mac",dmsUserBindCabinet.getCabinetMac()));
            dmsUserBindCabinetDto.setDoorEnable(doorEnable);
            // 是否在线
            Device device = deviceService.selectOne(new EntityWrapper<Device>().eq("mac",dmsUserBindCabinet.getCabinetMac()));
            dmsUserBindCabinetDto.setOnlineStatus(device.getOnlineStatus());
            dmsUserBindCabinetDtos.add(dmsUserBindCabinetDto);
        }

        Page<DmsUserBindCabinetDto> dtoPage = new Page<>();
        dtoPage.setSize(pageable.getSize());
        dtoPage.setCurrent(pageable.getCurrent());
        dtoPage.setRecords(dmsUserBindCabinetDtos);
        dtoPage.setTotal(selectCount(wrapper));
        return dtoPage;
    }
}
