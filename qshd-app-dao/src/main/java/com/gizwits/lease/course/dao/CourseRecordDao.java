package com.gizwits.lease.course.dao;

import com.gizwits.lease.course.entity.CourseRecord;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.course.entity.dto.CourseRecordDetailDto;
import com.gizwits.lease.course.entity.dto.CourseRecordDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  *  Mapper 接口
 * </p>
 *
 * @author jw
 * @since 2020-05-06
 */
public interface CourseRecordDao extends BaseMapper<CourseRecord> {


    /**
     * 根据问题ID获取文章类型。
     * @param id
     * @return
     */
    List<CourseRecordDto> getContentByQuestionId(@Param("id") Integer id);

}