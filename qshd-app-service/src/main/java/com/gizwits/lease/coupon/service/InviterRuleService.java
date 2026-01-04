package com.gizwits.lease.coupon.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.coupon.entity.InviterRule;

import java.util.List;

/**
 * <p>
 *  分享邀请规则 服务类
 * </p>
 *
 * @author jw
 * @since 2020-02-19
 */
public interface InviterRuleService extends IService<InviterRule> {

    /**
     * 查询所有分享邀请规则
     * @return
     */
    List<InviterRule> list();

}
