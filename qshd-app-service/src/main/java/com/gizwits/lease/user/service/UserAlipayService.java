package com.gizwits.lease.user.service;

import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.lease.benefit.entity.ShareBenefitSheet;
import com.gizwits.lease.order.dto.AlipayOrderDto;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Created by yinhui on 2017/8/15.
 */
public interface UserAlipayService {


    void verifyAlipay(HttpServletResponse response, HttpServletRequest request);

    /**
     * 用户授权后获取用户信息并返回相应参数到cookie中
     * @param deviceId
     * @param authCode
     * @param response
     */
    void getAndSaveUserinfo(String deviceId,String authCode,HttpServletResponse response);

    boolean queryOrderPayStatus(String orderNo);

    boolean queryOrderPayStatus2(String orderNo);

    String signByAlipaysOrder(AlipayOrderDto alipayOrderDto);

    String shareBenefitSheetByAlipay(ShareBenefitSheet shareBenefitSheet, SysUserExt sysUserExt);

    String queryShareBenefitSheetStatus(ShareBenefitSheet shareBenefitSheet, SysUserExt sysUserExt);
}
