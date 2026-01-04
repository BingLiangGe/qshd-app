package com.gizwits.lease.integral.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.integral.TitleService;
import com.gizwits.lease.integral.dao.TitleDao;
import com.gizwits.lease.integral.dto.TitleQueryDto;
import com.gizwits.lease.integral.entity.Title;
import com.gizwits.lease.util.PageUtil;
import io.swagger.models.auth.In;
import org.omg.CORBA.TIMEOUT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 用户积分等级 业务实现类
 */
@Service
public class TitleServiceImpl extends ServiceImpl<TitleDao,Title> implements TitleService {

    @Autowired
    private TitleDao titleDao;

    @Override
    public Page<Title> pageList(Pageable<TitleQueryDto> pageable) {
        List<Title> list = titleDao.selectList(new EntityWrapper<>());
        return PageUtil.buildPageData(pageable,list,list.size());
    }

    @Override
    public boolean edit(Title title) {
        Integer max = title.getMaximum();   //最大值
        Integer min = title.getMinimum();   //最小值
        if(max < min){
            LeaseException.throwSystemException(LeaseExceEnums.RULE_CONFLICT);
        }
        List<Title> list = new ArrayList<>();
        list = selectList(new EntityWrapper<Title>().ne("id",title.getId()));
        for(Title tt : list){
            if(min <= tt.getMaximum() && max >= tt.getMinimum()){
                LeaseException.throwSystemException(LeaseExceEnums.RULE_CONFLICT);
            }
            if(title.getLevel().equals(tt.getLevel())){
                LeaseException.throwSystemException(LeaseExceEnums.LEVEL_DUPLICATION);
            }
        }
        titleDao.updateById(title);
        return true;
    }

    @Override
    public boolean add(Title title) {
        Integer max = title.getMaximum();   //最大值
        Integer min = title.getMinimum();   //最小值
        if(max < min){
            LeaseException.throwSystemException(LeaseExceEnums.RULE_CONFLICT);
        }
        List<Title> list = new ArrayList<>();
        list = selectList(new EntityWrapper<Title>());
        for(Title tt : list){
            if(min <= tt.getMaximum() && max >= tt.getMinimum()){
                LeaseException.throwSystemException(LeaseExceEnums.RULE_CONFLICT);
            }
            if(title.getLevel().equals(tt.getLevel())){
                LeaseException.throwSystemException(LeaseExceEnums.LEVEL_DUPLICATION);
            }
        }
        titleDao.insert(title);
        return true;
    }
}
