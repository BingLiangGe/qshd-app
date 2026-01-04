package com.gizwits.lease.device.cabinet2.protocol;

import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * 美团换电监听
 */
@Data
public class MeiTuanChangeEvent extends ApplicationEvent {

    MeiTuanExchangeDto meiTuanExchangeDto;


    public MeiTuanChangeEvent(MeiTuanExchangeDto meiTuanExchangeDto) {
        super(meiTuanExchangeDto);
        this.meiTuanExchangeDto = meiTuanExchangeDto;

    }


}