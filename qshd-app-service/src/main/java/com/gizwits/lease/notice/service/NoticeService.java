package com.gizwits.lease.notice.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.notice.dto.*;
import com.gizwits.lease.notice.entity.Notice;

import java.util.List;

/**
 * <p>
 * 公告 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-01-28
 */
public interface NoticeService extends IService<Notice > {

    /**
     * 返回当前时段公告
     * @return
     */
    Page<NoticeDto> getNotice(Pageable<NoticePageQueryDto> pageable);

    /**
     * 分页接口
     * @param pageable
     * @return
     */
    Page<NoticePageDto> pageList(Pageable<NoticePageQueryDto> pageable);

    /**
     * 新增接口
     * @param noticeAddDto
     * @return
     */
    boolean addNotice(NoticeAddDto noticeAddDto);

    /**
     * 新增接口
     * @param
     * @return
     */
    boolean updateNotice(NoticeUpdateDto noticeUpdateDto);

    /**
     * 删除接口
     * @param id
     * @return
     */
    boolean deleteNotice(Integer id);

    /**
     * 返回公告详情
     * @return
     */
    NoticeDto getNoticeDetail(Integer noticeId);

}
