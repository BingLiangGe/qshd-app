package com.gizwits.lease.pinorder.entity.dto;

import java.io.Serializable;
import java.util.List;

public class CabinetPinOrderListDto implements Serializable {
    /**
     * 柜子mac地址
     */
    private String cabinetMac;

    /**
     * pin码集合
     */
    private List<CabinetPinOrderDto> cabinetPinOrders;

    public String getCabinetMac() {
        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {
        this.cabinetMac = cabinetMac;
    }

    public void setCabinetPinOrders(List<CabinetPinOrderDto> cabinetPinOrders) {
        this.cabinetPinOrders = cabinetPinOrders;
    }

    public List<CabinetPinOrderDto> getCabinetPinOrders() {
        return cabinetPinOrders;
    }

    @Override
    public String toString() {
        return "CabinetPinOrderListDto{" +
                "cabinetMac='" + cabinetMac + '\'' +
                ", cabinetPinOrders=" + cabinetPinOrders +
                '}';
    }
}
