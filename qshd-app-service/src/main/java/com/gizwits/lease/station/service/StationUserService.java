package com.gizwits.lease.station.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.coupon.dto.InviterDetail;
import com.gizwits.lease.station.dto.*;
import com.gizwits.lease.station.entity.StationUser;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;
import java.util.Set;


/**
 * <p>
 * 站长用户表 服务类
 * </p>
 *
 * @author zsy
 * @since 2019-05-24
 */
public interface StationUserService extends IService<StationUser> {


    /**
     * 站长注册
     * @param registerDto
     * @return
     */
    boolean register(RegisterDto registerDto);

    /**
     * 用户登录
     */
    StationTokenDto login(StationUserLoginDto dto);

    StationTokenDto loginByOpenid(String code);

    /**
     * 登出
     * @return
     */
    boolean logout();

    StationUser getUserByMobile(String mobile);

    /**
     * @param user
     * @param openid
     * @param loginType 登录类型 true 手动登录， false openid 登录
     * @return
     */
    StationTokenDto updateDmsUserToken(StationUser user,String openid,Boolean loginType);

    StationUser getUserById(Integer id);

    StationUser getCurrentUser();

    /**
     * 站长首页数据
     * @return
     */
    IndexDto getIndexData(Integer activityId);

    /**
     * 邀请详情分页
     *  1 已邀请 2 已缴费 3 已返券 4 已失效
     * @param pageable
     * @return
     */
    Page<InviterDetail> getInviterDetails(Pageable<ActivityDetailsQueryDto> pageable);

    /**
     * 站长申请列表
     * @param pageable
     * @return
     */
    Page<StationUserDto> list(Pageable<StationUserQueryDto> pageable);

    /**
     * 站长详情
     * @param id
     * @return
     */
    StationUserDetailDto detail(Integer id);

    Page<UserDto> detailList(Pageable<InvitationDetailQueryDto> pageable);

    /**
     * 站长审核
     * @param dto
     * @return
     */
    Boolean approval(StationUserApprovalDto dto);

    /**
     * 数据列表统计
     * @return
     */
    StationDataDto stationData(Integer activityId);



    /**
     * 统计返利
     */
    void rebate(StationUser stationUser);

    /**
     * 生成小程序二维码
     * @return
     */
    String generatingCode(String wxAppid);

    /**
     * 发短信接口
     * @param mobile
     */
    void messageCodeForBind(String mobile);

    /**
     * 注册发短信接口（加了校验）
     * @param mobile
     */
    void registerMessageCodeForBind(String mobile);

    /**
     * 提现
     * @param dto
     * @return
     */
    ExtractDto extract(ExtractDto dto);

    /**
     * 地区站长id列表
      * @param city
     * @return
     */
    Set<Integer> getStationUserByCity(List<String> city);

    /**
     * 站长列表返利金额明细
     * @param pageable
     * @return
     */
    Page<StationUserAmountDetailDto> amountDetails(Pageable<StationUserAmountDetailQueryDto> pageable);

}
