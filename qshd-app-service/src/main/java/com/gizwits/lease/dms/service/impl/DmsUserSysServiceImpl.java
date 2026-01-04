package com.gizwits.lease.dms.service.impl;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.dto.LoginDto;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.PasswordUtil;
import com.gizwits.lease.dms.dao.DmsUserSysMapper;
import com.gizwits.lease.dms.device.entity.DmsDepot;
import com.gizwits.lease.dms.dto.WebTokenDto;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.service.IDmsDepotService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.service.IDmsUserSysService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserSys;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.user.dto.TokenDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-07
 */
@Component
public class DmsUserSysServiceImpl extends ServiceImpl<DmsUserSysMapper, DmsUserSys> implements IDmsUserSysService {

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private IDmsUserService dmsUserService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IDmsDepotService dmsDepotService;


    @Override
    public WebTokenDto login(LoginDto loginDto) {
        EntityWrapper<DmsUserSys> wrapper = new EntityWrapper<DmsUserSys>();
        DmsUserSys sysUser = new DmsUserSys();
        DmsUser user=null;
        sysUser.setUsername(loginDto.getUsername());
        sysUser.setIsDeleted(DeleteStatus.NOT_DELETED.getCode());
        wrapper.setEntity(sysUser);
        sysUser = selectOne(wrapper);
        boolean isAdmin = true;
        if (ParamUtil.isNullOrEmptyOrZero(sysUser)) {
            isAdmin=false;
            user = dmsUserService.getUserByMobile(loginDto.getUsername());

        if (ParamUtil.isNullOrEmptyOrZero(user)){
            throw new SystemException(SysExceptionEnum.USER_NOT_EXIST.getCode(), SysExceptionEnum.USER_NOT_EXIST.getMessage());
        }

        if (!PasswordUtil.verify(loginDto.getPassword(),user.getPassword())){
            throw new SystemException(SysExceptionEnum.ILLEGAL_USER_PASSWORD.getCode(), SysExceptionEnum.ILLEGAL_USER_PASSWORD.getMessage());
        }

//        if (user.getTerminal().equals(TerminalEnums.WX_APP.getCode())){
//            throw new SystemException(SysExceptionEnum.NO_PRIVILEGE.getCode(), SysExceptionEnum.NO_PRIVILEGE.getMessage());
//        }

        }
        WebTokenDto webTokenDto = new WebTokenDto();
        if (isAdmin){
            String md5Pass = sysUser.getPassword();
            if (!PasswordUtil.verify(loginDto.getPassword(), md5Pass)) {
                throw new SystemException(SysExceptionEnum.ILLEGAL_USER.getCode(), SysExceptionEnum.ILLEGAL_USER.getMessage());
            }
            String accessToken = UUID.randomUUID().toString();
            Cache cache = cacheManager.getCache(Constants.ACCESS_TOKEN_CACHE_NAME);
            cache.put(accessToken, sysUser);
            webTokenDto.setToken(accessToken);
            redisService.cacheDmsAdminUser(accessToken, sysUser);
        }else{
           TokenDto tokenDto= dmsUserService.updateDmsUserToken(user);
           String tokenStr = tokenDto.getJwtAuthenticationDto().getToken();
            webTokenDto.setToken(tokenStr);
            webTokenDto.setTerminal(user.getTerminal());

            DmsUser dmsUser = tokenDto.getDmsUser();
            if(dmsUser.getDepotId() != null){
                DmsDepot dmsDepot = dmsDepotService.selectById(dmsUser.getDepotId());
                if(Objects.nonNull(dmsDepot)){
                    webTokenDto.setDepotName(dmsDepot.getDepotName());
                }
            }
        }
        webTokenDto.setAdmin(isAdmin);
        webTokenDto.setEdition(WebTokenDto.EDITION);

        return webTokenDto;
    }
}
