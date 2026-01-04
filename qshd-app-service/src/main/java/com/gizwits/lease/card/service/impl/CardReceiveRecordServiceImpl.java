package com.gizwits.lease.card.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.CardReceiveRecord;
import com.gizwits.lease.card.dao.CardReceiveRecordDao;
import com.gizwits.lease.card.service.CardReceiveRecordService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.user.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;

/**
 * <p>
 * 卡券领取次数记录 服务实现类
 * </p>
 *
 * @author ${author}
 * @since 2018-02-06
 */
@Service
public class CardReceiveRecordServiceImpl extends ServiceImpl<CardReceiveRecordDao, CardReceiveRecord> implements CardReceiveRecordService {

    @Override
    public void saveUserReceiveCardRecord(User user, Card card) {
        CardReceiveRecord record = new CardReceiveRecord();
        record.setUserId(user.getId());
        record.setCardId(card.getCardId());
        record.setReceiveCount(1);
        try {
            insert(record);
        } catch (Exception e) {
            int rows = baseMapper.saveUserReceiveCardRecord(user.getId(), card.getCardId(), card.getReceiveLimit());
            if (rows == 0) {
                LeaseException.throwSystemException(LeaseExceEnums.CARD_RECEIVED);
            }
        }
    }

    @Override
    public int getUserReceivedCardCount(User user, Card card) {
        Wrapper<CardReceiveRecord> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id", user.getId()).eq("card_id", card.getCardId());
        CardReceiveRecord cardReceiveRecord = selectOne(wrapper);
        if (cardReceiveRecord == null) {
            return 0;
        } else {
            return cardReceiveRecord.getReceiveCount();
        }
    }
}
