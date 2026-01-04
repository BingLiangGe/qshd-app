package com.gizwits.lease.reason.service;


import com.alibaba.fastjson.JSONArray;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 下拉框 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-03-11
 */
public interface ReasonOptionService {

    /**
     * 根据分类查询原因列表
     * @param type 2 设置正常
     * @return
     */
    Map<Integer, JSONArray> getReasonOptionByType(Integer type);

    JSONArray getStationDropdownBox(Integer type);

    Object getOpenCity(String type);

    CouponActiveBuyOneFreeOne getBuyOneFreeOneConfig(Integer id);
}
