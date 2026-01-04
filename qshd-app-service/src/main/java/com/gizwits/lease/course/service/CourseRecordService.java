package com.gizwits.lease.course.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.course.entity.CourseRecord;
import com.gizwits.lease.course.entity.dto.CourseRecordDetailDto;
import com.gizwits.lease.course.entity.dto.CourseRecordDto;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author jw
 * @since 2020-05-06
 */
public interface CourseRecordService extends IService<CourseRecord> {

    /**
     * 获取置顶教程问题
     * @param type
     * @return
     */
    List<CourseRecord> getTopCourseRecord(Integer type);

    /**
     * 获取分页列表
     * @param courseRecordPageable
     * @return
     */
    Page<CourseRecord> getCourseRecordList(Pageable<CourseRecord> courseRecordPageable);

    /**
     * 获取教程问题详情
     * @param id
     * @return
     */
    CourseRecordDetailDto getCourseRecordDetail(Integer id);

    /**
     * 新增或更新教程问题
     * @param courseRecordDetailDto
     */
    void insertOrUpdate(CourseRecordDetailDto courseRecordDetailDto);

    /**
     * 删除教程问题
     * @param id
     */
    void delete(Integer id);

    /**
     * 置顶或撤顶教程问题
     * @param id
     * @param isTop
     */
    void updateIsTop(Integer id, Integer isTop);

    /**
     * 根据问题ID获取内容
     * @param id
     * @return
     */
    List<CourseRecordDto> getContentByQuestionId(Integer id);


    /**
     *  更新文章内容状态
     * @param courseRecordDetailDto
     */
    void updateCourseRecordStatus(CourseRecordDetailDto courseRecordDetailDto);
}
