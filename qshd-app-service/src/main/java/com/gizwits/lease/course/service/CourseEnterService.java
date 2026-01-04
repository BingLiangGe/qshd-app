package com.gizwits.lease.course.service;

import com.gizwits.lease.course.entity.CourseEnter;
import com.baomidou.mybatisplus.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author jw
 * @since 2020-04-29
 */
public interface CourseEnterService extends IService<CourseEnter> {

    /**
     * 获取教程入口
     * @return
     */
    CourseEnter getCourseEnter();
	
}
