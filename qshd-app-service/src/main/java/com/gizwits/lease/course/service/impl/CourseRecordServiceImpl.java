package com.gizwits.lease.course.service.impl;

import com.baomidou.mybatisplus.enums.SqlLike;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.WebUtils;
import com.gizwits.lease.course.dao.CourseRecordDao;
import com.gizwits.lease.course.entity.CourseRecord;
import com.gizwits.lease.course.entity.CourseUserRecord;
import com.gizwits.lease.course.entity.dto.CourseRecordDetailDto;
import com.gizwits.lease.course.entity.dto.CourseRecordDto;
import com.gizwits.lease.course.service.CourseRecordService;
import com.gizwits.lease.course.service.CourseUserRecordService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Title: CourseRecordServiceImpl
 * @Description: 文章内容Service
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/9 11:43
 */
@Service
public class CourseRecordServiceImpl extends ServiceImpl<CourseRecordDao, CourseRecord> implements CourseRecordService {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseUserRecordService courseUserRecordService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CourseRecordDao courseRecordDao;

    @Override
    public List<CourseRecord> getTopCourseRecord(Integer type) {
        List<CourseRecord> courseRecordList = selectList(new EntityWrapper<CourseRecord>()
                .eq("type", type)
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("is_top", 1)
                .orderBy("top_time", false)
                .last("LIMIT 5"));
        return courseRecordList;
    }

    @Override
    public Page<CourseRecord> getCourseRecordList(Pageable<CourseRecord> courseRecordPageable) {
        if(courseRecordPageable.getCurrent() < 1){
            courseRecordPageable.setCurrent(1);
        }
        Page<CourseRecord> page = new Page<CourseRecord>();
        page.setCurrent(courseRecordPageable.getCurrent());
        page.setSize(courseRecordPageable.getSize());

        //查询条件
        EntityWrapper<CourseRecord> wrapper = new EntityWrapper<CourseRecord>();
        wrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        CourseRecord query = courseRecordPageable.getQuery();
        if(Objects.nonNull(query)){
            if(Objects.nonNull(query.getType())){
                wrapper.eq("type", query.getType());
            }
            if(StringUtils.isNotEmpty(query.getTitle())){
                wrapper.like("title", query.getTitle(), SqlLike.DEFAULT);
            }
            if(Objects.nonNull(query.getIsTop())){
                wrapper.eq("is_top", query.getIsTop());
            }
        }
        if(StringUtils.isNotEmpty(courseRecordPageable.getOrderByField())){
            wrapper.orderBy(courseRecordPageable.getOrderByField(),false);
        }else{
            wrapper.orderBy("utime",false);
        }

        Page<CourseRecord> pageList = selectPage(page, wrapper);
        return pageList;
    }

    @Override
    public CourseRecordDetailDto getCourseRecordDetail(Integer id) {
        CourseRecord courseRecord = selectById(id);

        CourseRecordDetailDto courseRecordDetailDto = new CourseRecordDetailDto();
        BeanUtils.copyProperties(courseRecord, courseRecordDetailDto);

        User user = redisService.getAppUser(WebUtils.getHeader(Constants.TOKEN_HEADER_NAME));
        if(Objects.nonNull(user)){
            user = userService.selectById(user.getId());
            if(Objects.nonNull(user)){
                CourseUserRecord courseUserRecord = courseUserRecordService.selectOne(new EntityWrapper<CourseUserRecord>()
                        .eq("course_record_id", courseRecord.getId())
                        .eq("user_id", user.getId())
                        .orderBy("utime", false));

                //CourseRecordDetailDto状态  0 未配置  1 未解决  2 已解决
                if(Objects.isNull(courseUserRecord)){
                    courseRecordDetailDto.setStatus(0);
                }else{
                    //CourseUserRecord状态  0 未解决  1 已解决
                    if(courseUserRecord.getStatus()==0){
                        courseRecordDetailDto.setStatus(1);
                    }else if(courseUserRecord.getStatus()==1){
                        courseRecordDetailDto.setStatus(2);
                    }else{
                        courseRecordDetailDto.setStatus(0);
                    }
                }
            }else{
                courseRecordDetailDto.setStatus(0);
            }
        }else{
            courseRecordDetailDto.setStatus(0);
        }

        courseRecord.setCount(courseRecord.getCount()+1);
        updateById(courseRecord);

        return courseRecordDetailDto;
    }

    @Override
    public void updateCourseRecordStatus(CourseRecordDetailDto courseRecordDetailDto) {
        User user = userService.getCurrentUser();
        CourseRecord courseRecord = selectById(courseRecordDetailDto.getId());

        CourseUserRecord courseUserRecord = courseUserRecordService.selectOne(new EntityWrapper<CourseUserRecord>()
                .eq("course_record_id", courseRecord.getId())
                .eq("user_id", user.getId())
                .orderBy("utime", false));
        //CourseRecordDetailDto状态  0 未配置  1 未解决  2 已解决
        Date date = new Date();
        Integer status = courseRecordDetailDto.getStatus();
        if(status==0){
            if(Objects.nonNull(courseUserRecord)){
                //CourseUserRecord状态  0 未解决  1 已解决
                if(courseUserRecord.getStatus()==0){
                    courseRecord.setUnsettled(courseRecord.getUnsettled() - 1);
                    //点击量
                    courseRecord.setTrafficCount(courseRecord.getTrafficCount()+1);
                }else{
                    courseRecord.setSettled(courseRecord.getSettled() - 1);
                    //点击量
                    courseRecord.setTrafficCount(courseRecord.getTrafficCount()+1);
                }
//                courseRecord.setUtime(date);
                updateById(courseRecord);

                courseUserRecordService.delete(new EntityWrapper<CourseUserRecord>().eq("course_record_id", courseRecord.getId()).eq("user_id", user.getId()));
            }
        }else if(status==1){
            if(Objects.nonNull(courseUserRecord)){
                if(courseUserRecord.getStatus()!=0){
                    courseRecord.setUnsettled(courseRecord.getUnsettled() + 1);
                    courseRecord.setSettled(courseRecord.getSettled() - 1);
                    //点击量
                    courseRecord.setTrafficCount(courseRecord.getTrafficCount()+1);
//                    courseRecord.setUtime(date);
                    updateById(courseRecord);

                    courseUserRecord.setStatus(0);
                    courseUserRecord.setUtime(date);
                    courseUserRecordService.updateById(courseUserRecord);
                }
            }else{
                courseRecord.setUnsettled(courseRecord.getUnsettled() + 1);
                //点击量
                courseRecord.setTrafficCount(courseRecord.getTrafficCount()+1);

//                courseRecord.setUtime(date);
                updateById(courseRecord);

                courseUserRecord = new CourseUserRecord();
                courseUserRecord.setCourseRecordId(courseRecord.getId());
                courseUserRecord.setUserId(user.getId());
                courseUserRecord.setCtime(date);
                courseUserRecord.setUtime(date);
                courseUserRecord.setStatus(0);
                courseUserRecordService.insert(courseUserRecord);
            }
        }else if(status==2){
            if(Objects.nonNull(courseUserRecord)){
                if(courseUserRecord.getStatus()!=1){
                    courseRecord.setUnsettled(courseRecord.getUnsettled() - 1);
                    courseRecord.setSettled(courseRecord.getSettled() + 1);
                    //点击量
                    courseRecord.setTrafficCount(courseRecord.getTrafficCount()+1);
//                    courseRecord.setUtime(date);
                    updateById(courseRecord);

                    courseUserRecord.setStatus(1);
                    courseUserRecord.setUtime(date);
                    courseUserRecordService.updateById(courseUserRecord);
                }
            }else{
                courseRecord.setSettled(courseRecord.getSettled() + 1);
                //点击量
                courseRecord.setTrafficCount(courseRecord.getTrafficCount()+1);
//                courseRecord.setUtime(date);
                updateById(courseRecord);

                courseUserRecord = new CourseUserRecord();
                courseUserRecord.setCourseRecordId(courseRecord.getId());
                courseUserRecord.setUserId(user.getId());
                courseUserRecord.setCtime(date);
                courseUserRecord.setUtime(date);
                courseUserRecord.setStatus(1);
                courseUserRecordService.insert(courseUserRecord);
            }
        }else{
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

    }

    @Override
    public void insertOrUpdate(CourseRecordDetailDto courseRecordDetailDto) {
        SysUser sysUser = sysUserService.getCurrentUser();
        Integer id = courseRecordDetailDto.getId();
        CourseRecord courseRecord = new CourseRecord();
        Date date = new Date();
        if(Objects.nonNull(id)){
            selectById(id);
            courseRecord.setUtime(date);
        }else{
            courseRecord.setUtime(date);
            courseRecord.setCtime(date);
        }

        BeanUtils.copyProperties(courseRecordDetailDto, courseRecord, new String[]{"ctime","utime","status"});
        courseRecord.setSysUserId(sysUser.getId());
        courseRecord.setSysUserName(sysUser.getUsername());
        insertOrUpdate(courseRecord);
    }

    @Override
    public void delete(Integer id) {
        SysUser sysUser = sysUserService.getCurrentUser();
        CourseRecord courseRecord = selectById(id);

        courseRecord.setIsDeleted(DeleteStatus.DELETED.getCode());
        courseRecord.setUtime(new Date());
        courseRecord.setSysUserId(sysUser.getId());
        courseRecord.setSysUserName(sysUser.getUsername());
        updateById(courseRecord);
    }

    @Override
    public void updateIsTop(Integer id, Integer isTop) {
        CourseRecord courseRecord = selectById(id);

        //是否置顶  0 未置顶  1 置顶
        if(isTop==0){
            if(courseRecord.getIsTop()!=0){
                courseRecord.setIsTop(0);
                courseRecord.setTopTime(null);
            }
        }else{
            if(courseRecord.getIsTop()!=1){
                courseRecord.setIsTop(1);
                courseRecord.setTopTime(new Date());
            }
        }
        updateAllColumnById(courseRecord);
    }

    @Override
    public List<CourseRecordDto> getContentByQuestionId(Integer id) {
        return courseRecordDao.getContentByQuestionId(id);
    }

    public CourseRecord selectById(Integer id){
        CourseRecord courseRecord = selectOne(new EntityWrapper<CourseRecord>()
                .eq("id", id)
                .eq("is_deleted", DeleteStatus.NOT_DELETED));
        if(Objects.isNull(courseRecord)){
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        return courseRecord;
    }

}
