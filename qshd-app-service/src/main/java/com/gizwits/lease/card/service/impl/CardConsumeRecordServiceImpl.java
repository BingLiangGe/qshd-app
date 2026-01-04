package com.gizwits.lease.card.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.card.dao.CardConsumeRecordDao;
import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.CardConsumeRecord;
import com.gizwits.lease.card.service.CardConsumeRecordService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.user.entity.User;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 卡券使用次数记录 服务实现类
 * </p>
 *
 * @author ${author}
 * @since 2018-02-08
 */
@Service
public class CardConsumeRecordServiceImpl extends ServiceImpl<CardConsumeRecordDao, CardConsumeRecord> implements CardConsumeRecordService {

    @Override
    public void saveUserConsumeCardRecord(User user, Card card) {
        CardConsumeRecord record = new CardConsumeRecord();
        record.setUserId(user.getId());
        record.setCardId(card.getCardId());
        record.setConsumeCount(1);
        try {
            insert(record);
        } catch (Exception e) {
            int rows = baseMapper.saveUserConsumeCardRecord(user.getId(), card.getCardId(), card.getReceiveLimit());
            if (rows == 0) {
                LeaseException.throwSystemException(LeaseExceEnums.CARD_EXCEEDED);
            }
        }
    }

    @Override
    public void rollbackCardConsumption(Integer userId, String cardId) {
        baseMapper.rollbackCardConsumption(userId, cardId);
    }

    @Override
    public boolean canUserConsumeCard(User user, Card card) {
        Wrapper wrapper = new EntityWrapper<CardConsumeRecord>();
        wrapper.eq("user_id", user.getId());
        wrapper.eq("card_id", card.getCardId());
        CardConsumeRecord record = selectOne(wrapper);
        if (record != null && record.getConsumeCount() >= card.getReceiveLimit()) {
            return false;
        } else {
            return true;
        }
    }
}
