package com.gizwits.lease.questionrecord.service;

import com.gizwits.lease.questionrecord.entity.QuestionRecord;

import java.util.List;

/**
 * @Title: QuestionRecordService
 * @Description: 问题类型Service
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/6 17:16
 */
public interface QuestionRecordService {

    /**
     * 获取所有的类型
     * @return
     */
    List<QuestionRecord> getAllQuestion();


    /**
     * 根据问题ID获取文章类型。
     * @param questionId
     * @return
     */
    Object getContentByQuestionId(Integer questionId);


    /**
     * 根据用户ID获取对应的用户信息
     * @param id
     * @return
     */
    Object getUdeskCustomInfoByUserId(Integer id);


}
