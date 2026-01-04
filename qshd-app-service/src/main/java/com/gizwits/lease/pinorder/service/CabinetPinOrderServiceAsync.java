package com.gizwits.lease.pinorder.service;

import com.gizwits.lease.pinorder.entity.CabinetPinOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.pinorder.service
 * @Author: Micheal.chen
 * @CreateTime: 2018-12-10 15:04
 * @Description: ${Description}
 */
@Service
public class CabinetPinOrderServiceAsync {
    Logger logger = LoggerFactory.getLogger(CabinetPinOrderServiceAsync.class);

    @Autowired
    CabinetPinOrderService cabinetPinOrderService;

    @Async
    public void savePinOrderList(List<CabinetPinOrder> newPinOrderList){
        logger.info("=savePinOrderList="+Thread.currentThread().getName());
        cabinetPinOrderService.insertBatch(newPinOrderList);
    }
}
