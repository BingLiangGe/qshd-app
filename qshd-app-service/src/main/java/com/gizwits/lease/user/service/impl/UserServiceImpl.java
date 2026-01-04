package com.gizwits.lease.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.response.AlipayUserUserinfoShareResponse;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.JwtAuthenticationDto;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.*;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.entity.china.dto.AreaDto;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.coupon.entity.CouponActiveReceiveLog;
import com.gizwits.lease.coupon.entity.InviterInfo;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.gizwits.lease.coupon.service.InviterInfoService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.event.NameModifyEvent;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.integral.RecordService;
import com.gizwits.lease.integral.StrategyService;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.integral.entity.Title;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.meituan.dto.LeaveNotifyDto;
import com.gizwits.lease.meituan.dto.RefundableInfoDto;
import com.gizwits.lease.meituan.dto.RefundableInfoqueryDto;
import com.gizwits.lease.meituan.dto.UserSyncDto;
import com.gizwits.lease.model.JSTicket;
import com.gizwits.lease.model.WeiXinSignature;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.dto.OpenCityConfig;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.user.dao.CapitalFlowDao;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.dto.*;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserMessage;
import com.gizwits.lease.user.entity.UserWxExt;
import com.gizwits.lease.user.service.UserChargeCardService;
import com.gizwits.lease.user.service.UserMessageService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.user.service.UserWxExtService;
import com.gizwits.lease.user.vo.CardNoAndNameVo;
import com.gizwits.lease.util.*;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.utils.SHA1Util;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.weixin.dto.WxUserDto;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 服务实现类
 * </p>
 *
 * @author rongmc
 * @since 2017-06-28
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {

    protected final static Logger logger = LoggerFactory.getLogger("USER_LOGGER");

    @Autowired
    private UserWxExtService userWxExtService;

    @Autowired
    private TimePackageOrderBlockedService timePackageOrderBlockedService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private CapitalFlowDao capitalFlowDao;
    @Autowired
    private CompanyUserService companyUserService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private UserMessageService userMessageService;

    @Autowired
    private RecordService recordService;

    @Autowired
    private StrategyService strategyService;

    @Autowired
    private StationUserService stationUserService;

    @Autowired
    private InviterInfoService inviterInfoService;

    @Autowired
    CouponDataService couponDataService;

    private static Map<MoveType, UserStatus> map = new HashMap<>();

    private static Map<String, String> code = new HashMap<>();



    static {
        map.put(MoveType.MOVE_IN_BLACK, UserStatus.BLACK);
        map.put(MoveType.MOVE_OUT_BLACK, UserStatus.NORMAL);
    }

    @Autowired
    private UserDao userDao;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private AgentService agentService;

    /**
     * 根据openid获取用户信息
     *
     * @param userIdentify 如果是微信用户,此处的openid对应的是各个公众号的生成的openid
     */
    @Autowired
    private UserWalletService userWalletService;

    @Autowired
    private UserChargeCardService userChargeCardService;

    @Override
    public User selectById(Serializable id) {//修复覆写父方法
        return selectOne(new EntityWrapper<User>().eq("id", id).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
    }

    @Override
    public User getUserByIdOrOpenidOrMobile(String userIdentify) {
        if (ParamUtil.isNullOrEmptyOrZero(userIdentify)) {
            return null;
        }
        //先判断ID
        User dbUser = selectById(userIdentify);
        if (dbUser != null) {
            logger.info("根据userIdentify=" + userIdentify + ",查询到用户" + dbUser.getUsername());
            return dbUser;
        }

        //判断是否是微信用户
        EntityWrapper<UserWxExt> extEntityWrapper = new EntityWrapper<>();
        extEntityWrapper.eq("openid", userIdentify).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).orderBy("ctime asc").last("limit 1");
        UserWxExt dbUserWxExt = userWxExtService.selectOne(extEntityWrapper);
        /*if (dbUserWxExt != null) {
            dbUser = userDao.findByOpenid(dbUserWxExt.getUserOpenid());
            if (dbUser == null) {
                dbUser = userDao.findByOpenid(dbUserWxExt.getOpenid());
            }
            if(Objects.nonNull(dbUserWxExt.getMoveInBlackTime())) {
                dbUser.setMoveInBlackTime(dbUserWxExt.getMoveInBlackTime());
            }
            if(Objects.nonNull(dbUserWxExt.getMoveOutBlackTime())) {
                dbUser.setMoveOutBlackTime(dbUserWxExt.getMoveOutBlackTime());
            }
            dbUser.setStatus(dbUserWxExt.getStatus());
            dbUser.setOpenid(dbUserWxExt.getOpenid());
            dbUser.setAuthorizationTime(dbUserWxExt.getAuthorizationTime());
            dbUser.setWxId(dbUserWxExt.getWxId());
            logger.info("根据openId=" + userIdentify + ",查询到用户" + dbUser.getUsername());
            return dbUser;
        }*/

        //在判断是否是手机号或第三方ID
        dbUser = userDao.findByOpenid(userIdentify);
        if (dbUser != null) {
            EntityWrapper<UserWxExt> userWxExtEntityWrapper = new EntityWrapper<>();
            userWxExtEntityWrapper.eq("user_openid", dbUser.getOpenid()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).orderBy("ctime", false);
            dbUserWxExt = userWxExtService.selectOne(userWxExtEntityWrapper);
            if (Objects.nonNull(dbUserWxExt)) {
                dbUser.setMoveInBlackTime(dbUserWxExt.getMoveInBlackTime());
                dbUser.setMoveOutBlackTime(dbUserWxExt.getMoveOutBlackTime());
                dbUser.setStatus(dbUserWxExt.getStatus());
                dbUser.setOpenid(dbUserWxExt.getOpenid());
                dbUser.setAuthorizationTime(dbUserWxExt.getAuthorizationTime());
                dbUser.setWxId(dbUserWxExt.getWxId());
            }
            logger.info("根据user_openid=" + dbUser.getOpenid() + ",查询到用户" + dbUser.getUsername());

            return dbUser;
        } else {
            return null;
        }
    }

    @Override
    public User getUserByOpenidAndExistAndNotInBlack(String openid) {
        EntityWrapper<UserWxExt> extEntityWrapper = new EntityWrapper<>();
        extEntityWrapper.eq("openid", openid).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        UserWxExt dbUserWxExt = userWxExtService.selectOne(extEntityWrapper);
        if (dbUserWxExt == null) {//说明不是微信用户
            User user = userDao.findByOpenid(openid);
            if (Objects.isNull(user) || user.getStatus().equals(UserStatus.BLACK.getCode())) {
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            return user;
        } else {
            if (dbUserWxExt.getStatus().equals(UserStatus.BLACK.getCode())) {
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            User user = userDao.findByOpenid(dbUserWxExt.getUserOpenid());
            if (user == null) {
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
            user.setMoveInBlackTime(dbUserWxExt.getMoveInBlackTime());
            user.setMoveOutBlackTime(dbUserWxExt.getMoveOutBlackTime());
            user.setStatus(dbUserWxExt.getStatus());
            user.setAuthorizationTime(dbUserWxExt.getAuthorizationTime());
            user.setOpenid(dbUserWxExt.getOpenid());
            return user;
        }
    }

    /**
     * 根据微信用户openid获取微信主体信息,返回对象的openid,为用户的unionid
     *
     * @param wxOpenid
     * @return
     */
    @Override
    public User getUserNoRecoverByWxOpenid(String wxOpenid) {
        EntityWrapper<UserWxExt> extEntityWrapper = new EntityWrapper<>();
        extEntityWrapper.eq("openid", wxOpenid).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        UserWxExt dbUserWxExt = userWxExtService.selectOne(extEntityWrapper);
        if (dbUserWxExt == null) {//说明不是微信用户
            User user = userDao.findByOpenid(wxOpenid);
            if (Objects.isNull(user) || user.getStatus().equals(UserStatus.BLACK.getCode())) {
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
        } else {
            EntityWrapper<User> userEntityWrapper = new EntityWrapper<>();
            userEntityWrapper.eq("openid", dbUserWxExt.getUserOpenid()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
            User user = selectOne(userEntityWrapper);
            if (user == null) {
                user = selectOne(new EntityWrapper<User>().eq("openid", dbUserWxExt.getOpenid()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            }
            return user;
        }
        return null;
    }

    /**
     * 获取支付宝信息
     *
     * @param userinfoShareResponse
     * @return
     */
    public User addUserByAlipay(AlipayUserUserinfoShareResponse userinfoShareResponse, SysUserExt sysUserExt) {
        String userid = userinfoShareResponse.getUserId();
        User dbUser = userDao.findByOpenid(userid);
        if (dbUser != null) {
            dbUser.setAvatar(userinfoShareResponse.getAvatar());
            dbUser.setNickname(userinfoShareResponse.getNickName());
            dbUser.setGender(getAlipayUserGender(userinfoShareResponse.getGender()));
            dbUser.setProvince(userinfoShareResponse.getProvince());
            dbUser.setCity(userinfoShareResponse.getCity());
            dbUser.setUtime(new Date());
            updateById(dbUser);
        } else {
            dbUser = new User();
            String username = userid.substring(userid.length() - 5, userid.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            dbUser.setCtime(new Date());
            dbUser.setUtime(new Date());
            dbUser.setAlipayUnionid(userid);
            dbUser.setNickname(userinfoShareResponse.getNickName());
            dbUser.setUsername(username);
            //dbUser.setPassword("qwe!123");

            dbUser.setGender(getAlipayUserGender(userinfoShareResponse.getGender()));
            dbUser.setProvince(userinfoShareResponse.getProvince());
            dbUser.setCity(userinfoShareResponse.getCity());
            dbUser.setAvatar(userinfoShareResponse.getAvatar());
            dbUser.setThirdParty(ThirdPartyUserType.ALIPAY.getCode());
            dbUser.setLastLoginTime(new Date());

            dbUser.setSysUserId(sysUserExt.getSysUserId());
            insert(dbUser);
        }
        return dbUser;
    }

    private int getAlipayUserGender(String gender) {
        if (ParamUtil.isNullOrEmptyOrZero(gender)) {
            return SexType.OTHER.getCode();
        } else if (gender.toLowerCase().equals("m")) {
            return SexType.MALE.getCode();
        } else if (gender.toLowerCase().equals("f")) {
            return SexType.FEMALE.getCode();
        } else {
            return SexType.OTHER.getCode();
        }
    }

    @Override
    public User addUserByWx(String wxUserinfoJson, SysUserExt sysUserExt, Integer sysUserid) {
        if (StringUtils.isBlank(wxUserinfoJson))
            return null;
        JSONObject jsonObject = JSON.parseObject(wxUserinfoJson);
        String openid = jsonObject.getString("openid");
        String unionid = jsonObject.getString("unionid");
        if (ParamUtil.isNullOrEmptyOrZero(unionid)) {
            unionid = openid;
        }
        // TODO: 2017/8/19 享智云确定只有一个公众号,因此不需要unionid的存在
        /**
         * 注:由于微信用户体系的缘故,相同的用户在每个公众号的openid是不同的,因此需要使用unionId作为微信用户的唯一标示
         * 在User_wx_ext表中存储对应公众号的用户openid
         */
        //查询User主表的ID
        User dbUser = userDao.findByOpenid(openid);

        EntityWrapper<UserWxExt> extEntityWrapper = new EntityWrapper<>();
        extEntityWrapper.eq("openid", openid).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        UserWxExt dbUserWxExt = userWxExtService.selectOne(extEntityWrapper);
        //用户第一次使用平台
        if (dbUser == null) {
            String username = openid.substring(openid.length() - 5, openid.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            dbUser = new User();
            dbUser.setCtime(new Date());
            dbUser.setUtime(new Date());
            dbUser.setOpenid(openid);
            dbUser.setNickname(jsonObject.getString("nickname"));
            dbUser.setUsername(username);
            //dbUser.setPassword("qwe!123");
            if(jsonObject.containsKey("mobile")) {
                dbUser.setMobile(jsonObject.getString("mobile"));
            }
            dbUser.setGender(jsonObject.getInteger("sex"));
            dbUser.setProvince(jsonObject.getString("province"));
            dbUser.setCity(jsonObject.getString("city"));
            dbUser.setAvatar(jsonObject.getString("headimgurl"));
            dbUser.setThirdParty(ThirdPartyUserType.WEIXIN.getCode());
            dbUser.setWxId(sysUserExt.getWxId());

            dbUser.setInfoState(UserInfoState.THIRD.getValue());

            dbUserWxExt = new UserWxExt();
            dbUserWxExt.setUserOpenid(unionid);
            dbUserWxExt.setOpenid(openid);
            dbUserWxExt.setWxId(sysUserExt.getWxId());
            dbUserWxExt.setSysUserId(sysUserExt.getSysUserId());
            dbUserWxExt.setCtime(new Date());



        } else {
            if (!Objects.equals(dbUser.getInfoState(), UserInfoState.SELF.getValue())) {
                dbUser.setNickname(jsonObject.getString("nickname"));
                dbUser.setGender(jsonObject.getInteger("sex"));
                dbUser.setProvince(jsonObject.getString("province"));
                dbUser.setCity(jsonObject.getString("city"));
                dbUser.setAvatar(jsonObject.getString("headimgurl"));
            }
            dbUser.setOpenid(unionid);
            dbUser.setUtime(new Date());
            dbUser.setThirdParty(ThirdPartyUserType.WEIXIN.getCode());
            if (dbUserWxExt == null) {
                dbUserWxExt = new UserWxExt();
                dbUserWxExt.setUserOpenid(unionid);
                dbUserWxExt.setOpenid(openid);
                dbUserWxExt.setWxId(sysUserExt.getWxId());
                dbUserWxExt.setSysUserId(sysUserExt.getSysUserId());
                dbUserWxExt.setCtime(new Date());
            } else {
                dbUserWxExt.setUtime(new Date());
            }
        }

        if (sysUserid != null) {
            dbUser.setSysUserId(sysUserid);
        } else {
            if (dbUser.getSysUserId() == null) {
                dbUser.setSysUserId(sysUserExt.getSysUserId());
            }
        }
        dbUser.setLastLoginTime(new Date());

        if (insertOrUpdate(dbUser)) {

            //第一次注册  添加对应积分
            //添加第一次登录积分
            try {
                IntegralUtil.createIntegralRecords(StrategyKey.REGISTER.getCode(),dbUser.getId(),null);

//                IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),dbUser.getId(),null);
            } catch (IOException e) {
                e.printStackTrace();
            }

            userWxExtService.insertOrUpdate(dbUserWxExt);
            return dbUser;
        }
        return null;
    }


    @Override
    public Page<UserForListDto> page(Pageable<UserForQueryDto> pageable) {
//        List<Integer> accessableIds = sysUserService.resolveSysUserAllSubIds(sysUserService.getCurrentUserOwner());

        UserForQueryDto queryDto = pageable.getQuery();
//        queryDto.setSysUserIds(accessableIds);
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        queryDto.setBegin(pageable.getOffsetCurrent());
        queryDto.setSize(pageable.getSize());

        //如果是代理商，查询代理商有月卡/押金的用户
        SysUser sysUser = sysUserService.getCurrentUser();
        Agent agent = agentService.getAgentBySysAccountId(sysUser.getId());
        if(Objects.nonNull(agent)){
            queryDto.setAgent_id(agent.getId());
        }

        List<User> list = userDao.listPage(queryDto);
        if (ParamUtil.isNullOrEmptyOrZero(list)) {
            return new Page<>();
        }

        Page<UserForListDto> result = new Page<>();
        result.setRecords(new ArrayList<>(list.size()));
        list.forEach(item -> {
            UserForListDto dto = new UserForListDto(item);
            //查询用户禁用备注
            if(queryDto.getStatus() == 2){
                EntityWrapper<UserWxExt> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("openid", item.getOpenid()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
                UserWxExt wxExt = userWxExtService.selectOne(entityWrapper);
                if(Objects.nonNull(wxExt)){
                    dto.setReason(wxExt.getReason());
                }
            }
            if(Objects.isNull(dto.getReason())){
                dto.setReason(item.getRemark());
            }
            dto.setId(item.getId());
            dto.setMobile(item.getMobile());
            dto.setNickname(item.getNickname());
            // 暂时将创建时间当作授权时间
            dto.setAuthorizationTime(item.getCtime());
            dto.setGenderDesc(SexType.getName(item.getGender()));
            result.getRecords().add(dto);
        });
        result.setCurrent(pageable.getCurrent());
        result.setSize(pageable.getSize());
        result.setTotal(userDao.findTotalSize(queryDto));
        return result;
    }

    @Override
    public Page<UserForBindCabinet> bindCabinetUserListPage(Pageable<UserForBindCabinetQueryDto> pageable) {
        List<Integer> accessableIds = sysUserService.resolveSysUserAllSubIds(sysUserService.getCurrentUserOwner());

        UserForBindCabinetQueryDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        queryDto.setBegin(pageable.getOffsetCurrent());
        queryDto.setSize(pageable.getSize());
        List<UserForBindCabinet> list = userDao.getBindCabinetUserList(queryDto);
        if (ParamUtil.isNullOrEmptyOrZero(list)) {
            return new Page<>();
        }
        Page<UserForBindCabinet> result = new Page<>();
        result.setRecords(new ArrayList<>(list.size()));
        list.forEach(item -> {
            UserForBindCabinet dto = new UserForBindCabinet(item);
            dto.setAccount(item.getMobile());
            // 暂时将创建时间当作授权时间
            dto.setAuthorizationTime(item.getCtime());
            dto.setGenderDesc(SexType.getName(item.getGender()));
            result.getRecords().add(dto);
        });
        result.setCurrent(pageable.getCurrent());
        result.setSize(pageable.getSize());
        result.setTotal(userDao.getBindCabinetUserListSize(queryDto.getCabinetSno()));
        return result;
    }

    @Override
    public UserForDetailDto detail(String openid) {
        User dbUser;
        UserWxExt dbUserWxExt;

        dbUser = getUserByIdOrOpenidOrMobile(openid);
        if (dbUser == null) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        EntityWrapper<UserWxExt> extEntityWrapper = new EntityWrapper<>();
        extEntityWrapper.eq("openid", dbUser.getOpenid());
        extEntityWrapper.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        dbUserWxExt = userWxExtService.selectOne(extEntityWrapper);

        UserForDetailDto result = new UserForDetailDto(dbUser);
        if (dbUserWxExt != null) {
            dbUser.setMoveInBlackTime(dbUserWxExt.getMoveInBlackTime());
            dbUser.setMoveOutBlackTime(dbUserWxExt.getMoveOutBlackTime());
            dbUser.setStatus(dbUserWxExt.getStatus());
            // 暂时将创建时间当作授权时间
            dbUser.setAuthorizationTime(dbUser.getCtime());
            dbUser.setOpenid(dbUserWxExt.getOpenid());
            if(dbUser.getStatus() == 2){
                result.setReason(dbUserWxExt.getReason());
            }
        }


        result.setGenderDesc(SexType.getName(dbUser.getGender()));
        result.setOpenid(dbUser.getOpenid());
        if (StringUtils.isBlank(dbUser.getProvince()) && StringUtils.isBlank(dbUser.getCity())) {
            result.setRegion("未知");
        } else {
           result.setRegion(dbUser.getProvince()+ "/" + dbUser.getCity());
        }
        /*
         * 企业押金来源
         */
        boolean cFlag = false; //是否是企业代缴
        boolean uFlag = false;  //是否是自费
        //押金类型
        //取企业用户
        String cCity="";
        String uCity="";
        CompanyUser companyUser = companyUserService.selectCompanyUser(dbUser.getId());
        if(Objects.nonNull(companyUser) && companyUser.getFee().doubleValue() > 0 ){
            cFlag = true;
            cCity = companyUser.getCity();
        }
        //取个人钱包
        EntityWrapper<UserWallet> eWrapper = new EntityWrapper<>();
        eWrapper.eq("user_id",dbUser.getId())
                .eq("wallet_type",WalletEnum.DEPOSIT.getCode());
        List<UserWallet> userWallets = userWalletService.selectList(eWrapper);
        if(! ParamUtil.isNullOrEmptyOrZero(userWallets)){
            for (UserWallet userWallet : userWallets){
                if(userWallet.getMoney() > 0){
                    uFlag = true;
                    if (StringUtils.isEmpty(uCity)){
                        uCity = userWallet.getCity();
                    }else{
                        uCity=uCity+","+userWallet.getCity();
                    }

                }
            }
        }
        if(cFlag && uFlag){ //既有企业代缴，也有个人自费，前端显示 企业代缴/自费
            result.setDepositType(3);
//            result.setDepositTypeDesc("企业代缴押金--"+uCity+"--"+"自费"+"--"+cCity);
            String descStr="";
            String cityArray[] = uCity.split(",");
            boolean flagIsCompany =true;
            for (int i = 0; i <cityArray.length ; i++) {
                if (cCity.equals(cityArray[i])){
                    descStr=  cCity+":自费,企业;  ("+dbUser.getCompanyName()+")";
                    flagIsCompany = false;
                }else{
                    descStr=descStr+ cityArray[i]+":自费;";
                }
            }
            if (flagIsCompany){
                descStr=descStr+cCity+":企业("+dbUser.getCompanyName()+");";
            }
            result.setDepositTypeDesc(descStr);
        } else if (cFlag) {//代缴
            result.setDepositType(CompanyUserPayType.DEPOSIT_COMPANY.getCode());
            result.setDepositTypeDesc(cCity+":企业("+dbUser.getCompanyName()+");");
        } else if (uFlag) {//自费
            result.setDepositType(CompanyUserPayType.DEPOSIT_SELF.getCode());
            result.setDepositTypeDesc(uCity+":自费;");
        } else { //无押金
            result.setDepositType(CompanyUserPayType.DEPOSIT_NO.getCode());
            result.setDepositTypeDesc("无押金");
        }
        return result;
    }

    /**
     * 移入移出黑名单
     *
     * @param dto 传递的是openid
     */
    @Override
    public boolean move(UserForMoveDto dto, MoveType moveType) {
        SysUser currentUser = sysUserService.getCurrentUser();

        UserStatus toUserStatus = map.get(moveType);
        if (Objects.isNull(toUserStatus)) {
            return false;
        }
        //TODO 暂时去除用户的归属限制
//        List<User> users = userDao.findByUnionids(dto.getUserIds(), sysUserService.resolveOwnerAccessableUserIds(sysUserService.getCurrentUser()));
        List<User> users = userDao.findByUnionids(dto.getUserIds(), new ArrayList<>());
        if (CollectionUtils.isNotEmpty(users)) {
            List<User> needToMove = users.stream().filter(user -> !Objects.equals(user.getStatus(), toUserStatus.getCode())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(needToMove)) {
                needToMove.forEach(item -> {
                    item.setStatus(toUserStatus.getCode());
                    item.setUtime(new Date());
                    if (Objects.equals(MoveType.MOVE_IN_BLACK, moveType)) {
                        logger.info("移入黑名单：系统账号id:{},移入黑名单用户:{}",currentUser.getId(),Arrays.toString(dto.getUserIds().toArray()));
                        //移入
                        item.setMoveInBlackTime(new Date());
                        item.setMoveOutBlackTime(null);
                        item.setLaheiIntegral(dto.isLaheiIntegral());
                        // 根据配置扣除积分
                        if(dto.isLaheiIntegral()){
                            Integer availableIntegral = item.getAvailableIntegral();
                            Strategy strategy = strategyService.selectOne(new EntityWrapper<Strategy>().eq("strategy_key",StrategyKey.MANUAL_BLACKLIST.getCode()));
                            if(strategy.getScore() > 0){
//                            if(availableIntegral > strategy.getScore()){
//                                item.setAvailableIntegral(availableIntegral-strategy.getScore());
//                                try {
//                                    IntegralUtil.createRecord(item,strategy,StrategyKey.MANUAL_BLACKLIST.getCode());
//                                } catch (IOException e) {
//                                    e.printStackTrace();
//                                }
//                            }
                                try {
                                    IntegralUtil.createIntegralRecords(StrategyKey.MANUAL_BLACKLIST.getCode(),item.getId(),-strategy.getScore());
                                    item.setAvailableIntegral(item.getAvailableIntegral() - strategy.getScore());
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }else {
                                try {
                                    IntegralUtil.createIntegralRecords(StrategyKey.MANUAL_BLACKLIST.getCode(),item.getId(),-availableIntegral);
                                    item.setAvailableIntegral(0);
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                        }

                    } else {
                        //移出
                        item.setMoveOutBlackTime(new Date());
                        item.setMoveInBlackTime(null);
                    }
                });
                updateBatchById(needToMove);
            }
        }


        EntityWrapper<UserWxExt> entityWrapper = new EntityWrapper<>();
        List openids = users.stream().map(user -> user.getOpenid()).collect(Collectors.toList());
        entityWrapper.in("openid", openids).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        List<UserWxExt> wxExtList = userWxExtService.selectList(entityWrapper);

        if (CollectionUtils.isNotEmpty(wxExtList)) {
            List<UserWxExt> needToMove = wxExtList.stream().filter(user -> !Objects.equals(user.getStatus(), toUserStatus.getCode())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(needToMove)) {
                needToMove.forEach(item -> {
                    item.setStatus(toUserStatus.getCode());
                    item.setUtime(new Date());
                    if (Objects.equals(MoveType.MOVE_IN_BLACK, moveType)) {
                        //移入
                        item.setMoveInBlackTime(new Date());
                        item.setMoveOutBlackTime(null);
                        item.setReason(dto.getReason());
                    } else {
                        //移出
                        item.setMoveOutBlackTime(new Date());
                        item.setMoveInBlackTime(null);
                        item.setReason(null);
                    }
                });
                // 操作记录
                userWxExtService.updateBatchById(needToMove);
            }
        }
        return true;
    }

    @Override
    public TokenDto login(UserLoginDto userLoginDto) {
        String mobile = userLoginDto.getMobile();
        logger.info("登录手机号：" + mobile);
        User user = getUserByMobile(mobile);
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_NOT_REGISTER);
        }
        logger.error("======="+userLoginDto.getPassword());
        logger.error("======="+user.getPassword());

        if (!PasswordUtil.verify(userLoginDto.getPassword(), user.getPassword())) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_OR_PASSWORD_ERROR);
        }
        return updateUserToken(user);
    }

    @Override
    public TokenDto updateUserToken(User user) {
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, user);

        //删除掉用户的前一个token值
        String token = redisService.getAppUserId2Token(user.getId());
        if(!StringUtils.isEmpty(token)){
            redisService.deleteAppUser(token);
        }
        redisService.cacheAppUserId2Token(user.getId(), accessToken);

        TokenDto tokenDto = new TokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
        return tokenDto;
    }

    @Override
    public TokenDto login2(UserLoginDto userLoginDto) {
        String mobile = userLoginDto.getMobile();
        logger.info("登录手机号：" + mobile);
        User user = getUserByMobile(mobile);
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_NOT_REGISTER);
        }
        if (!PasswordUtil.verify(userLoginDto.getPassword(), user.getPassword())) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_OR_PASSWORD_ERROR);
        }
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, user);
        //TODO 家博会期间使用
        String res = GizwitsUtil.createUser(user.getUsername(), "799cf934e497415eaf5b743f451b6aa6");
        JSONObject json = JSONObject.parseObject(res);
        String userToken = String.valueOf(json.get("token"));
        String uid = String.valueOf(json.get("uid"));
        TokenDto tokenDto = new TokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
        tokenDto.setUserToken(userToken);
        tokenDto.setUid(uid);
        return tokenDto;
    }

    /**
     * 美团同步获取授权信息
     * @param mtDeviceId
     * @return
     */
    @Override
    public TokenDto mtlogin(String mtDeviceId) {
        logger.info("mt登录：" + mtDeviceId);
        User user = getUserByMtDeviceId(mtDeviceId);
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_BIND_ID_ERROR);
        }
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, user);
        //TODO 美团同步使用
        TokenDto tokenDto = new TokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
        tokenDto.setUserToken(accessToken);
        tokenDto.setUid(user.getId().toString());
        return tokenDto;
    }

    /**
     * 美团隐藏式校验同步获取授权信息
     * @param authDto
     * @return
     */
    @Override
    public TokenDto mtAuthlogin(UserForAuthDto authDto) {
        logger.info("mt隐藏式登录：{},mobileMd5:{}" , authDto.getMtDriverId(),authDto.getMobile());
        User user = getUserByMtDeviceId(authDto.getMtDriverId());
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_BIND_ID_ERROR);
        }
        if (Objects.isNull(user.getMobile())) {
            LeaseException.throwSystemException(LeaseExceEnums.ERROE_MOBILE);
        }
        //校验手机号MD5
        String mobileMd5= SHA1Util.getMd5(user.getMobile());
        if(!mobileMd5.equals(authDto.getMobile())){
            logger.error("mt隐藏式登录校验手机号失败|mobile={},md5={},mtMobile={}",user.getMobile(),mobileMd5,authDto.getMobile());
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_BIND_USER_ERROR);
        }
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, user);
        //TODO 美团同步使用
        TokenDto tokenDto = new TokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
        tokenDto.setUserToken(accessToken);
        tokenDto.setUid(user.getId().toString());
        tokenDto.setUserMobile(user.getMobile());
        if(Objects.nonNull(user.getName())){
            tokenDto.setUserName(user.getName());
        }else if(Objects.nonNull(user.getNickname())){
            tokenDto.setUserName(user.getNickname());
        }

        return tokenDto;
    }

    @Override
    public TokenDto thirdLogin(UserForThirdLoginDto dto) {
        Integer thirdType = dto.getThirdType();
        ThirdPartyLoginType thirdPartyLoginType = ThirdPartyLoginType.get(thirdType);
        if (thirdPartyLoginType == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        logger.info("第三方登录类型：" + thirdPartyLoginType.getName());
        String openId = dto.getOpenId();
        User user = null;
        switch (thirdPartyLoginType) {
            case WX:
                user = selectOne(new EntityWrapper<User>().eq("openid", openId).isNotNull("mobile").eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
                break;
            case TENCENT:
                user = selectOne(new EntityWrapper<User>().eq("tencent_unionid", openId).isNotNull("mobile").eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        }
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, user);
        //TODO 家博会期间使用
        String res = GizwitsUtil.createUser(user.getUsername(), "799cf934e497415eaf5b743f451b6aa6");
        JSONObject json = JSONObject.parseObject(res);
        String userToken = String.valueOf(json.get("token"));
        String uid = String.valueOf(json.get("uid"));
        TokenDto tokenDto = new TokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
        tokenDto.setUserToken(userToken);
        tokenDto.setUid(uid);
        return tokenDto;
    }

    @Override
    public void register(UserForRegisterDto userForRegisterDto) {
        if (!Objects.equals(userForRegisterDto.getMessage(), redisService.getRegisterMessageCode(userForRegisterDto.getMobile()))) {
            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
        }
        if (StringUtils.isEmpty(userForRegisterDto.getWeChatUnionId())) {
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_OPENID_IS_NULL);
        }
        checkMobileExist(userForRegisterDto.getMobile());
        User user = selectOne(new EntityWrapper<User>().eq("openid", userForRegisterDto.getWeChatUnionId()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if (Objects.isNull(user)) {
            user = new User();
            String mobile = userForRegisterDto.getMobile();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
        }
        user.setMobile(userForRegisterDto.getMobile());
        user.setPassword(PasswordUtil.generate(userForRegisterDto.getPassword()));
        user.setOpenid(userForRegisterDto.getWeChatUnionId());
        user.setSinaUnionid(userForRegisterDto.getSinaUnionid());
        user.setBaiduUnionid(userForRegisterDto.getBaiduUniond());
        user.setCtime(new Date());
        user.setUtime(new Date());
        user.setLastLoginTime(new Date());
        insertOrUpdate(user);
        code.clear();

    }

    @Override
    public TokenDto register(UserForRegisterDto userForRegisterDto, Integer browserAgentType) {
        //验证图形
        if (!ParamUtil.isNullOrEmptyOrZero(userForRegisterDto.getPictureId())) {
            String pictrue = redisService.getPictureCode(userForRegisterDto.getPictureId());
            if (!Objects.equals(pictrue.toUpperCase(), userForRegisterDto.getPictureCode().toUpperCase())) {
                LeaseException.throwSystemException(LeaseExceEnums.PICTURE_CODE_ERROR);
            }
        }

//        if (!Objects.equals(userForRegisterDto.getMessage(), redisService.getRegisterMessageCode(userForRegisterDto.getMobile()))) {
//            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
//        }
        User user = null;
        //微信端绑定
        if (browserAgentType.equals(ThirdPartyUserType.WEIXIN.getCode())) {
            user = getUserNoRecoverByWxOpenid(userForRegisterDto.getWeChatUnionId());
            //普通浏览器注册
        } else if (browserAgentType.equals(ThirdPartyUserType.NORMAL.getCode())) {
            user = new User();
            String mobile = userForRegisterDto.getMobile();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setMobile(userForRegisterDto.getMobile());
            user.setInfoState(UserInfoState.SELF.getValue());

        } else if (browserAgentType.equals(ThirdPartyUserType.ALIPAY.getCode())
                || browserAgentType.equals(ThirdPartyUserType.BAIDU.getCode())
                || browserAgentType.equals(ThirdPartyUserType.SINA.getCode())) {
            user = getUserByIdOrOpenidOrMobile(userForRegisterDto.getAlipayUnionid());

        }
        if (user == null) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        user.setMobile(userForRegisterDto.getMobile());
        user.setPassword(PasswordUtil.generate(userForRegisterDto.getPassword()));
        user.setCtime(new Date());
        user.setUtime(new Date());
        user.setLastLoginTime(new Date());
        insertOrUpdate(user);
        UserLoginDto dto = new UserLoginDto();
        dto.setMobile(user.getMobile());
        dto.setPassword(userForRegisterDto.getPassword());
        return login(dto);
    }


    @Override
    public TokenDto register2(UserForRegisterDto userForRegisterDto, Integer browserAgentType) {
        //验证图形
        if (!ParamUtil.isNullOrEmptyOrZero(userForRegisterDto.getPictureId())) {
            String pictrue = redisService.getPictureCode(userForRegisterDto.getPictureId());
            if (!Objects.equals(pictrue.toUpperCase(), userForRegisterDto.getPictureCode().toUpperCase())) {
                LeaseException.throwSystemException(LeaseExceEnums.PICTURE_CODE_ERROR);
            }
        }

        if (!Objects.equals(userForRegisterDto.getMessage(), redisService.getRegisterMessageCode(userForRegisterDto.getMobile()))) {
            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
        }
        User user = null;
        //微信端绑定
        if (browserAgentType.equals(ThirdPartyUserType.WEIXIN.getCode())) {
            user = getUserNoRecoverByWxOpenid(userForRegisterDto.getWeChatUnionId());
            //普通浏览器注册
        } else if (browserAgentType.equals(ThirdPartyUserType.NORMAL.getCode())) {
            user = new User();
            String mobile = userForRegisterDto.getMobile();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setMobile(userForRegisterDto.getMobile());
            user.setInfoState(UserInfoState.SELF.getValue());

        } else if (browserAgentType.equals(ThirdPartyUserType.ALIPAY.getCode())
                || browserAgentType.equals(ThirdPartyUserType.BAIDU.getCode())
                || browserAgentType.equals(ThirdPartyUserType.SINA.getCode())) {
            user = getUserByIdOrOpenidOrMobile(userForRegisterDto.getAlipayUnionid());

        }
        if (user == null) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        user.setMobile(userForRegisterDto.getMobile());
        user.setPassword(PasswordUtil.generate(userForRegisterDto.getPassword()));
        user.setCtime(new Date());
        user.setUtime(new Date());
        user.setLastLoginTime(new Date());
        insertOrUpdate(user);
        UserLoginDto dto = new UserLoginDto();
        dto.setMobile(user.getMobile());
        dto.setPassword(userForRegisterDto.getPassword());
        return login2(dto);
    }

    @Transactional
    @Override
    public TokenDto thirdRegister(UserForThirdRegisterDto dto) {
        String thirdPartRegisterWithMobile =
                SysConfigUtils.get(CommonSystemConfig.class).getThirdPartRegisterWithMobile();
        Boolean needMobile = null;
        try {
            needMobile = Boolean.parseBoolean(thirdPartRegisterWithMobile);
        } catch (Exception e) {
            logger.error("不能判断是否需要绑定手机号", e);
        }

        User user = new User();

        if (BooleanUtils.isTrue(needMobile)) {
            // 注册需要手机号、验证码、密码
            if (StringUtils.isBlank(dto.getMobile()) || StringUtils.isBlank(dto.getMessage()) || StringUtils.isBlank(dto.getPassword())) {
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
            }
            user.setMobile(dto.getMobile());
            // 校验验证码
            if (!Objects.equals(dto.getMessage(), redisService.getRegisterMessageCode(dto.getMobile()))) {
                throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
            }
            // 设置密码
            user.setPassword(PasswordUtil.generate(dto.getPassword()));

        }

        String username = RandomStringUtils.randomAlphanumeric(10);
        user.setUsername(username);
        logger.info("======>第三方注册， openId = " +dto.getOpenId());
        String nickname = null;
        Integer sex = null;
        String avatar = null;
        if (dto.getThirdType().equals(ThirdPartyLoginType.WX.getCode())) {
            //判断用户是否已通过微信公众号注册用户
            User userDb = selectOne(new EntityWrapper<User>().eq("openid", dto.getOpenId()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
            if (!ParamUtil.isNullOrEmptyOrZero(userDb)) {
                userDb.setMobile(dto.getMobile());
                // 设置密码
                userDb.setPassword(PasswordUtil.generate(dto.getPassword()));
                userDb.setUsername(username);
                updateById(userDb);
                String accessToken = UUID.randomUUID().toString();
                redisService.cacheAppUser(accessToken, user);
                //TODO 家博会期间使用
                String res = GizwitsUtil.createUser(user.getUsername(), "799cf934e497415eaf5b743f451b6aa6");
                JSONObject json = JSONObject.parseObject(res);
                String userToken = String.valueOf(json.get("token"));
                String uid = String.valueOf(json.get("uid"));
                TokenDto tokenDto = new TokenDto();
                tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
                tokenDto.setUserToken(userToken);
                tokenDto.setUid(uid);
                return tokenDto;
                /*user.setOpenid(userDb.getOpenid());
                //假删除微信公众号用户
                userDb.setIsDeleted(DeleteStatus.DELETED.getCode());
                userDb.setUtime(new Date());
                updateById(userDb);
                UserWxExt userWxExt = userWxExtService.selectOne(new EntityWrapper<UserWxExt>().eq("user_openid",userDb.getOpenid()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
                if (!ParamUtil.isNullOrEmptyOrZero(userWxExt)){
                    userWxExt.setUtime(new Date());
                    userWxExt.setIsDeleted(DeleteStatus.DELETED.getCode());
                    userWxExtService.updateById(userWxExt);
                }*/
            }else {
                //微信
                String userInfo = WxUtil.getUserInfoByToken(dto.getOpenId(), dto.getToken());
                JSONObject jsonObject = JSONObject.parseObject(userInfo);
                nickname = jsonObject.getString("nickname");
                user.setWxNickname(jsonObject.getString("nickname"));
                sex = jsonObject.getInteger("sex");
                avatar = jsonObject.getString("headimgurl");
                String unionid = jsonObject.getString("unionid");
                user.setOpenid(unionid);
            }


        } else if (dto.getThirdType().equals(ThirdPartyLoginType.TENCENT.getCode())) {
            // 腾讯
            String userInfo = TencentUtil.getUserInfoByToken(dto.getOpenId(), dto.getToken());
            JSONObject jsonObject = JSONObject.parseObject(userInfo);
            nickname = jsonObject.getString("nickname");
            sex = jsonObject.getString("gender").equals(SexType.MALE.getName()) ? SexType.MALE.getCode() : SexType.FEMALE.getCode();
            avatar = jsonObject.getString("figureurl_qq_1");
            user.setTencentUnionid(dto.getOpenId());
            user.setTencentNickname(jsonObject.getString("nickname"));
        }

        user.setNickname(nickname);
        user.setGender(sex);
        user.setAvatar(avatar);
        user.setCtime(new Date());
        user.setUtime(new Date());
        user.setLastLoginTime(new Date());
        insert(user);
        code.clear();
        // 第三方注册后自动登录
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, user);
        //TODO 家博会期间使用
        String res = GizwitsUtil.createUser(user.getUsername(), "799cf934e497415eaf5b743f451b6aa6");
        JSONObject json = JSONObject.parseObject(res);
        String userToken = String.valueOf(json.get("token"));
        String uid = String.valueOf(json.get("uid"));
        TokenDto tokenDto = new TokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
        tokenDto.setUserToken(userToken);
        tokenDto.setUid(uid);
        return tokenDto;
    }



  /*  @Transactional
    @Override
    public JwtAuthenticationDto thirdRegister2(UserForThirdRegisterDto dto) {
        String thirdPartRegisterWithMobile =
                SysConfigUtils.get(CommonSystemConfig.class).getThirdPartRegisterWithMobile();
        Boolean needMobile = null;
        try {
            needMobile = Boolean.parseBoolean(thirdPartRegisterWithMobile);
        } catch (Exception e) {
            logger.error("不能判断是否需要绑定手机号", e);
        }

        User user = getUserByIdOrOpenidOrMobile(dto.getOpenId());

        if (BooleanUtils.isTrue(needMobile)) {
            // 注册需要手机号、验证码、密码
            if (StringUtils.isBlank(dto.getMobile()) || StringUtils.isBlank(dto.getMessage()) || StringUtils.isBlank(dto.getPassword())) {
                LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
            }
            user.setMobile(dto.getMobile());
            // 校验验证码
            if (!Objects.equals(dto.getMessage(), redisService.getRegisterMessageCode(dto.getMobile()))) {
                throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
            }
            // 设置密码
            user.setPassword(PasswordUtil.generate(dto.getPassword()));
        }

        logger.info("======> 微信第三方注册，绑定手机号， openId = " +dto.getOpenId());

        user.setUtime(new Date());
        updateById(user);
        code.clear();
        // 第三方注册后自动登录
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, user);
        return new JwtAuthenticationDto(accessToken);
    }
*/

    @Override
    public void messageCodeForRegister(String mobile) {
        String message = null;//redisService.getRegisterMessageCode(mobile);
        int count = selectCount(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if (count > 0) {// 用户已经注册过，发送短信验证码提供登陆使用，使用的验证码的模板
            logger.error("==========messageCodeForRegister===用户已经注册过，发送短信验证码提供登陆使用，使用的验证码的模板===");
        }else{
            logger.error("========messageCodeForRegister====未能注册===");
        }
//        message="1234";//micheal test
        if(mobile.equals("13164707736")){
            message="1234";//micheal test
            redisService.cacheRegisterMessageCode(mobile, message, 300L);
            return;
        }
        if (message==null){
            message = sendMessageCode(mobile);
        }

        redisService.cacheRegisterMessageCode(mobile, message, 300L);

//        code.put(mobile, message);
    }

    @Override
    public TokenDto messageCodeForLogin(UserForRegisterDto userForRegisterDto) throws IOException {
        String mobile = userForRegisterDto.getMobile();
        String messageCode = userForRegisterDto.getMessage();
        logger.info("登录手机号：" + mobile+"  code:"+messageCode);
        String tempCode = redisService.getRegisterMessageCode(mobile);
        if (!Objects.equals(messageCode,tempCode)){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }

        boolean falg = false;
        User user = selectOne(new EntityWrapper<User>().eq("mobile", userForRegisterDto.getMobile()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if (Objects.isNull(user)) {
            user = new User();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setPassword(PasswordUtil.generate(userForRegisterDto.getPassword()));
            falg = true;
            user.setCtime(new Date());
        }

        user.setMobile(userForRegisterDto.getMobile());
        //user.setOpenid(userForRegisterDto.getWeChatUnionId());
        //user.setSinaUnionid(userForRegisterDto.getSinaUnionid());
        //user.setBaiduUnionid(userForRegisterDto.getBaiduUniond());
        user.setUtime(new Date());
        user.setLastLoginTime(new Date());
        insertOrUpdate(user);
        code.clear();
        // 添加登录注册积分
        if(falg){
            user = selectOne(new EntityWrapper<User>().eq("mobile",user.getMobile()));
            IntegralUtil.createIntegralRecords(StrategyKey.REGISTER.getCode(),user.getId(),null);
        }
        IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),user.getId(),null);

        return updateUserToken(user);
    }

    private String sendMessageCode(String mobile) {
//        String appMessage = SysConfigUtils.get(CommonSystemConfig.class).getMessageCodeParamApp();
        String tplValue = SysConfigUtils.get(CommonSystemConfig.class).getMessageCodeTemplate();
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();


        Map<String, String> params = new HashedMap();

        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        String message ="";
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)){
            String templageId = SysConfigUtils.get(CommonSystemConfig.class).getMessageCodeTemplateId();
            message = SmsApi.tplSendSms(apiKey, templageId, mobile, tplValue, params);
        }else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)){
            String templageId = SysConfigUtils.get(CommonSystemConfig.class).getHL_MessageCodeTemplateId();

            message = SmsUtils.tplSendSms(apiKey, templageId, mobile, tplValue, params);
        }else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)){
            message = YunXinSmsUtils.tplSendSms(mobile, tplValue, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            message = RuoFengSmsUtils.tplSendSms(mobile, tplValue, params);
        }


        return message;
    }

    @Override
    public void sendLowBatteryWarning(String mobileNum) {
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();
        String warningText = "您电池的电量低于30%，请及时充电";
//        String apikey, String text, String mobile, Map<String, String> map
        Map<String, String> params = new HashedMap();


        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();

        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)){
            SmsApi.sendSms(apiKey, warningText,mobileNum,params);
        }else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)){
             SmsUtils.sendSms(apiKey, warningText,mobileNum,params);
        }else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)){
            YunXinSmsUtils.sendSms(warningText, mobileNum, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            RuoFengSmsUtils.sendSms(warningText, mobileNum, params);
        }

    }

    /**
     * 发送预警短信通知
     *
     * @param mobile
     * @return
     */
    private String sendMessageWarning(String mobile) {
        String tplValue = SysConfigUtils.get(CommonSystemConfig.class).getMessageCodeTemplate();
        String apiKey = SysConfigUtils.get(CommonSystemConfig.class).getMessageApiKey();


        Map<String, String> params = new HashedMap();

        String msgPlatform = SysConfigUtils.get(CommonSystemConfig.class).getMessagePlatform();
        String message = "";
        if (SmsPlatform.YUNPIAN.getCode().equals(msgPlatform)) {
            String templageId = SysConfigUtils.get(CommonSystemConfig.class).getMessageCodeTemplateId();
            message = SmsApi.tplSendSms(apiKey, templageId, mobile, tplValue, params);
        } else if (SmsPlatform.HONELIAN.getCode().equals(msgPlatform)) {
            String templageId = SysConfigUtils.get(CommonSystemConfig.class).getHL_MessageCodeTemplateId();

            message = SmsUtils.tplSendSms(apiKey, templageId, mobile, tplValue, params);
        } else if (SmsPlatform.YUNXIN.getCode().equals(msgPlatform)) {
            message = YunXinSmsUtils.tplSendSms(mobile, tplValue, params);
        }else if (SmsPlatform.RUOFENG.getCode().equals(msgPlatform)){
            RuoFengSmsUtils.tplSendSms(mobile, tplValue, params);
        }


        return message;
    }

    @Override
    public void messageCode(String mobile) {

        SysUser user = sysUserService.selectOne(new EntityWrapper<SysUser>().eq("mobile", mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            throw new SystemException(SysExceptionEnum.ILLEGAL_PARAM.getCode(), SysExceptionEnum.ILLEGAL_PARAM.getMessage());
        }
        String _code = sendMessageCode(mobile);
        code.put(mobile, _code);
        user.setCode(_code);
        sysUserService.updateById(user);
    }

    private void checkMobileExist(String mobile) {
        int count = selectCount(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if (count > 0) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_PHONE_EXISTS);
        }
    }

    @Override
    public User getUserByMobile(String mobile) {
        User user = selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        return user;
    }

    /**
     * @Author fuzball
     * @Description 通过mtDeviceId 查询用户
     * @Date 2020/1/9 11:27
     * @Param
     * @return
     **/
    @Override
    public User getUserByMtDeviceId(String mtDeviceId) {
        User user = selectOne(new EntityWrapper<User>().eq("mt_driver_id", mtDeviceId).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        return user;
    }

    /**
     * 更新用户手机相关信息
     * @param data
     */
    @Override
    public boolean updateUserMobileVersionInfo(UserUpdateMobileInfoDto data) {
        User user = getCurrentUser();
        User forUpdate = new User();
        forUpdate.setId(user.getId());
        forUpdate.setUtime(new Date());
        if (StringUtils.isNotBlank(data.getMbrand())) {
            forUpdate.setmBrand(data.getMbrand());
        }
        if (StringUtils.isNotBlank(data.getMmodel())) {
            forUpdate.setmModel(data.getMmodel());
        }
        if (StringUtils.isNotBlank(data.getMsystemVersion())) {
            forUpdate.setmSystemVersion(data.getMsystemVersion());
        }
        if (StringUtils.isNotBlank(data.getMwxVersion())) {
            forUpdate.setmWxVersion(data.getMwxVersion());
        }
        if (StringUtils.isNotBlank(data.getMpixelRatio())) {
            forUpdate.setmPixelRatio(data.getMpixelRatio());
        }
        if (StringUtils.isNotBlank(data.getMscreen())) {
            forUpdate.setmScreen(data.getMscreen());
        }
        if (StringUtils.isNotBlank(data.getMbenchmarkLevel())) {
            forUpdate.setmBenchmarkLevel(data.getMbenchmarkLevel());
        }
        if (StringUtils.isNotBlank(data.getMlocationEnabled())) {
            forUpdate.setmLocationEnabled(data.getMlocationEnabled());
        }
        if (StringUtils.isNotBlank(data.getMlocationAuthorized())) {
            forUpdate.setmLocationAuthorized(data.getMlocationAuthorized());
        }
        if (StringUtils.isNotBlank(data.getGeTuiClinetID())) {
            forUpdate.setGetuiClientid(data.getGeTuiClinetID());
        }
        if(updateById(forUpdate)){
            return true;
        }
        return false;
    }
    @Override
    public void updateUsername(UserUpdateDto data) {
        User user = getCurrentUser();
        String oldname = user.getNickname();
        if(data.getNickname().length() > 15){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        if (!data.getNickname().equals(user.getNickname())) {
            User forUpdate = new User();
            forUpdate.setId(user.getId());
            forUpdate.setNickname(data.getNickname());
            forUpdate.setInfoState(UserInfoState.SELF.getValue());
            updateById(forUpdate);
            NameModifyEvent<Integer> nameModifyEvent = new NameModifyEvent<Integer>(user,user.getId(),oldname,data.getNickname());
            CommonEventPublisherUtils.publishEvent(nameModifyEvent);
        }
    }

    @Override
    public UserForDetailDto detail() {
        User user = getCurrentUser();
        if(Objects.nonNull(user)){
            if(Objects.isNull(user.getNickname())){
                user.setNickname("QSHD"+user.getId());
                updateById(user);
            }
        }else {
            return null;
        }

        UserForDetailDto result = getUserForDetailDto(user);

        //APP每次启动请求这个接口，增加登录打卡积分    2020-02-24
        try {
            IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),user.getId(),null);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return result;
    }

    private UserForDetailDto getUserForDetailDto(User user) {

//        if (Objects.isNull(user)) {
//            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
//        }
        UserForDetailDto result = new UserForDetailDto(user);
        result.setGenderDesc(SexType.getName(user.getGender()));
        result.setWxOpenId(user.getOpenid());
        result.setWxNickname(user.getWxNickname());
        result.setTencentOpenid(user.getTencentUnionid());
        result.setTencentNickname(user.getTencentNickname());
        // 根据用户历史积分 判断用户等级
        User u = selectById(user.getId());
        Title title = IntegralUtil.verificationIntegralLevel(u.getHistoryIntegra());
        if(Objects.nonNull(title)){
            result.setLv(title.getLevel());
            result.setTitle(title.getTitle());
            result.setAvailableIntegral(u.getAvailableIntegral());
        }
        return result;
    }

    @Override
    public User getUserByOpenid(String openid) {
        User user = userDao.findByOpenid(openid);
        return user;
    }

    @Override
    public void messageCodeForForgetPassword(String mobile) {

        User user = selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        String _code = sendMessageCode(mobile);
        redisService.cacheForgetMessageCode(mobile, _code, 300L);
       /* code.put(mobile, _code);

        user.setCode(_code);
        updateById(user);*/
    }

    @Override
    public void forgetPwd(UserResetPasswordDto userForgetPasswordDto) {
        String mobile = userForgetPasswordDto.getMobile();
        User user = getUserByMobile(mobile);
        if (ParamUtil.isNullOrEmptyOrZero(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        //验证图形
//        if (!ParamUtil.isNullOrEmptyOrZero(userForgetPasswordDto.getPictureId())) {
//            String pictrue = redisService.getPictureCode(userForgetPasswordDto.getPictureId());
//            if (!Objects.equals(pictrue.toUpperCase(), userForgetPasswordDto.getPictureCode().toUpperCase())) {
//                LeaseException.throwSystemException(LeaseExceEnums.PICTURE_CODE_ERROR);
//            }
//        }
//        if (!Objects.equals(userForgetPasswordDto.getMessage(), user.getCode())) {
        if (!Objects.equals(userForgetPasswordDto.getMessage(), redisService.getForgetMessageCode(mobile))) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }
        user.setPassword(PasswordUtil.generate(userForgetPasswordDto.getNewPassword()));
        user.setIsSetPassword(1);
        user.setUtime(new Date());
        updateById(user);
    }

    @Override
    public void resetPwd(UserForUpdatePwdDto userForUpdatePwdDto) {
        User user = getCurrentUser();
        if (!PasswordUtil.verify(userForUpdatePwdDto.getOldPassword(), user.getPassword())) {
            throw new SystemException(SysExceptionEnum.ILLEGAL_USER.getCode(), SysExceptionEnum.ILLEGAL_USER.getMessage());
        }
        User forUpdate = new User();
        forUpdate.setId(user.getId());
        forUpdate.setPassword(PasswordUtil.generate(userForUpdatePwdDto.getNewPassword()));
        forUpdate.setUtime(new Date());
        updateById(forUpdate);
    }

    @Override
    public UserForInfoDto userInfo(String mobile) {
        User user = getUserByMobile(mobile);
        UserForInfoDto userForInfoDto = new UserForInfoDto();
        userForInfoDto.setUsername(user.getUsername());
        userForInfoDto.setAvatar(user.getAvatar());
        userForInfoDto.setGender(user.getGender());
        userForInfoDto.setMobile(user.getMobile());
        userForInfoDto.setNickname(user.getNickname());
        userForInfoDto.setHasPassword(0);
        if (!ParamUtil.isNullOrEmptyOrZero(user.getOpenid())) {
            //需要更改
            userForInfoDto.setIsBindWeChat(1);
        }
        if (!ParamUtil.isNullOrEmptyOrZero(user.getAlipayUnionid())) {
            userForInfoDto.setIsBindAlipay(1);
        }
        if (!ParamUtil.isNullOrEmptyOrZero(user.getPassword())) {
            userForInfoDto.setHasPassword(1);
        }
        //TODO 需要查询用户钱包
        UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("username", user.getUsername()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()));
        if (userWallet == null) {
            userForInfoDto.setDeposit(null);
        } else {
            userForInfoDto.setDeposit(userWallet.getMoney());
        }

        return userForInfoDto;
    }

    @Override
    public UserForInfoDto getUserInfo(UserChargeCardOpenidDto openidDto) {
        User user = getUserByIdOrOpenidOrMobile(openidDto.getOpenid());
        if (user == null) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        UserForInfoDto userForInfoDto = new UserForInfoDto();
        userForInfoDto.setAvatar(user.getAvatar());
        userForInfoDto.setNickname(user.getNickname());

        userForInfoDto.setCardCount(userChargeCardService.countChargeCard(user.getId()));

        return userForInfoDto;
    }
    @Override
    public User getUserByUsername(String username) {
        return userDao.findByUsername(username);
    }

    @Override
    public boolean update(UserForInfoDto userForInfoDto) {
        User user = getCurrentUser();
        User forUpdate = new User();
        forUpdate.setId(user.getId());
        forUpdate.setUtime(new Date());
        if (StringUtils.isNotBlank(userForInfoDto.getNickname())) {
            //TODO 2019-3-6 11:07:54 如果用户昵称为null 或 "" 字符串，则设置为用户+ID  例：用户23511
            if (ParamUtil.isNullOrEmptyOrZero(userForInfoDto.getNickname())) {
                forUpdate.setNickname("用户" + user.getId());
                //updateById(dbUser);


            } else {
                forUpdate.setNickname(userForInfoDto.getNickname());
            }

            // 更新积分记录
            List<Record> records = recordService.selectList(new EntityWrapper<Record>()
                    .eq("user_id",user.getId())
                    .isNull("user_name"));
            for(Record record : records){
                record.setUserName(userForInfoDto.getNickname());
                recordService.updateById(record);
            }
            // 更新推送消息
            List<UserMessage> userMessages = userMessageService.selectList(new EntityWrapper<UserMessage>()
                    .eq("user_id",user.getId()).eq("status",0));
            for(UserMessage userMessage : userMessages){
                userMessage.setMessage(userMessage.getMessage().replace("null",userForInfoDto.getNickname()));
                userMessageService.updateById(userMessage);
            }
        }
        if (userForInfoDto.getGender() != null) {
            forUpdate.setGender(userForInfoDto.getGender());
            forUpdate.setInfoState(UserInfoState.SELF.getValue());
        }
        if (StringUtils.isNotBlank(userForInfoDto.getProvince())) {
            forUpdate.setProvince(userForInfoDto.getProvince());
            forUpdate.setInfoState(UserInfoState.SELF.getValue());
        }
        if (StringUtils.isNotBlank(userForInfoDto.getCity())) {
            forUpdate.setCity(userForInfoDto.getCity());
            forUpdate.setInfoState(UserInfoState.SELF.getValue());
        }
        if (StringUtils.isNotBlank(userForInfoDto.getAvatar())) {
            forUpdate.setAvatar(userForInfoDto.getAvatar());
            forUpdate.setInfoState(UserInfoState.SELF.getValue());
        }
        if (Objects.equals(userForInfoDto.getIsBindWeChat(), 0)) {
            userWxExtService.delete(new EntityWrapper<UserWxExt>().eq("openid", user.getOpenid()));//删除微信用户扩展表信息
            forUpdate.setOpenid(" ");
        }
        if (Objects.equals(userForInfoDto.getIsBindAlipay(), 0)) {
            forUpdate.setAlipayUnionid(" ");
        }

        if(updateById(forUpdate)){

            return true;
        }
        return false;
    }

    private void thirdBind(User userFromDb, UserForThirdBindDto dto) {
        Integer thirdType = dto.getThirdType();
        ThirdPartyLoginType thirdPartyLoginType = ThirdPartyLoginType.get(thirdType);
        if (thirdPartyLoginType == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        logger.info("第三方绑定类型：" + thirdPartyLoginType.getName());
        String openId = dto.getOpenId();
        User userForUpdate = new User();
        userForUpdate.setId(userFromDb.getId());
        String nickname = null;
        Integer sex = null;
        String avatar = null;
        switch (thirdPartyLoginType) {
            case WX:
                //判断微信是否已被其他账号绑定
                EntityWrapper<User> entity = new EntityWrapper<>();
                entity.eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()).eq("openid",openId).isNotNull("mobile");
                if (!ParamUtil.isNullOrEmptyOrZero(selectOne(entity))){
                    LeaseException.throwSystemException(LeaseExceEnums.CANT_BIND);
                }
                //判断用户是否已通过公众号扫码过
                EntityWrapper<User> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("openid", openId).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
                User user = selectOne(entityWrapper);
                if (!ParamUtil.isNullOrEmptyOrZero(user)){
                    //假删除微信公众号用户
                    user.setIsDeleted(DeleteStatus.DELETED.getCode());
                    user.setUtime(new Date());
                    updateById(user);
                    /*UserWxExt userWxExt = userWxExtService.selectOne(new EntityWrapper<UserWxExt>().eq("user_openid",user.getOpenid()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
                    if (!ParamUtil.isNullOrEmptyOrZero(userWxExt)){
                        userWxExt.setUtime(new Date());
                        userWxExt.setIsDeleted(DeleteStatus.DELETED.getCode());
                        userWxExtService.updateById(userWxExt);
                    }*/
                }
                String userInfoWx = WxUtil.getUserInfoByToken(openId, dto.getToken());
                JSONObject jsonObjectWx = JSONObject.parseObject(userInfoWx);
                nickname = jsonObjectWx.getString("nickname");
                userForUpdate.setWxNickname(nickname);
                sex = jsonObjectWx.getInteger("sex");
                avatar = jsonObjectWx.getString("headimgurl");
                userForUpdate.setOpenid(openId);
                break;
            case TENCENT:
                //qq是否已被其他账号绑定绑定
                EntityWrapper<User> entity1 = new EntityWrapper<>();
                entity1.eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()).eq("tencent_unionid",openId).isNotNull("mobile");
                if (!ParamUtil.isNullOrEmptyOrZero(selectOne(entity1))){
                    LeaseException.throwSystemException(LeaseExceEnums.CANT_BIND);
                }
                String userInfoTc = TencentUtil.getUserInfoByToken(openId, dto.getToken());
                JSONObject jsonObjectTc = JSONObject.parseObject(userInfoTc);
                nickname = jsonObjectTc.getString("nickname");
                userForUpdate.setTencentNickname(nickname);
                sex = jsonObjectTc.getString("gender").equals(SexType.MALE.getName()) ? SexType.MALE.getCode() : SexType.FEMALE.getCode();
                avatar = jsonObjectTc.getString("figureurl_qq_1");
                userForUpdate.setTencentUnionid(openId);
                break;
        }
   /* // 自动从第三方帐号补全信息
    if (StringUtils.isBlank(userFromDb.getNickname())) {
        userForUpdate.setNickname(nickname);
    }*/
        if (userFromDb.getGender() == null) {
            userForUpdate.setGender(sex);
        }
        if (StringUtils.isBlank(userFromDb.getAvatar())) {
            userForUpdate.setAvatar(avatar);
        }
        userForUpdate.setUtime(new Date());
        updateById(userForUpdate);
    }

    @Override
    public void thirdBindByToken(UserForThirdBindDto dto) {
        User userFromDb = getCurrentUser();
        thirdBind(userFromDb, dto);
    }

    @Override
    public JwtAuthenticationDto thirdBindByMobile(UserForThirdBindDto dto) {
        // 绑定需要手机号、验证码
        if (StringUtils.isBlank(dto.getMobile()) || StringUtils.isBlank(dto.getMessage())) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        User userFromDb = getUserByMobile(dto.getMobile());
        if (!ParamUtil.isNullOrEmptyOrZero(userFromDb)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        // 校验验证码
        if (!Objects.equals(dto.getMessage(),  redisService.getBindMessageCode(dto.getMobile()))) {
            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
        }

        thirdBind(userFromDb, dto);

        // 第三方绑定后自动登录
        String accessToken = UUID.randomUUID().toString();
        redisService.cacheAppUser(accessToken, selectById(userFromDb.getId()));
        return new JwtAuthenticationDto(accessToken);
    }

    @Override
    public void messageCodeForBind(String mobile){
        User user = selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NOT_EXIT);
        }
        String code = sendMessageCode(mobile);
        redisService.cacheBindMessageCode(mobile, code, 300L);
        logger.info("手机号码：，{}，验证码：{}", mobile, code);

    }

    /**
     * @param dto
     * @return
     * @Author fuzball
     * @Description 查询美团用户能否退款，返回可退款金额信息以及退款单号
     * @Date 2019/12/27 9:42
     * @Param
     */
    @Override
    public RefundableInfoDto checkMeituanIsRefund(User user, RefundableInfoqueryDto dto) {
        List<RefundableInfoqueryDto.RefundItemParam> itemParamList = dto.getRefundItems();

        RefundableInfoDto refundableInfoDto = new RefundableInfoDto();
        List<RefundableInfoDto.RefundItem> refundItemList = new ArrayList<>();
        refundableInfoDto.setMtDriverId(dto.getMtDriverId());
        //查询有无订单
        List<OrderBase> orderBaseList = orderBaseService.findByUserIdAndStatus(user.getId(), OrderStatus.USING.getCode());
        if(user.getStatus().equals(UserStatus.BLACK.getCode())) {
            //TODO 2020-2-28 15:41:39新增判断是否在黑名单
            for (RefundableInfoqueryDto.RefundItemParam param : itemParamList) {
                RefundableInfoDto.RefundItem item = new RefundableInfoDto.RefundItem();
                item.setTradeNo(param.getTradeNo());
                item.setRefundable(0);//是否可退 1可退 0不可退
                item.setIsAll(0);//是否全部退款1 全部退 0 部分退
                item.setRefundValue(0);//退款⾦额
                item.setRefundType(param.getRefundType());//1押⾦ 2租⾦
                item.setRefundDesc("用户在黑名单，请联系客服");
                refundItemList.add(item);
            }
            refundableInfoDto.setRefundItems(refundItemList);
        }else if (Objects.nonNull(orderBaseList)) {
            for (RefundableInfoqueryDto.RefundItemParam param : itemParamList) {
                RefundableInfoDto.RefundItem item = new RefundableInfoDto.RefundItem();
                item.setTradeNo(param.getTradeNo());
                item.setRefundable(0);//是否可退 1可退 0不可退
                item.setIsAll(0);//是否全部退款1 全部退 0 部分退
                item.setRefundValue(0);//退款⾦额
                item.setRefundType(param.getRefundType());//1押⾦ 2租⾦
                item.setRefundDesc("有使用中电池订单，请先归还电池");
                refundItemList.add(item);
            }
            refundableInfoDto.setRefundItems(refundItemList);
        } else {
            //无使用中订单，查询系统押金和租金
            for (RefundableInfoqueryDto.RefundItemParam param : itemParamList) {
                RefundableInfoDto.RefundItem item = new RefundableInfoDto.RefundItem();
                UserWalletChargeOrder chargeOrder = userWalletService.findValidRefundMeituanDeposit(user, param.getTradeNo());
                if (Objects.nonNull(chargeOrder)) {
                    //TODO 2020-3-4 10:30:58 判断订单状态符合退款条件  订单状态为已退款和退款失败
                    if(chargeOrder.getStatus().equals(OrderStatus.FINISH.getCode())|| chargeOrder.getStatus().equals(OrderStatus.REFUND_FAIL.getCode())){
                        if (chargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {//押金
                            UserWallet userWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), chargeOrder.getProvince(), chargeOrder.getCity());
                            double refundValue = userWallet.getMoney().doubleValue();
                            if (userWallet.getMoney().doubleValue() != chargeOrder.getFee().doubleValue()) {
                                logger.info("钱包金额和订单金额不一致，用户id：{},金额：{}", chargeOrder.getUserId(), chargeOrder.getFee());
                                if (userWallet.getMoney().doubleValue() >= chargeOrder.getFee().doubleValue()) {
                                    refundValue = chargeOrder.getFee();
                                } else {
                                    refundValue = userWallet.getMoney();
                                }
                            }
                            //SELECT IFNULL(sum(current_amount),0) as overduetotal FROM capital_flow WHERE user_id=47050 and type =17;
                            //SELECT * FROM capital_flow WHERE user_id=47050 and type =17;

                            //查询是否有逾期金额-----2019-12-30 因逾期记录原因，暂不查询逾期，全额退款
                            /*EntityWrapper<CapitalFlow> capitalFlowEntityWrapper = new EntityWrapper<>();
                            capitalFlowEntityWrapper.eq("","");
                            double ovTotal = capitalFlowDao.findUserOverdueTotal(userWallet.getId());*/

                            if (refundValue > 0) {
                                item.setRefundable(1);//是否可退 1可退 0不可退
                            } else {
                                item.setRefundable(0);//是否可退 1可退 0不可退
                            }

                            item.setIsAll(0);//是否全部退款1 全部退 0 部分退
                            item.setRefundValue(refundValue);//退款⾦额
                            item.setRefundType(1);//1押⾦ 2租⾦
                            String desc = "可退押金:" + refundValue;
                            item.setRefundDesc(desc);
                        } else if (chargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {//月卡
                            double refundValue = 0;
                            int remainderDay = 0;
                            String desc = "";
                            try {
                                //查询是否有冻结记录
                                int blockCardNum = timePackageOrderBlockedService.selectCount(new EntityWrapper<TimePackageBlocked>()
                                        .eq("user_id", chargeOrder.getUserId())
                                        .eq("order_no", chargeOrder.getChargeOrderNo())
                                        .last("limit 1"));
                                if (blockCardNum > 0) {
                                    refundValue = 0;
                                    remainderDay = 0;
                                    desc="月卡有冻结过,";
                                } else {
                                    Map<String, Object> mapRefundInfo = timePackageOrderService.retreatTimePackageInfo(chargeOrder.getChargeOrderNo());
                                    refundValue = new BigDecimal(mapRefundInfo.get("reFee").toString()).doubleValue();
                                    remainderDay = Integer.valueOf(mapRefundInfo.get("remainderDay").toString());
                                }

                                if(chargeOrder.getIsrefund()){
                                    if (refundValue > 0) {
                                        item.setRefundable(1);//是否可退 1可退 0不可退
                                    } else {
                                        item.setRefundable(0);//是否可退 1可退 0不可退
                                    }
                                    desc += "可退金额:" + refundValue + ",剩余有效天数：" + remainderDay;
                                }else{
                                    item.setRefundable(0);//是否可退 1可退 0不可退
                                    desc += "该订单不可退，城市："+chargeOrder.getCity()+",申请退款金额："+refundValue +",剩余有效天数：" + remainderDay;
                                }

                                item.setIsAll(0);//是否全部退款1 全部退 0 部分退
                                item.setRefundValue(refundValue);//退款⾦额
                                item.setRefundType(2);//1押⾦ 2租⾦
                            } catch (Exception ex) {
                                item.setRefundType(2);//1押⾦ 2租⾦
                                desc = ex.getMessage();
                            }

                            item.setRefundDesc(desc);
                        } else {
                            String desc = "订单类型不匹配";
                            item.setRefundDesc(desc);
                            item.setRefundType(param.getRefundType());
                        }
                    }else {
                        String desc = "用户订单"+OrderStatus.getOrderStatus(chargeOrder.getStatus()).getMsg();
                        item.setRefundDesc(desc);
                        item.setRefundType(param.getRefundType());
                    }
                }else{
                    String desc = "未查到相应订单信息";
                    item.setRefundDesc(desc);
                    item.setRefundType(param.getRefundType());

                }

                item.setTradeNo(param.getTradeNo());
                refundItemList.add(item);
            }
            refundableInfoDto.setRefundItems(refundItemList);
        }

        return refundableInfoDto;
    }

    /**
     * @param user
     * @param mtDriverId
     * @return
     * @Author fuzball
     * @Description 校验美团用户
     * @Date 2019/12/26 17:41
     * @Param
     */
    @Override
    public User checkMeituanUser(User user, String mtDriverId) {
        if(Objects.isNull(user.getMtDriverId())){
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_BIND_ID_ERROR);
        }
        if(user.getMtDriverId().equals(mtDriverId)){
            return user;
        }
        LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_ID_MISMATCH_ERROR);
        return null;
    }

    /**
     * 微信公众号绑定手机号
     *
     * @param userForRegisterDto
     */
    @Override
    public JwtAuthenticationDto bindMobile(UserBindMobileDto userForRegisterDto) {
        String mobile = userForRegisterDto.getMobile();
        User mobileUser = selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if (!Objects.equals(userForRegisterDto.getCode()+"", redisService.getBindMessageCode(userForRegisterDto.getMobile()))) {
            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
        }
        User user = getCurrentUser();

        String accessToken = UUID.randomUUID().toString();

        //手机已注册app用户(未绑定微信）和微信公众号用户是不同的用户,需要进行用户合并,将微信公众号用户的信息合并到app用户
        if (mobileUser != null && user != null && user.getId() != mobileUser.getId() && (mobileUser.getOpenid() == null || mobileUser.getOpenid().equals(user.getOpenid()))) {
            mobileUser.setOpenid(user.getOpenid());
            mobileUser.setAddress(user.getAddress());
            mobileUser.setAlipayUnionid(user.getAlipayUnionid());
            if (ParamUtil.isNullOrEmptyOrZero(mobileUser.getGender())) {
                mobileUser.setGender(user.getGender());
            }
            if (ParamUtil.isNullOrEmptyOrZero(mobileUser.getProvince())) {
                mobileUser.setProvince(user.getProvince());
                mobileUser.setCity(user.getCity());
            }
            mobileUser.setAvatar(user.getAvatar());
            mobileUser.setBaiduUnionid(user.getBaiduUnionid());
            mobileUser.setSinaUnionid(user.getSinaUnionid());
            mobileUser.setWxId(user.getWxId());
            mobileUser.setThirdParty(user.getThirdParty());
            mobileUser.setSysUserId(user.getSysUserId());
            if (ParamUtil.isNullOrEmptyOrZero(mobileUser.getOpenid()) || ParamUtil.isNullOrEmptyOrZero(mobileUser.getWxNickname())) {
                mobileUser.setWxNickname(user.getNickname());
                mobileUser.setOpenid(user.getOpenid());
            }
            //假删除微信用户
            user.setIsDeleted(DeleteStatus.DELETED.getCode());
            user.setUtime(new Date());
            updateById(user);
            UserWxExt userWxExt = userWxExtService.selectOne(new EntityWrapper<UserWxExt>().eq("user_openid",user.getOpenid()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
            if (!ParamUtil.isNullOrEmptyOrZero(userWxExt)){
                userWxExt.setUtime(new Date());
                userWxExt.setIsDeleted(DeleteStatus.DELETED.getCode());
                userWxExtService.updateById(userWxExt);
            }
            mobileUser.setUtime(new Date());
            updateById(mobileUser);
            redisService.cacheAppUser(accessToken, mobileUser);

            //如果手机号未注册，需要发送app初始账号，密码到公众号
        } else if (ParamUtil.isNullOrEmptyOrZero(mobileUser)) {
            String code =RandomUtils.createRandomCharData(6);
            user.setPassword(PasswordUtil.generate(code));
            user.setMobile(mobile);
            user.setUtime(new Date());
            updateById(user);
            redisService.cacheAppUser(accessToken, user);
            UserWxExt userWxExt = userWxExtService.getByOpenid(user.getOpenid());
            List<String> openIds = new ArrayList<>(2);
            openIds.add(userWxExt.getOpenid());
            openIds.add(userWxExt.getOpenid());
            SysUserExt sysUserExt = sysUserExtService.selectOne(new EntityWrapper<SysUserExt>().eq("wx_id",userWxExt.getWxId()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
            JSONObject sendData = new JSONObject();
            sendData.put("touser", userWxExt.getOpenid());
            sendData.put("msgtype", "text");
            JSONObject textData = new JSONObject();
            String value = "您已成功绑定手机号：" + mobile + "，初始密码为：" + code + "，您可使用此手机号和初始密码登录APP";
            textData.put("content", value);
            sendData.put("text", textData);
            //发送文本消息到微信
            String result = WxUtil.sendTextMessage(sendData.toJSONString(), sysUserExt);
            JSONObject jsonObject = JSONObject.parseObject(result);
            Integer errcode = jsonObject.getInteger("errcode");
            // 客户消息发送失败，转为群发消息接口发送
            if (errcode == null || !errcode.equals(0)) {
                sendData.replace("touser", openIds);
                WxUtil.sendManyNotices(sendData.toJSONString(), sysUserExt);
            }
        } else if (mobileUser.getOpenid() != null && !mobileUser.getOpenid().equals(user.getOpenid())) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_BINDED);
        }
        logger.info("绑定账号后登录");

        return new JwtAuthenticationDto(accessToken);
    }

    @Override
    public void thirdUnbind(UserForThirdUnbindDto dto) {
        User user = getCurrentUser();
        Integer thirdType = dto.getThirdType();
        ThirdPartyLoginType thirdPartyLoginType = ThirdPartyLoginType.get(thirdType);
        if (thirdPartyLoginType == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        logger.info("第三方解绑类型：" + thirdPartyLoginType.getName());
        switch (thirdPartyLoginType) {
            case WX:
                user.setOpenid(null);
                user.setWxNickname(null);
                break;
            case TENCENT:
                user.setTencentUnionid(null);
                user.setTencentNickname(null);
                break;
        }
        user.setUtime(new Date());
        updateAllColumnById(user);
    }

    /**
     * 修改用户手机号
     *
     * @param mobileDto
     * @return
     */
    @Override
    public boolean updateUserMobile(UserForUpdateMobileDto mobileDto) {
        checkMobileExist(mobileDto.getNewMobile());

        User user = getCurrentUser();
        //验证旧手机号
        if (!Objects.equals(user.getMobile(), mobileDto.getOldMobile())) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        //验证密码
        if (!PasswordUtil.verify(mobileDto.getPassword(), user.getPassword())) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_OR_PASSWORD_ERROR);
        }
        //验证图形
        if (!ParamUtil.isNullOrEmptyOrZero(mobileDto.getPictureId())) {
            String pictrue = redisService.getPictureCode(mobileDto.getPictureId());
            if (!Objects.equals(pictrue.toUpperCase(), mobileDto.getPictureCode().toUpperCase())) {
                LeaseException.throwSystemException(LeaseExceEnums.PICTURE_CODE_ERROR);
            }
        }

        //验证验证码
        if (!Objects.equals(mobileDto.getNewCode(), redisService.getRegisterMessageCode(mobileDto.getNewMobile()))) {
            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
        }
        User forUpdate = new User();
        forUpdate.setId(user.getId());
        forUpdate.setMobile(mobileDto.getNewMobile());
        forUpdate.setUtime(new Date());
        return updateById(forUpdate);
    }

    @Override
    public User getCurrentUser() {
        User user = redisService.getAppUser(WebUtils.getHeader(Constants.TOKEN_HEADER_NAME));
        if (user == null)
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        return selectById(user.getId());
    }

    /**
     * 查询用户是否当日注册，判断是否为新注册用户
     *
     * @param userIdorMobile  参数为用户id或者用户手机号
     * @param timer
     * @return
     */
    @Override
    public int hasUserCount(String userIdorMobile, String timer) {
        return userDao.hasUserCount(userIdorMobile,timer);
    }

    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private ChinaAreaService chinaAreaService;

    @Override
    public void insertWxUser(Date ctime) {
        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        String str = commonSystemConfig.getDefaultManufacturerRoleId();
        String[] ids = str.split(",");
        Random random = new Random();
        String id = ids[random.nextInt(ids.length)];
        Integer roleId = Integer.parseInt(id);
        SysUser currentUser = sysUserService.getUsersByRoleId(roleId).get(0);
        SysUserExt sysUserExt = sysUserExtService.selectById(currentUser.getId());
        String openid = RandomUtils.createRandomCharData(28);
        String unionid = openid;
        String username = openid.substring(openid.length() - 5, openid.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
        User dbUser = new User();
        dbUser.setCtime(ctime);
        dbUser.setUtime(ctime);
        dbUser.setOpenid(unionid);
        dbUser.setUsername(username);
        dbUser.setLastLoginTime(ctime);
        dbUser.setSysUserId(currentUser.getId());
        Map<String, String> map = RandomUtils.getUserInfo();
        String mobile = map.get("tel");
        dbUser.setMobile(mobile);
        String nickName = map.get("name");
        dbUser.setNickname(nickName);
        dbUser.setNickname(nickName);
        String gender = map.get("sex");
        dbUser.setGender(Integer.parseInt(gender));
        String avater = map.get("avatar");
        dbUser.setAvatar(avater);
        AreaDto areaDto = chinaAreaService.getArea(0);
        if (!ParamUtil.isNullOrEmptyOrZero(areaDto)) {
            dbUser.setProvince(areaDto.getName());
            areaDto = chinaAreaService.getArea(areaDto.getCode());
            if (!ParamUtil.isNullOrEmptyOrZero(areaDto)) {
                dbUser.setCity(areaDto.getName());
            }
        }
        //标记假数据
        dbUser.setRemark("aep");
        dbUser.setThirdParty(ThirdPartyUserType.WEIXIN.getCode());
        dbUser.setInfoState(UserInfoState.THIRD.getValue());

        UserWxExt dbUserWxExt = new UserWxExt();
        dbUserWxExt.setUserOpenid(unionid);
        dbUserWxExt.setOpenid(openid);
        if (ParamUtil.isNullOrEmptyOrZero(sysUserExt.getWxId())){
            dbUserWxExt.setWxId("gdms_wxId");
        }else {
            dbUserWxExt.setWxId(sysUserExt.getWxId());
        }
        dbUserWxExt.setSysUserId(sysUserExt.getSysUserId());
        dbUserWxExt.setCtime(ctime);
        dbUserWxExt.setUtime(ctime);
        insert(dbUser);
        userWxExtService.insert(dbUserWxExt);
    }

    @Override
    public void insertAppUser(Date ctime) {
        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        String str = commonSystemConfig.getDefaultManufacturerRoleId();
        String[] ids = str.split(",");
        Random random = new Random();
        String id = ids[random.nextInt(ids.length)];
        Integer roleId = Integer.parseInt(id);
        SysUser currentUser = sysUserService.getUsersByRoleId(roleId).get(0);
        User user = new User();
        user.setCtime(ctime);
        user.setUtime(ctime);
        String openid = RandomUtils.createRandomCharData(11);
        String username = openid.substring(openid.length() - 5, openid.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
        user.setUsername(username);
        //随机生成6-18为密码
        String password = RandomUtils.getStringRandom(random.nextInt(12) + 6);
        user.setPassword(PasswordUtil.generate(password));
        Map<String, String> map = RandomUtils.getUserInfo();
        String mobile = map.get("tel");
        user.setMobile(mobile);
        String nickName = map.get("name");
        user.setNickname(nickName);
        String gender = map.get("sex");
        String avater = map.get("avatar");
        user.setAvatar(avater);
        AreaDto areaDto = chinaAreaService.getArea(0);
        if (!ParamUtil.isNullOrEmptyOrZero(areaDto)) {
            user.setProvince(areaDto.getName());
            areaDto = chinaAreaService.getArea(areaDto.getCode());
            if (!ParamUtil.isNullOrEmptyOrZero(areaDto)) {
                user.setCity(areaDto.getName());
            }
        }
        user.setGender(Integer.parseInt(gender));
        user.setInfoState(UserInfoState.SELF.getValue());
        user.setLastLoginTime(ctime);
        user.setSysUserId(currentUser.getId());
        //标记假数据
        user.setRemark("aep");
        insert(user);
    }

    @Override
    public boolean isOpenidOwnedByUser(String openid, User user) {
        if (openid == null || user == null) {
            return false;
        }

        if (StringUtils.equals(openid, user.getOpenid())) {
            return true;
        }

        UserWxExt userWxExt = userWxExtService.getByOpenid(openid);
        return userWxExt != null && StringUtils.equals(user.getOpenid(), userWxExt.getUserOpenid());
    }

	@Override
	public String messageCodeForChange(String mobile) {
//		String code = "123456";
//        redisService.cacheChangeMessageCode(mobile,code,600L);
//        code = redisService.getChangeMessageCode(mobile);
//		logger.warn("Test Cache Save Cahange Message Code ["+code+"].");
		//上面是测试代码，缓存有问题

	    User user = selectOne(new EntityWrapper<User>().eq("mobile",mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
	    if (null != user){
	        LeaseException.throwSystemException(LeaseExceEnums.MOBILE_BINDED);
	    }
	    String code = sendMessageCode(mobile);
        redisService.cacheChangeMessageCode(mobile,code,600L);
        code = redisService.getChangeMessageCode(mobile);
        logger.warn("Test Cache Save Cahange Message Code ["+code+"].");
        return code;
	}

    @Override
    public User findUserByMobile(String mobile) {
        EntityWrapper<User> querEntity = new EntityWrapper<>();
        querEntity.eq("mobile",mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        User user = selectOne(querEntity);
        return user;
    }


    @Override
    public Page<UserForListDto> agentUserPage(Pageable<UserForQueryDto> pageable) {
        List<Integer> accessableIds = sysUserService.resolveSysUserAllSubIds(sysUserService.getCurrentUserOwner());
        SysUser current = sysUserService.getCurrentUser();
        EntityWrapper<Agent> entityWrapper = new EntityWrapper<Agent>();
        entityWrapper.eq("sys_account_id",current.getId()).eq("is_deleted",0);

        Agent agent= agentService.selectOne(entityWrapper);

        UserForQueryDto queryDto = pageable.getQuery();
        queryDto.setSysUserIds(accessableIds);
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }

        queryDto.setBegin(pageable.getOffsetCurrent());
        queryDto.setSize(pageable.getSize());
        if(Objects.isNull(queryDto.getAgent_id())){
            if (Objects.nonNull(agent)){
                queryDto.setAgent_id(agent.getId());
            }
        }


        List<User> list = userDao.getAgentUserlistPage(queryDto);
        if (ParamUtil.isNullOrEmptyOrZero(list)) {
            return new Page<>();
        }
        Page<UserForListDto> result = new Page<>();
        result.setRecords(new ArrayList<>(list.size()));
        list.forEach(item -> {
            UserForListDto dto = new UserForListDto(item);
            dto.setAccount(item.getMobile());
            // 暂时将创建时间当作授权时间
            dto.setAuthorizationTime(item.getCtime());
            dto.setGenderDesc(SexType.getName(item.getGender()));
            result.getRecords().add(dto);
        });
        result.setCurrent(pageable.getCurrent());
        result.setSize(pageable.getSize());
        result.setTotal(userDao.getAllAgentUserlistSize(queryDto));
        return result;
    }

    @Override
    public User getUserByUserId(Integer userId) {
        EntityWrapper<User> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("id",userId).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
       User user =selectOne(entityWrapper);
        return user;
    }


    @Override
	public Boolean changeUserMobile(UserForChangeMobileDto mobileDto) {
		String code = redisService.getChangeMessageCode(mobileDto.getMobile());
		logger.warn("Get Cahange Message Code ["+code+"] VS Request Code ["+mobileDto.getSmsCode()+"] ");
		if(StringUtils.isEmpty(code)){
			throw new SystemException(SysExceptionEnum.MESSAGE_CHANGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_CHANGE_ERROR.getMessage());
		}
        //验证验证码
        if (!Objects.equals(mobileDto.getSmsCode(), code)) {
            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
        }
        checkMobileExist(mobileDto.getMobile());
        User user = getCurrentUser();

        User forUpdate = new User();
        forUpdate.setId(user.getId());
        forUpdate.setMobile(mobileDto.getMobile());
        forUpdate.setUtime(new Date());
        return updateById(forUpdate);
	}

    @Override
    public boolean updateMobile(UserMobileDto userMobileDto) {
        User user = new User();
        user.setId(userMobileDto.getUserId());
        user.setMobile(userMobileDto.getMobile());
        /*
        * 校验手机号码是否重复
         */
        User users = selectOne(new EntityWrapper<User>().eq("mobile",userMobileDto.getMobile()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.nonNull(users)){
            LeaseException.throwSystemException(LeaseExceEnums.DUPLICATE_NUMBER);
        }
        return  updateById(user);
    }

    @Override
    public boolean realNameAuthentication(RealNameAuthenticationDto dto) throws IOException {
        String cardNo = dto.getCardNo();
        String name = dto.getName();
        if(!RegularUtil.isIDCard(cardNo)){ //判断身份证格式
            LeaseException.throwSystemException(LeaseExceEnums.USER_CAED_ERROR);
        }
        //实名认证每个账号只能绑定一个账号,
        User oldUser = selectOne(new EntityWrapper<User>().eq("card_no", cardNo).eq("name", name).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).last("limit 1"));
        if(Objects.nonNull(oldUser)){
            LeaseException.throwSystemException(LeaseExceEnums.REAL_NAME_ERROR);
        }
        User user = getCurrentUser();

        boolean flag = BaiDuApiUtil.baiDuAuthentication(cardNo, name);
        if(flag){
            Date nowDate = new Date();
            user.setCardNo(cardNo);
            user.setName(name);
            user.setAuthenticationType(1);
            user.setUtime(nowDate);
            user.setRealNameTime(nowDate);
            flag = user.updateById();
            IntegralUtil.createIntegralRecords(StrategyKey.REAL_NAME_AUTHENTICATION.getCode(),user.getId(),null);
        }
        return flag;
    }

    @Override
    public CardNoAndNameVo getCardNoAndName() {
        User user = getCurrentUser();
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        CardNoAndNameVo vo = new CardNoAndNameVo();
        String cardNo = user.getCardNo();
        if(Objects.nonNull(cardNo)){
            cardNo = RegularUtil.CardNoRegular(cardNo);
        }
        vo.setCardNo(cardNo);
        vo.setName(user.getName());
        vo.setRealNameTime(user.getRealNameTime());
        vo.setAuthenticationType(user.getAuthenticationType());
        return vo;
    }

    @Override
    public boolean checkRealName(String sno) {
        User user = getCurrentUser();
        Integer type = user.getAuthenticationType();
        if(Objects.isNull(type)){
            type = 0;
        }
        //如果认证过，则不用实名认证
        if(type == 1){
            return false;
        }
        //根据柜子sno查询柜子地区，然后取配置的需要进行实名认证的地区比较
        String city = deviceService.getCabinetCityBySno(sno);
        String realNameCity = SysConfigUtils.get(CommonSystemConfig.class).getRealNameCityList();

        Integer userId = user.getId();
        //TODO 没有押金或者租金，不用实名认证
        //押金
        EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", userId);
        entityWrapper.eq("wallet_type", WalletEnum.DEPOSIT.getCode());
        entityWrapper.eq("city", city);
        UserWallet userWallet = userWalletService.selectOne(entityWrapper);
        boolean depositFalg = true; //有押金
        if(Objects.isNull(userWallet) || (Objects.nonNull(userWallet) && userWallet.getMoney() <= 0 )){
            //企业代缴
            CompanyUser companyUser = companyUserService.selectCompanyUser(userId);
            if(Objects.isNull(companyUser) || (Objects.nonNull(companyUser) &&  companyUser.getFee().doubleValue() <= 0)){
                depositFalg = false;
            }
        }
        // 租金
        boolean rentAmountFalg = true; //有租金
        List<TimePackageOrder> userValidOrderList = timePackageOrderService.getUserValidOrderList(userId);
        if(ParamUtil.isNullOrEmptyOrZero(userValidOrderList)){
            rentAmountFalg = false;
        }
        //没有配置地区，全地区实名认证
        if(realNameCity == "" || realNameCity == null){
            if(depositFalg && rentAmountFalg){
                return true;
            }
        }
        String[] cityArr = realNameCity.split("\\|");
        for (String s : cityArr){
            if(s.equals(city)){
                if(depositFalg && rentAmountFalg){
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void setUserBlack(String openid,String reason) {
        EntityWrapper<UserWxExt> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("openid", openid).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        UserWxExt wxExt = userWxExtService.selectOne(entityWrapper);
        wxExt.setMoveInBlackTime(new Date());
        wxExt.setMoveOutBlackTime(null);
        wxExt.setReason(reason);
        userWxExtService.updateById(wxExt);
    }

    @Override
    public List<User> getBrokengroupUserList() {
        return userDao.getBrokengroupUserList();
    }

    @Override
    public String changeAvatar(HttpServletRequest request, MultipartFile file) {
        User user = getCurrentUser();

        String avatarUrl = "";
        Boolean falg = false;
        String visit = null;
        if(Objects.nonNull(file)){
            String finame = file.getOriginalFilename();
            if (!finame.contains(".")) {
                LeaseException.throwSystemException(LeaseExceEnums.FILE_SUFFIX_ERROT);
            }
            String last = finame.substring(finame.lastIndexOf(".")+1);
            if (!(last.equals("png") || last.equals("jpg"))) {
                LeaseException.throwSystemException(LeaseExceEnums.FILE_SUFFIX_ERROT);
            }
            String localPath = SysConfigUtils.get(CommonSystemConfig.class).getAvatarImgPath();
            System.out.println(localPath);
            // 上传成功或者失败的提示
            visit = FileUtils.upload(file, localPath, file.getOriginalFilename());
            if (visit != null){
                falg = true;
            }
        }
        if(falg){
            StringBuffer url = request.getRequestURL();
            String tempContextUrl = url.delete(url.length() - request.getRequestURI().length(), url.length()).append("/").toString();
            avatarUrl = tempContextUrl+SysConfigUtils.get(CommonSystemConfig.class).getAvatarImgVisitPath()+visit;

            user.setAvatar(avatarUrl);
            updateById(user);
        }
        return avatarUrl;
    }

    @Override
    public ResponseObject userSync(UserSyncDto userSyncDto) {
        ResponseObject responseObject = new ResponseObject();
        int type = userSyncDto.getType();
        if(type==1){
            //新增用户
            //通过美团唯一标识判断用户是否存在
            User userMt = selectOne(new EntityWrapper<User>().eq("mt_driver_id", userSyncDto.getMtDriverId()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
            if(Objects.isNull(userMt)){
                //通过手机号判断用户是否存在
                User userMobile = selectOne(new EntityWrapper<User>().eq("mobile", userSyncDto.getPhone()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
                if(Objects.isNull(userMobile)){
                    //新增用户
                    userMobile = new User();
                    String mobile = userSyncDto.getPhone();
                    String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
                    userMobile.setUsername(username);
                    userMobile.setMobile(mobile);
                    userMobile.setPassword(PasswordUtil.generate("meituan"));
                    userMobile.setNickname("美团用户"+mobile);
                    userMobile.setMtDriverId(userSyncDto.getMtDriverId());
                    Date date = new Date();
                    userMobile.setCtime(date);
                    userMobile.setUtime(date);
                    userMobile.setLastLoginTime(date);
                    userMobile.setProvince(chinaAreaService.selectOne(new EntityWrapper<ChinaArea>().eq("code", 110000)).getName());
                    userMobile.setCity(chinaAreaService.selectOne(new EntityWrapper<ChinaArea>().eq("code", 110100)).getName());
                    insertOrUpdate(userMobile);
                    logger.info("新增用户="+JSONObject.toJSONString(userMobile)+"|tid={}", userSyncDto.getTid());
                    responseObject.setCode("0");
                    responseObject.setMessage("同步成功，新增用户");

                    //用户信息同步回调的数据
                    JSONArray qualificationInfos = new JSONArray();
                    JSONObject userInfo = new JSONObject();
                    userInfo.put("phone", userMobile.getMobile());
                    userInfo.put("mtDriverId", userMobile.getMtDriverId());
                    // 是否完成身份认证 0 未实名认证 1 通 过 2未通过
                    userInfo.put("realNameCertification", 0);
                    userInfo.put("qualificationInfos", qualificationInfos);
//                    userInfo.put("extInfo", "");
                    JSONObject result = new JSONObject();
                    // 1 同步成功 2 拒绝 同步
                    result.put("syncResult", 1);
                    result.put("syncDesc", "同步成功");
                    result.put("userInfo", userInfo);

                    responseObject.setData(result);
                }else{
                    //判断用户手机号是否已经同步
                    String mtDriverId = userMobile.getMtDriverId();
                    if(StringUtils.isEmpty(mtDriverId)){
                        /*//判断用户是否黑名单
                        int status = userMobile.getStatus();
                        if(status!=2){*/
                            //检查用户是否有未完成订单  TODO 2020-3-20 美团要求去除订单验证
                            /*OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>()
                                    .eq("order_status", OrderStatus.USING.getCode()).eq("user_id", userMobile.getId()));
                            if(Objects.isNull(orderBase)){*/
                                //添加美团标识
                                userMobile.setMtDriverId(userSyncDto.getMtDriverId());
                                if(Objects.isNull(userMobile.getNickname())){
                                    userMobile.setNickname("美团用户"+userMobile.getMobile());
                                }
                                Date date = new Date();
                                userMobile.setUtime(date);
                                userMobile.setLastLoginTime(date);
                                insertOrUpdate(userMobile);
                                logger.info("添加用户美团标识="+userMobile+"|tid={}", userSyncDto.getTid());
                                responseObject.setCode("0");
                                responseObject.setMessage("同步成功，添加用户美团标识");

                                // 用户信息同步回调的数据
                                JSONArray qualificationInfos = new JSONArray();
                                // 押⾦状态1 已缴纳 0 未缴纳
                                List<UserWallet> userWallets = userWalletService.selectList(new EntityWrapper<UserWallet>().eq("user_id", userMobile.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()));
                                for(UserWallet userWallet:userWallets){
                                    JSONObject qualificationInfo = new JSONObject();
                                    if(!Objects.isNull(userWallet) && new BigDecimal(userWallet.getMoney()).compareTo(new BigDecimal("0.00"))>0){
                                        qualificationInfo.put("depositStatus", 1);
                                        qualificationInfo.put("rentExpires", 0);
                                        ChinaArea chinaArea = chinaAreaService.getAreaByName(userWallet.getCity());
                                        qualificationInfo.put("cityId", chinaArea.getCode());
//                                qualificationInfo.put("brrowBatteryInfos", brrowBatteryInfos);
                                        qualificationInfos.add(qualificationInfo);
                                    }
                                }

                                JSONObject userInfo = new JSONObject();
                                userInfo.put("phone", userMobile.getMobile());
                                userInfo.put("mtDriverId", userMobile.getMtDriverId());
                                // 是否完成身份认证 0 未实名认证 1 通 过 2未通过
                                userInfo.put("realNameCertification", userMobile.getAuthenticationType());
                                userInfo.put("qualificationInfos", qualificationInfos);
//                            userInfo.put("extInfo", "");

                                JSONObject result = new JSONObject();
                                // 1 同步成功 2 拒绝 同步
                                result.put("syncResult", 1);
                                result.put("syncDesc", "同步成功");
                                result.put("userInfo", userInfo);

                                responseObject.setData(result);
                            /*}else{
                                logger.info("同步失败，用户存在正在进行中订单="+JSONObject.toJSONString(userMobile)+"|tid={}", userSyncDto.getTid());
                                responseObject.setCode("100102");
                                responseObject.setMessage("用户存在正在进行中订单");

                                //用户信息同步回调的数据
                                JSONObject result = new JSONObject();
                                // 1 同步成功 2 拒绝 同步
                                result.put("syncResult", 2);
                                result.put("syncDesc", "用户存在正在进行中订单");

                                responseObject.setData(result);
                            }*/
                        /*}else{
                            logger.info("同步失败，用户黑名单="+JSONObject.toJSONString(userMobile)+"|tid={}", userSyncDto.getTid());
                            responseObject.setCode("100101");
                            responseObject.setMessage("在⿊名单中");

                            //用户信息同步回调的数据
                            JSONObject result = new JSONObject();
                            // 1 同步成功 2 拒绝 同步
                            result.put("syncResult", 2);
                            result.put("syncDesc", "在⿊名单中");

                            responseObject.setData(result);
                        }*/
                    }else{
                        logger.info("新增用户手机号已经同步="+JSONObject.toJSONString(userMobile)+"|tid={}", userSyncDto.getTid());
                        responseObject.setCode("0");
                        responseObject.setMessage("用户已经同步过，请勿重复同步");

                        // 用户信息同步回调的数据
                        JSONArray qualificationInfos = new JSONArray();
                        // 押⾦状态1 已缴纳 0 未缴纳
                        List<UserWallet> userWallets = userWalletService.selectList(new EntityWrapper<UserWallet>().eq("user_id", userMobile.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()));
                        for(UserWallet userWallet:userWallets){
                            JSONObject qualificationInfo = new JSONObject();
                            if(!Objects.isNull(userWallet) && new BigDecimal(userWallet.getMoney()).compareTo(new BigDecimal("0.00"))>0){
                                qualificationInfo.put("depositStatus", 1);
                                qualificationInfo.put("rentExpires", 0);
                                ChinaArea chinaArea = chinaAreaService.getAreaByName(userWallet.getCity());
                                qualificationInfo.put("cityId", chinaArea.getCode());
                                qualificationInfos.add(qualificationInfo);
                            }
                        }

                        JSONObject userInfo = new JSONObject();
                        userInfo.put("phone", userMobile.getMobile());
                        userInfo.put("mtDriverId", userMobile.getMtDriverId());
                        // 是否完成身份认证 0 未实名认证 1 通 过 2未通过
                        userInfo.put("realNameCertification", userMobile.getAuthenticationType());
                        userInfo.put("qualificationInfos", qualificationInfos);

                        //用户信息同步回调的数据
                        JSONObject result = new JSONObject();
                        // 1 同步成功 2 拒绝 同步
                        result.put("syncResult", 1);
                        result.put("syncDesc", "用户已经同步过，请勿重复同步");
                        result.put("userInfo", userInfo);

                        responseObject.setData(result);
                    }
                }
            }else{
                logger.info("新增用户美团标识已经存在="+JSONObject.toJSONString(userMt)+"|tid={}", userSyncDto.getTid());
                responseObject.setCode("0");
                responseObject.setMessage("同步成功");

                // 用户信息同步回调的数据
                JSONArray qualificationInfos = new JSONArray();
                // 押⾦状态1 已缴纳 0 未缴纳
                List<UserWallet> userWallets = userWalletService.selectList(new EntityWrapper<UserWallet>().eq("user_id", userMt.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()));
                for(UserWallet userWallet:userWallets){
                    JSONObject qualificationInfo = new JSONObject();
                    if(!Objects.isNull(userWallet) && new BigDecimal(userWallet.getMoney()).compareTo(new BigDecimal("0.00"))>0){
                        qualificationInfo.put("depositStatus", 1);
                        qualificationInfo.put("rentExpires", 0);
                        ChinaArea chinaArea = chinaAreaService.getAreaByName(userWallet.getCity());
                        qualificationInfo.put("cityId", chinaArea.getCode());
//                                qualificationInfo.put("brrowBatteryInfos", brrowBatteryInfos);
                        qualificationInfos.add(qualificationInfo);
                    }
                }

                JSONObject userInfo = new JSONObject();
                userInfo.put("phone", userMt.getMobile());
                userInfo.put("mtDriverId", userMt.getMtDriverId());
                // 是否完成身份认证 0 未实名认证 1 通 过 2未通过
                userInfo.put("realNameCertification", userMt.getAuthenticationType());
                userInfo.put("qualificationInfos", qualificationInfos);
//                            userInfo.put("extInfo", "");

                JSONObject result = new JSONObject();
                // 1 同步成功 2 拒绝 同步
                result.put("syncResult", 1);
                result.put("syncDesc", "同步成功");
                result.put("userInfo", userInfo);

                responseObject.setData(result);
            }
        }else if(type==2){
            //更新手机号
            //通过美团唯一标识判断用户是否存在
            User userMt = selectOne(new EntityWrapper<User>().eq("mt_driver_id", userSyncDto.getMtDriverId()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
            if(!Objects.isNull(userMt)){
                //判断是否重复手机号
                if(!userMt.getMobile().equals(userSyncDto.getPhone())){
                    //通过新手机号判断用户是否存在
                    User userMobile = selectOne(new EntityWrapper<User>().eq("mobile", userSyncDto.getPhone()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
                    if(Objects.isNull(userMobile)){
                        userMt.setMobile(userSyncDto.getPhone());
                        Date date = new Date();
                        userMt.setUtime(date);
                        userMt.setLastLoginTime(date);
                        insertOrUpdate(userMt);
                        logger.info("更新手机号成功="+JSONObject.toJSONString(userMt)+"|tid={}", userSyncDto.getTid());
                        responseObject.setCode("0");
                        responseObject.setMessage("同步成功，更新手机号");

                        // 用户信息同步回调的数据
                        JSONArray qualificationInfos = new JSONArray();
                        // 押⾦状态1 已缴纳 0 未缴纳
                        List<UserWallet> userWallets = userWalletService.selectList(new EntityWrapper<UserWallet>().eq("user_id", userMt.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()));
                        for(UserWallet userWallet:userWallets){
                            JSONObject qualificationInfo = new JSONObject();
                            if(!Objects.isNull(userWallet) && new BigDecimal(userWallet.getMoney()).compareTo(new BigDecimal("0.00"))>0){
                                qualificationInfo.put("depositStatus", 1);
                                qualificationInfo.put("rentExpires", 0);
                                ChinaArea chinaArea = chinaAreaService.getAreaByName(userWallet.getCity());
                                qualificationInfo.put("cityId", chinaArea.getCode());
//                                qualificationInfo.put("brrowBatteryInfos", brrowBatteryInfos);
                                qualificationInfos.add(qualificationInfo);
                            }
                        }

                        JSONObject userInfo = new JSONObject();
                        userInfo.put("phone", userMt.getMobile());
                        userInfo.put("mtDriverId", userMt.getMtDriverId());
                        // 是否完成身份认证 0 未实名认证 1 通 过 2未通过
                        userInfo.put("realNameCertification", userMt.getAuthenticationType());
                        userInfo.put("qualificationInfos", qualificationInfos);
//                            userInfo.put("extInfo", "");

                        JSONObject result = new JSONObject();
                        // 1 同步成功 2 拒绝 同步
                        result.put("syncResult", 1);
                        result.put("syncDesc", "同步成功");
                        result.put("userInfo", userInfo);

                        responseObject.setData(result);
                    }else{
                        logger.info("更新手机号失败，新手机号已存在="+JSONObject.toJSONString(userMt)+"|tid={}", userSyncDto.getTid());
                        responseObject.setCode("1");
                        responseObject.setMessage("更新手机号失败，新手机号已存在");

                        //用户信息同步回调的数据
                        JSONObject result = new JSONObject();
                        // 1 同步成功 2 拒绝 同步
                        result.put("syncResult", 2);
                        result.put("syncDesc", "更新手机号失败，新手机号已存在");

                        responseObject.setData(result);
                    }
                }else{
                    logger.info("更新手机号失败，手机号重复="+JSONObject.toJSONString(userMt)+"|tid={}", userSyncDto.getTid());
                    responseObject.setCode("0");
                    responseObject.setMessage("同步成功");

                    // 用户信息同步回调的数据
                    JSONArray qualificationInfos = new JSONArray();
                    // 押⾦状态1 已缴纳 0 未缴纳
                    List<UserWallet> userWallets = userWalletService.selectList(new EntityWrapper<UserWallet>().eq("user_id", userMt.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode()));
                    for(UserWallet userWallet:userWallets){
                        JSONObject qualificationInfo = new JSONObject();
                        if(!Objects.isNull(userWallet) && new BigDecimal(userWallet.getMoney()).compareTo(new BigDecimal("0.00"))>0){
                            qualificationInfo.put("depositStatus", 1);
                            qualificationInfo.put("rentExpires", 0);
                            ChinaArea chinaArea = chinaAreaService.getAreaByName(userWallet.getCity());
                            qualificationInfo.put("cityId", chinaArea.getCode());
//                                qualificationInfo.put("brrowBatteryInfos", brrowBatteryInfos);
                            qualificationInfos.add(qualificationInfo);
                        }
                    }

                    JSONObject userInfo = new JSONObject();
                    userInfo.put("phone", userMt.getMobile());
                    userInfo.put("mtDriverId", userMt.getMtDriverId());
                    // 是否完成身份认证 0 未实名认证 1 通 过 2未通过
                    userInfo.put("realNameCertification", userMt.getAuthenticationType());
                    userInfo.put("qualificationInfos", qualificationInfos);
//                            userInfo.put("extInfo", "");

                    JSONObject result = new JSONObject();
                    // 1 同步成功 2 拒绝 同步
                    result.put("syncResult", 1);
                    result.put("syncDesc", "同步成功");
                    result.put("userInfo", userInfo);

                    responseObject.setData(result);

                }
            }else{
                logger.info("更新手机号失败，美团标识不存在="+JSONObject.toJSONString(userMt)+"|tid={}", userSyncDto.getTid());
                responseObject.setCode("1");
                responseObject.setMessage("更新手机号失败，用户不存在");

                //用户信息同步回调的数据
                JSONObject result = new JSONObject();
                // 1 同步成功 2 拒绝 同步
                result.put("syncResult", 2);
                result.put("syncDesc", "更新手机号失败，用户不存在");

                responseObject.setData(result);
            }
        }else{
            logger.info("美团用户同步失败，type="+type+"类型错误|tid={}", userSyncDto.getTid());
            responseObject.setCode("1");
            responseObject.setMessage("type="+type+"类型错误");

            //用户信息同步回调的数据
            JSONObject result = new JSONObject();
            // 1 同步成功 2 拒绝 同步
            result.put("syncResult", 2);
            result.put("syncDesc", "type="+type+"类型错误");

            responseObject.setData(result);
        }
        return responseObject;
    }

    @Override
    public ResponseObject leaveNotify(LeaveNotifyDto leaveNotifyDto) {
        ResponseObject responseObject = new ResponseObject();
        //通过美团唯一标识判断用户是否存在
        User userMt = selectOne(new EntityWrapper<User>().eq("mt_driver_id", leaveNotifyDto.getMtDriverId()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if(!Objects.isNull(userMt)){
            userMt.setMtDriverId(null);
            Date date = new Date();
            userMt.setUtime(date);
            userMt.setLastLoginTime(date);
            updateAllColumnById(userMt);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("mtDriverId", leaveNotifyDto.getMtDriverId());
            //押⾦/租⾦是否可退款 1是 0 不是
            jsonObject.put("refundable", 1);
            jsonObject.put("reason", "测试");

            logger.info("骑手离职通知成功="+userMt+"|tid={}", leaveNotifyDto.getTid());
            responseObject.setCode("0");
            responseObject.setMessage("骑手离职通知成功");
            responseObject.setData(jsonObject);
        }else{
            logger.info("骑手离职通知失败,美团唯一标识不存在|tid={}", leaveNotifyDto.getTid());
            responseObject.setCode("1");
            responseObject.setMessage("美团骑手不存在");
        }
        return responseObject;
    }

    @Override
    public ResponseObject mtRealNameAuthentication(RealNameAuthenticationDto realNameAuthenticationDto) {
        ResponseObject responseObject = new ResponseObject();

        String cardNo = realNameAuthenticationDto.getCardNo();
        String name = realNameAuthenticationDto.getName();
        String mtDriverId = realNameAuthenticationDto.getMtDriverId();
        boolean flag = false;
        User userMt = null;

        try {
            //通过美团唯一标识判断用户是否存在
            userMt = selectOne(new EntityWrapper<User>().eq("mt_driver_id", mtDriverId).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
            if(Objects.nonNull(userMt)){
                if(!RegularUtil.isIDCard(cardNo)){ //判断身份证格式
                    logger.info(LeaseExceEnums.USER_CAED_ERROR.getCode()+LeaseExceEnums.USER_CAED_ERROR.getMessage()+"|tid={}", realNameAuthenticationDto.getTid());
                    LeaseException.throwSystemException(LeaseExceEnums.USER_CAED_ERROR);
                }
                //实名认证每个账号只能绑定一个账号,
                User oldUser = selectOne(new EntityWrapper<User>().eq("card_no", cardNo).eq("name", name).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).last("limit 1"));
                if(Objects.nonNull(oldUser)){
                    //用户ID 或 mtID不匹配，就返回异常
                    logger.info("用户已经实名|oldID={}|oldmtDriverId={}|mtID={}|mtDriverId={}|tid={}",
                            oldUser.getId(),oldUser.getMtDriverId(),userMt.getId(),userMt.getMtDriverId(), realNameAuthenticationDto.getTid());
                    if(Objects.isNull(oldUser.getMtDriverId())){
                        LeaseException.throwSystemException(LeaseExceEnums.USER_REAL_NAME_ISNOT_ID_ERROR);
                    }
                    if(!oldUser.getMtDriverId().equals(userMt.getMtDriverId()) || !oldUser.getId().equals(userMt.getId())) {
                        LeaseException.throwSystemException(LeaseExceEnums.USER_REAL_NAME_ISNOT_ID_ERROR);
                        responseObject.setCode("1");
                        responseObject.setMessage(LeaseExceEnums.USER_REAL_NAME_ISNOT_ID_ERROR.getMessage());
                    }else{
                        // 实名认证结果回调数据
                        JSONObject result = new JSONObject();
                        result.put("phone", userMt.getMobile());
                        result.put("mtDriverId", mtDriverId);
                        // 完成实名认证 1 通过 2 未通过
                        result.put("realNameCertification", 1);
                        responseObject.setData(result);
                        return responseObject;
                    }
                }
                flag = BaiDuApiUtil.baiDuAuthentication(cardNo, name);
                //临时修改测试环境认证
                //flag=true;

                if(flag){
                    Date nowDate = new Date();
                    userMt.setCardNo(cardNo);
                    userMt.setName(name);
                    userMt.setAuthenticationType(1);
                    userMt.setUtime(nowDate);
                    userMt.setRealNameTime(nowDate);
                    flag = userMt.updateById();
                    logger.info("美团用户实名认证成功="+realNameAuthenticationDto+"|tid={}", realNameAuthenticationDto.getTid());
                    responseObject.setCode("200");
                    responseObject.setMessage("美团用户实名认证成功");

                    // 实名认证结果回调数据
                    JSONObject result = new JSONObject();
                    result.put("phone", userMt.getMobile());
                    result.put("mtDriverId", mtDriverId);
                    // 完成实名认证 1 通过 2 未通过
                    result.put("realNameCertification", 1);

                    responseObject.setData(result);
                }else{
                    logger.info("实名认证失败mtDriverId={}"+"|tid={}",mtDriverId ,realNameAuthenticationDto.getTid());
                    LeaseException.throwSystemException(LeaseExceEnums.BAIDU_ERROR_CARD_OR_NAME_ERROR);
                }
            }else{
                logger.info("未查到用户信息mtDriverId={}|tid={}|info={}",mtDriverId ,realNameAuthenticationDto.getTid(),realNameAuthenticationDto.toString());
                LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
            }
        }catch (SystemException e){
            responseObject.setCode("1");
            responseObject.setMessage(e.getMessage());

            // 实名认证结果回调数据
            JSONObject result = new JSONObject();
            result.put("phone", Objects.isNull(userMt) ? null:userMt.getMobile());
            result.put("mtDriverId", mtDriverId);
            // 完成实名认证 1 通过 2 未通过
            result.put("realNameCertification", 2);

            responseObject.setData(result);
        }
        return responseObject;
    }

    @Override
    public JSONObject getMobileAndNickname(Integer userId) {
        JSONObject jsonObject = new JSONObject();

        if(Objects.isNull(userId)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        User user = selectById(userId);
        if(Objects.isNull(user)){
            jsonObject.put("mobile", "用户不存在");
            jsonObject.put("nickname", "用户不存在");
        }else{
            jsonObject.put("mobile", user.getMobile());
            jsonObject.put("nickname", user.getNickname());
        }
        return jsonObject;
    }

    @Override
    public Integer checkUserByMobile(String mobile) {
        //0 用户未注册  1 用户已设置密码 2 用户未设置密码
        logger.info("通过手机号{}查询用户信息", mobile);
        User user = selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.isNull(user)){
            logger.info("通过手机号{}查询用户信息，用户不存在，返回注册", mobile);
            return 0;
        }else{
            Integer isSetPassword =  user.getIsSetPassword();
            if(isSetPassword == 1){
                logger.info("通过手机号{}查询用户信息，用户存在已设置密码，返回密码登录", mobile);
                return 1;
            }else{
                logger.info("通过手机号{}查询用户信息，用户存在未设置密码，返回验证码登录并设置密码", mobile);
                return 2;
            }
        }
    }

    @Override
    public TokenDto loginForPassword(UserLoginDto userLoginDto) throws IOException {
        String mobile = userLoginDto.getMobile();
        logger.info("APP密码登录手机号：" + mobile);
        User user = getUserByMobile(mobile);
        Integer userId = user.getId();
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_NOT_REGISTER);
        }
        logger.info("用户：{}，APP密码登录密码：{}", userId, userLoginDto.getPassword());
        if (!PasswordUtil.verify(userLoginDto.getPassword(), user.getPassword())) {
            Integer times = redisService.getLoginFailTimes(userId);
            times = times + 1;
            redisService.cacheLoginFailTimes(userId, times);
            if(times>=4){
                logger.info("用户：{}，APP密码登录失败，失败次数大于等于4：{}", userId, times);
                LeaseException.throwSystemException(LeaseExceEnums.PHONE_OR_PASSWORD_ERROR1_PASS);
            }else{
                logger.info("用户：{}，APP密码登录失败，失败次数小于4：{}", userId, times);
                LeaseException.throwSystemException(LeaseExceEnums.PHONE_OR_PASSWORD_ERROR1);
            }
        }
        IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),user.getId(),null);
        TokenDto tokenDto = updateUserToken(user);
        tokenDto.setUserToken(tokenDto.getJwtAuthenticationDto().getToken());
        return tokenDto;
    }

    @Override
    public TokenDto registerForPassword(UserForRegisterDto userForRegisterDto) throws IOException {
        String mobile = userForRegisterDto.getMobile();
        String messageCode = userForRegisterDto.getMessage();
        logger.info("APP用户注册手机号：" + mobile+"  code:"+messageCode);
        String tempCode = redisService.getRegisterMessageCode(mobile);
        if (!Objects.equals(messageCode,tempCode)){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }

        User userCheck = getUserByMobile(mobile);
        if(Objects.nonNull(userCheck)){
            logger.info("APP用户注册，用户已经存在，手机号：" + mobile);
            LeaseException.throwSystemException(LeaseExceEnums.USER_EXIST);
        }

        User user = new User();

        //推荐人ID或手机号
        String oldUserIdOrMobile = userForRegisterDto.getOldUserIdOrMobile();
        Integer oldUserId = null;
        if(StringUtils.isNotEmpty(oldUserIdOrMobile)){
            if(oldUserIdOrMobile.length() >= 11){
                //查询手机号
                User oldUser1 = getUserByMobile(oldUserIdOrMobile);
                if(Objects.isNull(oldUser1)){
                    //查询站长
                    StationUser stationUser1 = stationUserService.getUserByMobile(oldUserIdOrMobile);
                    if(Objects.isNull(stationUser1)){
                        logger.info("APP用户注册，推荐人手机号不存在：" + oldUserIdOrMobile);
                        LeaseException.throwSystemException(LeaseExceEnums.INVITER_NOT_EXISTS);
                    }else{
                        oldUserId = stationUser1.getId();
                        user.setInviterId(oldUserId);
                    }
                }else{
                    oldUserId = oldUser1.getId();
                    user.setInviterId(oldUserId);
                }
            }else{
                //查询推荐人ID
                //查询老带新
                User oldUser2 = selectById(Integer.valueOf(oldUserIdOrMobile));
                if(Objects.isNull(oldUser2)){
                    //查询站长
                    StationUser stationUser2 = stationUserService.getUserById(Integer.valueOf(oldUserIdOrMobile));
                    if(Objects.isNull(stationUser2)){
                        logger.info("APP用户注册，推荐人ID不存在：" + oldUserIdOrMobile);
                        LeaseException.throwSystemException(LeaseExceEnums.INVITER_NOT_EXISTS);
                    }else{
                        oldUserId = stationUser2.getId();
                        user.setInviterId(oldUserId);
                    }
                }else{
                    oldUserId = oldUser2.getId();
                    user.setInviterId(oldUserId);
                }
            }
        }

        String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
        user.setUsername(username);
        user.setPassword(PasswordUtil.generate(userForRegisterDto.getPassword()));
        user.setIsSetPassword(1);
        user.setCtime(new Date());
        user.setMobile(userForRegisterDto.getMobile());
        user.setUtime(new Date());
        user.setLastLoginTime(new Date());
        insert(user);

        IntegralUtil.createIntegralRecords(StrategyKey.REGISTER.getCode(),user.getId(),null);

        TokenDto tokenDto = updateUserToken(user);
        tokenDto.setUserToken(tokenDto.getJwtAuthenticationDto().getToken());
        if(Objects.nonNull(oldUserId)){
            tokenDto.setOldUserId(oldUserId);
        }
        return tokenDto;
    }

    @Override
    public JSONObject checkUserByOpenId(UserForThirdLoginDto userForThirdLoginDto) {
        Integer thirdType = userForThirdLoginDto.getThirdType();
        ThirdPartyLoginType thirdPartyLoginType = ThirdPartyLoginType.get(thirdType);
        if (thirdPartyLoginType == null) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        String openId = userForThirdLoginDto.getOpenId();
        logger.info("第三方登录类型：{}，登录信息：{}", thirdPartyLoginType.getName(), openId);
        JSONObject jsonObject = new JSONObject();
        //返回类型type 0 注册 1 绑定手机号码 2 登录成功
        //是否填写推荐人isInvite  1 填写  0 不填写
        User user = selectOne(new EntityWrapper<User>().eq("openid", openId).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.isNull(user)){
            jsonObject.put("type", 0);
            jsonObject.put("isInvite", 1);
        }else{
            boolean is_invite = false;
            InviterInfo inviterInfo = inviterInfoService.selectOne(new EntityWrapper<InviterInfo>().eq("invitee_id", user.getId()));
            if(Objects.isNull(inviterInfo)){
                is_invite = true;
            }
            if(is_invite){
                ArrayList<Integer> list = new ArrayList<>();
                list.add(TimePackageOrderActiveStatus.ACTIVATION.getCode());
                list.add(TimePackageOrderActiveStatus.FREEZE.getCode());
                list.add(TimePackageOrderActiveStatus.INACTIVATED.getCode());
                TimePackageOrder timePackageOrder1 = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", user.getId())
                        .eq("is_deleted", DeleteStatus.NOT_DELETED)
                        .eq("status", OrderStatus.PAYED)
                        .in("active_status",list)
                        .orderBy("pay_time", false)
                        .last("LIMIT 1"));
                //判断是否有有效月卡
                if(Objects.isNull(timePackageOrder1)){
                    UserWallet userWallet = userWalletService.selectOne(new EntityWrapper<UserWallet>().eq("user_id", user.getId())
                            .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                            .addFilter("( money > 0 OR company_id > 0 )")
                            .orderBy("utime", false)
                            .last("LIMIT 1"));
                    //判断是否有押金
                    if(Objects.nonNull(userWallet)){
                        is_invite = false;
                    }
                }else{
                    is_invite = false;
                }
            }

            String mobile = user.getMobile();
            if(StringUtils.isEmpty(mobile)){
                jsonObject.put("type", 1);
                if(is_invite){
                    jsonObject.put("isInvite", 1);
                }else{
                    jsonObject.put("isInvite", 0);
                }
            }else{
                jsonObject.put("type", 2);
            }
            TokenDto tokenDto = updateUserToken(user);
            jsonObject.put("userToken", tokenDto.getJwtAuthenticationDto().getToken());
        }
        return jsonObject;
    }

    @Override
    public TokenDto wxRegister(WxUserDto wxUserDto) throws IOException {
        logger.info("微信信息注册：{}", wxUserDto.toString());
        User userCheck = selectOne(new EntityWrapper<User>().eq("openid", wxUserDto.getOpenid()).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        if(Objects.nonNull(userCheck)){
            logger.info("微信信息注册失败：{}，用户已经存在", wxUserDto.getOpenid());
            LeaseException.throwSystemException(LeaseExceEnums.USER_EXIST);
        }
        User user = new User();
        String openid = wxUserDto.getOpenid();
        String username = openid.substring(openid.length() - 5, openid.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
        Date date = new Date();
        user.setUsername(username);
        user.setOpenid(openid);
        user.setNickname(wxUserDto.getNickname());
        user.setGender(wxUserDto.getSex());
        user.setProvince(wxUserDto.getProvince());
        user.setCity(wxUserDto.getCity());
        user.setAvatar(wxUserDto.getHeadimgurl());
        user.setThirdParty(ThirdPartyUserType.WEIXIN.getCode());
        user.setInfoState(UserInfoState.THIRD.getValue());
        user.setCtime(date);
        user.setUtime(date);
        user.setLastLoginTime(date);
        insert(user);

        IntegralUtil.createIntegralRecords(StrategyKey.REGISTER.getCode(),user.getId(),null);

        TokenDto tokenDto = updateUserToken(user);
        tokenDto.setUserToken(tokenDto.getJwtAuthenticationDto().getToken());
        return tokenDto;
    }

    @Override
    public Integer bindPhone(UserForRegisterDto userForRegisterDto) {
        String mobile = userForRegisterDto.getMobile();
        String messageCode = userForRegisterDto.getMessage();
        logger.info("APP用户绑定手机号：" + mobile+"  code:"+messageCode);
        String tempCode = redisService.getChangeMessageCode(mobile);
        if (!Objects.equals(messageCode,tempCode)){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }

        checkMobileExist(mobile);

        User forUpdate = new User();
        //推荐人ID或手机号
        String oldUserIdOrMobile = userForRegisterDto.getOldUserIdOrMobile();
        Integer oldUserId = null;
        if(StringUtils.isNotEmpty(oldUserIdOrMobile)){
            if(oldUserIdOrMobile.length() >= 11){
                //查询手机号
                User oldUser1 = getUserByMobile(oldUserIdOrMobile);
                if(Objects.isNull(oldUser1)){
                    //查询站长
                    StationUser stationUser1 = stationUserService.getUserByMobile(oldUserIdOrMobile);
                    if(Objects.isNull(stationUser1)){
                        logger.info("APP用户注册，推荐人手机号不存在：" + oldUserIdOrMobile);
                        LeaseException.throwSystemException(LeaseExceEnums.INVITER_NOT_EXISTS);
                    }else{
                        oldUserId = stationUser1.getId();
                        forUpdate.setInviterId(oldUserId);
                    }
                }else{
                    oldUserId = oldUser1.getId();
                    forUpdate.setInviterId(oldUserId);
                }
            }else{
                //查询推荐人ID
                //查询老带新
                User oldUser2 = selectById(Integer.valueOf(oldUserIdOrMobile));
                if(Objects.isNull(oldUser2)){
                    //查询站长
                    StationUser stationUser2 = stationUserService.getUserById(Integer.valueOf(oldUserIdOrMobile));
                    if(Objects.isNull(stationUser2)){
                        logger.info("APP用户注册，推荐人ID不存在：" + oldUserIdOrMobile);
                        LeaseException.throwSystemException(LeaseExceEnums.INVITER_NOT_EXISTS);
                    }else{
                        oldUserId = stationUser2.getId();
                        forUpdate.setInviterId(oldUserId);
                    }
                }else{
                    oldUserId = oldUser2.getId();
                    forUpdate.setInviterId(oldUserId);
                }
            }
        }

        User currentUser = getCurrentUser();
        forUpdate.setId(currentUser.getId());
        forUpdate.setMobile(mobile);
        forUpdate.setUtime(new Date());
        updateById(forUpdate);

        return oldUserId;
    }

    @Override
    public void getOpenCityMessage(OpenCityActivityLoginDto dto) {
        String mobile = dto.getMobile();
        String cityType = dto.getCityType();
        OpenCityConfig cityConfig = checkOpenCity(cityType);
        String city = cityConfig.getCity();

        User user = selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        if (Objects.nonNull(user)) {
            // 查询是否领取该优惠券，领取不发短信
            /*CouponData couponData = couponDataService.selectOne(new EntityWrapper<CouponData>().eq("user_id", user.getId()).eq("coupon_id", cityConfig.getCouponId()));
            if(Objects.nonNull(couponData)){
                LeaseException.throwSystemException(LeaseExceEnums.COUPON_MAX_ERROR);
            }*/
            ArrayList<Integer> list = new ArrayList<>();
            list.add(TimePackOrderFromType.COMPANYPAY.getType());
            list.add(TimePackOrderFromType.SELFPAY.getType());

            //查询非开城活动的月卡
            TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
                    .eq("user_id", user.getId())
                    .eq("city", city)
                    .in("form_type", list)
                    .ne("open_city_type", OpenCityType.IS_OPEN_CITY.getType())
                    .last("limit 1"));

            if(Objects.nonNull(timePackageOrder)){
                logger.info("开城活动，手机号：{},用户是老用户，不发短信");
                LeaseException.throwSystemException(LeaseExceEnums.NOT_NEW_USER);
            }
        }
        String message = sendMessageCode(mobile);
        logger.info("开城活动，用户手机号：{}，验证码：{}", mobile, message);
        redisService.cacheRegisterMessageCode(mobile, message, 300L);
    }

    /**
     * 领取活动优惠券注册/登录手机验证码
     *
     * @param mobile
     */
    @Override
    public void getreceiveCouponMessage(String mobile) {
        if(Objects.isNull(mobile) ){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        List<String> mobiles = new ArrayList<>();
        mobiles.add(mobile);
        List<String> params = new ArrayList<>();
        String message = RandomStringUtils.random(4, false, true);
        params.add(message);
        sendMessageBySvr(1,mobiles,params,null);
        redisService.cacheRegisterMessageCode(mobile, message, 300L);
    }

    @Override
    public TokenDto OpenCityLogin(OpenCityActivityDto dto) {

        String cityType = dto.getCityType();

        checkOpenCity(cityType);

        String mobile = dto.getMobile();
        String message = dto.getMessage();
        String code = redisService.getRegisterMessageCode(dto.getMobile());
//        String code = "1111";

        if( !Objects.equals(message, code)){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }

        User user = selectOne(new EntityWrapper<User>().eq("mobile", mobile).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        Date nowDate = new Date();
        boolean isNewUser = false;
        if (Objects.isNull(user)) { // 注册
            //注册
            user = new User();
            String username = mobile.substring(mobile.length() - 5, mobile.length()).replaceAll("-", "").replaceAll("_", "") + IdGenerator.getRandomString(5);
            user.setUsername(username);
            user.setMobile(mobile);
            user.setCtime(nowDate);
            user.setUtime(nowDate);
            user.setLastLoginTime(nowDate);
            insertOrUpdate(user);
            isNewUser =true;
            //注册积分
            try {
                IntegralUtil.createIntegralRecords(StrategyKey.REGISTER.getCode(),user.getId(),null);
            } catch (IOException e) {
                logger.error("register integral exception：{}",e.getMessage(),e);
            }
        }
        //记录活动参与
        CouponActiveReceiveLog receiveLog = new CouponActiveReceiveLog();
        if(Objects.nonNull(dto.getCityType())){
            String openCity = SysConfigUtils.get(CommonSystemConfig.class).getOpenCity();
            logger.info("开城活动配置：{}", openCity);
            JSONObject jsonObject = JSONObject.parseObject(openCity);
            if(Objects.nonNull(dto.getCityType()) && jsonObject.containsKey(dto.getCityType())){
                JSONObject json = jsonObject.getJSONObject(cityType);
                OpenCityConfig cityConfig = json.toJavaObject(OpenCityConfig.class);
                receiveLog.setCouponName("app-"+cityConfig.getCouponName());
                receiveLog.setCity(cityConfig.getCity());
            }
        }

        receiveLog.setCtime(new Date());
        receiveLog.setUserId(user.getId());
        if(isNewUser){//用户类型  1 新用户   2老用户
            receiveLog.setUserType(1);
        }else{
            receiveLog.setUserType(2);
        }
        receiveLog.insert();
        //登陆
        TokenDto tokenDto = updateUserToken(user);
        tokenDto.setUid(user.getId()+"");
        tokenDto.setUserToken(tokenDto.getJwtAuthenticationDto().getToken());

        // 登陆积分
        try {
            IntegralUtil.createIntegralRecords(StrategyKey.LOG_IN_AND_PUNCH_IN.getCode(),user.getId(),null);
        } catch (IOException e) {
            logger.error("login integral exception：{}",e.getMessage(),e);
        }

        return tokenDto;
    }
    @Override
    public OpenCityConfig checkOpenCity(String cityType){
        String openCity = SysConfigUtils.get(CommonSystemConfig.class).getOpenCity();
        JSONObject jsonObject = JSONObject.parseObject(openCity);
        if(Objects.isNull(openCity) || !jsonObject.containsKey(cityType)){
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVITY_CONFIG_END);
        }
        JSONObject json = jsonObject.getJSONObject(cityType);
        OpenCityConfig cityConfig = json.toJavaObject(OpenCityConfig.class);
        String endTime = cityConfig.getEndTime();
        Date endDate = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            endDate = sdf.parse(endTime);
            endDate = DateUtil.addDay(endDate, 1);  // 活动是当前时间之后，这里没有精确到时分秒，直接接加一天
        } catch (ParseException e) {
            logger.error("open city coupon exception:{}", e.getMessage(), e);
        }
        if(endDate.before(new Date())){
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVITY_CONFIG_END);
        }
        return cityConfig;
    }

    /**
     * 开城活动发送短信
     * @param type    短信类型（1：验证码，2：电池占用，3：退款成功，4：退款失败，5：月卡解冻，6：预警通知，7：注册成功）
     * @param mobiles 手机号（支持多个，有数量限制
     * @param params 变量参数（个数与短信模板变量相匹配）
     * @param source 业务来源（可以是任意业务类型，或则关联ID）、用于区分业务、扩展字段
     * @return
     */
    @Override
    public Boolean sendMessageBySvr(Integer type, List<String> mobiles, List<String> params, String source) {
        if(Objects.isNull(mobiles) || mobiles.size() == 0 || Objects.isNull(type)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        String url = SysConfigUtils.get(CommonSystemConfig.class).getMessageServer();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", type);
        jsonObject.put("mobileList", mobiles);
        jsonObject.put("params", params);
        if(Objects.nonNull(source)){
            jsonObject.put("source", source);
        }
        boolean flag = false;
        try {
            String s = HttpUtils.sendPost(url, jsonObject.toJSONString());
            JSONObject object = JSONObject.parseObject(s);
            if(object.containsKey("code")){
                String code = (String)object.get("code");
                if(Objects.nonNull(code) && Objects.equals(code,"0")){
                    flag = true;
                }
            }
        } catch (Exception e) {
            logger.error("消息推送错误：{}", e.getMessage(), e);
        }

        logger.info("消息推送结果：{}", flag);
        return flag;
    }

    @Override
    public WeiXinSignature getweiXinSignature(String urlStr, HttpServletRequest request) {
        String appid = SysConfigUtils.get(CommonSystemConfig.class).getOfficialWXAppid();
        String appSccret = SysConfigUtils.get(CommonSystemConfig.class).getOfficialWXAppSccret();
//        String appid = "wx8dd68cc4e1376071";
//        String appSccret = "5b21ce48ead39e84ab906a5b11f56880";
        JSTicket jsapiTicket = WxUtil.getJSAPITicket2(appid, appSccret);
        if (jsapiTicket == null || StringUtils.isBlank(jsapiTicket.getTicket())) {
            logger.error("====>>>> 获取微信JSTicket出错");
            LeaseException.throwSystemException(LeaseExceEnums.WEIXIN_GET_JSTICKET_ERROR);
        }
        long timestamp = System.currentTimeMillis() / 1000;
        String noncestr = RandomStringUtils.randomAlphanumeric(16);
        try {
            String signature = SHA1.jsGen("jsapi_ticket=" + jsapiTicket.getTicket(),
                    "noncestr=" + noncestr, "timestamp=" + timestamp, "url=" + urlStr);
            logger.info("请求微信js签名appid:{},url:{},timestamp:{},noncestr:{},Ticket:{},生成签名：{}", appid, urlStr, timestamp, noncestr, jsapiTicket.getTicket(), signature);
            WeiXinSignature weiXinSignature = new WeiXinSignature();
            weiXinSignature.setAppId(appid);
            weiXinSignature.setNonceStr(noncestr);
            weiXinSignature.setTimestamp(timestamp);
            weiXinSignature.setSignature(signature);
            return weiXinSignature;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
