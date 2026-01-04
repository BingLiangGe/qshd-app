package com.gizwits.boot.common;

import com.gizwits.boot.annotation.SysConfig;

/**
 * Config - web配置
 *
 * @author lilh
 * @date 2017/7/20 14:33
 */
public interface WebCommonConfig {

    @SysConfig(value = "false", remark = "是否使用反向代理")
    String getIsUsedReverseProxy();


    @SysConfig(value = "1", remark = "管理员角色id")
    Integer getManagerRoleId();

    @SysConfig(value = "1",remark = "管理员用户id")
    Integer getManagerUserId();

    @SysConfig(value = "ChenGang", remark = "系统内部异常预警通知,多个用户之前的预警使用‘|’间隔")
    String getNoticeSysExceptionUserList();
}
