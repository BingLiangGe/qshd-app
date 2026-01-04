package com.gizwits.lease.cabinet2.log.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.cabinet2.log.dto.Cabinet2LogQueryDto;
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 * 记录柜子和netty server 的通讯日志，此日志保存三天 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-04-03
 */
public interface Cabinet2LogService extends IService<Cabinet2Log> {

    Page<Cabinet2Log>  pageList(Pageable<Cabinet2LogQueryDto> pageableQueryDto);
}
