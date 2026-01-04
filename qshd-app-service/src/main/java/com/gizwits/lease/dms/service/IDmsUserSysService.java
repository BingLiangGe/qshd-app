package com.gizwits.lease.dms.service;


import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.LoginDto;
import com.gizwits.lease.dms.dto.WebTokenDto;
import com.gizwits.lease.dms.user.entity.DmsUserSys;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-07
 */
public interface IDmsUserSysService extends IService<DmsUserSys> {

    /**
     * 登陆
     */
    WebTokenDto login(LoginDto loginDto);

}
