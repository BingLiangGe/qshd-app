package com.gizwits.lease.notice.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.enums.NoticeDisplayType;
import com.gizwits.lease.enums.NoticeType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.notice.dao.NoticeDao;
import com.gizwits.lease.notice.dto.*;
import com.gizwits.lease.notice.entity.Notice;
import com.gizwits.lease.notice.service.NoticeService;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 公告 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-01-28
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeDao, Notice> implements NoticeService {


    @Autowired
    private NoticeDao noticeDao;

    @Autowired
    private SysUserService sysUserService;

    @Override
    public Page<NoticeDto> getNotice(Pageable<NoticePageQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        List<NoticeDto> noticeByCity = new ArrayList<>();
        if(pageable.getSize() <= 1){  //首页只请求一条
            NoticeDto noticeDto = noticeDao.getNoticeDto(NoticeDisplayType.DISPLAY.getCode());
            //如果没有设置显示首页的，则按发布时间取倒叙第一条
//            if(Objects.isNull(noticeDto)){
//                noticeDto = noticeDao.getNoticeDto(NoticeDisplayType.NOT_DISPLAY.getCode());
//            }
            noticeByCity.add(noticeDto);
            return PageUtil.buildPageData(pageable, noticeByCity, pageable.getTotal());
        } else { //请求列表
            //计算第一条数据位置
            int curr = pageable.getCurrent();

            if(curr == 1 || curr == 0){
                pageable.setCurrent(0);
            } else {
                pageable.setCurrent((curr - 1) * pageable.getSize());
            }
            noticeByCity = noticeDao.getNotice(pageable.getCurrent(),pageable.getSize());
            int total = noticeDao.countNotice();
            Page<NoticeDto> noticeDtoPage = PageUtil.buildPageData(pageable, noticeByCity, total);
            if(current != 1){
                noticeDtoPage.setCurrent(current);
                noticeDtoPage.setSize(size);
            }
            return noticeDtoPage;
        }
    }

    @Override
    public Page<NoticePageDto> pageList(Pageable<NoticePageQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        List<NoticePageDto> noticePageDtos = noticeDao.pageList(pageable, pageable.getQuery());
        Notice notice = new Notice();
        boolean flag = true;
        for(NoticePageDto noticePageDto : noticePageDtos){
            //如果已经有一条在首页显示的数据，则后面数据全部设置为不在首页显示
           /* if(flag && NoticeType.RELEASED.getCode().equals(noticePageDto.getStat()) && "0".equals(noticePageDto.getDisplayType()+"")){
                flag = false;
            } else {
                noticePageDto.setDisplayType(1);
            }*/
            //已失效、已过期、已下架均不用做状态变更，跳过
            if(NoticeType.FAILURE.getCode().equals(noticePageDto.getStat()) || NoticeType.EXCEED.getCode().equals(noticePageDto.getStat())
                    || NoticeType.UNDERCARRIAGE.getCode().equals(noticePageDto.getStat())){
                continue;
            }
            notice.setId(noticePageDto.getId());
            //发布中-->已过期
            if (Objects.equals(noticePageDto.getStat(),NoticeType.RELEASED.getCode()) && noticePageDto.getEndTime().before(new Date())) {
                //更新noticePageDto
                noticePageDto.setStat(NoticeType.EXCEED.getCode());
                notice.setStat(NoticeType.EXCEED.getCode());
                notice.setUtime(new Date());
                updateById(notice);
            } else if (Objects.equals(noticePageDto.getStat(),NoticeType.UNPUBISHED.getCode()) && noticePageDto.getReleaseTime().before(new Date())) { //待发布-->发布中
                //更新noticePageDto
                noticePageDto.setStat(NoticeType.RELEASED.getCode());
                notice.setStat(NoticeType.RELEASED.getCode());
                notice.setUtime(new Date());
                updateById(notice);
            }
        }
        Page<NoticePageDto> noticePageDtoPage = PageUtil.buildPageData(pageable, noticePageDtos, pageable.getTotal());
        if(current != 1){
            noticePageDtoPage.setCurrent(current);
            noticePageDtoPage.setSize(size);
        }
        return noticePageDtoPage;
    }

    @Override
    public boolean addNotice(NoticeAddDto noticeAddDto) {
        if(Objects.isNull(noticeAddDto)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Date nowTime = new Date();
        if(noticeAddDto.getEndTime().before(nowTime) || noticeAddDto.getEndTime().before(noticeAddDto.getReleaseTime())){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR,"公告结束时间必须大于当前时间！");
        }
        Notice notice = new Notice();
        notice.setCtime(new Date());
        notice.setUtime(new Date());
        notice.setReleaseTime(noticeAddDto.getReleaseTime());
        notice.setEndTime(noticeAddDto.getEndTime());
        notice.setTitle(noticeAddDto.getTitle());
        notice.setNoticeDetail(noticeAddDto.getNoticeDetail());
        SysUser sysUser = sysUserService.getCurrentUser();
        notice.setUsername(sysUser.getUsername());
        notice.setSysUserId(sysUser.getId());
        notice.setExpiredType(noticeAddDto.getExpiredType());
        notice.setDisplayType(noticeAddDto.getDisplayType());
        if((noticeAddDto.getReleaseTime().before(new Date()) && noticeAddDto.getEndTime().after(new Date())) ||
                noticeAddDto.getReleaseTime().getTime() == new Date().getTime()) { //发布中
            notice.setStat(NoticeType.RELEASED.getCode());
        } else if(noticeAddDto.getReleaseTime().after(new Date())) { //待发布
            notice.setStat(NoticeType.UNPUBISHED.getCode());
        } else { //已过期
            notice.setStat(NoticeType.FAILURE.getCode());
            //如果创建时就过期，则不在小程序显示
            notice.setExpiredType(1);
        }
        return insert(notice);
    }

    @Override
    public boolean updateNotice(NoticeUpdateDto noticeUpdateDto) {
        if(Objects.isNull(noticeUpdateDto)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Date nowTime = new Date();
        if(noticeUpdateDto.getEndTime().before(nowTime) || noticeUpdateDto.getEndTime().before(noticeUpdateDto.getReleaseTime())){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR,"公告结束时间必须大于当前时间！");
        }
        //根据公告id查询公告
        Notice oldNotice = selectOne(new EntityWrapper<Notice>().eq("id", noticeUpdateDto.getId()));
        if(Objects.isNull(oldNotice)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR,"，公告不存在！");
        }
        Date nowDate = new Date();
        //已过期和已下架的公告，编辑后，插入一条新数据
        if(NoticeType.EXCEED.getCode().equals(oldNotice.getStat()) || NoticeType.UNDERCARRIAGE.getCode().equals(oldNotice.getStat())){
            Notice notice = new Notice();
            notice.setCtime(nowDate);
            notice.setUtime(nowDate);
            notice.setReleaseTime(noticeUpdateDto.getReleaseTime());
            notice.setTitle(noticeUpdateDto.getTitle());
            notice.setEndTime(noticeUpdateDto.getEndTime());
            notice.setNoticeDetail(noticeUpdateDto.getNoticeDetail());
            SysUser sysUser = sysUserService.getCurrentUser();
            notice.setUsername(sysUser.getUsername());
            notice.setSysUserId(sysUser.getId());
            notice.setExpiredType(noticeUpdateDto.getExpiredType());
            notice.setDisplayType(noticeUpdateDto.getDisplayType());
            if((noticeUpdateDto.getReleaseTime().before(nowDate) && noticeUpdateDto.getEndTime().after(nowDate)) ||
                    noticeUpdateDto.getReleaseTime().getTime() == new Date().getTime()) { //发布中
                notice.setStat(NoticeType.RELEASED.getCode());
            } else if(noticeUpdateDto.getReleaseTime().after(new Date())) { //待发布
                notice.setStat(NoticeType.UNPUBISHED.getCode());
            } else { //已失效
                notice.setStat(NoticeType.FAILURE.getCode());
            }
            return insert(notice);
        } else {
            Notice notice = new Notice();
            notice.setId(noticeUpdateDto.getId());
            notice.setUtime(nowDate);
            notice.setReleaseTime(noticeUpdateDto.getReleaseTime());
            notice.setTitle(noticeUpdateDto.getTitle());
            notice.setEndTime(noticeUpdateDto.getEndTime());
            notice.setNoticeDetail(noticeUpdateDto.getNoticeDetail());
            notice.setDisplayType(noticeUpdateDto.getDisplayType());
            notice.setExpiredType(noticeUpdateDto.getExpiredType());
            if((noticeUpdateDto.getReleaseTime().before(nowDate) && noticeUpdateDto.getEndTime().after(nowDate)) ||
                    noticeUpdateDto.getReleaseTime().getTime() == new Date().getTime()) { //进行中
                notice.setStat(NoticeType.RELEASED.getCode());
            } else if(noticeUpdateDto.getReleaseTime().after(nowDate)) { //待发布
                notice.setStat(NoticeType.UNPUBISHED.getCode());
            } else { //已失效
                notice.setStat(NoticeType.FAILURE.getCode());
            }
            return updateById(notice);
        }
    }

    @Override
    public boolean deleteNotice(Integer id) {
        if(id <= 0){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        Notice notice = new Notice();
        notice.setId(id);
        notice.setUtime(new Date());
        Notice oldNotice = selectOne(new EntityWrapper<Notice>().eq("id", id));
        if(Objects.isNull(oldNotice)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR,"，公告不存在！");
        }
        //待发布公告，取消，设置已失效
        if(NoticeType.UNPUBISHED.getCode().equals(oldNotice.getStat())){
            notice.setStat(NoticeType.FAILURE.getCode());
        } else {
            notice.setStat(NoticeType.UNDERCARRIAGE.getCode());
        }
        return updateById(notice);
    }

    @Override
    public NoticeDto getNoticeDetail(Integer noticeId) {
        Notice notice = selectOne(new EntityWrapper<Notice>().eq("id", noticeId));
        NoticeDto dto = new NoticeDto();
        BeanUtils.copyProperties(notice, dto);
        return dto;
    }
}
