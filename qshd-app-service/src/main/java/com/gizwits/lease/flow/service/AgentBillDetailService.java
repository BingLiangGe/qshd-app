package com.gizwits.lease.flow.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.flow.dto.AgentBillDetailDto;
import com.gizwits.lease.flow.dto.AgentBillDto;
import com.gizwits.lease.flow.entity.AgentBillDetail;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.user.dto.CapitalFlowDto;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zsy
 * @since 2019-09-19
 */
public interface AgentBillDetailService extends IService<AgentBillDetail> {


    /**
     * 添加用户个人月卡账单
     * @param userWalletChargeOrder
     */
    void addAgentBill(UserWalletChargeOrder userWalletChargeOrder);

    /**
     * 月账单分页
     * @param pageable  t  1  月账单分页  2 日账单分页
     * @return
     */
    Page<AgentBillDetail> getPage(Pageable<AgentBillDto> pageable);


    /**
     * 缴费明细
     * @param pageable
     * @return
     */
    Page<AgentBillDetailDto> getUserBillList(Pageable<AgentBillDto> pageable);

    /**
     * 本月，上月分别 总收入
     * @return
     */
    HashMap<String,Object> getMonthBillIncome();


}
