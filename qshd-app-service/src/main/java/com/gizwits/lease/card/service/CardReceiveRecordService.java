package com.gizwits.lease.card.service;

import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.CardReceiveRecord;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.user.entity.User;

/**
 * <p>
 * 卡券领取次数记录 服务类
 * </p>
 *
 * @author ${author}
 * @since 2018-02-06
 */
public interface CardReceiveRecordService extends IService<CardReceiveRecord> {
    /**
     * 记录用户领取卡券次数（超出可领取数量则抛出异常）
     */
	void saveUserReceiveCardRecord(User user, Card card);

    /**
     * 查询用户领取卡券次数
     */
	int getUserReceivedCardCount(User user, Card card);
}
