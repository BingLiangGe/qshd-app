package com.gizwits.lease.card.service;

import com.gizwits.lease.card.entity.CardEvent;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.user.entity.User;

import java.util.Date;

/**
 * <p>
 * 微信卡券领取事件 服务类
 * </p>
 *
 * @author ${author}
 * @since 2018-03-15
 */
public interface CardEventService extends IService<CardEvent> {

    /**
     * 查询用户领取卡券时间
     */
	Date getReceivedTime(User user, String cardId, String code);

}
