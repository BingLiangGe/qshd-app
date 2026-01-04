package com.gizwits.lease.install.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.install.dto.*;
import com.gizwits.lease.install.entity.InstallFeeRule;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.manager.dto.AgentForListDto;
import com.gizwits.lease.manager.dto.OperatorForListDto;

import java.util.List;

/**
 * <p>
 * 初装费规则 服务类
 * </p>
 *
 * @author Joke
 * @since 2018-04-16
 */
public interface InstallFeeRuleService extends IService<InstallFeeRule> {
	void add(InstallFeeRuleAddDto dto);
	List<Integer> delete(List<Integer> ids);
	void edit(InstallFeeRuleEditDto dto);
	InstallFeeRuleDetailDto detail(Integer id);
	Page<AgentForListDto> agentList(Pageable<Integer> pageable);
	Page<OperatorForListDto> operatorList(Pageable<Integer> pageable);
	Page<InstallFeeRuleListDto> list(Pageable<InstallFeeRuleQueryDto> pageable);
	InstallFeeRule getRuleByDevice(Device device);
	void link(InstallFeeRuleLinkDto dto);
}
