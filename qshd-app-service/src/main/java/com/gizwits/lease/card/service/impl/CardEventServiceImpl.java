package com.gizwits.lease.card.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.lease.card.entity.CardEvent;
import com.gizwits.lease.card.dao.CardEventDao;
import com.gizwits.lease.card.service.CardEventService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 微信卡券领取事件 服务实现类
 * </p>
 *
 * @author ${author}
 * @since 2018-03-15
 */
@Service
public class CardEventServiceImpl extends ServiceImpl<CardEventDao, CardEvent> implements CardEventService {

    private static final Logger logger = LoggerFactory.getLogger("CARD_LOGGER");

    @Autowired
    private UserService userService;

    @Override
    public Date getReceivedTime(User user, String cardId, String code) {
        Wrapper<CardEvent> wrapper = new EntityWrapper<>();
        wrapper.eq("card_id", cardId);
        wrapper.eq("code", code);
        List<CardEvent> cardEventList = selectList(wrapper);
        if (cardEventList.size() > 0) {
            if (cardEventList.size() > 1) {
                logger.warn("card event for cardId {} code {} duplicate", cardId,  code);
            }
            CardEvent cardEvent = cardEventList.get(0);

            if (userService.isOpenidOwnedByUser(cardEvent.getUserOpenid(), user)) {
                return cardEvent.getEventTime();
            } else {
                logger.warn("card event for cardId {} code {} openid {} not match user {}", cardId, code, cardEvent.getUserOpenid(), user.getId());
                return null;
            }
        } else {
            logger.info("card event for cardId {} code {} not exist", cardId,  code);
            return null;
        }
    }

}
