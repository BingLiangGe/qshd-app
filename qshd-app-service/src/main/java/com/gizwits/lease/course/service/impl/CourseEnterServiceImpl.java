package com.gizwits.lease.course.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.course.entity.CourseEnter;
import com.gizwits.lease.course.dao.CourseEnterDao;
import com.gizwits.lease.course.service.CourseEnterService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jw
 * @since 2020-04-29
 */
@Service
public class CourseEnterServiceImpl extends ServiceImpl<CourseEnterDao, CourseEnter> implements CourseEnterService {

    @Override
    public CourseEnter getCourseEnter() {
        CourseEnter courseEnter = selectOne(new EntityWrapper<CourseEnter>()
                .eq("status", 1)
                .orderBy("utime", false));
        return courseEnter;
    }
}
