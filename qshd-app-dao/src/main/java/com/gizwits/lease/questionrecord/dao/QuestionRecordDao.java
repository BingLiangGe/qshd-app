package com.gizwits.lease.questionrecord.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.questionrecord.entity.QuestionRecord;
import org.apache.ibatis.annotations.Param;


/**
 * @Title: QuestionRecordDao
 * @Description: 问题类型Dao
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/6 17:05
 */
public interface QuestionRecordDao extends BaseMapper<QuestionRecord> {

    /**
     * 根据用户ID获取用户访问信息列表
     * @param userId
     * @return
     */
    Object getUdeskCustomInfoByUserId(@Param("userId") Integer userId);
}
