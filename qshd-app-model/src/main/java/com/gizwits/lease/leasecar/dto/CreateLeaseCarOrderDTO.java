package com.gizwits.lease.leasecar.dto;

import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;

/**
 * @author 胡剑波（Bruce）
 * @title
 * @date 2020/08/07 17:59
 */
public class CreateLeaseCarOrderDTO {

    /**
     * 订单类型（0=首租、1=续租）
     */
    @NotNull(message = "订单类型不能为空")
    private Integer orderType;

    /**
     * 所选车辆型号ID
     **/
    @NotNull(message = "车辆型号不能为空")
    private Integer carId;

    /**
     * 车架号
     * 续费时、必传
     */
    private String carNo;

    /**
     * 下单商户
     **/
    @NotNull(message = "商户不能为空")
    private Integer shopId;

    /**
     * 所选站点
     **/
    @NotNull(message = "站点不能为空")
    private Integer siteId;

    /**
     * 租几个月
     */
    @NotNull(message = "租赁月份不能为空")
    private Integer leaseNum;

    /**
     * 配送方式（0=自提，1=快递， 2=续费无需配送）
     **/
    @NotNull(message = "配送方式不能为空")
    private Integer deliveryType;

    /**
     * 省
     */
    @NotBlank(message = "省不能为空")
    private String province;

    /**
     * 市
     */
    @NotBlank(message = "市不能为空")
    private String city;


    public Integer getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(Integer deliveryType) {
        this.deliveryType = deliveryType;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCarNo() {
        return carNo;
    }

    public void setCarNo(String carNo) {
        this.carNo = carNo;
    }

    public Integer getCarId() {
        return carId;
    }

    public void setCarId(Integer carId) {
        this.carId = carId;
    }

    public Integer getShopId() {
        return shopId;
    }

    public void setShopId(Integer shopId) {
        this.shopId = shopId;
    }

    public Integer getSiteId() {
        return siteId;
    }

    public void setSiteId(Integer siteId) {
        this.siteId = siteId;
    }

    public Integer getLeaseNum() {
        return leaseNum;
    }

    public void setLeaseNum(Integer leaseNum) {
        this.leaseNum = leaseNum;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public void setOrderType(Integer orderType) {
        this.orderType = orderType;
    }
}
