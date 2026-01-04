package com.gizwits.lease.pinkey.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.device.dto.DevicePinListDto;
import com.gizwits.lease.pinkey.entity.CabinetPinKey;
import com.gizwits.lease.pinorder.entity.dto.CabinetPinOrderListDto;
import org.springframework.scheduling.annotation.Async;

import java.util.HashSet;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author micheal
 * @since 2018-12-05
 */
public interface CabinetPinKeyService extends IService<CabinetPinKey> {

    /**
     * 根据mac获取 状态为 新生成 pin码
     * @param mac
     * @return
     */
    CabinetPinKey getCabinetPinKeyByMac(String mac);

    /**
     * 统计用户pin码换电使用次数
     * @param mac
     * @param userId
     * @return
     */
    Integer countUse(String mac,Integer userId);
    /**
     * 请求业务后台换电pin码
     * @param devicePinListDto
     * @return
     */
    HashSet<Integer> getPinList(DevicePinListDto devicePinListDto);


    /**
     * 获取用户已经领用的pin 码
     * @param cabinetMac
     * @param pinkey
     * @return
     */
    CabinetPinKey getUsedCabinetPinKey(String cabinetMac,Integer pinkey);
    /**
     * @Author fuzball
     * @Description 获取柜子当前 新生成和已领用 的PIN码
     * @Date 2018/12/10 16:49 
     * @Param
     * @return 
     **/
    CabinetPinKey getCabinetPinKey(String cabinetMac,Integer pinkey);

    int getRemainderPinKey(String cabinetMac);

}
