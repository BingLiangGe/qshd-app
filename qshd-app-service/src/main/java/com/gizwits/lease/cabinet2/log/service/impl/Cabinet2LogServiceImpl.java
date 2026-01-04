package com.gizwits.lease.cabinet2.log.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.cabinet2.log.dto.Cabinet2LogQueryDto;
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import com.gizwits.lease.cabinet2log.dao.Cabinet2LogDao;
import com.gizwits.lease.cabinet2.log.service.Cabinet2LogService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 * 记录柜子和netty server 的通讯日志，此日志保存三天 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-04-03
 */
@Service
public class Cabinet2LogServiceImpl extends ServiceImpl<Cabinet2LogDao, Cabinet2Log> implements Cabinet2LogService {

    Logger logger = LoggerFactory.getLogger (Cabinet2LogServiceImpl.class);

    @Override
    public Page<Cabinet2Log> pageList(Pageable<Cabinet2LogQueryDto> pageableQueryDto) {

        Cabinet2LogQueryDto logQueryDto = pageableQueryDto.getQuery ();
        if (pageableQueryDto.getCurrent() < 1) {
            pageableQueryDto.setCurrent(1);
        }

        Integer current = pageableQueryDto.getCurrent ();
        Integer pageSize = pageableQueryDto.getSize ();

        EntityWrapper<Cabinet2Log> entityWrapper = new EntityWrapper<> ();
        entityWrapper.orderBy ("ctime",false);

        if (Objects.nonNull (logQueryDto.getLog_type ())){
            entityWrapper.eq ("type",logQueryDto.getLog_type ());
        }
        if (Objects.nonNull (logQueryDto.getLog_from ())){
            entityWrapper.eq("from_type",logQueryDto.getLog_from ());
        }
        if (!StringUtils.isEmpty (logQueryDto.getCabinet_mac ())){
            entityWrapper.eq ("cabinet_mac",logQueryDto.getCabinet_mac ());
        }

        if (StringUtils.isNotEmpty (logQueryDto.getContext ())){
            entityWrapper.like ("ctx",logQueryDto.getContext ());
        }

        if (Objects.nonNull (logQueryDto.getBeginTime ())&&Objects.nonNull (logQueryDto.getEndTime ())){
            entityWrapper.gt ("ctime",logQueryDto.getBeginTime ());
            entityWrapper.lt ("ctime",logQueryDto.getEndTime ());
        }



        Page<Cabinet2Log> page = new Page<> ();
        page.setSize (pageSize);
        page.setCurrent (current);

        page = selectPage (page,entityWrapper);

        return  page;
    }


}
