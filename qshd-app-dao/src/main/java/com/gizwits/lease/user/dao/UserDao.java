package com.gizwits.lease.user.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.user.dto.UserForBindCabinet;
import com.gizwits.lease.user.dto.UserForBindCabinetQueryDto;
import com.gizwits.lease.user.dto.UserForQueryDto;
import com.gizwits.lease.user.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
  * 用户表,不要前缀,因为用户模块计划抽象成通用功能 Mapper 接口
 * </p>
 *
 * @author rongmc
 * @since 2017-06-28
 */
public interface UserDao extends BaseMapper<User> {

    User findByUsername(String username);

    /**
     * @param openid
     * @return
     */
    User findByOpenid(@Param("openid") String openid);

    List<Integer> getDiffSysUserId();

    /**
     * 查询用户是否当日注册，判断是否为新注册用户
     * @param userIdorMobile
     * @param ctime
     * @return
     */
    int hasUserCount(@Param("userIdorMobile") String userIdorMobile,@Param("ctime") String ctime);

    List<String> findDiffProvince(@Param("sysUserId") Integer sysUserId);

    List<Map<String, Object>> findProvinceAndCount(@Param("sysUserId")Integer sysUserId);

    Map<String,Number> getTrendDate(@Param("sysUserId") Integer sysUserId,@Param("date") Date date);

    Integer getTotal(@Param("sysUserId") Integer sysUserId);

    Integer getNewByDate(@Param("sysUserId") Integer sysUserId,@Param("date") Date date);

    Integer getOrderedCount(@Param("sysUserId") Integer sysUserId);

    Integer getNewOrderedCount(@Param("sysUserId") Integer sysUserId,@Param("date") Date date);

    Integer getActive(@Param("sysUserId") Integer sysUserId,@Param("fromDate") Date fromDate,@Param("toDate") Date toDate);

    Integer getSex(@Param("sysUserId") Integer sysUserId,@Param("gender") Integer gender);

    List<Map<Integer, Number>> getOrderTimes(@Param("sysUserId") Integer sysUserId,@Param("fromDate") Date fromDate,@Param("toDate") Date toDate);

    List<User> findByUnionids(@Param("unionids")List<String> unionids, @Param("sysUserIds")List<Integer> sysUserIds);

    List<User> listPage(UserForQueryDto query);

    List<User> selectPageGMDS(UserForQueryDto query);

    int findTotalSize(UserForQueryDto query);

    int findTotalSizeGMDS(UserForQueryDto query);

    List<String> getAllAppUsersMobile();

    int updateMobileApp(@Param("id") Integer id, @Param("mobile") String mobile,@Param("openid")String openid);
    int updateMobile(@Param("id") Integer id, @Param("mobile") String mobile);

    List<User> getAgentUserlistPage(UserForQueryDto query);

    List<UserForBindCabinet> getBindCabinetUserList(UserForBindCabinetQueryDto userForBindCabinetQueryDto);

    int getBindCabinetUserListSize(String  cabinetSno);

    int getAllAgentUserlistSize(UserForQueryDto query);

    // 的到所有断组用户并且积分大于零
    List<User> getBrokengroupUserList();

    /**
     * 根据userId查询黑名单用户id
     * @param userIds
     * @return
     */
    List<Integer> getUserIdByStatus(@Param("userIds")List<Integer> userIds);

    List<Integer> getUserList();


    Integer getOldUser();

    Integer getNewUser();
}