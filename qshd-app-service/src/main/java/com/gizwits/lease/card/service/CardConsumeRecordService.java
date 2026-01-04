package com.gizwits.lease.card.service;

import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.CardConsumeRecord;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.user.entity.User;

/**
 * <p>
 * 卡券使用次数记录 服务类
 * </p>
 *
 * @author ${author}
 * @since 2018-02-08
 */
public interface CardConsumeRecordService extends IService<CardConsumeRecord> {

    /**
     * 记录用户使用卡券次数，不能超出卡券的可领取数量
     */
    void saveUserConsumeCardRecord(User user, Card card);

    /**
     * 撤销卡券使用
     */
    void rollbackCardConsumption(Integer userId, String cardId);

    /**
     * 用户是否能使用卡券，不能超出卡券的可领取数量
     */
    boolean canUserConsumeCard(User user, Card card);
}
