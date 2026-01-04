package com.gizwits.lease.manager.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.constant.WalletEnum;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.flow.service.AgentBillDetailService;
import com.gizwits.lease.manager.entity.UserAgent;
import com.gizwits.lease.manager.dao.UserAgentDao;
import com.gizwits.lease.manager.service.UserAgentService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zhousy
 * @since 2020-05-28
 */
@Service
public class UserAgentServiceImpl extends ServiceImpl<UserAgentDao, UserAgent> implements UserAgentService {

    private static final Logger logger = LoggerFactory.getLogger(UserAgentServiceImpl.class);

    @Autowired
    OrderBaseService orderBaseService;
    @Autowired
    DeviceService deviceService;

    @Override
    public Boolean userBindAgent(Integer userId, Device device) {

        try {
            int count = orderBaseService.selectCount(new EntityWrapper<OrderBase>().eq("user_id", userId));
            if(count <= 1){ //第一次扫码换电
                // 查询用户是否绑定代理商，已绑定，不处理，未绑定，绑定代理商
                UserAgent userAgent = selectOne(new EntityWrapper<UserAgent>().eq("user_id", userId).last("limit 1"));
                if(Objects.isNull(userAgent)){
                    Integer agentId = device.getAgentId();
                    userAgent = new UserAgent();
                    userAgent.setAgentId(agentId);
                    userAgent.setUserId(userId);
                    userAgent.setCtime(new Date());
                    userAgent.insert();
                    logger.info("user bind agent,user_id:{},agentId{}", userId, agentId);
                    return true;
                }
            }
        } catch (Exception e) {
            logger.error("扫码代理商关系绑定异常，userId:{},异常：{}", userId, e);
        }
        return false;
    }
}
