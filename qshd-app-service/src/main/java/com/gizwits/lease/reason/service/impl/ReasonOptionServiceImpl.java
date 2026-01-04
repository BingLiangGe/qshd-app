package com.gizwits.lease.reason.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.coupon.dao.CouponActiveBuyOneFreeOneDao;
import com.gizwits.lease.coupon.entity.CouponActiveBuyOneFreeOne;
import com.gizwits.lease.coupon.service.CouponActiveBuyOneFreeOneService;
import com.gizwits.lease.enums.ReasonOptionType;
import com.gizwits.lease.reason.service.ReasonOptionService;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 下拉框 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-03-11
 */
@Service
public class ReasonOptionServiceImpl implements ReasonOptionService {

    private static Logger logger = LoggerFactory.getLogger(ReasonOptionServiceImpl.class);

    @Autowired
    CouponActiveBuyOneFreeOneDao couponActiveBuyOneFreeOneDao;

    @Override
    public Map<Integer,JSONArray> getReasonOptionByType(Integer type) {

        String reasonOption1 = SysConfigUtils.get(CommonSystemConfig.class).getReasonOption();
        JSONObject jsonObject = JSONObject.parseObject(reasonOption1);
        Map<Integer,JSONArray> map = new HashMap<>();
        if(ReasonOptionType.NORMAL.getCode().equals(type)){ //设置正常下拉框
            JSONArray jsonArray = jsonObject.getJSONArray(ReasonOptionType.NORMAL.getCode().toString());
            map.put(ReasonOptionType.NORMAL.getCode(),jsonArray);
        } else if (ReasonOptionType.PROHIBIT.getCode().equals(type)){ //禁用/启用下拉框
            JSONArray enable = jsonObject.getJSONArray(ReasonOptionType.ENABLE.getCode().toString());
            map.put(ReasonOptionType.ENABLE.getCode(),enable);
            JSONArray prohtbit = jsonObject.getJSONArray(ReasonOptionType.PROHIBIT.getCode().toString());
            map.put(ReasonOptionType.PROHIBIT.getCode(),prohtbit);
        } else {  //通用配置的下拉框，传配置的key
            JSONArray jsonArray = jsonObject.getJSONArray(type.toString());
            map.put(type,jsonArray);
        }
        return map;
    }

    @Override
    public JSONArray getStationDropdownBox(Integer type) {

        String reasonOption1 = SysConfigUtils.get(CommonSystemConfig.class).getStationDropdownBox();
        JSONObject jsonObject = JSONObject.parseObject(reasonOption1);
        Map<Integer,JSONArray> map = new HashMap<>();
        if(ReasonOptionType.STATION_REGISTER_CITY.getCode().equals(type)){ //设置正常下拉框
            JSONArray city = jsonObject.getJSONArray(ReasonOptionType.STATION_REGISTER_CITY.getCode().toString());
            return city;
        } else if (ReasonOptionType.STATION_BANK_CARD.getCode().equals(type)){ //禁用/启用下拉框
            JSONArray card = jsonObject.getJSONArray(ReasonOptionType.STATION_BANK_CARD.getCode().toString());
            return card;
        }
        return null;
    }

    @Override
    public Object getOpenCity(String type) {

        // fz   hz   两个地区
        String openCity = SysConfigUtils.get(CommonSystemConfig.class).getOpenCity();
        logger.info("开城活动配置：{}", openCity);
        JSONObject jsonObject = JSONObject.parseObject(openCity);
        if(Objects.nonNull(type) && jsonObject.containsKey(type)){
            return jsonObject.get(type);
        }
        return null;
    }

    @Override
    public CouponActiveBuyOneFreeOne getBuyOneFreeOneConfig(Integer id) {
        CouponActiveBuyOneFreeOne couponActiveBuyOneFreeOne = new CouponActiveBuyOneFreeOne();
        couponActiveBuyOneFreeOne.setId(id);
        couponActiveBuyOneFreeOne = couponActiveBuyOneFreeOneDao.selectOne(couponActiveBuyOneFreeOne);
        return couponActiveBuyOneFreeOne;
    }
}
