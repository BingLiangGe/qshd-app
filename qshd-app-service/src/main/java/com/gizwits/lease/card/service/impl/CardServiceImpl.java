package com.gizwits.lease.card.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.common.MessageCodeConfig;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysRoleService;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.QueryResolverUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.card.dao.CardDao;
import com.gizwits.lease.card.dto.*;
import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.UserCard;
import com.gizwits.lease.card.service.CardConsumeRecordService;
import com.gizwits.lease.card.service.CardReceiveRecordService;
import com.gizwits.lease.card.service.CardService;
import com.gizwits.lease.card.service.UserCardService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.BooleanEnum;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.CardChannel;
import com.gizwits.lease.enums.UserCardStatus;
import com.gizwits.lease.enums.WxCardType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.manager.entity.Manufacturer;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.ManufacturerService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.util.WxCardSign;
import com.gizwits.lease.util.WxUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 卡券 服务实现类
 * </p>
 *
 * @author ${author}
 * @since 2018-01-04
 */
@Service
public class CardServiceImpl extends ServiceImpl<CardDao, Card> implements CardService {

    private static final Logger logger = LoggerFactory.getLogger("CARD_LOGGER");

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OperatorService operatorService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserWxExtService userWxExtService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private ManufacturerService manufacturerService;

    @Autowired
    private UserCardService userCardService;

    @Autowired
    private CardReceiveRecordService cardReceiveRecordService;

    @Autowired
    private CardConsumeRecordService cardConsumeRecordService;

    @Override
    public CardSyncActionDto syncCards(SysUser sysUser) {
        SysUserExt sysUserExt = getWxAppInfo(sysUser);
        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        CardSyncDto cardSyncDto = redisService.getWxCardSyncStatus(sysUserExt.getWxAppid());
        if (cardSyncDto != null && !cardSyncDto.getFinished()) {
            logger.info("syncing wx cards sync_id {}", cardSyncDto.getSyncId());
            return new CardSyncActionDto(cardSyncDto);
        }

        List<String> cardIdList = fetchWxCardIds(sysUserExt);

        cardSyncDto = new CardSyncDto();
        redisService.cacheWxCardSyncStatus(sysUserExt.getWxAppid(), cardSyncDto);

        cardIdList.forEach(cardId -> redisService.deleteWxCardDetail(cardId));
        if (cardIdList.isEmpty()) {
            cardSyncDto.setFinished(true);
            cardSyncDto.setProgress(1.0f);
            redisService.cacheWxCardSyncStatus(sysUserExt.getWxAppid(), cardSyncDto);
            logger.info("no wx cards for sync sync_id {}", cardSyncDto.getSyncId());
            return new CardSyncActionDto(cardSyncDto);
        } else {
            CardSyncActionDto cardSyncActionDto = new CardSyncActionDto(cardSyncDto);
            cardSyncActionDto.setNeedSync(true);
            cardSyncActionDto.setSysUserExt(sysUserExt);
            cardSyncActionDto.setCardIdList(cardIdList);
            logger.info("need sync wx cards {} for appid {} sync_id {}", cardSyncDto.getSyncId(), sysUserExt.getWxAppid(), cardSyncDto.getSyncId());
            return cardSyncActionDto;
        }
    }

    @Override
    public CardSyncDto getSyncStatus(SysUser sysUser, CardSyncQueryDto cardSyncQueryDto) {
        SysUserExt sysUserExt = getWxAppInfo(sysUser);
        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        CardSyncDto cardSyncDto = redisService.getWxCardSyncStatus(sysUserExt.getWxAppid());
        if (cardSyncDto != null) {
            logger.info("wx card sync {} status {} {} wx.appid {}", cardSyncDto.getSyncId(), cardSyncDto.getProgress(), cardSyncDto.getFinished(), sysUserExt.getWxAppid());
            if (cardSyncDto.getSyncId().equals(cardSyncQueryDto.getSyncId())) {
                return cardSyncDto;
            } else {
                logger.warn("query wx card sync {} not exist", sysUserExt.getWxAppid(), cardSyncQueryDto.getSyncId());
                LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
            }
        } else {
            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }
        return null;
    }

    @Override
    public Page<CardDto> getList(SysUser sysUser, Pageable<CardListQueryDto> pageable) {
        SysUserExt sysUserExt = getWxAppInfo(sysUser);
        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }
        Page<Card> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        Wrapper wrapper = QueryResolverUtils.parse(pageable.getQuery(), new EntityWrapper<>());
        wrapper.eq("sys_user_id", sysUserExt.getSysUserId());
        if (pageable.getQuery()!= null && pageable.getQuery().getDispatched() != null) {
            if (pageable.getQuery().getDispatched()) {
                wrapper.and("(dispatch_web = 1 OR dispatch_app = 1)");
            } else {
                wrapper.and("(dispatch_web = 0 AND dispatch_app = 0)");
            }
        }
        page = selectPage(page, wrapper);
        Page<CardDto> result = new Page<>();
        BeanUtils.copyProperties(page, result);
        result.setRecords(page.getRecords().stream().map(item -> {
            CardDto dto = new CardDto();
            BeanUtils.copyProperties(item, dto);
            return dto;
        }).collect(Collectors.toList()));
        return result;
    }

    @Override
    public CardDetailDto getDetail(SysUser sysUser, CardDetailQueryDto cardDetailQueryDto) {
        SysUserExt sysUserExt = getWxAppInfo(sysUser);
        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        JSONObject cardDetail = redisService.getWxCardDetail(cardDetailQueryDto.getCardId());
        if (cardDetail != null) {
            return new CardDetailDto(cardDetail);
        }

        cardDetail = fetchWxCardDetail(sysUserExt, cardDetailQueryDto.getCardId());
        redisService.cacheWxCardDetail(cardDetailQueryDto.getCardId(), cardDetail);
        return new CardDetailDto(cardDetail);
    }

    // 查询微信卡券详细信息
    private JSONObject getDetailInfoForCard(String cardId) {
        JSONObject cardDetail = redisService.getWxCardDetail(cardId);
        if (cardDetail != null) {
            return cardDetail;
        }

        Card card = selectById(cardId);
        if (card == null) { // 卡券不存在或者未同步
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }
        SysUserExt sysUserExt = getWxAppInfoForCard(card);
        if (sysUserExt == null) { // 找不到卡券对应的微信开发账号
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }
        cardDetail = fetchWxCardDetail(sysUserExt, cardId);
        redisService.cacheWxCardDetail(cardId, cardDetail);
        return cardDetail;
    }

    @Override
    @Transactional
    public void dispatchCard(SysUser sysUser, CardDispatchDto cardDispatchDto) {
        SysUserExt sysUserExt = getWxAppInfo(sysUser);
        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        Wrapper<Card> wrapper = new EntityWrapper<>();
        wrapper.eq("sys_user_id", sysUserExt.getSysUserId()).eq("card_id", cardDispatchDto.getCardId());
        Card card = selectOne(wrapper);
        if (card == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        Card cardForUpdate = new Card();
        BeanUtils.copyProperties(cardDispatchDto, cardForUpdate);
        if (cardDispatchDto.getProductId() == null) {
            baseMapper.removeProductLimit(cardDispatchDto.getCardId());
        }
        if (CollectionUtils.isEmpty(cardDispatchDto.getOperatorIdList())) {
            baseMapper.removeOperatorLimit(cardDispatchDto.getCardId());
        } else {
            cardForUpdate.setOperatorIds(StringUtils.join(cardDispatchDto.getOperatorIdList(), ","));
        }
        cardForUpdate.setUtime(new Date());
        updateById(cardForUpdate);
    }

    @Override
    public CardDispatchInfoDto getDispatchInfo(SysUser sysUser, CardDetailQueryDto cardDetailQueryDto) {
        SysUserExt sysUserExt = getWxAppInfo(sysUser);
        if (sysUserExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        Wrapper<Card> wrapper = new EntityWrapper<>();
        wrapper.eq("sys_user_id", sysUserExt.getSysUserId()).eq("card_id", cardDetailQueryDto.getCardId());
        Card card = selectOne(wrapper);
        if (card == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        CardDispatchInfoDto cardDispatchInfoDto = new CardDispatchInfoDto();
        BeanUtils.copyProperties(card, cardDispatchInfoDto);
        cardDispatchInfoDto.setLimitProduct(getCardLimitProduct(card));
        cardDispatchInfoDto.setLimitOperatorList(getCardLimitOperatorList(card));
        return cardDispatchInfoDto;
    }

    /**
     * 根据系统用户获取微信开发账号信息
     */
    private SysUserExt getWxAppInfo(SysUser sysUser) {
        SysUserExt sysUserExt = sysUserExtService.selectById(sysUser.getId());
        if (sysUserExt != null
                && StringUtils.isNotEmpty(sysUserExt.getWxAppid())
                && StringUtils.isNotEmpty(sysUserExt.getWxAppSecret())) {
            return sysUserExt;
        }

        List<SysUser> children = sysUserService.selectList(new EntityWrapper<SysUser>().eq("sys_user_id", sysUser.getId()));
        for (SysUser child : children) {
            Wrapper<Manufacturer> wrapper = new EntityWrapper<>();
            wrapper.eq("sys_account_id", child.getId()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
            wrapper.orderBy("ctime");
            Manufacturer manufacturer = manufacturerService.selectOne(wrapper);
            if (manufacturer != null) {
                sysUserExt = sysUserExtService.selectById(child.getId());
                if (sysUserExt != null
                        && StringUtils.isNotEmpty(sysUserExt.getWxAppid())
                        && StringUtils.isNotEmpty(sysUserExt.getWxAppSecret())) {
                    return sysUserExt;
                }
            }
        }

        logger.warn("sys_user {} cannot resolve wx app info", sysUser.getId());
        return null;
    }

    /**
     * 根据卡券获取微信开发账号信息
     */
    private SysUserExt getWxAppInfoForCard(Card card) {
        SysUserExt sysUserExt = sysUserExtService.selectById(card.getSysUserId());
        if (sysUserExt != null
                && StringUtils.isNotEmpty(sysUserExt.getWxAppid())
                && StringUtils.isNotEmpty(sysUserExt.getWxAppSecret())) {
            return sysUserExt;
        }

        logger.warn("card {} cannot resolve wx app info", card.getCardId());
        return null;
    }

    private CardLimitProductDto getCardLimitProduct(Card card) {
        if (card.getProductId() == null) {
            return null;
        }
        Product product = productService.selectById(card.getProductId());
        if (product != null) {
            return new CardLimitProductDto(product);
        } else {
            logger.error("card {} product {} not exist", card.getCardId(), card.getProductId());
            return null;
        }
    }

    private List<CardLimitOperatorDto> getCardLimitOperatorList(Card card) {
        if (StringUtils.isEmpty(card.getOperatorIds())) {
            return null;
        }

        List<String> operatorIds = Arrays.asList(StringUtils.splitByWholeSeparator(card.getOperatorIds(), ","));
        List<Integer> operatorIdList = operatorIds.stream().map(operatorId -> Integer.valueOf(operatorId)).collect(Collectors.toList());
        List<Operator> operatorList = operatorService.selectBatchIds(operatorIdList);
        List<CardLimitOperatorDto> operatorDtoList = operatorList.stream().map(operator -> {
            return new CardLimitOperatorDto(operator);
        }).collect(Collectors.toList());
        return operatorDtoList;
    }

    @Async
    public CardSyncDto updateWxCards(SysUserExt sysUserExt, List<String> cardIdList, CardSyncDto cardSyncDto) {
        logger.info("start update wx cards {} for appid {} sync_id {}", cardIdList, sysUserExt.getWxAppid(), cardSyncDto.getSyncId());
        try {
            for (int i = 0; i < cardIdList.size(); i++) {
                String cardId = cardIdList.get(i);
                fetchWxCardDetail(sysUserExt, cardId);
                CardSyncDto syncStatus = redisService.getWxCardSyncStatus(sysUserExt.getWxAppid());
                if (syncStatus != null && syncStatus.getSyncId().equals(cardSyncDto.getSyncId())) {
                    cardSyncDto.setProgress((i + 1.0f) / cardIdList.size());
                    redisService.cacheWxCardSyncStatus(sysUserExt.getWxAppid(), cardSyncDto);
                }
            }
            cardSyncDto.setFinished(true);
            cardSyncDto.setProgress(1.0f);
            redisService.cacheWxCardSyncStatus(sysUserExt.getWxAppid(), cardSyncDto);
            logger.info("finish update wx cards {} for appid {} sync_id {}", cardIdList, sysUserExt.getWxAppid(), cardSyncDto.getSyncId());
            return cardSyncDto;
        } catch (Exception e) {
            logger.info("fail update wx cards {} for appid {} sync_id {}", cardIdList, sysUserExt.getWxAppid(), cardSyncDto.getSyncId());
            redisService.cacheWxCardSyncStatus(sysUserExt.getWxAppid(), null);
            return null;
        }
    }

    private List<String> fetchWxCardIds(SysUserExt sysUserExt) {
        int offset = 0;
        int count = 50;
        List<String> cardIdList = new ArrayList<>();
        List<String> statusList = Arrays.asList("CARD_STATUS_VERIFY_OK", "CARD_STATUS_DISPATCH");
        while (true) {
            JSONObject jsonObject = WxUtil.getCardList(sysUserExt, offset, count, statusList);
            if (jsonObject.getInteger("errcode") == 0) {
                JSONArray jsonArray = jsonObject.getJSONArray("card_id_list");
                cardIdList.addAll(jsonArray.stream().map(item -> (String)item).collect(Collectors.toList()));
                if (jsonArray.size() < count) {
                    break;
                }
            } else {
                LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
            }
            offset += count;
        }
        return cardIdList;
    }

    private JSONObject fetchWxCardDetail(SysUserExt sysUserExt, String cardId) {
        JSONObject jsonObject = WxUtil.getCardDetail(sysUserExt, cardId);
        if (jsonObject.getInteger("errcode") == 0) {
            JSONObject cardDetail = jsonObject.getJSONObject("card");
            Card card = parseCardDetail(cardDetail);
            Date now = new Date();
            card.setCtime(now);
            card.setSyncTime(now);
            card.setSysUserId(sysUserExt.getSysUserId());
            try {
                insert(card);
            } catch (Exception e) {
                Card cardForUpdate = new Card();
                cardForUpdate.setCardId(card.getCardId());
                cardForUpdate.setTitle(card.getTitle());
                cardForUpdate.setStatus(card.getStatus());
                cardForUpdate.setQuantity(card.getQuantity());
                cardForUpdate.setDateType(card.getDateType());
                cardForUpdate.setDateBeginTimestamp(card.getDateBeginTimestamp());
                cardForUpdate.setDateEndTimestamp(card.getDateEndTimestamp());
                cardForUpdate.setDateFixedBeginTerm(card.getDateFixedBeginTerm());
                cardForUpdate.setDateFixedTerm(card.getDateFixedTerm());
                cardForUpdate.setReceiveLimit(card.getReceiveLimit());
                cardForUpdate.setTimeLimit(card.getTimeLimit());
                cardForUpdate.setSyncTime(now);
                updateById(cardForUpdate);
            }
            return cardDetail;
        } else {
            logger.error("get wx card {} detail fail {}", cardId, jsonObject);
            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }
        return null;
    }

    private Card parseCardDetail(JSONObject cardObject) {
        String cardType = cardObject.getString("card_type");

        JSONObject cardInfo = cardObject.getJSONObject(cardType.toLowerCase());
        JSONObject baseInfo = cardInfo.getJSONObject("base_info");
        String cardId = baseInfo.getString("id");
        String title = baseInfo.getString("title");
        String status = baseInfo.getString("status");
        int quantity = baseInfo.getJSONObject("sku").getIntValue("quantity");
        Integer receiveLimit = baseInfo.getInteger("get_limit"); // 每人可领券的数量限制

        JSONObject dateInfo = baseInfo.getJSONObject("date_info");
        String dateType = dateInfo.getString("type");
        Long beginTimestamp = dateInfo.getLong("begin_timestamp");
        Long endTimestamp = dateInfo.getLong("end_timestamp");
        Integer fixedTerm = dateInfo.getInteger("fixed_term");
        Integer fixedBeginTerm = dateInfo.getInteger("fixed_begin_term");

        Integer leaseCost = cardInfo.getInteger("least_cost");
        Integer reduceCost = cardInfo.getInteger("reduce_cost");
        Integer discount = cardInfo.getInteger("discount");

        JSONObject advancedInfo = cardInfo.getJSONObject("advanced_info");
        JSONArray timeLimit = advancedInfo.getJSONArray("time_limit");

        Card card = new Card();
        card.setCardId(cardId);
        card.setCardType(cardType);
        card.setTitle(title);
        card.setStatus(status);
        card.setQuantity(quantity);
        card.setReceiveLimit(receiveLimit);

        card.setDateType(dateType);
        card.setDateBeginTimestamp((beginTimestamp != null) ? new Date(beginTimestamp * 1000) : null);
        card.setDateEndTimestamp((endTimestamp != null) ? new Date(endTimestamp * 1000) : null);
        card.setDateFixedTerm(fixedTerm);
        card.setDateFixedBeginTerm(fixedBeginTerm);

        card.setLeastCost(leaseCost);
        card.setReduceCost(reduceCost);
        card.setDiscount(discount);

        if (timeLimit != null) {
            card.setTimeLimit(timeLimit.toJSONString());
        }

        return card;
    }

    @Override
    public CardCoverDto uploadCover(MultipartFile cover) {
        String originalFilename = cover.getOriginalFilename();
        logger.info("upload file name {}", originalFilename);
        int index = originalFilename.lastIndexOf(".");
        if (index < 0) {
            LeaseException.throwSystemException(LeaseExceEnums.IMAGE_SUFFIX_NOT_SUPPORT);
        }
        String suffixList = SysConfigUtils.get(MessageCodeConfig.class).getPictureType();
        String suffix = originalFilename.substring(index + 1);
        if (!suffixList.contains(suffix.trim().toLowerCase())) {
            LeaseException.throwSystemException(LeaseExceEnums.IMAGE_SUFFIX_NOT_SUPPORT);
        }

        String cardCoverPath = SysConfigUtils.get(CommonSystemConfig.class).getCardCoverPath();
        if (StringUtils.isBlank(cardCoverPath)) {
            logger.error("cardCoverPath config {}", cardCoverPath);
            LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL);
        }

        try {
            String newFilename = UUID.randomUUID() + "." + suffix;
            if (!StringUtils.endsWith(cardCoverPath, "/")) {
                cardCoverPath += "/";
            }
            String savePath = cardCoverPath + newFilename;
            cover.transferTo(new File(savePath));
            logger.info("save file {}", savePath);

            CardCoverDto dto = new CardCoverDto();
            String host = SysConfigUtils.get(CommonSystemConfig.class).getHostWithContext();
            String cardCoverURL = SysConfigUtils.get(CommonSystemConfig.class).getCardCoverURL();
            if (cardCoverURL == null) {
                dto.setCover(newFilename);
            } else {
                if (!StringUtils.endsWith(cardCoverURL, "/")) {
                    cardCoverURL += "/";
                }
                dto.setCover(host + cardCoverURL + newFilename);
            }
            return dto;
        } catch (IOException e) {
            logger.error("upload cover fail", e);
            LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL);
            return null;
        }
    }

    /**
     * 根据用户获取微信开发账号信息
     */
    private SysUserExt getWxAppInfoForUser(User user) {
        EntityWrapper<UserWxExt> userWrapper = new EntityWrapper<>();
        userWrapper.eq("user_openid", user.getOpenid()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .orderBy("ctime", false);
        UserWxExt userWxExt = userWxExtService.selectOne(userWrapper);
        if (userWxExt != null) {
            EntityWrapper<SysUserExt> sysUserExtWrapper = new EntityWrapper<>();
            sysUserExtWrapper.eq("wx_id", userWxExt.getWxId()).orderBy("ctime", false);
            SysUserExt sysUserExt = sysUserExtService.selectOne(sysUserExtWrapper);
            if (sysUserExt != null) {
                return sysUserExt;
            }
        }
        logger.warn("user {} cannot resolve wx app info by user.openid {}", user.getId(), user.getOpenid());
        return null;
    }

    @Override
    public List<UserCardDto> getDispatchedCardList(User user, DispatchedCardQueryDto dto) {
        Integer sysUserId = null;
        if (dto.getChannel().equals(CardChannel.WECHAT.getCode())) {
            SysUserExt sysUserExt = getWxAppInfoForUser(user);
            if (sysUserExt != null) {
                sysUserId = sysUserExt.getSysUserId();
            } else {
                LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
            }
        }

        List<Card> cardList = baseMapper.selectDispatchedCardList(dto.getChannel(), sysUserId);
        List<UserCardDto> result = cardList.stream().map(card -> {
            UserCardDto cardDto = mapForUserCardDto(card);
            int receivedCount = cardReceiveRecordService.getUserReceivedCardCount(user, card);
            if (receivedCount < card.getReceiveLimit()) {
                cardDto.setReceivable(true);
            } else {
                cardDto.setReceivable(false);
            }
            return cardDto;
        }).collect(Collectors.toList());
        return result;
    }

    @Override
    @Transactional
    public void receiveCardInApp(User user, ReceiveCardDto dto) {
        Date now = new Date();
        Card card = selectById(dto.getCardId());
        if (card == null) { // 卡券不存在或者未同步
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        if (!card.getDispatchApp().equals(BooleanEnum.TRUE.getCode())) { // 卡券没投放APP
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        if (card.getDateEndTimestamp() != null) { // 卡券过期
            if (now.after(card.getDateEndTimestamp())) {
                LeaseException.throwSystemException(LeaseExceEnums.CARD_EXPIRED);
            }
        }

        if (Objects.equals(card.getQuantity(), 0)) { // 库存为0
            LeaseException.throwSystemException(LeaseExceEnums.CARD_OUT_OF_STOCK);
        }

        SysUserExt sysUserExt = getWxAppInfoForCard(card);
        UserWxExt userWxExt = userWxExtService.getByOpenid(user.getOpenid());
        if (userWxExt == null) {
            logger.warn("user {} cannot get openid", user.getId());
        } else {
            syncWxUserCard(sysUserExt, user, userWxExt.getOpenid());
        }

        String code = UUID.randomUUID().toString().replace("-", "");
        userCardService.receiveCardInApp(user, card, code, now);

        // 减少库存
        JSONObject jsonObject = WxUtil.modifyCardStock(sysUserExt, card.getCardId(), 1);
        if (jsonObject.getInteger("errcode") != 0) {
            logger.error("wx card {} modifystock fail", dto.getCardId());

            // 查询库存是否为0
            fetchWxCardDetail(sysUserExt, card.getCardId());
            card = selectById(dto.getCardId());
            if (Objects.equals(card.getQuantity(), 0)) {
                LeaseException.throwSystemException(LeaseExceEnums.CARD_OUT_OF_STOCK);
            }

            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }
    }

    private UserCardDto mapForUserCardDto(Card card) {
        UserCardDto userCardDto = new UserCardDto();
        BeanUtils.copyProperties(card, userCardDto);
        userCardDto.setLimitProduct(getCardLimitProduct(card));
        userCardDto.setLimitOperatorList(getCardLimitOperatorList(card));
        List<CardTimeLimit> cardTimeLimitList = new ArrayList<>();
        if (StringUtils.isNotBlank(card.getTimeLimit())) {
            JSONArray array = JSONArray.parseArray(card.getTimeLimit());
            for (Object object : array) {
                JSONObject jsonObject = (JSONObject) object;
                String type = jsonObject.getString("type");
                int weekday = 0;
                switch (type) {
                    case "MONDAY":
                        weekday = Calendar.MONDAY;
                        break;
                    case "TUESDAY":
                        weekday = Calendar.TUESDAY;
                        break;
                    case "WEDNESDAY":
                        weekday = Calendar.WEDNESDAY;
                        break;
                    case "THURSDAY":
                        weekday = Calendar.THURSDAY;
                        break;
                    case "FRIDAY":
                        weekday = Calendar.FRIDAY;
                        break;
                    case "SATURDAY":
                        weekday = Calendar.SATURDAY;
                        break;
                    case "SUNDAY":
                        weekday = Calendar.SUNDAY;
                        break;
                    default:
                        LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
                }
                CardTimeLimit cardTimeLimit = new CardTimeLimit();
                cardTimeLimit.setWeekday(weekday);
                Integer beginHour = jsonObject.getInteger("begin_hour");
                Integer beginMinute = jsonObject.getInteger("begin_minute");
                if (beginHour != null) {
                    LocalTime begin = LocalTime.of(beginHour, beginMinute);
                    cardTimeLimit.setBegin(begin);
                }
                Integer endHour = jsonObject.getInteger("end_hour");
                Integer endMinute = jsonObject.getInteger("end_minute");
                if (endHour != null) {
                    LocalTime end = LocalTime.of(endHour, endMinute);
                    cardTimeLimit.setEnd(end);
                }
                cardTimeLimitList.add(cardTimeLimit);
            }
        }
        userCardDto.setTimeLimitList(cardTimeLimitList);
        return userCardDto;
    }

    @Override
    public UserCardListDto getUserCardListForConsume(User user, UserCardQueryDto dto) {
        List<UserCardDto> userCardList = getCardListForUser(user, UserCardStatus.NORMAL, true);
        Device device = getDeviceOfSno(dto.getSno());
        Integer productId = device.getProductId();
        Integer operatorId = getOperatorIdForDevice(device);

        List<UserCardDto> availableCards = new ArrayList<>();
        List<UserCardDto> unavailableCards = new ArrayList<>();
        for (UserCardDto userCardDto : userCardList) {
            if (isCardAvailableForProduct(userCardDto, productId)
                    && isCardAvailableForOperator(userCardDto, operatorId)
                    && isCashCardAvailable(userCardDto, dto.getPrice())
                    && isCardDateAvailable(userCardDto)) {
                availableCards.add(userCardDto);
            } else {
                userCardDto.setCode(null);
                unavailableCards.add(userCardDto);
            }
        }

        return new UserCardListDto(availableCards, unavailableCards);
    }

    @Override
    public List<UserCardDto> getUserCardList(User user, UserCardStatus status) {
        return getCardListForUser(user, status, false);
    }

    private List<UserCardDto> getCardListForUser(User user, UserCardStatus status, boolean withCode) {
        if (status == UserCardStatus.NORMAL) {
            SysUserExt sysUserExt = getWxAppInfoForUser(user);
            if (sysUserExt == null) {
                logger.warn("user {} cannot get SysUserExt", user.getId());
            }

            UserWxExt userWxExt = userWxExtService.getByOpenid(user.getOpenid());
            if (userWxExt == null) {
                logger.warn("user {} cannot get openid", user.getId());
            }

            if (sysUserExt != null && userWxExt != null) {
                if (StringUtils.equals(sysUserExt.getWxId(), userWxExt.getWxId())) {
                    syncWxUserCard(sysUserExt, user, userWxExt.getOpenid());
                } else {
                    logger.warn("user {} openid {} wx_id {} not equal user resolved wx app info wx_id {}", user.getId(), userWxExt.getOpenid(), userWxExt.getWxId(), sysUserExt.getWxId());
                }
            } else {
                logger.warn("user {} cannot sync wx card", user.getId());
            }
        }

        List<UserCard> userCardList = userCardService.getUserCardList(user, status);
        if (userCardList.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> cardIds = userCardList.stream().map(item -> item.getCardId()).distinct().collect(Collectors.toList());
        Map<String, UserCardDto> cardMap = selectBatchIds(cardIds).stream().map(item -> mapForUserCardDto(item))
                .collect(Collectors.toMap(item -> item.getCardId(), item -> item));
        List<UserCardDto> result = userCardList.stream().map(item -> {
            UserCardDto card = cardMap.get(item.getCardId());
            card.setValidBeginTime(item.getBeginTime());
            card.setValidEndTime(item.getEndTime());
            if (withCode) {
                card.setCode(item.getCode());
            }
            return card;
        }).collect(Collectors.toList());
        return result;
    }

    /**
     * 根据订单号查询订单
     */
    private OrderBase getOrderOfOrderNo(String orderNo) {
        OrderBase orderBase = orderBaseService.selectById(orderNo);
        if (orderBase == null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_DONT_EXISTS);
        }
        return orderBase;
    }

    /**
     * 查询订单对应的设备
     */
    private Device getDeviceOfSno(String sno) {
        Device device = deviceService.selectById(sno);
        if (device == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        return device;
    }

    /**
     * 查询设备的运营商的ID
     */
    private Integer getOperatorIdForDevice(Device device) {
        Operator operator = operatorService.selectOne(new EntityWrapper<Operator>().eq("sys_account_id", device.getOwnerId()));
        if (operator == null) {
            return null;
        }
        return operator.getId();
    }

    /**
     * 卡券是否可用于指定的产品
     */
    private boolean isCardAvailableForProduct(UserCardDto userCardDto, Integer productId) {
        if (userCardDto.getLimitProduct() != null) {
            if (Objects.equals(userCardDto.getLimitProduct().getId(), productId)) {
                return true;
            } else {
                logger.info("card {} limit product {} reject productId {}", userCardDto.getCardId(), userCardDto.getLimitProduct().getId(), productId);
                return false;
            }
        } else {
            return true;
        }
    }

    /**
     * 卡券是否可用于指定的运营商
     */
    private boolean isCardAvailableForOperator(UserCardDto userCardDto, Integer operatorId) {
        if (CollectionUtils.isNotEmpty(userCardDto.getLimitOperatorList())) {
            for (CardLimitOperatorDto operatorDto : userCardDto.getLimitOperatorList()) {
                if (Objects.equals(operatorDto.getId(), operatorId)) {
                    return true;
                }
            }
            String operatorIdsForLog = userCardDto.getLimitOperatorList().stream()
                    .map(dto -> dto.getId().toString())
                    .reduce("", (a, b) -> a + "," + b);
            logger.info("card {} limit operatorList {} reject operatorId {}", userCardDto.getCardId(), operatorIdsForLog, operatorId);
            return false;
        } else {
            return true;
        }
    }

    /**
     * 同步微信用户的卡券
     */
    private void syncWxUserCard(SysUserExt sysUserExt, User user, String openid) {

        // 获取微信用户已领取卡券
        List<JSONObject> wxCardCodeList = fetchWxUserCardCodeList(sysUserExt, openid);
        Map<String, List<String>> cardCodeMap = new HashMap<>();
        for (JSONObject wxCardCode : wxCardCodeList) {
            String cardId = wxCardCode.getString("card_id");
            String code = wxCardCode.getString("code");
            List<String> codeList = cardCodeMap.get(cardId);
            if (codeList == null) {
                codeList = new ArrayList<>();
            }
            codeList.add(code);
            cardCodeMap.put(cardId, codeList);
        }

        // 查询用户卡券列表（从微信领取的，状态是可用的）
        List<UserCard> userWxCardList = userCardService.getUserWxCardList(user, UserCardStatus.NORMAL);
        userWxCardList.forEach(wxCard -> {
            List<String> codeList = cardCodeMap.get(wxCard.getCardId());
            if (codeList == null || !codeList.contains(wxCard.getCode())) { // 卡券已失效
                userCardService.updateCardStatusToInvalid(user, wxCard.getCardId(), wxCard.getCode());
            }
        });

        Map<String, Card> cardMap = cardCodeMap.keySet().stream().map(cardId -> {
            Card card = selectById(cardId);
            if (card == null) {
                fetchWxCardDetail(sysUserExt, cardId);
                card = selectById(cardId);
            }
            return card;
        }).collect(Collectors.toMap(card -> card.getCardId(), card -> card));

        wxCardCodeList.forEach(wxCardCode -> {
            String cardId = wxCardCode.getString("card_id");
            Card card = cardMap.get(cardId);
            if (card == null) {
                logger.error("card not exist {} appid {}", cardId, sysUserExt.getWxAppid());
            }
            userCardService.saveWxUserCard(user, card, wxCardCode.getString("code"));
        });
    }

    private List<JSONObject> fetchWxUserCardCodeList(SysUserExt sysUserExt, String openid) {
        JSONObject jsonObject = WxUtil.getUserCardList(sysUserExt, openid);
        if (jsonObject.getInteger("errcode") == 0) {
            JSONArray jsonArray = jsonObject.getJSONArray("card_list");
            List<JSONObject> cardCodeList = jsonArray.stream().map(item -> (JSONObject)item).collect(Collectors.toList());
            return cardCodeList;
        } else {
            logger.error("wx card get user openid {} card list fail {}", openid, jsonObject);
            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }
        return null;
    }

    @Override
    @Transactional
    public void useCardForOrder(User user, CardConsumeDto dto) {
        UserCard userCard = userCardService.getUserCard(user.getId(), dto.getCardId(), dto.getCardCode());
        if (userCard == null) {
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }
        if (!userCard.getStatus().equals(UserCardStatus.NORMAL.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.CARD_CODE_NOT_AVAILABLE);
        }

        Card card = selectById(userCard.getCardId());
        if (card == null) { // 卡券不存在或者未同步
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        UserCardDto userCardDto = mapForUserCardDto(card);
        userCardDto.setValidBeginTime(userCard.getBeginTime());
        userCardDto.setValidEndTime(userCard.getEndTime());
        userCardDto.setCode(userCard.getCode());

        // 订单和设备是否适用卡券
        OrderBase orderBase = getOrderOfOrderNo(dto.getOrderNo());
        if (!Objects.equals(orderBase.getOrderStatus(), OrderStatus.INIT.getCode())) { // 订单已在处理中
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_STATUS_ERROR);
        } else if (orderBase.getCardId() != null) { // 订单已使用卡券
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_USED_CARD);
        }

        Device device = getDeviceOfSno(orderBase.getSno());
        Integer productId = device.getProductId();
        Integer operatorId = getOperatorIdForDevice(device);
        if (isCardAvailableForProduct(userCardDto, productId)
                && isCardAvailableForOperator(userCardDto, operatorId)
                && isCashCardAvailable(userCardDto, new BigDecimal(orderBase.getAmount()))
                && isCardDateAvailable(userCardDto)) {
            // 卡券可用
        } else {
            // 卡券限制条件 不适用于订单和设备
            LeaseException.throwSystemException(LeaseExceEnums.CARD_CODE_NOT_AVAILABLE);
        }

        SysUserExt sysUserExt = null;
        if (userCard.getReceiveChannel().equals(CardChannel.WECHAT.getCode())) { // 微信领取的卡券
            sysUserExt = getWxAppInfoForCard(card);
            if (sysUserExt == null) {
                LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
            }

            JSONObject jsonObject = WxUtil.checkCardCode(sysUserExt, dto.getCardId(), dto.getCardCode());
            if (jsonObject.getInteger("errcode") != 0) {// 微信卡券不可以核销（无效）
                userCardService.asyncUpdateCardStatusToInvalid(user, userCardDto.getCardId(), userCardDto.getCode());
                logger.error("wx card {} check code {} fail", dto.getCardId(), dto.getCardCode());
                LeaseException.throwSystemException(LeaseExceEnums.CARD_CODE_NOT_AVAILABLE);
            }
        }

        // 更新订单应付金额
        BigDecimal cardDiscount = calculateCardDiscount(userCardDto, orderBase);
        orderBaseService.updateAmountByCardDiscount(orderBase.getOrderNo(), userCardDto.getCardId(), userCardDto.getCode(), cardDiscount);

        // 记录卡券已使用
        userCardService.updateUserCardStatusToConsumed(user, card, userCardDto.getCode());
    }

    @Override
    public void consumeCard(Integer userId, String cardId, String code) {
        if (cardId == null) {
            return;
        }

        Card card = selectById(cardId);
        if (card == null) { // 卡券不存在或者未同步
            logger.error("consumeCard {} not exist", cardId);
            return;
        }

        UserCard userCard = userCardService.getUserCard(userId, cardId, code);
        if (userCard.getReceiveChannel().equals(CardChannel.WECHAT.getCode())) { // 核销微信卡券
            SysUserExt sysUserExt = getWxAppInfoForCard(card);
            JSONObject consumeResult = WxUtil.consumeCardCode(sysUserExt, cardId, code);
            if (consumeResult.getInteger("errcode") != 0) {
                logger.error("wx card {} consume code {} fail", cardId, code);
//                LeaseException.throwSystemException(LeaseExceEnums.CARD_CONSUME_FAIL);

                consumeResult = WxUtil.consumeCardCode(sysUserExt, cardId, code);
                if (consumeResult.getInteger("errcode") != 0) {
                    logger.error("wx card {} consume code {} fail again", cardId, code);
                }
            }
        }
    }

    @Override
    public void rollbackCardConsumption(OrderBase order) {
        if (order.getCardId() != null) {
            logger.info("rollbackCardConsumption cardId {} code {}", order.getCardId(), order.getCardCode());
            userCardService.rollbackCardConsumption(order.getUserId(), order.getCardId(), order.getCardCode());
            cardConsumeRecordService.rollbackCardConsumption(order.getUserId(), order.getCardId());
        }
    }

    /**
     * 计算卡券优惠金额
     */
    private BigDecimal calculateCardDiscount(UserCardDto userCardDto, OrderBase orderBase) {
        BigDecimal originalPrice = orderBase.getOriginalPrice();
        if (ObjectUtils.equals(userCardDto.getCardType(), WxCardType.DISCOUNT.getCode())) {
            BigDecimal discount = new BigDecimal(originalPrice.doubleValue() * userCardDto.getDiscount() / 100).setScale(2, RoundingMode.HALF_UP);
            if (discount.compareTo(originalPrice) >= 0) {
                return originalPrice;
            } else {
                return discount;
            }
        } else if (ObjectUtils.equals(userCardDto.getCardType(), WxCardType.CASH.getCode())) {
            if (isCashCardAvailable(userCardDto, originalPrice)) {
                BigDecimal discount = new BigDecimal(userCardDto.getReduceCost() / 100.0).setScale(2, RoundingMode.HALF_UP);
                if (discount.compareTo(originalPrice) >= 0) {
                    return originalPrice;
                } else {
                    return discount;
                }
            } else {
                logger.error("cannot use card {} for order {} price {} because cash card lease cost {}", userCardDto.getCardId(), orderBase.getOrderNo(), originalPrice, userCardDto.getLeastCost());
                LeaseException.throwSystemException(LeaseExceEnums.CARD_CODE_NOT_AVAILABLE);
            }
        }

        logger.error("cannot use card {} because card type {}", userCardDto.getCardId(), userCardDto.getCardType());
        LeaseException.throwSystemException(LeaseExceEnums.CARD_CODE_NOT_AVAILABLE);
        return null;
    }

    private boolean isCashCardAvailable(UserCardDto userCardDto, BigDecimal price) {
        if (ObjectUtils.equals(userCardDto.getCardType(), WxCardType.CASH.getCode())) {
            return price.doubleValue() * 100 >= userCardDto.getLeastCost();
        } else {
            return true;
        }
    }

    private boolean isCardDateAvailable(UserCardDto userCardDto) {
        Calendar calendar = Calendar.getInstance();
        Date now = calendar.getTime();
        if (userCardDto.getValidBeginTime() != null) {
            if (now.before(userCardDto.getValidBeginTime())) {
                return false;
            }
        }

        if (userCardDto.getValidEndTime() != null) {
            if (now.after(userCardDto.getValidEndTime())) {
                return false;
            }
        }

        List<CardTimeLimit> timeLimitList = userCardDto.getTimeLimitList();
        if (CollectionUtils.isNotEmpty(timeLimitList)) {
            int weekday = calendar.get(Calendar.DAY_OF_WEEK);
            LocalTime localTime = LocalDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault()).toLocalTime();
            for (CardTimeLimit timeLimit : timeLimitList) {
                if (timeLimit.getWeekday() == weekday) {
                    if (timeLimit.getBegin() != null) {
                        if (localTime.isBefore(timeLimit.getBegin())) { // 未到开始时间
                            continue;
                        }
                    }
                    if (timeLimit.getEnd() != null) {
                        if (localTime.isAfter(timeLimit.getEnd())) { // 超过结束时间
                            continue;
                        }
                    }

                    // 符合可用时段
                    return true;
                }
            }

            // 不在可用时段
            return false;
        }

        return true;
    }

    @Override
    public CardSignDto getCardSign(User user, CardIdDto dto) {
        Card card = selectById(dto.getCardId());
        if (card == null) { // 卡券不存在或者未同步
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        int receivedCount = cardReceiveRecordService.getUserReceivedCardCount(user, card);
        if (card.getReceiveLimit() != null) {
            if (receivedCount >= card.getReceiveLimit()) {
                LeaseException.throwSystemException(LeaseExceEnums.CARD_RECEIVED);
            }
        }

        SysUserExt sysUserExt = getWxAppInfoForCard(card);
        if (sysUserExt == null) { // 找不到卡券对应的微信开发账号
            LeaseException.throwSystemException(LeaseExceEnums.UNSUPPORTED_OPERATION);
        }

        String ticket = WxUtil.getCardAPITicket(sysUserExt);
        if (StringUtils.isEmpty(ticket)) { // 获取不到卡券API ticket
            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }

        Map<String, String> result = WxCardSign.sign(ticket, dto.getCardId());
        String signature = result.get("signature");
        if (StringUtils.isEmpty(signature)) {
            logger.error("wx card sign error ticket {} cardid {}", ticket, dto.getCardId());
            LeaseException.throwSystemException(LeaseExceEnums.OPERATION_FAIL);
        }

        CardSignDto cardSignDto = new CardSignDto();
        cardSignDto.setApiTicket(result.get("apiTicket"));
        cardSignDto.setTimestamp(result.get("timestamp"));
        cardSignDto.setNonceStr(result.get("nonceStr"));
        cardSignDto.setCardId(result.get("cardId"));
        cardSignDto.setSignature(signature);
        return cardSignDto;
    }
}
