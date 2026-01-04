package com.gizwits.lease.coupon.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.coupon.dao.InviterRuleDao;
import com.gizwits.lease.coupon.entity.InviterRule;
import com.gizwits.lease.coupon.service.InviterRuleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jw
 * @since 2020-02-19
 */
@Service
public class InviterRuleServiceImpl extends ServiceImpl<InviterRuleDao, InviterRule> implements InviterRuleService {

    @Override
    public List<InviterRule> list() {
        List<InviterRule> list = selectList(new EntityWrapper<InviterRule>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).orderBy("sort", true));
        return list;
    }
}
