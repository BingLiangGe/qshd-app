package com.gizwits.lease.card.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.card.dao.UserCardDao;
import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.UserCard;
import com.gizwits.lease.card.service.CardConsumeRecordService;
import com.gizwits.lease.card.service.CardEventService;
import com.gizwits.lease.card.service.CardReceiveRecordService;
import com.gizwits.lease.card.service.UserCardService;
import com.gizwits.lease.enums.CardChannel;
import com.gizwits.lease.enums.UserCardStatus;
import com.gizwits.lease.enums.WxCardDateType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.util.DateUtil;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户的卡券 服务实现类
 * </p>
 *
 * @author ${author}
 * @since 2018-01-23
 */
@Service
public class UserCardServiceImpl extends ServiceImpl<UserCardDao, UserCard> implements UserCardService {

    private static final Logger logger = LoggerFactory.getLogger("CARD_LOGGER");

    @Autowired
    private CardReceiveRecordService cardReceiveRecordService;

    @Autowired
    private CardConsumeRecordService cardConsumeRecordService;

    @Autowired
    private CardEventService cardEventService;

    @Override
    @Transactional
    public void receiveCardInApp(User user, Card card, String code, Date receivedTime) {

        cardReceiveRecordService.saveUserReceiveCardRecord(user, card);

        UserCard userCard = new UserCard();
        userCard.setCtime(receivedTime);
        userCard.setUserId(user.getId());
        userCard.setCardId(card.getCardId());
        userCard.setCode(code);
        userCard.setReceiveChannel(CardChannel.APP.getCode());
        userCard.setStatus(UserCardStatus.NORMAL.getCode());
        userCard.setReceivedTime(receivedTime);

        UserCard beginAndEndTime = calculateCardBeginAndEndTime(card, receivedTime);
        if (beginAndEndTime != null) {
            userCard.setBeginTime(beginAndEndTime.getBeginTime());
            userCard.setEndTime(beginAndEndTime.getEndTime());
        }

        insert(userCard);
    }

    @Override
    @Transactional
    public void saveWxUserCard(User user, Card card, String code) {
        UserCard existUserCard = getUserCard(user.getId(), card.getCardId(), code);
        if (existUserCard == null) {
            UserCard userCard = new UserCard();
            userCard.setCtime(new Date());
            userCard.setUserId(user.getId());
            userCard.setCardId(card.getCardId());
            userCard.setCode(code);
            userCard.setReceiveChannel(CardChannel.WECHAT.getCode());
            userCard.setStatus(UserCardStatus.NORMAL.getCode());

            // 领取时间
            Date receivedTime = cardEventService.getReceivedTime(user, card.getCardId(), code);

            UserCard beginAndEndTime = calculateCardBeginAndEndTime(card, receivedTime);
            if (beginAndEndTime != null) {
                userCard.setBeginTime(beginAndEndTime.getBeginTime());
                userCard.setEndTime(beginAndEndTime.getEndTime());
            }

            try {
                cardReceiveRecordService.saveUserReceiveCardRecord(user, card);
                boolean result = insert(userCard);
                if (!result) {
                    logger.error("insert wx user card fail card_id {} code {} userId {}", userCard.getCardId(), userCard.getCode(), userCard.getUserId());
                }
            } catch (Exception e) {
                logger.error("save wx user card exception", e);
            }

        } else {
            if (!existUserCard.getReceiveChannel().equals(CardChannel.WECHAT.getCode())) {
                logger.error("wx user card {} code {} conflict with app card code", existUserCard.getCardId(), existUserCard.getCode());
            } else {
                // 微信用户卡券已保存
                logger.info("wx user card {} code {} exist", existUserCard.getCardId(), existUserCard.getCode());

                if (!Objects.equals(existUserCard.getStatus(), UserCardStatus.NORMAL.getCode())) {
                    logger.warn("wx user card {} code {} status not available but still can get from wx api", existUserCard.getCardId(), existUserCard.getCode());
                }

                // 补充领取时间，更新卡券有效期
                if (existUserCard.getReceivedTime() == null) {
                    Date receivedTime = cardEventService.getReceivedTime(user, card.getCardId(), code);
                    if (receivedTime != null) {
                        UserCard beginAndEndTime = calculateCardBeginAndEndTime(card, receivedTime);
                        if (beginAndEndTime != null) {

                            UserCard userCardForUpdateTime = new UserCard();
                            userCardForUpdateTime.setId(existUserCard.getId());
                            userCardForUpdateTime.setBeginTime(beginAndEndTime.getBeginTime());
                            userCardForUpdateTime.setEndTime(beginAndEndTime.getEndTime());
                            updateById(userCardForUpdateTime);
                        }
                    }
                }
            }
        }
    }

    @Override
    public UserCard getUserCard(Integer userId, String cardId, String code) {
        Wrapper wrapper = new EntityWrapper<>();
        wrapper.eq("user_id", userId)
                .eq("card_id", cardId)
                .eq("code", code);
        return selectOne(wrapper);
    }

    @Override
    @Transactional
    public void updateUserCardStatusToConsumed(User user, Card card, String code) {
        Wrapper wrapper = new EntityWrapper<>();
        wrapper.eq("user_id", user.getId())
                .eq("card_id", card.getCardId())
                .eq("code", code)
                .eq("status", UserCardStatus.NORMAL.getCode());
        UserCard cardForUpdate = new UserCard();
        cardForUpdate.setStatus(UserCardStatus.CONSUMED.getCode());
        cardForUpdate.setConsumedTime(new Date());
        boolean result = update(cardForUpdate, wrapper);
        if (!result) {
            LeaseException.throwSystemException(LeaseExceEnums.CARD_CONSUME_FAIL);
        }
        
        cardConsumeRecordService.saveUserConsumeCardRecord(user, card);
    }

    @Override
    public void updateCardStatusToInvalid(User user, String cardId, String code) {
        Wrapper wrapper = new EntityWrapper<>();
        wrapper.eq("user_id", user.getId())
                .eq("card_id", cardId)
                .eq("code", code);
        UserCard cardForUpdate = new UserCard();
        cardForUpdate.setStatus(UserCardStatus.INVALID.getCode());
        update(cardForUpdate, wrapper);
    }

    @Override
    @Async
    public void asyncUpdateCardStatusToInvalid(User user, String cardId, String code) {
        logger.info("async updateCardStatusToInvalid cardId {} code {}", cardId, code);
        updateCardStatusToInvalid(user, cardId, code);
    }

    @Override
    public void rollbackCardConsumption(Integer userId, String cardId, String code) {
        Wrapper wrapper = new EntityWrapper<>();
        wrapper.eq("user_id", userId)
                .eq("card_id", cardId)
                .eq("code", code);
        UserCard cardForUpdate = new UserCard();
        cardForUpdate.setStatus(UserCardStatus.NORMAL.getCode());
        update(cardForUpdate, wrapper);
    }

    @Override
    public List<UserCard> getUserCardList(User user, UserCardStatus status) {
        Wrapper<UserCard> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id", user.getId()).eq("status", status.getCode());
        wrapper.orderBy("ctime", false);
        List<UserCard> userCardList = selectList(wrapper);
        if (status == UserCardStatus.NORMAL) {
            Date now = new Date();
            userCardList = userCardList.stream().filter(userCard -> {
                if (userCard.getEndTime() != null && now.after(userCard.getEndTime())) {
                    updateCardStatusToInvalid(user, userCard.getCardId(), userCard.getCode());
                    return false;
                } else {
                    return true;
                }
            }).collect(Collectors.toList());
        }
        return userCardList;
    }

    private UserCard calculateCardBeginAndEndTime(Card card, Date receivedTime) {
        UserCard result = new UserCard();
        if (StringUtils.equals(card.getDateType(), WxCardDateType.DATE_TYPE_FIX_TIME_RANGE.getCode())) {
            result.setBeginTime(card.getDateBeginTimestamp());
            result.setEndTime(card.getDateEndTimestamp());
            return result;
        } else if (StringUtils.equals(card.getDateType(), WxCardDateType.DATE_TYPE_FIX_TERM.getCode()) && receivedTime != null) {
            Date beginTime = DateUtil.getDayStartTime(DateUtil.addDay(receivedTime, card.getDateFixedBeginTerm()));
            result.setBeginTime(beginTime);
            result.setEndTime(DateUtil.addDay(beginTime, card.getDateFixedTerm()));
            return result;
        }
        return null;
    }

    @Override
    public List<UserCard> getUserWxCardList(User user, UserCardStatus status) {
        Wrapper<UserCard> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id", user.getId()).eq("status", status.getCode());
        wrapper.eq("receive_channel", CardChannel.WECHAT.getCode());
        wrapper.orderBy("ctime", false);
        List<UserCard> userCardList = selectList(wrapper);
        return userCardList;
    }

}
