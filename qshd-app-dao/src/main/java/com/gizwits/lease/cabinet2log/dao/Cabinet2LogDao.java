package com.gizwits.lease.cabinet2log.dao;

import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import com.baomidou.mybatisplus.mapper.BaseMapper;

/**
 * <p>
  * 记录柜子和netty server 的通讯日志，此日志保存三天 Mapper 接口
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-04-03
 */
public interface Cabinet2LogDao extends BaseMapper<Cabinet2Log> {

}