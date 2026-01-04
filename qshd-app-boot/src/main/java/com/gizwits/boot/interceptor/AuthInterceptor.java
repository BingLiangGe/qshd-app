package com.gizwits.boot.interceptor;

import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Autowired
    private SimpleCacheManager cacheManager;

    @Autowired
    private SysUserService sysUserService;


    @Override
    public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o) throws Exception {
        String requestURI = httpServletRequest.getServletPath();
        String accessToken = httpServletRequest.getHeader(Constants.TOKEN_HEADER_NAME);

        String uri = httpServletRequest.getRequestURI();
        if ("/device/cabinet/ota/package/download".equals (uri)){
            String downloadAccessToken = "android_cabinet_qshd_2019147258369";
            if (downloadAccessToken.equals (accessToken)){
                return true;
            }
        }

        if(ParamUtil.isNullOrEmptyOrZero(accessToken)){
            throw  new SystemException(SysExceptionEnum.NO_LOGIN.getCode(), SysExceptionEnum.NO_LOGIN.getMessage());
        }
        Cache cache = cacheManager.getCache(Constants.ACCESS_TOKEN_CACHE_NAME);
        if(ParamUtil.isNullOrEmptyOrZero(cache)){
            throw  new SystemException(SysExceptionEnum.NO_LOGIN.getCode(),SysExceptionEnum.NO_LOGIN.getMessage());
        }
        SysUser sysUser  = cache.get(accessToken, SysUser.class);
        if(ParamUtil.isNullOrEmptyOrZero(sysUser)){
            throw  new SystemException(SysExceptionEnum.NO_LOGIN.getCode(),SysExceptionEnum.NO_LOGIN.getMessage());
        }

        if (Objects.isNull(sysUserService.selectById(sysUser.getId()))){
            throw  new SystemException(SysExceptionEnum.NO_LOGIN.getCode(),SysExceptionEnum.NO_LOGIN.getMessage());
        }

        Map<String,String> permissionMap =sysUserService.getPermissionList(sysUser.getId());
        if(ParamUtil.isNullOrEmptyOrZero(permissionMap.get(uri))){
            throw  new SystemException(SysExceptionEnum.NO_PRIVILEGE.getCode(),SysExceptionEnum.NO_PRIVILEGE.getMessage()+",uri="+uri);
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, Exception e) throws Exception {

    }
}
