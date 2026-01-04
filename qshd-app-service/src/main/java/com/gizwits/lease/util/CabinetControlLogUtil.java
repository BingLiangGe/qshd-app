package com.gizwits.lease.util;

import com.gizwits.lease.device.dto.DeviceCommandLogDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


/**
 * 柜子指令推送
 */
@Component
public class CabinetControlLogUtil {

    private static final Logger logger = LoggerFactory.getLogger(CabinetControlLogUtil.class);

//    @Autowired
//    @Qualifier("cabinetControlProducer")
//    private QshdKafkaProducer cabinetControlProducer;


    /**
     * 柜子指令推送
     * @param dto
     */
    public void cabinetControlLog(DeviceCommandLogDto dto){

//        try {
//            cabinetControlProducer.send(JSONObject.toJSONString(dto));
//        } catch (Exception e) {
//            logger.error("柜子指令推送异常：{}",e.getMessage());
//        }
    }


}
