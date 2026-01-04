package com.gizwits.lease.install.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.enums.SysUserType;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.install.dto.*;
import com.gizwits.lease.install.entity.InstallFeeRule;
import com.gizwits.lease.install.dao.InstallFeeRuleDao;
import com.gizwits.lease.install.entity.InstallFeeRuleToAgent;
import com.gizwits.lease.install.entity.InstallFeeRuleToOperator;
import com.gizwits.lease.install.service.InstallFeeRuleService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.install.service.InstallFeeRuleToAgentService;
import com.gizwits.lease.install.service.InstallFeeRuleToOperatorService;
import com.gizwits.lease.manager.dto.AgentForListDto;
import com.gizwits.lease.manager.dto.OperatorForListDto;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * <p>
 * 初装费规则 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2018-04-16
 */
@Service
public class InstallFeeRuleServiceImpl extends ServiceImpl<InstallFeeRuleDao, InstallFeeRule> implements InstallFeeRuleService {

	@Autowired
	private DeviceService deviceService;
	@Autowired
	private ProductService productService;
	@Autowired
	private InstallFeeRuleToAgentService installFeeRuleToAgentService;
	@Autowired
	private InstallFeeRuleToOperatorService installFeeRuleToOperatorService;
	@Autowired
	private AgentService agentService;
	@Autowired
	private OperatorService operatorService;
	@Autowired
	private SysUserService sysUserService;

	@Override
	public void add(InstallFeeRuleAddDto dto) {
		Product product = productService.selectById(dto.getProductId());
		if(product == null) LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
		InstallFeeRule forSave = new InstallFeeRule();
		forSave.setName(dto.getName());
		forSave.setProductId(dto.getProductId());
		forSave.setFee(dto.getFee());
		forSave.setSysUserId(dto.getSysUser().getId());
		insert(forSave);
	}

	@Override
	public List<Integer> delete(List<Integer> ids) {
		List<Integer> failIds = new LinkedList<>();
		for (Integer id : ids) {
			InstallFeeRule forDelete = new InstallFeeRule();
			forDelete.setId(id);
			forDelete.setDel(true);
			if(!updateById(forDelete)){
				failIds.add(id);
			}
		}
		return failIds;
	}

	@Override
	public void edit(InstallFeeRuleEditDto dto) {
		Product product = productService.selectById(dto.getProductId());
		if(product == null) LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
		InstallFeeRule forSave = new InstallFeeRule();
		forSave.setId(dto.getId());
		forSave.setName(dto.getName());
		forSave.setProductId(dto.getProductId());
		forSave.setFee(dto.getFee());
		forSave.setUtime(new Date());
		updateById(forSave);
	}

	@Override
	public InstallFeeRuleDetailDto detail(Integer id) {
		InstallFeeRule installFeeRule = selectById(id);
		if(installFeeRule == null) LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
		InstallFeeRuleDetailDto dto = new InstallFeeRuleDetailDto();
		BeanUtils.copyProperties(installFeeRule, dto);
		Product product = productService.selectById(dto.getProductId());
		if(product == null) LeaseException.throwSystemException(LeaseExceEnums.PRODUCT_DONT_EXISTS);
		dto.setProductName(product.getName());
		return dto;
	}

	@Override
	public Page<AgentForListDto> agentList(Pageable<Integer> pageable) {
		Page<InstallFeeRuleToAgent> pageAgent = new Page<>();
		BeanUtils.copyProperties(pageable, pageAgent);
		pageAgent = installFeeRuleToAgentService.selectPage(pageAgent, new EntityWrapper<InstallFeeRuleToAgent>()
				.eq("del", 0).eq("rule_id", pageable.getQuery()));
		Page<AgentForListDto> page = new Page<>();
		BeanUtils.copyProperties(pageAgent, page);
		List<AgentForListDto> list = new LinkedList<>();
		page.setRecords(list);
		for (InstallFeeRuleToAgent toAgent : pageAgent.getRecords()) {
			Agent agent = agentService.selectById(toAgent.getAgentId());
			AgentForListDto dto = new AgentForListDto(agent);
			int deviceCount = deviceService.selectCount(new EntityWrapper<Device>()
					.eq("owner_id", agent.getSysAccountId())
					.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
			dto.setDeviceCount(deviceCount);
			list.add(dto);
		}

		return page;
	}

	@Override
	public Page<OperatorForListDto> operatorList(Pageable<Integer> pageable) {
		Page<InstallFeeRuleToOperator> pageOperator = new Page<>();
		BeanUtils.copyProperties(pageable, pageOperator);
		pageOperator = installFeeRuleToOperatorService.selectPage(pageOperator, new EntityWrapper<InstallFeeRuleToOperator>()
				.eq("del", 0).eq("rule_id", pageable.getQuery()));
		Page<OperatorForListDto> page = new Page<>();
		BeanUtils.copyProperties(pageOperator, page);
		List<OperatorForListDto> list = new LinkedList<>();
		page.setRecords(list);
		for (InstallFeeRuleToOperator toOperator : pageOperator.getRecords()) {
			Operator operator = operatorService.selectById(toOperator.getOperatorId());
			OperatorForListDto dto = new OperatorForListDto(operator);
			int deviceCount = deviceService.selectCount(new EntityWrapper<Device>()
					.eq("owner_id", operator.getSysAccountId())
					.eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
			dto.setDeviceCount(deviceCount);
			list.add(dto);
		}

		return page;
	}

	@Override
	public Page<InstallFeeRuleListDto> list(Pageable<InstallFeeRuleQueryDto> pageable) {
		List<InstallFeeRuleListDto> list = baseMapper.list(pageable, pageable.getQuery());
		for (InstallFeeRuleListDto dto : list) {
			int agentCount = installFeeRuleToAgentService.selectCount(new EntityWrapper<InstallFeeRuleToAgent>()
					.eq("del", 0).eq("rule_id", dto.getId()));
			dto.setAgentCount(agentCount);
			int operatorCount = installFeeRuleToOperatorService.selectCount(new EntityWrapper<InstallFeeRuleToOperator>()
					.eq("del", 0).eq("rule_id", dto.getId()));
			dto.setOperatorCount(operatorCount);
		}
		Page<InstallFeeRuleListDto> page = new Page<>();
		BeanUtils.copyProperties(pageable, page);
		page.setRecords(list);
		return page;
	}

	@Override
	public InstallFeeRule getRuleByDevice(Device device) {
		SysUser sysUser = sysUserService.selectById(device.getOwnerId());
		if(sysUser == null) LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
		return getRuleByProductIdAndSysUser(device.getProductId(), sysUser);
	}

	private InstallFeeRule getRuleByProductIdAndSysUser(Integer productId, SysUser sysUser) {
		if(sysUser.getIsAdmin().equals(SysUserType.MANUFACTURER.getCode())
				||sysUser.getIsAdmin().equals(SysUserType.SUPERADMIN.getCode())){
			return null;
		}
		if(sysUser.getIsAdmin().equals(SysUserType.OPERATOR.getCode())){
			Operator operator = operatorService.getOperatorByAccountId(sysUser.getId());
			InstallFeeRule rule = baseMapper.getRuleByProductIdAndOperatorId(productId, operator.getId());
			if(rule!=null)return rule;
		}else if(sysUser.getIsAdmin().equals(SysUserType.AGENT.getCode())){
			Agent agent = agentService.getAgentBySysAccountId(sysUser.getId());
			InstallFeeRule rule = baseMapper.getRuleByProductIdAndAgentId(productId, agent.getId());
			if(rule!=null)return rule;
		}
		SysUser parent = sysUserService.selectById(sysUser.getParentAdminId());
		return getRuleByProductIdAndSysUser(productId, parent);
	}

	@Override
	@Transactional
	public void link(InstallFeeRuleLinkDto dto) {
		for (Integer ruleId:dto.getRuleIds()) {
			InstallFeeRule rule = selectById(ruleId);
			if(rule == null)LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
			unlinkAll(rule);
			if(CollectionUtils.isNotEmpty(dto.getAgentIds())){
				for (Integer agentId:dto.getAgentIds()) {
					Agent agent = agentService.selectById(agentId);
					if(agent == null)LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
					InstallFeeRule existRule = baseMapper.getRuleByProductIdAndAgentId(rule.getProductId(), agent.getId());
					if(existRule != null && !existRule.getId().equals(rule.getId())){
						Product product = productService.selectById(rule.getProductId());
						LeaseException.throwSystemException(LeaseExceEnums.INSTALL_FEE_RULE_LINK_FAIL,
								"：代理商["+agent.getName()+"]已经关联的规则["+existRule.getName()+
										"]和即将关联的规则["+rule.getName()+"]指定的是同一款产品["+product.getName()+"]");
					}
					link(rule, agent, dto.getSysUser());
				}
			}
			if(CollectionUtils.isNotEmpty(dto.getOperatorIds())){
				for (Integer operatorId:dto.getOperatorIds()) {
					Operator operator = operatorService.selectById(operatorId);
					if(operator == null)LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
					InstallFeeRule existRule = baseMapper.getRuleByProductIdAndOperatorId(rule.getProductId(), operator.getId());
					if(existRule != null && !existRule.getId().equals(rule.getId())){
						Product product = productService.selectById(rule.getProductId());
						LeaseException.throwSystemException(LeaseExceEnums.INSTALL_FEE_RULE_LINK_FAIL,
								"：运营商["+operator.getName()+"]已经关联的规则["+existRule.getName()+
										"]和即将关联的规则["+rule.getName()+"]指定的是同一款产品["+product.getName()+"]");
					}
					link(rule, operator, dto.getSysUser());
				}
			}
		}
	}

	private void unlinkAll(InstallFeeRule rule) {
		Date now = new Date();
		InstallFeeRuleToAgent installFeeRuleToAgent = new InstallFeeRuleToAgent();
		installFeeRuleToAgent.setUtime(now);
		installFeeRuleToAgent.setDel(true);
		installFeeRuleToAgentService.update(installFeeRuleToAgent, new EntityWrapper<InstallFeeRuleToAgent>()
				.eq("del", 0).eq("rule_id", rule.getId()));
		InstallFeeRuleToOperator installFeeRuleToOperator = new InstallFeeRuleToOperator();
		installFeeRuleToOperator.setUtime(now);
		installFeeRuleToOperator.setDel(true);
		installFeeRuleToOperatorService.update(installFeeRuleToOperator, new EntityWrapper<InstallFeeRuleToOperator>()
				.eq("del", 0).eq("rule_id", rule.getId()));
	}

	private void link(InstallFeeRule rule, Agent agent, SysUser sysUser) {
		InstallFeeRuleToAgent forSave = new InstallFeeRuleToAgent();
		forSave.setRuleId(rule.getId());
		forSave.setAgentId(agent.getId());
		forSave.setSysAccountId(agent.getSysAccountId());
		forSave.setSysUserId(sysUser.getId());
		installFeeRuleToAgentService.insert(forSave);
	}

	private void link(InstallFeeRule rule, Operator operator, SysUser sysUser) {
		InstallFeeRuleToOperator forSave = new InstallFeeRuleToOperator();
		forSave.setRuleId(rule.getId());
		forSave.setOperatorId(operator.getId());
		forSave.setSysAccountId(operator.getSysAccountId());
		forSave.setSysUserId(sysUser.getId());
		installFeeRuleToOperatorService.insert(forSave);
	}
}
