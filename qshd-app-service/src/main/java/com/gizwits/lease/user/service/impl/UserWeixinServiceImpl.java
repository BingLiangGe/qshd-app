package com.gizwits.lease.user.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.utils.CommonEventPublisherUtils;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SHA1;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.app.utils.XmlResp;
import com.gizwits.lease.card.entity.Card;
import com.gizwits.lease.card.entity.CardEvent;
import com.gizwits.lease.card.service.CardEventService;
import com.gizwits.lease.card.service.CardService;
import com.gizwits.lease.card.service.UserCardService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.UserDevice;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.UserDeviceService;
import com.gizwits.lease.device.vo.DeviceAuth;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.enums.TimePackageOrderActiveStatus;
import com.gizwits.lease.event.DeviceWeiXinUnBindEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.model.JSTicket;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.entity.ProductServiceDetail;
import com.gizwits.lease.product.service.ProductServiceDetailService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.dao.UserWxExtDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWeixinService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.util.IntegralUtil;
import com.gizwits.lease.util.WxUtil;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.weixin.dto.WXDecryptionDto;
import com.gizwits.lease.weixin.dto.WXOpenidDto;
import com.gizwits.lease.weixin.dto.WXSessionKeyOpenidDto;
import com.gizwits.lease.weixin.dto.WXUserInfoDto;
import com.gizwits.lease.weixin.util.News;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.TimeUnit;


/**
 * Created by zhl on 2017/6/28.
 */
@Service
public class UserWeixinServiceImpl implements UserWeixinService {

    private final static org.slf4j.Logger logger = LoggerFactory.getLogger("WEIXIN_LOGGER");

    @Autowired
    private UserService userService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private RedisService redisService;

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserDeviceService userDeviceService;
    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;
    @Autowired
    private ProductServiceDetailService productServiceDetailService;
    @Autowired
    private UserWxExtService userWxExtService;
    @Autowired
    private UserWxExtDao userWxExtDao;

    @Autowired
    private CardEventService cardEventService;

    @Autowired
    private CardService cardService;

    @Autowired
    private UserCardService userCardService;

    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Resource(name = "redisTemplate")
    private RedisTemplate redisTemplate;

    /**
     * 验证微信token
     *
     * @param signature
     * @param timestamp
     * @param nonce
     * @return
     */
    public boolean verifySignature(String signature, String timestamp, String nonce) {
        List<SysUserExt> list = sysUserExtService.selectList(new EntityWrapper<>());
        if (list == null || list.size() <= 0) {
            return false;
        }
        try {
            //由于微信验证的回调无法确定是哪个公众号,因此需要一个一个的循环验证,只要有一个验证通过就可以
            for (SysUserExt sysUserExt : list) {
                if (StringUtils.isNotBlank(sysUserExt.getWxToken())
                        && signature.equals(SHA1.gen(sysUserExt.getWxToken(), timestamp, nonce))) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("===> 微信验证Token失败");
            return false;
        }
        return false;
    }

    /**
     * 获取Code请求页面
     *
     * @param request
     * @param param
     */
    public void skipToGetCode(HttpServletRequest request, HttpServletResponse response, String param) {
        if (org.springframework.util.StringUtils.isEmpty(param)) {
            logger.error("===> 未传递相应参数进来进来");
            return;
        } else {

            //先判断传递进来的参数是wxId
            if (redisService.containWxConfig(LeaseUtil.judgeWxId(param))) {
                WxUtil.getCodeRedirectUrl(request, response, LeaseUtil.judgeWxId(param), param);
                return;
            }
            //传递过来的参数是deviceId
            Device device = deviceService.selectById(param);
            if (device != null) {
                SysUserExt sysUseExt = deviceService.getWxConfigByDeviceId(param);
                if (sysUseExt != null) {
                    WxUtil.getCodeRedirectUrl(request, response, sysUseExt.getWxId(), param);
                    return;
                }
            }
        }
    }


    @Override
    public String authorizeDevice(List<DeviceAuth> deviceAuths, SysUserExt sysUserExt) {
        JSONObject json = new JSONObject();
        json.put("device_num", String.valueOf(deviceAuths.size()));
        json.put("op_type", 1);
        json.put("device_list", deviceAuths);
        return WxUtil.getAuthorizeDeviceUrl(json.toString(), sysUserExt);
    }

    private void saveOpenidAndSessionKey(String openid, String sessionKey) {
        redisTemplate.opsForValue().set(openid, sessionKey, 24, TimeUnit.HOURS);
    }

    private String getSessionKey(String openid) {
        return (String) redisTemplate.opsForValue().get(openid);
    }

    @Override
    public String decrypt(WXDecryptionDto decryptionDto) {
        String sessionKey = getSessionKey(decryptionDto.getOpenid());
        if (sessionKey == null) {
            LeaseException.throwSystemException(LeaseExceEnums.SESSION_KEY_NOT_FOUND);
        }
        return WxUtil.decrypt(sessionKey, decryptionDto.getEncryptedData(), decryptionDto.getIv());
    }

    @Override
    public String getAndSetPhoneNumber(WXDecryptionDto decryptionDto) {
        String text = decrypt(decryptionDto);
        logger.info("解密信息 text："+text);
        JSONObject jsonObject = JSONObject.parseObject(text);
        Integer uid = 0;
        if (jsonObject.containsKey("purePhoneNumber")) {
            String mobile = jsonObject.getString("purePhoneNumber");
            User mobileUser = userService.getUserByMobile(mobile);
            User openIdUser = userService.getUserByOpenid(decryptionDto.getOpenid());
            //从openid缓存取
            //TODO 2020-1-3 11:47:01  所有注册兼容都从该处处理
            WXUserInfoDto userInfoDto = redisService.getWxOpenid(decryptionDto.getOpenid());
            logger.warn("缓存WXUserInfoDto:{}",userInfoDto==null? null:userInfoDto.toString());
            if(userInfoDto!=null) {
                userInfoDto.setMobile(mobile);
            }
            logger.info("[getAndSetPhoneNumber] user1's id={},openid={} with mobile={},user2's id={},mobile={} with openid={}",
                    mobileUser != null ? mobileUser.getId() : null,
                    mobileUser != null ? mobileUser.getOpenid() : null,
                    mobile,
                    openIdUser != null ? openIdUser.getId() : null,
                    openIdUser != null ? openIdUser.getMobile() : null,
                    decryptionDto.getOpenid());
            if (mobileUser != null && openIdUser != null) {
                if (Objects.equals(mobileUser.getId(), openIdUser.getId())) {
                    // 同一个用户，不处理
                    uid= openIdUser.getId();
                } else {
                    // 不同用户，以openid为准，清空其中一个mobile
                    // 清空id大的 记录
//                    Integer mobileUserId = mobileUser.getId();
//                    Integer openIdUserId = openIdUser.getId();
//
//                    Integer availableIntegral = mobileUser.getAvailableIntegral();
//                    Integer historyIntegra = mobileUser.getHistoryIntegra();
//                    boolean laheiIntegral = mobileUser.isLaheiIntegral();
//
//                    Integer availableIntegral1 = openIdUser.getAvailableIntegral();
//                    Integer historyIntegra1 = openIdUser.getHistoryIntegra();
//                    boolean laheiIntegral1 = openIdUser.isLaheiIntegral();
//
//                    if(mobileUser.getId() > openIdUser.getId()){
//                        String userName = openIdUser.getUsername();
//                        BeanUtils.copyProperties(mobileUser,openIdUser );
//
//                        mobileUser.setIsDeleted(DeleteStatus.DELETED.getCode());
//                        userService.updateById(mobileUser);
//
//                        openIdUser.setUsername(userName);
//                        openIdUser.setAvailableIntegral(availableIntegral1);
//                        openIdUser.setHistoryIntegra(historyIntegra1);
//                        openIdUser.setLaheiIntegral(laheiIntegral1);
//                        openIdUser.setId(openIdUserId);
//                        openIdUser.setMobile(mobile);
//                        userService.updateById(openIdUser);
//                        uid= openIdUser.getId();
//                    }else {
//                        String userName = mobileUser.getUsername();
//                        BeanUtils.copyProperties(openIdUser , mobileUser);
//                        openIdUser.setIsDeleted(DeleteStatus.DELETED.getCode());
//                        userService.updateById(openIdUser);
//
//                        mobileUser.setOpenid(decryptionDto.getOpenid());
//                        mobileUser.setUsername(userName);
//                        mobileUser.setAvailableIntegral(availableIntegral);
//                        mobileUser.setHistoryIntegra(historyIntegra);
//                        mobileUser.setLaheiIntegral(laheiIntegral);
//                        mobileUser.setId(mobileUserId);
//                        mobileUser.setMobile(mobile);
//                        userService.updateById(mobileUser);
//                        uid= mobileUser.getId();
//                    }

                    // 修改为以有押金和月卡的用户为主，另一个用户标记删除    2020-04-14
                    boolean openIdUserCheck = false;
                    boolean mobileUserCheck = false;
                    Integer openIdUserId = openIdUser.getId();
                    Integer mobileUserId = mobileUser.getId();
                    ArrayList<Integer> list = new ArrayList<>();
                    list.add(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                    list.add(TimePackageOrderActiveStatus.FREEZE.getCode());
                    list.add(TimePackageOrderActiveStatus.INACTIVATED.getCode());

                    //检查openIdUser用户
                    TimePackageOrder timePackageOrder1 = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", openIdUserId)
                            .eq("is_deleted", DeleteStatus.NOT_DELETED)
                            .eq("status", OrderStatus.PAYED)
                            .in("active_status",list)
                            .orderBy("pay_time", false)
                            .last("LIMIT 1"));
                    //判断是否有有效月卡
                    if(Objects.isNull(timePackageOrder1)){
                        UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("user_id", openIdUserId)
                                .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                                .addFilter("( money > 0 OR company_id > 0 )")
                                .orderBy("utime", false)
                                .last("LIMIT 1"));
                        //判断是否有押金
                        if(Objects.nonNull(userWallet)){
                            openIdUserCheck = true;
                        }
                    }else{
                        openIdUserCheck = true;
                    }
                    //检查mobileUser用户
                    TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", mobileUserId)
                            .eq("is_deleted", DeleteStatus.NOT_DELETED)
                            .eq("status", OrderStatus.PAYED)
                            .in("active_status",list)
                            .orderBy("pay_time", false)
                            .last("LIMIT 1"));
                    //判断是否有有效月卡
                    if(Objects.isNull(timePackageOrder)){
                        UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("user_id", mobileUserId)
                                .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                                .addFilter("( money > 0 OR company_id > 0 )")
                                .orderBy("utime", false)
                                .last("LIMIT 1"));
                        //判断是否有押金
                        if(Objects.nonNull(userWallet)){
                            mobileUserCheck = true;
                        }
                    }else{
                        mobileUserCheck = true;
                    }
                    //根据判断合并账户
                    if(openIdUserCheck){
                        if(mobileUserCheck){
                            //都有信息不做处理
                        }else{
                            //openIdUser用户有信息，mobileUser用户无信息
                            mobileUser.setIsDeleted(DeleteStatus.DELETED.getCode());
                            userService.updateById(mobileUser);

                            openIdUser.setMobile(mobile);
                            userService.updateById(openIdUser);
                        }
                    }else{
                        if(mobileUserCheck){
                            //mobileUser用户有信息，openIdUser用户无信息
                            openIdUser.setIsDeleted(DeleteStatus.DELETED.getCode());
                            userService.updateById(openIdUser);

                            mobileUser.setOpenid(openIdUser.getOpenid());
                            mobileUser.setNickname(openIdUser.getNickname());
                            mobileUser.setThirdParty(openIdUser.getThirdParty());
                            mobileUser.setAvatar(openIdUser.getAvatar());
                            mobileUser.setGender(openIdUser.getGender());
                            userService.updateById(mobileUser);
                        }else{
                            //都无信息,以mobileUser用户为主,防止有绑定美团ID
                            openIdUser.setIsDeleted(DeleteStatus.DELETED.getCode());
                            userService.updateById(openIdUser);

                            mobileUser.setOpenid(openIdUser.getOpenid());
                            mobileUser.setNickname(openIdUser.getNickname());
                            mobileUser.setThirdParty(openIdUser.getThirdParty());
                            mobileUser.setAvatar(openIdUser.getAvatar());
                            mobileUser.setGender(openIdUser.getGender());
                            userService.updateById(mobileUser);
                        }
                    }

                    //TODO 新增操作，更新user_wx_ext
                    if(decryptionDto.getOpenid() !=null){
                        EntityWrapper<UserWxExt> wxExtEntity= new EntityWrapper<>();
                        wxExtEntity.eq("openid",decryptionDto.getOpenid());
                        Integer total =  userWxExtService.selectCount(wxExtEntity);
                        total = Objects.nonNull(total) ? total:0;
                        if(total>1){
                           int uwx_id = userWxExtDao.findOpenidMin(decryptionDto.getOpenid());
                           userWxExtDao.upOpenidDelete(decryptionDto.getOpenid(),uwx_id);
                        }

                    }
                    /*User forUpdate = new User();
                    forUpdate.setId(openIdUser.getId());
                    forUpdate.setMobile(mobile);

                    userService.updateById(forUpdate);*/

                    // clear mobile
                    //userDao.updateMobile(mobileUser.getId(), null);
                }
            } else if (mobileUser == null && openIdUser == null) {
                // 注册新用户
                Wrapper<SysUserExt> wrapper = new EntityWrapper<>();
                wrapper.eq("wx_appid", userInfoDto.getAppid());
                SysUserExt sysUserExt = sysUserExtService.selectOne(wrapper);
                if (sysUserExt == null) {
                    return null;
                }
                User user = saveUserBy(decryptionDto.getOpenid(), sysUserExt, userInfoDto);
                uid= user.getId();
            } else if (mobileUser == null) { // update mobile
                User forUpdate = new User();
                forUpdate.setId(openIdUser.getId());
                forUpdate.setMobile(mobile);
                uid= openIdUser.getId();
                userService.updateById(forUpdate);
            } else if (openIdUser == null) { // update openid
                User forUpdate = new User();
                forUpdate.setId(mobileUser.getId());
                forUpdate.setOpenid(decryptionDto.getOpenid());
                uid= mobileUser.getId();
                userService.updateById(forUpdate);
            }
        }
        /*EntityWrapper uwrapper = new EntityWrapper();
        uwrapper.eq("id",uid);
        User retUser = userService.selectOne(uwrapper);
        if(Objects.isNull(retUser)){
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_GETPHONENUMBER_ERROT);
        }*/
        /*WXOpenidDto wxOpenidDto = new WXOpenidDto();
        wxOpenidDto.setOpenid(decryptionDto.getOpenid());
        wxOpenidDto.setToken(userService.updateUserToken(retUser));*/
        return text;
    }

    @Override
    public void updateUserInfo(String openid, WXUserInfoDto userInfo) {
        if (openid == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        logger.debug("update user info openid:{}", openid);

        if (userInfo == null) {
            return;
        }

        User user = new User();
        user.setNickname(userInfo.getNickName());
        user.setAvatar(userInfo.getAvatarUrl());
        user.setGender(userInfo.getGender());
        user.setProvince(userInfo.getProvince());
        user.setCity(userInfo.getCity());
        Wrapper wrapper = new EntityWrapper<User>();
        wrapper.eq("openid", openid);
        userService.update(user, wrapper);
    }

    /**
     * 根据Code获取openid
     *
     * @param code
     * @param state
     * @return
     */
    public String getOpenid(String code, String state) {
        //获取相应的微信配置信息
        SysUserExt sysUseExt = null;
        if (redisService.containWxConfig(state)) {
            sysUseExt = JSONObject.parseObject(redisService.getWxConfig(state), SysUserExt.class);
        }
        //传递过来的参数是deviceId
        Device device = deviceService.selectById(state);
        if (device != null && sysUseExt == null) {
            sysUseExt = deviceService.getWxConfigByDeviceId(state);
        }
        if (sysUseExt == null) {
            return null;
        }
        return WxUtil.getOpenid(code, sysUseExt);
    }

    @Override
    public WXOpenidDto appGetOpenid(String code, String appId, WXUserInfoDto userInfoDto) {
        Wrapper<SysUserExt> wrapper = new EntityWrapper<>();
        wrapper.eq("wx_appid", appId);
        SysUserExt sysUserExt = sysUserExtService.selectOne(wrapper);
        if (sysUserExt == null) {
            return null;
        }
        WXSessionKeyOpenidDto sessionKeyOpenidDto = WxUtil.getSessionKeyAndOpenidByCode(appId, sysUserExt.getWxAppSecret(), code);
        if (sessionKeyOpenidDto != null) {

            // 记录用户
            logger.debug("getOpenidByCode openid:" + sessionKeyOpenidDto.getOpenid());
            User user = saveUserBy(sessionKeyOpenidDto.getOpenid(), sysUserExt, userInfoDto);

            WXOpenidDto wxOpenidDto = new WXOpenidDto();
            wxOpenidDto.setOpenid(sessionKeyOpenidDto.getOpenid());
            saveOpenidAndSessionKey(sessionKeyOpenidDto.getOpenid(), sessionKeyOpenidDto.getSessionKey());
            //TODO 2020-1-3 11:31:57 多端用户兼容，缓存
            if(userInfoDto!=null){
                userInfoDto.setAppid(appId);
                redisService.cacheWxOpenid(sessionKeyOpenidDto.getOpenid(),userInfoDto);
            }
            if(Objects.nonNull(user)){
                wxOpenidDto.setUserId(user.getId());
            }
            wxOpenidDto.setToken(userService.updateUserToken(user));
            return wxOpenidDto;
        }
        return null;
    }

    private User saveUserBy(String openid, SysUserExt sysUserExt, WXUserInfoDto wxUserInfoDto) {
        User dbUser = userService.getUserByIdOrOpenidOrMobile(openid);
        if (dbUser == null) {
            // new user
            JSONObject wxUserInfoObject = new JSONObject();
            wxUserInfoObject.put("openid", openid);

            //dbUser = new User();

            if(wxUserInfoDto != null) {
                wxUserInfoObject.put("nickname", wxUserInfoDto.getNickName());
                if(Objects.nonNull(wxUserInfoDto.getMobile())) {
                    wxUserInfoObject.put("mobile", wxUserInfoDto.getMobile());
                }
                wxUserInfoObject.put("sex", wxUserInfoDto.getGender());
                wxUserInfoObject.put("province", wxUserInfoDto.getProvince());
                wxUserInfoObject.put("city", wxUserInfoDto.getCity());
                wxUserInfoObject.put("headimgurl", wxUserInfoDto.getAvatarUrl());

                /*dbUser.setNickname(wxUserInfoDto.getNickName());
                if(Objects.nonNull(wxUserInfoDto.getMobile())) {
                    dbUser.setMobile(wxUserInfoDto.getMobile());
                }
                dbUser.setGender(wxUserInfoDto.getGender());
                dbUser.setProvince(wxUserInfoDto.getProvince());
                dbUser.setCity(wxUserInfoDto.getCity());
                dbUser.setAvatar(wxUserInfoDto.getAvatarUrl());*/
            }

            dbUser = userService.addUserByWx(wxUserInfoObject.toJSONString(), sysUserExt, sysUserExt.getSysUserId());
            /*dbUser.setOpenid(openid);
            dbUser.setWxId(sysUserExt.getWxId());*/

            if (dbUser == null) {
                // 记录用户失败
                logger.warn("[saveUserBy] can not add user,openid={}", openid);
            }
        } else {
            if(wxUserInfoDto != null) {
                updateUserInfo(openid, wxUserInfoDto);
            }
            dbUser = userService.getUserByOpenid(openid);
            // 如果 不是注册 那么就登录
            try {
                IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),dbUser.getId(),null);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return dbUser;
    }

    /**
     * 用户扫码进入微信页面,需要生成H5页面调动微信JSSDK的所需参数
     *
     * @param req
     * @param openid
     * @param param  有可能是wxId,或者deviceId
     * @return
     */
    public ResponseObject createJSSDKSignature(HttpServletRequest req, String openid, String param) {
        if (StringUtils.isBlank(openid)) {
            logger.error("====>>>>> 用户扫码未获取到openid");
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_OPENID_IS_NULL);
        }

        logger.debug("createJSSDKSignature param:" + param);

        //获取相应的微信配置信息
        SysUserExt sysUseExt = deviceService.getWxConfigByDeviceId(param);

        String wxId = LeaseUtil.judgeWxId(param);
        if (redisService.containWxConfig(wxId)) {
            sysUseExt = JSONObject.parseObject(redisService.getWxConfig(wxId), SysUserExt.class);
        }

        //传递过来的参数是deviceId
        Device device = deviceService.selectById(param);
        if (device != null && sysUseExt == null) {
            if (!deviceService.checkDeviceIsInOperator(param)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }
            sysUseExt = deviceService.getWxConfigByDeviceId(param);
        }
        if (sysUseExt == null) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_NOT_IN_OPERATOR);
        }

        //获取并保存微信用户信息
        User user;
        synchronized (this) {
            user = userService.getUserByIdOrOpenidOrMobile(openid);
            if (user == null) {//数据库中还未存储用户信息
                String wxUserinfo = WxUtil.getUserInfo(openid, sysUseExt);
                logger.info("H5页面新增微信用户：" + wxUserinfo + "，openid = " + openid);
                user = userService.addUserByWx(wxUserinfo, sysUseExt, deviceService.getDeviceOperatorSysuserid(param));
                if (user == null) {
                    logger.error("=====>>> 无法获取并保存用户信息");
                    LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_OPENID_IS_NULL);
                }
            }
        }

        //检查用户是否在黑名单
        if (UserStatus.BLACK.getCode().equals(user.getStatus())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }

        //获取JSJSTicket用户JSSDK的签名
        JSTicket jsapiTicket = WxUtil.getJSAPITicket(sysUseExt);
        if (jsapiTicket == null || StringUtils.isBlank(jsapiTicket.getTicket())) {
            logger.error("====>>>> 获取微信JSTicket出错");
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_GET_JSTICKET_ERROR);
        }

        StringBuffer reqUri = req.getRequestURL();
        if (StringUtils.isNotEmpty(req.getQueryString())) {
            reqUri = StringUtils.isNotEmpty(req.getQueryString()) ? reqUri.append("?").append(req.getQueryString()) : reqUri;
        }
        String url = req.getRequestURL().toString();
        url = url.substring(0, url.indexOf(req.getRequestURI())) + "/";

        long timestamp = System.currentTimeMillis() / 1000;
        String noncestr = RandomStringUtils.randomAlphanumeric(16);
        try {
            String signature = SHA1.jsGen("jsapi_ticket=" + jsapiTicket.getTicket(),
                    "noncestr=" + noncestr, "timestamp=" + timestamp, "url=" + url);

            Map<String, Object> result = new HashedMap();
            result.put("signature", signature);
            result.put("timestamp", timestamp);
            result.put("noncestr", noncestr);
            result.put("url", reqUri.toString());
            result.put("appId", sysUseExt.getWxAppid());
            result.put("isBind", ParamUtil.isNullOrEmptyOrZero(user.getMobile()) ? 0 : 1);
            result.put("mobile", ParamUtil.isNullOrEmptyOrZero(user.getMobile()) ? "" : user.getMobile());
            if (device != null) {
                result.put("deviceId", device.getSno());
            }
            return ResponseObject.ok(result);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 微信公众号回调处理
     *
     * @param message
     * @return
     */
    public String handleCallbackMsg(String message) {

        Map<String, String> reqMap = WxUtil.parseXml(message);

        if (reqMap == null)
            return null;
        return switchMessageTypeHandle(reqMap);
    }

    private String switchMessageTypeHandle(Map<String, String> reqMap) {
        String msgType = reqMap.get("MsgType");
        switch (msgType) {
            case "text": // 文本消息
            case "image": //媒体消息
            case "video":
            case "voice":
            case "shortvideo":
                return "";
            case "event":
                return handleEventMsg(reqMap); // 基础事件推送
            case "device_event":
                return handleDeviceEventMsg(reqMap); // 设备事件推送
            default:
                return "";
        }
    }

    private String handleDeviceEventMsg(Map<String, String> reqMap) {
        //获取微信里面的wxDid，用于获取设备
        String wxDid = reqMap.get("DeviceID");
        Device device = deviceService.selectOne(new EntityWrapper<Device>().eq("wx_did", wxDid));
        String openId = reqMap.get("OpenID");
        String wxId = reqMap.get("ToUserName");
        logger.info("微信推送设备信息==>openId:" + openId + ",微信did==>" + wxDid + ", wxId="+wxId);

        if (Objects.isNull(device)) {
            logger.error("设备不能通过" + wxDid + "获取,请查看数据库中设备是否存在");
            return "";
        }

        String event = reqMap.get("Event");
        logger.info("微信推送设备信息==>event: " + event);
        //如果是绑定设备的操作
        if ("bind".equals(event)) {
            //判断user是否已经存在于数据库（用openId和sysUserId判断），不存在就添加到数据库
            User dbUser;
            synchronized (this) {
                dbUser = userService.getUserByIdOrOpenidOrMobile(openId);
                if (dbUser == null) {
                    String userInfo = WxUtil.getUserInfoBySubscribe(openId, wxId);
                    SysUserExt sysUserExt =
                            sysUserExtService.selectOne(new EntityWrapper<SysUserExt>().eq("wx_id", wxId));
                    logger.info("绑定设备新增微信用户：" + userInfo);
                    dbUser = userService.addUserByWx(userInfo, sysUserExt, device.getOwnerId());
                }
            }
            //用户绑定设备记录表
            UserDevice userDevice = userDeviceService.selectOne(new EntityWrapper<UserDevice>().eq("openid", openId).eq("wechat_device_id", wxDid));
            userDevice = userDevice == null ? userDevice = new UserDevice(new Date()) : userDevice;
            userDevice.setUtime(new Date());
            userDevice.setWechatDeviceId(wxDid);
            userDevice.setSno(device.getSno());
            userDevice.setIsBind(BindType.BIND.getCode());
            userDevice.setMac(device.getMac());
            userDevice.setOpenid(dbUser.getOpenid());
            userDevice.setUserId(dbUser.getId());
            userDeviceService.insertOrUpdate(userDevice);
            //解绑操作
            SysUserExt sysUserExt = deviceService.getWxConfigByDeviceId(device.getSno());
            CommonEventPublisherUtils.publishEvent(new DeviceWeiXinUnBindEvent("").build(openId, wxDid, sysUserExt, userDevice));
            //判断当前用户是否是该设备的使用者
            Boolean usingFlag = deviceService.checkDeviceIfUsedByOpenid(device, openId);
            //推送消息
            sendMessage(reqMap.get("FromUserName"), openId, device, sysUserExt, usingFlag);
        } else if ("unbind".equals(event)) {
            //记录用户解绑信息（userDevice）
        } else {//其他事件
            //不管订阅和不订阅的情况
            if ("subscribe_status".equals(event) || "unsubscribe_status".equals(event)) {
                return null;
            }
        }
        return null;
    }

    private void sendMessage(String fromUserName, String toUserOpenId, Device device, SysUserExt sysUserExt, Boolean flag) {
        News news = new News();
        StringBuilder sb = new StringBuilder();
        StringBuilder firstSb = new StringBuilder();
        StringBuilder statusSb = new StringBuilder();
        StringBuilder remarkSb = new StringBuilder();
        String toUrl;
        //根据wxDid获取device
        DeviceLaunchArea deviceLaunch = deviceLaunchAreaService.selectById(device.getLaunchAreaId());
        sb.append("您扫描的设备位于：").append("\n");
        firstSb.append("您扫描的设备位于：");
        if (Objects.isNull(deviceLaunch) || StringUtils.isEmpty(deviceLaunch.getAddress())) {
            sb.append("地址不详").append("\n");
            firstSb.append("地址不详");
        } else {
            String address = deviceLaunch.getProvince() + deviceLaunch.getCity() + deviceLaunch.getArea() +
                    deviceLaunch.getAddress();
            sb.append(address).append("\n");
            firstSb.append(address);
        }
        //如果被租用中,故障，异常，离线
        if (device.getWorkStatus().equals(DeviceStatus.USING.getCode()) && flag) {
            sb.append("设备租用状态:").append("\n");
            sb.append("设备正在被您使用").append("\n");
            statusSb.append("设备正在被您使用");
            sb.append("点击阅读全文进行设备租赁").append("\n");
            remarkSb.append("点击阅读全文进行设备租赁");
            toUrl = SysConfigUtils.get(CommonSystemConfig.class).getWxAccessUrl() + device.getSno();
        } else if (device.getWorkStatus().equals(DeviceStatus.USING.getCode()) || device.getWorkStatus().equals(DeviceStatus.FAULT.getCode())
                || device.getWorkStatus().equals(DeviceStatus.STOP.getCode())) {
            sb.append("设备租用状态:").append("\n");
            String deviceTipMsgForWx = getDeviceTipMsgForWx(device.getWorkStatus());
            sb.append(deviceTipMsgForWx);
            statusSb.append(deviceTipMsgForWx);
            toUrl = SysConfigUtils.get(CommonSystemConfig.class).getWxTipUrl();
        } else if (device.getOnlineStatus().equals(DeviceStatus.OFFLINE.getCode())) {
            sb.append("设备租用状态:").append("\n");
            String deviceTipMsgForWx = getDeviceTipMsgForWx(device.getOnlineStatus());
            sb.append(deviceTipMsgForWx);
            statusSb.append(deviceTipMsgForWx);
            toUrl = SysConfigUtils.get(CommonSystemConfig.class).getWxTipUrl();
        } else {
            String deviceTipMsgForWx = getDeviceTipMsgForWx(device.getWorkStatus());
            statusSb.append(deviceTipMsgForWx);
            sb.append("设备租用价格：").append("\n");
            remarkSb.append("设备租用价格：");
            List<ProductServiceDetail> productServiceDetails = productServiceDetailService.selectList(new EntityWrapper<ProductServiceDetail>().eq("service_mode_id", device.getServiceId()));
            for (int i = 0; i < productServiceDetails.size(); ++i) {
                ProductServiceDetail p = productServiceDetails.get(i);
                String detailStr = null;
                if (i != productServiceDetails.size() - 1) {
                    detailStr = p.getNum() + p.getUnit() + p.getPrice() + "元,";
                } else {
                    detailStr = p.getNum() + p.getUnit() + p.getPrice() + "元\n";
                }
                sb.append(detailStr);
                remarkSb.append(detailStr);
            }
            sb.append("点击阅读全文进行设备租赁").append("\n");
            remarkSb.append("点击阅读全文进行设备租赁");
            //TODO:设备H5路径还没确定
            toUrl = SysConfigUtils.get(CommonSystemConfig.class).getWxAccessUrl() + device.getSno();
        }
        news.setUrl(toUrl);
        news.setPicUrl(SysConfigUtils.get(CommonSystemConfig.class).getWxNewsPicUrl());
        news.setDescription(sb.toString());
        news.setTitle(SysConfigUtils.get(CommonSystemConfig.class).getWxWelcomeMsg());
        String result = WxUtil.customSendNews(fromUserName, news, sysUserExt);
        logger.info("客服消息发送结果====》："+result);
        JSONObject jsonObject = JSONObject.parseObject(result);
        Integer errcode = jsonObject.getInteger("errcode");
        // 客户消息发送失败，转为模版消息发送
        if (errcode == null || !errcode.equals(0)) {
            JSONObject body = new JSONObject();
            body.put("touser", toUserOpenId);
            body.put("template_id", SysConfigUtils.get(CommonSystemConfig.class).getWxTipTemplateId());
            body.put("url", toUrl);
            JSONObject first = new JSONObject();
            first.put("value", firstSb.toString());
            first.put("color", "#173177");
            JSONObject keyword1 = new JSONObject();
            keyword1.put("value", device.getSno());
            keyword1.put("color", "#173177");
            JSONObject keyword2 = new JSONObject();
            keyword2.put("value", statusSb.toString());
            keyword2.put("color", "#173177");
            JSONObject remark = new JSONObject();
            remark.put("value", remarkSb.toString());
            remark.put("color", "#173177");
            JSONObject data = new JSONObject();
            data.put("first", first);
            data.put("keyword1", keyword1);
            data.put("keyword2", keyword2);
            data.put("remark", remark);
            body.put("data", data);
            String resp = WxUtil.sendTemplateNotice(body.toJSONString(), sysUserExt);
            logger.info("模版消息发送结果====》："+resp);
        }
    }

    String getDeviceTipMsgForWx(Integer status) {
        switch (status) {
            case 2:
                return "设备已离线，请选择其他设备";
            case 3:
                return "设备已被租赁，请选择其他设备";
            case 5:
                return "设备已被禁用，请选择其他设备";
            case 6:
                return "设备出现故障，请选择其他设备";
            default:
                return StringUtils.isEmpty(DeviceStatus.getName(status)) ? "设备出现问题，请选择其他设备" : "设备状态:" + DeviceStatus.getName(status);
        }
    }

    /**
     * 关注公众号消息推送:
     * <xml>
     * <ToUserName><![CDATA[gh_3c719aa39cad]]></ToUserName>
     * <FromUserName><![CDATA[oTGqGwit7iDZ0uNb_MX9D0QnvfaY]]></FromUserName>
     * <CreateTime>1499825357</CreateTime>
     * <MsgType><![CDATA[event]]></MsgType>
     * <Event><![CDATA[subscribe]]></Event>
     * <EventKey><![CDATA[]]></EventKey>
     * </xml>
     *
     * @param reqMap
     * @return
     */
    private String handleEventMsg(Map<String, String> reqMap) {
        String event = reqMap.get("Event");
        logger.info("微信推送公众号信息==>: event=" + event);
        // 关注公众号,save user info
        if ("subscribe".equals(event)) {
            String wxId = reqMap.get("ToUserName");
            String openid = reqMap.get("FromUserName");
            logger.info("微信推送公众号信息==>: wxId={}, openid={}", wxId, openid);
            if (redisService.containWxConfig(wxId)) {//WxId在缓存中存在
                String wxConfig = redisService.getWxConfig(wxId);
                if (StringUtils.isBlank(wxConfig)) {
                    return null;
                }
                SysUserExt sysUserExt = JSONObject.parseObject(redisService.getWxConfig(wxId), SysUserExt.class);
                User dbUser;
                synchronized (this) {
                    dbUser = userService.getUserByIdOrOpenidOrMobile(openid);
                    if (Objects.isNull(dbUser)) {
                        String wxUserinfo = WxUtil.getUserInfoBySubscribe(openid, sysUserExt);
                        //添加用户通过wxUserinfo
                        logger.info("关注公众号新增微信用户：" + wxUserinfo);
                        userService.addUserByWx(wxUserinfo, sysUserExt, null);
                        return XmlResp.buildText(openid, wxId, StringUtils.isBlank(sysUserExt.getWxSubscribeMsg()) ?
                                SysConfigUtils.get(CommonSystemConfig.class).getWxSubscribeMsg() :
                                sysUserExt.getWxSubscribeMsg());
                    }
                }

                // 回复欢迎语
                return XmlResp.buildText(openid, wxId, SysConfigUtils.get(CommonSystemConfig.class).getWxSubscribeMsg());
            }

            //取消关注,do nothing
            if ("unsubscribe".equals(event)) {
                //String openId = reqMap.get("FromUserName");
                return "";
            }

            // 菜单点击事件
            if ("CLICK".equals(event)) {
                return "";
            }
            return "";
        }
        else if (StringUtils.equals(event, "user_get_card")) {
            CardEvent cardEvent = new CardEvent();
            cardEvent.setWxId(reqMap.get("ToUserName"));
            cardEvent.setUserOpenid(reqMap.get("FromUserName"));
            cardEvent.setCardId(reqMap.get("CardId"));
            cardEvent.setCode(reqMap.get("UserCardCode"));

            Date createTime = new Date();
            try {
                createTime = new Date(Long.valueOf(reqMap.get("CreateTime")) * 1000);
            } catch (Exception e) {
                logger.error("get CreateTime {}", reqMap.get("CreateTime"));
            }
            cardEvent.setEventTime(createTime);

            int isGiveByFriend = 0;
            String friendOpenid = null;
            String oldUserCardCode = null;
            if (StringUtils.equals(reqMap.get("IsGiveByFriend"), "1")) {
                isGiveByFriend = 1;
                friendOpenid = reqMap.get("FriendUserName");
                oldUserCardCode = reqMap.get("OldUserCardCode");
            }
            cardEvent.setIsGiveByFriend(isGiveByFriend);
            cardEvent.setFriendOpenid(friendOpenid);
            cardEvent.setOldCode(oldUserCardCode);

            try {
                cardEventService.insert(cardEvent);
            } catch (Exception e) {
                logger.error("insert card_event exception", e);
                logger.error("insert card_event fail wxId {} cardId {} openid {}", cardEvent.getWxId(), cardEvent.getCardId(), cardEvent.getUserOpenid());
            }

            User user = userService.getUserByOpenid(cardEvent.getUserOpenid());
            Card card = cardService.selectById(cardEvent.getCardId());
            if (user != null && card != null) {
                userCardService.saveWxUserCard(user, card, cardEvent.getCode());
            } else {
                logger.warn("user openid {} not exist or card {} not exist", cardEvent.getUserOpenid(), cardEvent.getCardId());
            }

        }
        return "";
    }
}
