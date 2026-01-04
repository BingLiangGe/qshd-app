package com.gizwits.lease.pinkey.service;

import com.gizwits.lease.device.event.DevicePinStatus;
import com.gizwits.lease.pinkey.entity.CabinetPinKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.pinkey.service
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-09 19:50
 * @Description: ${Description}
 */
@Service
public class CabinetPinKeyServiceAsync {

    Logger logger = LoggerFactory.getLogger(CabinetPinKeyServiceAsync.class);

    @Autowired
    CabinetPinKeyService cabinetPinKeyService;

    @Async
    public void syncSaveNewCabinetPinKey(HashSet<Integer> randomlist, String mac) {
        List<CabinetPinKey> cabinetPinKeys = new ArrayList<>();
        //循环插入值
        for(Integer integer : randomlist){
            CabinetPinKey cabinetPinKey = new CabinetPinKey();
            cabinetPinKey.setStatus(DevicePinStatus.NEWGENERATION.getCode());
            cabinetPinKey.setCtime(new Date());
            cabinetPinKey.setPinkey(integer);
            cabinetPinKey.setCabinetMac(mac);
            cabinetPinKeys.add(cabinetPinKey);
            //String pinKey = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, String.valueOf(integer));

        }
        cabinetPinKeyService.insertBatch(cabinetPinKeys);
    }
}
