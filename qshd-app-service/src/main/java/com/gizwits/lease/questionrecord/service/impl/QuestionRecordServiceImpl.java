package com.gizwits.lease.questionrecord.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.course.dao.CourseRecordDao;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.questionrecord.dao.QuestionRecordDao;
import com.gizwits.lease.questionrecord.entity.QuestionRecord;
import com.gizwits.lease.questionrecord.entity.dto.QuestionRecordDto;
import com.gizwits.lease.questionrecord.service.QuestionRecordService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.service.UserService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Title: QuestionRecordServiceImpl
 * @Description: 客服问题类型服务实现类
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/6 17:18
 */
@Service
public class QuestionRecordServiceImpl extends ServiceImpl<QuestionRecordDao, QuestionRecord> implements QuestionRecordService {

    @Autowired
    private CourseRecordDao courseRecordDao;

    @Autowired
    private QuestionRecordDao questionRecordDao;

    @Override
    public List<QuestionRecord> getAllQuestion() {
        List<QuestionRecord> allQuestionRecord = selectList(new EntityWrapper<QuestionRecord>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        return allQuestionRecord;
    }

    @Override
    public Object getContentByQuestionId(Integer questionId) {
        if (Objects.isNull(questionId)) {
            return false;
        }
        return courseRecordDao.getContentByQuestionId(questionId);
    }

    @Override
    public Object getUdeskCustomInfoByUserId(Integer userId) {
        if (Objects.isNull(userId)) {
            return false;
        }
        return questionRecordDao.getUdeskCustomInfoByUserId(userId);
    }
}
