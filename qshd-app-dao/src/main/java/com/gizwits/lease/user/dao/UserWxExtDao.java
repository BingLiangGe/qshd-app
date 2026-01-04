package com.gizwits.lease.user.dao;

import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserWxExt;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  * 微信用户信息 Mapper 接口
 * </p>
 *
 * @author zhl
 * @since 2017-08-10
 */
public interface UserWxExtDao extends BaseMapper<UserWxExt> {

    List<User> findUserByOpenids(@Param("openids")List<String> openids, @Param("sysUserIds")List<Integer> sysUserIds);

    /**
     * 批量更新多余的openid数据 逻辑删除
     * @param openid
     */
    void upOpenidDelete(@Param("openid")String openid,@Param("id")int id);
    Integer findOpenidMin(@Param("openid")String openid);
}
