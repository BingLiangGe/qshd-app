package com.gizwits.lease.service.util.test;

import com.gizwits.boot.dto.JwtAuthenticationDto;
import com.gizwits.boot.dto.LoginDto;
import com.gizwits.boot.sys.service.SysUserService;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class CommonUtil {

    public static void login(SysUserService sysUserService) {
        LoginDto loginDto = new LoginDto();
        loginDto.setPassword("gizwits2017");
        loginDto.setUsername("admin");
        JwtAuthenticationDto authenticationDto = sysUserService.login(loginDto);
        String authorization = authenticationDto.getToken();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        if (request instanceof MockHttpServletRequest) {
            ((MockHttpServletRequest) request).addHeader("Authorization", authorization);
        }
    }

}
