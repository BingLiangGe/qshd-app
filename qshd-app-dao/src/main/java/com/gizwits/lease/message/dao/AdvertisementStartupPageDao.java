package com.gizwits.lease.message.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.message.entity.AdvertisementDisplay;
import com.gizwits.lease.message.entity.AdvertisementStartupPage;

import java.util.List;

/**
 * <p>
  * 启动页广告表 Mapper 接口
 * </p>
 *
 * @author zhousy
 * @since 2020-07-28
 */
public interface AdvertisementStartupPageDao extends BaseMapper<AdvertisementStartupPage> {

    AdvertisementStartupPage getAdvertisementStartupPage();

}