package com.gizwits.lease.message.dao;

import com.gizwits.lease.message.entity.AdvertisementDisplay;
import com.baomidou.mybatisplus.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
  * 广告展示表 Mapper 接口
 * </p>
 *
 * @author yinhui
 * @since 2018-01-19
 */
public interface AdvertisementDisplayDao extends BaseMapper<AdvertisementDisplay> {

    List<AdvertisementDisplay> getAdvertisementDisplay(String city);

}