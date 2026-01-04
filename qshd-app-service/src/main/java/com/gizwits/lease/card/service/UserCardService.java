package com.gizwits.lease.card.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.UserCard;
import com.gizwits.lease.enums.UserCardStatus;
import com.gizwits.lease.user.entity.User;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 用户的卡券 服务类
 * </p>
 *
 * @author ${author}
 * @since 2018-01-23
 */
public interface UserCardService extends IService<UserCard> {
    /**
     * 用户领取卡券
     */
    void receiveCardInApp(User user, Card card, String code, Date receivedTime);

    /**
     * 保存微信用户的卡券
     */
    void saveWxUserCard(User user, Card card, String code);

    /**
     * 查询用户的卡券
     */
    UserCard getUserCard(Integer userId, String cardId, String code);

    /**
     * 更新用户的卡券状态为已使用
     */
    void updateUserCardStatusToConsumed(User user, Card card, String code);

    /**
     * 更新用户的卡券状态为已失效
     */
    void updateCardStatusToInvalid(User user, String cardId, String code);
    void asyncUpdateCardStatusToInvalid(User user, String cardId, String code);

    /**
     * 撤销卡券使用
     */
    void rollbackCardConsumption(Integer userId, String cardId, String code);

    /**
     * 查询用户未使用的卡券
     */
    List<UserCard> getUserCardList(User user, UserCardStatus status);

    /**
     * 查询用户微信领取的卡券（可用的）
     */
    List<UserCard> getUserWxCardList(User user, UserCardStatus status);
}
