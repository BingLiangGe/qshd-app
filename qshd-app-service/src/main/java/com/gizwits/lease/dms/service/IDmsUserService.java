package com.gizwits.lease.dms.service;


import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.dto.UserLoginDto;

import java.util.List;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-04
 */
public interface IDmsUserService extends IService<DmsUser> {



    DmsUser getUserByMobile(String mobileNum);

    DmsUser getUserByUserName(String userName);

    TokenDto updateDmsUserToken(DmsUser user);


    /**
     * 分页列表
     */
    Page<DmsUser> page(Pageable<UserForQueryDto> pageable);

    boolean  registeredUser(UserForRegisterDto userForRegisterDto);

    boolean  deleteUser(UserForRegisterDto userForRegisterDto);

    boolean modifyUserPassWord(UserForRegisterDto userForRegisterDto);


    /**
     * 用户登录
     */
    TokenDto login(UserLoginDto userLoginDto);


    DmsUser getCurrentUser();

    boolean userBindOrUnBindCabinet(UserBindCabinetDto userBindCabinetDto);


    /**
     * 分页列表
     */
    List<DmsUserBindCabinet> bindCabinetPage(UserBindCabinetDto queryDto);

    /**
     * 用户详情
     * @param dmsUser
     * @return
     */
    DmsUserDto details(DmsUser dmsUser);

    /**
     * 修改保存
     * @param userForRegisterDto
     * @return
     */
    Boolean saveUser(UserForRegisterDto userForRegisterDto);

    /**
     * 根据code登录
     * @param code
     * @return
     */
    TokenDto loginByOpenid(String code);

    List<DmsUserDropDownBoxDto> getAgentOrOperatorList();

    /**
     * DB运营手里电池情况
     * @param pageable
     * @return
     */
    Page<DmsDBUserDto> getDBList(Pageable<DmsDBUserDto> pageable);


}
