package com.gizwits.lease.notice.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.notice.dto.NoticeDto;
import com.gizwits.lease.notice.dto.NoticePageDto;
import com.gizwits.lease.notice.dto.NoticePageQueryDto;
import com.gizwits.lease.notice.entity.Notice;
import com.gizwits.lease.operator.entity.OperatorExt;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
  * 公告信息 Mapper 接口
 * </p>
 *
 * @author zsy
 * @since 2019-01-28
 */
public interface NoticeDao extends BaseMapper<Notice> {

    /**
     * 返回小程序公告,包括 发布中 与 已过期且expired_type = 0
     * @return
     */
    List<NoticeDto> getNotice(@Param("start") int start,@Param("size")int size);

    /**
     * 小程序分页
     * @param pageable
     * @param noticePageQueryDto
     * @return
     */
    List<NoticePageDto> pageList(Pageable<NoticePageQueryDto> pageable, NoticePageQueryDto noticePageQueryDto);

    /**小程序首页的公告*/
    NoticeDto getNoticeDto(@Param("displayType")Integer displayType);

    /**
     * 取分页总条数
     * @return
     */
    Integer countNotice();

}