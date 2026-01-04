package com.gizwits.lease.dms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;
import java.util.List;

/**
 * dms首页数据查询条件
 */

public class IndexDataQueryDto {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date beginTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date endTime;

    /** 地区 */
    private String city;

    /** 省 */
    private String province;

    /** 代理商仓库id列表 */
    private List<Integer> ids;

    // 首页搜索给出id和名称，传id过来
    /** 商户Id */
    private Integer merchantId ;

    /** 商户类型 0 供货商（供货商/租赁商） 1 代理商/运营商（目前没有） */
    /** 商户类型 0 供货商（供货商/租赁商） 1 代理商  2 运营商（目前没有） */
    private Integer type;

    /** 当前时间30天之前的时间 */
    private String startTime;

    public Date getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Integer merchantId) {
        this.merchantId = merchantId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public List<Integer> getIds() {
        return ids;
    }

    public void setIds(List<Integer> ids) {
        this.ids = ids;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
}
