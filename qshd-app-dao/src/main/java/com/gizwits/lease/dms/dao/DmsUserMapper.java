package com.gizwits.lease.dms.dao;

import com.gizwits.lease.dms.dto.DmsDBUserDto;
import com.gizwits.lease.dms.dto.DmsUserDropDownBoxDto;
import com.gizwits.lease.dms.dto.IndexDropDownBoxDto;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 Mapper 接口
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-04
 */
public interface DmsUserMapper extends BaseMapper<DmsUser> {

    int updateMobile(@Param("id") Integer id, @Param("mobile") String mobile);

    /**
     * 取代理商、运营商 商家名称及id
     * @return
     */
    List<DmsUserDropDownBoxDto> getAgentOrOperatorList();


    List<DmsDBUserDto> getDBList(DmsDBUserDto dmsDBUserDto);

}
