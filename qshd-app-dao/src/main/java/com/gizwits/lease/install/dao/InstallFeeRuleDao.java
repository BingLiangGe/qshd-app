package com.gizwits.lease.install.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.gizwits.lease.install.dto.InstallFeeRuleListDto;
import com.gizwits.lease.install.dto.InstallFeeRuleQueryDto;
import com.gizwits.lease.install.entity.InstallFeeRule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
  * 初装费规则 Mapper 接口
 * </p>
 *
 * @author Joke
 * @since 2018-04-16
 */
public interface InstallFeeRuleDao extends BaseMapper<InstallFeeRule> {
	List<InstallFeeRuleListDto> list(Pagination page, InstallFeeRuleQueryDto dto);
	InstallFeeRule getRuleByProductIdAndAgentId(@Param("productId") Integer productId, @Param("agentId") Integer agentId);
	InstallFeeRule getRuleByProductIdAndOperatorId(@Param("productId") Integer productId, @Param("operatorId") Integer operatorId);
}