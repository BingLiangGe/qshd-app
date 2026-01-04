package com.gizwits.lease.card.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.lease.card.dto.*;
import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.enums.UserCardStatus;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.user.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 卡券 服务类
 * </p>
 *
 * @author ${author}
 * @since 2018-01-04
 */
public interface CardService extends IService<Card> {

    /**
     * 同步卡券
     */
    CardSyncActionDto syncCards(SysUser sysUser);

    /**
     * 同步卡券
     */
    CardSyncDto getSyncStatus(SysUser sysUser, CardSyncQueryDto cardSyncQueryDto);

    /**
     * 查询卡券列表
     */
    Page<CardDto> getList(SysUser sysUser, Pageable<CardListQueryDto> pageable);

    /**
     * 查询卡券详情
     */
    CardDetailDto getDetail(SysUser sysUser, CardDetailQueryDto cardDetailQueryDto);

    /**
     * 投放卡券
     */
    void dispatchCard(SysUser sysUser, CardDispatchDto cardDispatchDto);

    /**
     * 查询卡券投放管理信息
     */
    CardDispatchInfoDto getDispatchInfo(SysUser sysUser, CardDetailQueryDto cardDetailQueryDto);

    /**
     * 刷新卡券
     */
    CardSyncDto updateWxCards(SysUserExt sysUserExt, List<String> cardIdList, CardSyncDto cardSyncDto);

    /**
     * 上传封面
     */
    CardCoverDto uploadCover(MultipartFile cover);

    /**
     * 查询已投放的卡券
     */
    List<UserCardDto> getDispatchedCardList(User user, DispatchedCardQueryDto dto);

    /**
     * APP领取卡券
     */
    void receiveCardInApp(User user, ReceiveCardDto dto);

    /**
     * 查询用户用于订单的卡券选择列表
     */
    UserCardListDto getUserCardListForConsume(User user, UserCardQueryDto dto);

    /**
     * 查询用户未使用或已使用或无效的卡券
     */
    List<UserCardDto> getUserCardList(User user, UserCardStatus status);

    /**
     * 订单使用卡券
     */
    void useCardForOrder(User user, CardConsumeDto dto);

    /**
     * 获取卡券签名
     */
    CardSignDto getCardSign(User user, CardIdDto dto);

    /**
     * 核销卡券
     */
    void consumeCard(Integer userId, String cardId, String code);

    /**
     * 撤销卡券使用
     */
    void rollbackCardConsumption(OrderBase order);
}
