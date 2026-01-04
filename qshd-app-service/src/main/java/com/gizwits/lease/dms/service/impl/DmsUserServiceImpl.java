package com.gizwits.lease.dms.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.dto.JwtAuthenticationDto;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.utils.PasswordUtil;
import com.gizwits.boot.utils.PhoneNumberUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.boot.utils.WebUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.dao.DmsUserMapper;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.IDmsUserBindCabinetService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.enums.UserActivateStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.dto.UserLoginDto;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.util.WxUtil;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.weixin.dto.WXSessionKeyOpenidDto;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-04
 */
@Service
public class DmsUserServiceImpl extends ServiceImpl<DmsUserMapper, DmsUser> implements IDmsUserService {

    Logger logger = LoggerFactory.getLogger(DmsUserServiceImpl.class);
    private static final int LOGIN_INTERVAL = 15;


    @Autowired
    private SimpleCacheManager cacheManager;

    @Autowired
    private DmsUserMapper dmsUserSysDao;

    @Autowired
    RedisService redisService;

    @Resource(name = "redisTemplate")
    private RedisTemplate redisTemplate;


    @Autowired
    IDmsUserBindCabinetService userBindCabinetService;

    @Autowired
    DeviceService cabinetDeviceService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private AgentService agentService;

    @Autowired
    private OperatorService operatorService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;


    @Override
    public DmsUser getUserByMobile(String mobileNum) {
        DmsUser user = selectOne(new EntityWrapper<DmsUser>().eq("mobile", mobileNum).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        return user;
    }

    @Override
    public DmsUser getUserByUserName(String userName) {
        DmsUser user = selectOne(new EntityWrapper<DmsUser>().eq("username", userName).eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()));
        return user;
    }

    @Override
    public TokenDto updateDmsUserToken(DmsUser user) {
        String accessToken = UUID.randomUUID().toString();

        Cache cache = cacheManager.getCache(Constants.ACCESS_TOKEN_CACHE_NAME);
        cache.put(accessToken, user);
        redisService.cacheDmsAppUser(accessToken, user);
        //缓存一个用户id对应的最新token，注销用户的时候，如果该缓存有，则通过该缓存，取token，删除登录缓存；
        // 解决场景（运营提出）：后台注销后用户在一个小时左右还能使用（用户在一个小时内未重新登录的情况下）；
        redisService.cacheUserIdToken(user.getId(), accessToken);
        TokenDto tokenDto = new TokenDto();
        tokenDto.setJwtAuthenticationDto(new JwtAuthenticationDto(accessToken));
//        tokenDto.setUid(user.getId().toString());

        //返回用户信息 和 站点集合
        tokenDto.setDmsUser(user);
        // 站点集合
        List<DmsUserBindCabinet> list = userBindCabinetService.selectList(new EntityWrapper<DmsUserBindCabinet>()
                .eq("user_id",user.getId())
                .eq("is_deleted",IsTrueEnum.FALSE.getCode()));
//        tokenDto.setList(list);
        tokenDto.setType(UserActivateStatus.ADOPT.getCode());

        // 获取我的站点数
        tokenDto.setCabinetCount(userBindCabinetService.selectCount(new EntityWrapper<DmsUserBindCabinet>()
                .eq("user_id",user.getId())
                .eq("is_deleted", IsTrueEnum.FALSE.getCode())));
        // 获取我的电池数
        tokenDto.setBatteryCount(dmsBatteryService.selectCount(new EntityWrapper<DmsBattery>().eq("user_id",user.getId())));
        return tokenDto;
    }


    @Override
    public Page<DmsUser> page(Pageable<UserForQueryDto> pageable) {
        UserForQueryDto  queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            queryDto.setCurrentPage(1);
        }
        queryDto.setPagesize(pageable.getSize());
        Page<DmsUser> selectPage = new Page<>(pageable.getCurrent(),pageable.getSize());
        EntityWrapper<DmsUser>  userEntityWrapper = new EntityWrapper<>();
        if (Objects.nonNull(queryDto.getUserId())){
            userEntityWrapper.eq("id",queryDto.getUserId());
        }
        if (Objects.nonNull(queryDto.getUserName())){
            userEntityWrapper.eq("username",queryDto.getUserName());
        }
        if (Objects.nonNull(queryDto.getMobile())){
            userEntityWrapper.eq("mobile",queryDto.getMobile());
        }

        if (Objects.nonNull(queryDto.getStartTime())){
            userEntityWrapper.gt("ctime",queryDto.getStartTime());
        }

        if (Objects.nonNull(queryDto.getEndTime())){
            userEntityWrapper.lt("ctime",queryDto.getEndTime());
        }
        userEntityWrapper.orderBy("ctime", false);
        Page<DmsUser> userPage= selectPage(selectPage,userEntityWrapper);
        userPage.setSize(pageable.getSize());
        userPage.setTotal(userPage.getTotal());

        return userPage;
    }

    @Override
    @Transactional
    public boolean registeredUser(UserForRegisterDto userForRegisterDto) {
        boolean flag = false;

           if (StringUtils.isEmpty(userForRegisterDto.getUserName())){
               LeaseException.throwSystemException(LeaseExceEnums.USERNAME_NULL);
           }else if (StringUtils.isEmpty(userForRegisterDto.getMobile())){
               LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NULL);
            }else if (StringUtils.isEmpty(userForRegisterDto.getPassword())){
               LeaseException.throwSystemException(LeaseExceEnums.PASSWORD_NULL);
            }

            DmsUser dmsUser  = getUserByMobile(userForRegisterDto.getMobile());
            if (Objects.nonNull(dmsUser)){
                if (dmsUser.getMobile().equals(userForRegisterDto.getMobile())){
                        LeaseException.throwSystemException(LeaseExceEnums.MOBILE_REPEATE);
                    }

//                if (dmsUser.getTerminal().equals(userForRegisterDto.getTerminal())){
//                    if (dmsUser.getUsername().equals(userForRegisterDto.getUserName())){
//                        LeaseException.throwSystemException(LeaseExceEnums.USERNAME_REPEATE);
//                    }else if (dmsUser.getMobile().equals(userForRegisterDto.getMobile())){
//                        LeaseException.throwSystemException(LeaseExceEnums.MOBILE_REPEATE);
//                    }
//
//                }else{
//                    dmsUser.setTerminal(userForRegisterDto.getTerminal());
//                    updateById(dmsUser);
//                }

            }



            dmsUser = new DmsUser();
            dmsUser.setMobile(userForRegisterDto.getMobile());
            dmsUser.setUsername(userForRegisterDto.getUserName());
            dmsUser.setPassword(PasswordUtil.generate(userForRegisterDto.getPassword()));
            dmsUser.setTerminal(userForRegisterDto.getTerminal());
            dmsUser.setCity(userForRegisterDto.getCountry());
            dmsUser.setProvince(userForRegisterDto.getProvince());
            dmsUser.setCity(userForRegisterDto.getCity());
            dmsUser.setCtime(new Date());
            dmsUser.setUtime(new Date());
            dmsUser.setType(userForRegisterDto.getType());
            dmsUser.setAgentOrOperatorId(userForRegisterDto.getAgentOrOperatorId());
            if(userForRegisterDto.getDepotId() != null){
                dmsUser.setDepotId(userForRegisterDto.getDepotId());
            }
            flag = insert(dmsUser);
//&&!StringUtils.isEmpty(userForRegisterDto.getCabinetSno())
//          for(String str : userForRegisterDto.getCabinetSnos()){
              if (flag && userForRegisterDto.getCabinetSnos().length > 0){
                  cabinetBinding(userForRegisterDto.getCabinetSnos(),dmsUser);
              }
//          }


            return  flag;


    }

    @Override
    public boolean deleteUser(UserForRegisterDto userForRegisterDto) {
        boolean flag = false;
        if (Objects.isNull(userForRegisterDto)){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NULL);
            if (Objects.isNull(userForRegisterDto.getMobile())){
                LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NULL);
            }
        }

        DmsUser user = getUserByMobile(userForRegisterDto.getMobile());
        if (Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        user.setIsDeleted(DeleteStatus.DELETED.getCode());
        flag =   updateById(user);
        if (flag){
            userBindCabinetService.unBindCabinetByUserId(user.getId());
            String dmsUserToken = redisService.getUserIdToken(user.getId());
            if(Objects.nonNull(dmsUserToken)){
                redisService.deleteDmsAppUser(dmsUserToken);
            }
        }
        return flag;
    }

    @Override
    public boolean modifyUserPassWord(UserForRegisterDto userForRegisterDto) {
        if (StringUtils.isEmpty(userForRegisterDto.getMobile())){
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NULL);
        }
        EntityWrapper<DmsUser> userWrapper = new EntityWrapper<>();
        userWrapper.eq("mobile",userForRegisterDto.getMobile())
                .eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        DmsUser user = selectOne(userWrapper);
        if (Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        user.setPassword(PasswordUtil.generate(userForRegisterDto.getPassword()));
        boolean flag = updateById(user);
        if (flag){
            updateDmsUserToken(user);
        }

        return flag;
    }

    @Override
    public DmsUser getCurrentUser() {
        DmsUser user = redisService.getDmsAppUser(WebUtils.getHeader(Constants.TOKEN_HEADER_NAME));
        if (user == null)
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_LOGIN);
        return selectById(user);
//        selectOne(new EntityWrapper<DmsUser>().eq("id",user.getId()));
    }

    @Override
    public boolean userBindOrUnBindCabinet(UserBindCabinetDto userBindCabinetDto) {
        boolean flag = false;
        //TODO 删除原来绑定站点
        //获取已绑定站点
        List<DmsUserBindCabinet> list = userBindCabinetService.selectList(new EntityWrapper<DmsUserBindCabinet>()
                .eq("user_id",userBindCabinetDto.getUser_id())
                .eq("is_deleted",0));
        for(DmsUserBindCabinet dmsUserBindCabinet : list){
            dmsUserBindCabinet.setIsDeleted(IsTrueEnum.TRUE.getCode());
            userBindCabinetService.updateById(dmsUserBindCabinet);
            flag = true;
        }
        for(String cabinetSno : userBindCabinetDto.getCabinetSnos()){
            Device cabinetDevice = cabinetDeviceService.getCabinetDeviceByCabinetSno(cabinetSno);
            if (Objects.isNull(cabinetDevice)) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }
            DeviceLaunchArea launchArea = deviceLaunchAreaService.selectById(cabinetDevice.getLaunchAreaId());
            if(Objects.isNull(launchArea)){
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
            }
            DmsUserBindCabinet userBindCabinet = userBindCabinetService.getUserBindCabinetRecordByCabinetSno(cabinetSno);

            if (userBindCabinetDto.isBindCabinet()) {
                if (Objects.nonNull(userBindCabinet)) {
                    if (!userBindCabinet.getUserId().equals(userBindCabinetDto.getUser_id())) {
                        //是给提示还是自动解绑
//                    LeaseException.throwSystemException(LeaseExceEnums.CABINETBINDBYUSER,userBindCabinet.getCabinetName());
                        userBindCabinet.setIsDeleted(DeleteStatus.DELETED.getCode());
                        userBindCabinet.setUtime(new Date());
                        flag = userBindCabinetService.updateById(userBindCabinet);
                    }else{
//                        LeaseException.throwSystemException(LeaseExceEnums.CABINET_BIND_BY_USER_REPEAT);
                        continue;
                    }

                }
                DmsUserBindCabinet bindCabinet = new DmsUserBindCabinet();
                bindCabinet.setCabinetSno(cabinetSno);
                bindCabinet.setUserId(userBindCabinetDto.getUser_id());
                bindCabinet.setUserName(dmsUserSysDao.selectById(userBindCabinetDto.getUser_id()).getUsername());
                bindCabinet.setCabinetName(cabinetDevice.getName());
                bindCabinet.setCabinetMac(cabinetDevice.getMac());
                bindCabinet.setCabinetProvince(cabinetDevice.getProvince());
                bindCabinet.setCabinetCity(cabinetDevice.getCity());
                bindCabinet.setCtime(new Date());
                bindCabinet.setUtime(new Date());
                bindCabinet.setArea(launchArea.getArea());
                flag = userBindCabinetService.insert(bindCabinet);
                //如果变动绑定  往device表标识 负责人
                if(flag){
                    Device device = deviceService.selectOne(new EntityWrapper<Device>().eq("mac",bindCabinet.getCabinetMac()));
                    device.setPersonLable(bindCabinet.getUserName());
                    deviceService.selectById(device);
                }
            } else {
                if (Objects.isNull(userBindCabinet)) {
                    LeaseException.throwSystemException(LeaseExceEnums.CABINETUNBINDBYUSER);
                }
                userBindCabinet.setUtime(new Date());
                userBindCabinet.setIsDeleted(DeleteStatus.DELETED.getCode());
                flag = userBindCabinetService.updateById(userBindCabinet);

            }
        }



        return flag;

    }

    @Override
    public List<DmsUserBindCabinet> bindCabinetPage(UserBindCabinetDto queryDto) {
//        UserBindCabinetDto  queryDto = pageable.getQuery();
//        if (pageable.getCurrent() < 1) {
//            pageable.setCurrent(1);
//        }

//        Page<DmsUserBindCabinet> pageSelect = new Page<>(pageable.getCurrent(),pageable.getSize());
        EntityWrapper<DmsUserBindCabinet>  userBindCabinetEntityWrapper = new EntityWrapper<>();
        if (Objects.nonNull(queryDto.getUser_id())){
            userBindCabinetEntityWrapper.eq("user_id",queryDto.getUser_id());
            userBindCabinetEntityWrapper.eq("is_deleted",DeleteStatus.NOT_DELETED.getCode());
        }

        List<DmsUserBindCabinet> userbindCabinetRecordPage= userBindCabinetService.selectList(userBindCabinetEntityWrapper);
//        userbindCabinetRecordPage.setSize(pageable.getSize());
//        userbindCabinetRecordPage.setTotal(userbindCabinetRecordPage.getSize());

        return userbindCabinetRecordPage;
    }

    @Override
    public DmsUserDto details(DmsUser dmsUser) {
        DmsUser user = selectById(dmsUser);
        user.setPassword(PasswordUtil.generate(user.getPassword()));
        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        List<DmsUserBindCabinet> list = userBindCabinetService.selectList(new EntityWrapper<DmsUserBindCabinet>()
                .eq("user_id",user.getId()).eq("is_deleted",IsTrueEnum.FALSE.getCode()));
        DmsUserDto userDto = new DmsUserDto();
        // 0 代理商 1 运营商
//        if(user.getType() == 0){
//            Agent agent = agentService.selectById(dmsUser.getAgentOrOperatorId());
//            userDto.setMerchantName(agent.getName());
//        } else {
//            Operator operator = operatorService.selectById(dmsUser.getAgentOrOperatorId());
//            userDto.setMerchantName(operator.getName());
//        }
        //实体copy值
        BeanUtils.copyProperties(user,userDto);
        userDto.setDmsUserBindCabinets(list);
        return userDto;

    }

    @Override
    public Boolean saveUser(UserForRegisterDto userForRegisterDto) {
        DmsUser dmsUser = new DmsUser();
        BeanUtils.copyProperties(userForRegisterDto,dmsUser);
        dmsUser.setUsername(userForRegisterDto.getUserName());
        if(!dmsUser.getPassword().equals("") && dmsUser.getPassword() != null){
            dmsUser.setPassword(PasswordUtil.generate(dmsUser.getPassword()));
        }
        Boolean falg = updateById(dmsUser);
        if(falg && userForRegisterDto.getCabinetSnos().length > 0){
            falg = cabinetBinding(userForRegisterDto.getCabinetSnos(),dmsUser);
        }
        return falg;
    }

    public Boolean cabinetBinding(String[] cabinetSnos,DmsUser dmsUser){
        UserBindCabinetDto userBindCabinetDto = new UserBindCabinetDto();
        userBindCabinetDto.setBindCabinet(true);
        userBindCabinetDto.setCabinetSnos(cabinetSnos);
        userBindCabinetDto.setUser_id(dmsUser.getId());
        return userBindOrUnBindCabinet(userBindCabinetDto);
    }


    @Override
    public TokenDto login(UserLoginDto userLoginDto) {

        String mobile = userLoginDto.getMobile();

        if ("".equals(mobile) ||mobile == null|| StringUtils.isBlank(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NOT_NULL);
        }
        if (!PhoneNumberUtil.isPhone(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_ILLEGAL);
        }
        logger.info("登录手机号：" + mobile);
        DmsUser user = getUserByMobile(mobile);
        if (Objects.isNull(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_NOT_REGISTER);
        }
        logger.error("======="+userLoginDto.getCode());
        logger.error("======="+userLoginDto.getCode());

        /*
        if (!PasswordUtil.verify(userLoginDto.getPassword(), user.getPassword())) {
            LeaseException.throwSystemException(LeaseExceEnums.PHONE_OR_PASSWORD_ERROR);
        }
        */
        if ("".equals(mobile) ||mobile == null|| StringUtils.isBlank(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NOT_NULL);
        }
        if (!PhoneNumberUtil.isPhone(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_ILLEGAL);
        }
        String msgCode = redisService.getBindMessageCode(mobile);
        String code = userLoginDto.getCode();
        if (!code.equals(msgCode) || "".equals(msgCode) || StringUtils.isBlank(msgCode)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }

        if (user.getTerminal().equals(TerminalEnums.WEB.getCode()) && user.getTerminal().equals(TerminalEnums.WEB_ADMIN.getCode())){
            throw new SystemException(SysExceptionEnum.NO_PRIVILEGE.getCode(), SysExceptionEnum.NO_PRIVILEGE.getMessage());
        }
        if(Objects.isNull(user.getOpenid())){
            //根据登录传过来登录的code取用户openid然后绑定
            String appId = SysConfigUtils.get(CommonSystemConfig.class).getDBAppId();
            String appSecret = SysConfigUtils.get(CommonSystemConfig.class).getDBAppSecret();
            WXSessionKeyOpenidDto sessionKeyOpenidDto = WxUtil.getSessionKeyAndOpenidByCode(appId, appSecret, userLoginDto.getCode());
            String openid = sessionKeyOpenidDto.getOpenid();
            DmsUser stationUserByOpenid = getDmsUserByOpenid(openid);
            if(Objects.isNull(stationUserByOpenid)){
                user.setOpenid(openid);
            }
        }
        Date nowDate = new Date();
        user.setLastLoginTime(nowDate);
        user.setUtime(nowDate);
        user.updateById();
        return updateDmsUserToken(user);
    }

    /**
     * 根据openid查询
     * @param openid
     * @return
     */
    DmsUser getDmsUserByOpenid(String openid){
        DmsUser dmsUser = selectOne(new EntityWrapper<DmsUser>().eq("openid", openid).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        return dmsUser;
    }

    @Override
    public TokenDto loginByOpenid(String code) {
        String appId = SysConfigUtils.get(CommonSystemConfig.class).getDBAppId();
        String appSecret = SysConfigUtils.get(CommonSystemConfig.class).getDBAppSecret();
        WXSessionKeyOpenidDto sessionKeyOpenidDto = WxUtil.getSessionKeyAndOpenidByCode(appId, appSecret, code);
        String openid = sessionKeyOpenidDto.getOpenid();
        TokenDto tokenDto = new TokenDto();
        //判断openid是否为空，为空跳登录
        if(Objects.isNull(openid)){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            return tokenDto;
        }
        //查询用户,为空跳登录
        DmsUser dmsUser = getDmsUserByOpenid(openid);
        if(Objects.isNull(dmsUser)){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            return tokenDto;
        }
        //判断最后一次登录时间是否为null，是 跳登录页面
        Date lastLoginTime = dmsUser.getLastLoginTime();
        if(Objects.isNull(lastLoginTime)){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            return tokenDto;
        }
        //判断是否距离上次登录大于15天，是 跳登录页面
        int dayDiff = TimeUtils.dayDiff2(lastLoginTime,new Date());
        if(dayDiff > LOGIN_INTERVAL){
            tokenDto.setType(UserActivateStatus.LOGIN.getCode());
            return tokenDto;
        }
        return updateDmsUserToken(dmsUser);
    }

    @Override
    public List<DmsUserDropDownBoxDto> getAgentOrOperatorList() {
        /**type 0 代理商 1 运营商 */
        List<DmsUserDropDownBoxDto> list = dmsUserSysDao.getAgentOrOperatorList();
        return list;
    }

    @Override
    public Page<DmsDBUserDto> getDBList(Pageable<DmsDBUserDto> pageable) {
        DmsDBUserDto dmsDBUserDto = pageable.getQuery();
        List<DmsDBUserDto> list = dmsUserSysDao.getDBList(dmsDBUserDto);
        return PageUtil.buildPageData(pageable,list,list.size());
    }


}
