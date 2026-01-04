package com.gizwits.lease.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

/**
 * @author yuqing
 * @date 2018-04-17
 */
public class DeviceExtCabinetQueryDto implements Serializable {

    @ApiModelProperty("搜索类型，name：柜点名称；doors：柜门数量；mac：MAC地址; version：版本号 ")
    private String search;

    @ApiModelProperty("搜索关键字")
    private String keyword;

    @ApiModelProperty("在线状态：1：在线，2：离线")
    private Integer status;

    @ApiModelProperty("省或直辖市")
    private String province;

    @ApiModelProperty("市")
    private String city;

    @ApiModelProperty("区")
    private String area;

    private List<String> snos;

    @ApiModelProperty("代理商id")
    private int agent_id;

    private int currentPage;
    private int pageSize;
    private int begin;

    /**
     * 小于出电池的电量的阀值
     */
    private int lessThanBorrowBarValue;

    /**
     * 固件版本
     */
    private String version;

    private Integer type;

    /**  one 一代柜；two 二代柜 */
    private String oneOrTwoVersion;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public List<String> getSnos() {
        return snos;
    }

    public void setSnos(List<String> snos) {
        this.snos = snos;
    }

    public void setAgent_id(int agent_id) {
        this.agent_id = agent_id;
    }

    public int getAgent_id() {
        return agent_id;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setBegin(int begin) {
        this.begin = begin;
    }

    public int getBegin() {
        return begin;
    }

    public void setLessThanBorrowBarValue(int lessThanBorrowBarValue) {
        this.lessThanBorrowBarValue = lessThanBorrowBarValue;
    }

    public int getLessThanBorrowBarValue() {
        return lessThanBorrowBarValue;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getOneOrTwoVersion() {
        return oneOrTwoVersion;
    }

    public void setOneOrTwoVersion(String oneOrTwoVersion) {
        this.oneOrTwoVersion = oneOrTwoVersion;
    }
}
