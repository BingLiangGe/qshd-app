package com.gizwits.lease.device.cabinet2.ota.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaRuleDto;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaRuleQueryDto;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRule;
import com.baomidou.mybatisplus.service.IService;

import java.util.List;

/**
 * <p>
 * 2.0 柜子ota 升级包升级规则记录表 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-03-19
 */
public interface OtaRuleService extends IService<OtaRule> {

     boolean createOtaRule(OtaRuleDto otaRuleDto);

    boolean deleteOtaRule(List<String> otaRuleSnoList);

    boolean startOtaRule(String otaRuleSno);

    OtaRule getOtaRuleBySno(String otaRuleSno);

     List<OtaRule> getOtaRuleListBySno(String otaRuleSno,Integer otaRuleType);

     Page<OtaRuleDto> pageList(Pageable<OtaRuleQueryDto> pageable);

     List<OtaRule> getOtaRuleListForStatusRuning();

    List<OtaRule> getOtaRuleByPackageId(Integer packageId);


}
