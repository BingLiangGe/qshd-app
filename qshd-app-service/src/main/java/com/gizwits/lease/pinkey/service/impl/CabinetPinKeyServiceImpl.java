package com.gizwits.lease.pinkey.service.impl;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.device.dto.DevicePinListDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.event.DevicePinStatus;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.pinkey.dao.CabinetPinKeyDao;
import com.gizwits.lease.pinkey.entity.CabinetPinKey;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.pinkey.service.CabinetPinKeyServiceAsync;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.RandomUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author micheal
 * @since 2018-12-05
 */
@Service
public class CabinetPinKeyServiceImpl extends ServiceImpl<CabinetPinKeyDao, CabinetPinKey> implements CabinetPinKeyService {

    Logger logger = LoggerFactory.getLogger(CabinetPinKeyServiceImpl.class);

    @Autowired
    CabinetPinKeyDao cabinetPinKeyDao;

    @Autowired
    DeviceService deviceService;

    @Autowired
    CabinetPinKeyServiceAsync cabinetPinKeyServiceAsync;

    @Override
    public CabinetPinKey getCabinetPinKeyByMac(String mac) {
        EntityWrapper<CabinetPinKey> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac",mac).eq("status",1);
        List<CabinetPinKey> list = selectList(entityWrapper);
        if (list != null && list.size() >0)
        return list.get(0);
        return  null;
    }

    @Override
    public Integer countUse(String mac, Integer userId) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        EntityWrapper<CabinetPinKey> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", userId).eq("cabinet_mac", mac).like("ctime", format.format(new Date()));
        int count = selectCount(entityWrapper);
        return count;
    }

    @Override
    public HashSet<Integer> getPinList(DevicePinListDto devPinListDto) {
        if (Objects.isNull(devPinListDto)){
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_POST_PARAM_ERROR);
        }
        String st = DateUtil.getSecondTimestampTwo(new Date());
        Integer timeStampInt = 0;
        try{
            timeStampInt = Integer.valueOf(devPinListDto.getTimeStamp());
        }catch (Exception exception){
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERRORS);
        }

        Integer stInt = Integer.valueOf(st);
        Integer dv = stInt - timeStampInt;
        if(dv > 60){ //验证时间戳与当前时间按是否大于1分钟
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_TIMEOUT);
        }

        String cabinetMacSecret = devPinListDto.getMac();
        String cabinetMac = AesCBCEncryptUtils.decrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, cabinetMacSecret);
        if (Objects.isNull (cabinetMac)){
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERRORS);
        }
        cabinetMac = cabinetMac.toLowerCase();
        Device cabinetDevice= deviceService.getDeviceByMac(cabinetMac);
        if (Objects.isNull(cabinetDevice)){
            logger.error("getPinList--cabinet2 mac="+cabinetMac);
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_CABINET_NOT_FOUND);
        }
        //生成PIN
        HashSet<Integer> randomlist = new HashSet<>();
        Integer min =100000;
        Integer max = 1000000;
        Integer lenth = 400;
        RandomUtils.getPinKeyRandomSet(min, max, lenth, randomlist);

       List<Integer> status = new ArrayList<>();
       status.add(DevicePinStatus.NEWGENERATION.getCode());
       status.add(DevicePinStatus.ALREADYUSED.getCode());
        //废弃上一次生成的pinkey
        EntityWrapper<CabinetPinKey> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac",cabinetDevice.getMac())
                       .in("status", status);
        CabinetPinKey updateCabinetPinKeyStatus = new CabinetPinKey();
        updateCabinetPinKeyStatus.setStatus(DevicePinStatus.EXPIRED.getCode());
        cabinetPinKeyDao.update(updateCabinetPinKeyStatus,entityWrapper);

        //异步处理插入
        cabinetPinKeyServiceAsync.syncSaveNewCabinetPinKey(randomlist,cabinetDevice.getMac());

        //返回数组

        return randomlist;
    }



    @Override
    public CabinetPinKey getUsedCabinetPinKey(String cabinetMac,Integer pinkey) {
        EntityWrapper<CabinetPinKey> wrapper = new EntityWrapper<>();
        wrapper.eq("cabinet_mac",cabinetMac)
                .eq("pinkey",pinkey)
                .eq("status",DevicePinStatus.ALREADYUSED.getCode());
        CabinetPinKey cabinetPinKey = selectOne(wrapper);
        return cabinetPinKey;
    }

    @Override
    public CabinetPinKey getCabinetPinKey(String cabinetMac,Integer pinkey) {
        List<Integer> status = new ArrayList<>();
        status.add(DevicePinStatus.NEWGENERATION.getCode());
        status.add(DevicePinStatus.ALREADYUSED.getCode());

        EntityWrapper<CabinetPinKey> wrapper = new EntityWrapper<>();
        wrapper.eq("cabinet_mac",cabinetMac)
                .eq("pinkey",pinkey)
                .in("status",status);
        CabinetPinKey cabinetPinKey = selectOne(wrapper);
        return cabinetPinKey;
    }

    @Override
    public int getRemainderPinKey(String cabinetMac) {
        EntityWrapper<CabinetPinKey> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("cabinet_mac",cabinetMac)
                .eq("status",DevicePinStatus.NEWGENERATION.getCode());
       int result= selectCount(entityWrapper);
        return result;
    }

}
