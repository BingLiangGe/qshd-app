package com.gizwits.lease.flow.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;

import com.gizwits.lease.flow.dto.AgentBillDetailDto;
import com.gizwits.lease.flow.dto.AgentBillDto;
import com.gizwits.lease.flow.entity.AgentBillDetail;
import com.gizwits.lease.flow.dao.AgentBillDetailDao;
import com.gizwits.lease.flow.service.AgentBillDetailService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.UserAgent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.UserAgentService;
import com.gizwits.lease.packages.dto.TimePackageDto;

import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-09-19
 */
@Service
public class AgentBillDetailServiceImpl extends ServiceImpl<AgentBillDetailDao, AgentBillDetail> implements AgentBillDetailService {


    @Autowired
    private AgentService agentService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private AgentBillDetailDao agentBillDetailDao;

    @Autowired
    UserAgentService userAgentService;

    @Override
    @Async
    public void addAgentBill(UserWalletChargeOrder userWalletChargeOrder) {
        String city = userWalletChargeOrder.getCity();
        String province = userWalletChargeOrder.getProvince();
        // 代理商规则调整，一对多，用户首次扫码柜子有代理商则绑定代理商
        UserAgent userAgent = userAgentService.selectOne(new EntityWrapper<UserAgent>().eq("user_id", userWalletChargeOrder.getUserId()).last("limit 1"));
        if(Objects.nonNull(userAgent)){
            Integer agentId = userAgent.getAgentId();
            SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");
            SimpleDateFormat dayFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date nowDate = new Date();
            Integer status = userWalletChargeOrder.getStatus();
            Double fee = userWalletChargeOrder.getFee();
            BigDecimal nowfee = new BigDecimal(fee + "");
            //查询月账单，存在则更新，不存在插入
            AgentBillDetail monthBillDetail = selectOne(new EntityWrapper<AgentBillDetail>()
                    .eq("type",1).eq("agent_id", agentId).like("ctime", monthFormat.format(nowDate)));
            if(Objects.nonNull(monthBillDetail)){ //存在
                //更新月账单
                updateBill(monthBillDetail,userWalletChargeOrder, agentId);

                //查询日账单是否存在，存在则更新，不存在插入
                AgentBillDetail dayBillDetail = selectOne(new EntityWrapper<AgentBillDetail>()
                        .eq("type",2).eq("agent_id", agentId).like("ctime", dayFormat.format(nowDate)));
                if(Objects.nonNull(dayBillDetail)){ //存在
                    //更新 日 账单
                    updateBill(dayBillDetail,userWalletChargeOrder, agentId);

                } else { // 不存在，插入日账单
                    insertBill(userWalletChargeOrder,2, agentId);
                }

            } else { //没有
                /** 插入 月账单、日账单 */
                insertBill(userWalletChargeOrder,1, agentId);

                //日账单
                insertBill(userWalletChargeOrder,2, agentId);

            }

            /** 插入资金记录（个人数据） */
            insertBill(userWalletChargeOrder,3, agentId);
        }

    }

    private void insertBill(UserWalletChargeOrder userWalletChargeOrder,Integer type, Integer agentId){
        Date nowDate = new Date();
        Integer status = userWalletChargeOrder.getStatus();
        Double fee = userWalletChargeOrder.getFee();
        BigDecimal nowfee = new BigDecimal(fee + "");
        AgentBillDetail billDetail = new AgentBillDetail();
        billDetail.setCtime(nowDate);
        billDetail.setUtime(nowDate);
        billDetail.setType(type);  //存储的类型 1 每月数据 2 每天数据 3 个人数据
        billDetail.setProvince(userWalletChargeOrder.getProvince());
        billDetail.setCity(userWalletChargeOrder.getCity());
        billDetail.setOrderNo(userWalletChargeOrder.getChargeOrderNo());
        if(type == 3){
            billDetail.setStatus(status);
            billDetail.setUserId(userWalletChargeOrder.getUserId());
            billDetail.setUserName(userWalletChargeOrder.getUsername());
        }
        if(OrderStatus.REFUNDED.getCode().equals(status)){ // 退款
            billDetail.setRefund(new BigDecimal(fee + ""));
        } else {
            billDetail.setNetIncome(new BigDecimal(fee));
            billDetail.setIncome(new BigDecimal(fee));
        }
        billDetail.setAgentId(agentId);
        billDetail.insert();
    }

    private void updateBill(AgentBillDetail billDetail,UserWalletChargeOrder userWalletChargeOrder, Integer agentId){
        Date nowDate = new Date();
        Integer status = userWalletChargeOrder.getStatus();
        Double fee = userWalletChargeOrder.getFee();
        BigDecimal nowfee = new BigDecimal(fee + "");
        BigDecimal monthNetIncome = billDetail.getNetIncome();
        BigDecimal monthIncome = billDetail.getIncome();
        if(OrderStatus.REFUNDED.getCode().equals(status)){ // 退款
            BigDecimal monthRefund = billDetail.getRefund();
            //净收入减
            monthNetIncome = monthNetIncome.subtract(nowfee).setScale(2, BigDecimal.ROUND_HALF_UP);
            billDetail.setNetIncome(monthNetIncome);
            //退款金额加
            monthRefund = monthRefund.add(nowfee).setScale(2, BigDecimal.ROUND_HALF_UP);
            billDetail.setRefund(monthRefund);
        } else { //缴费
            //净收入、总收入都加
            monthNetIncome = monthNetIncome.add(nowfee).setScale(2, BigDecimal.ROUND_HALF_UP);
            billDetail.setNetIncome(monthNetIncome);
            monthIncome = monthIncome.add(nowfee).setScale(2, BigDecimal.ROUND_HALF_UP);
            billDetail.setIncome(monthIncome);
        }
        billDetail.updateById();

    }

    @Override
    public Page<AgentBillDetail> getPage(Pageable<AgentBillDto> pageable) {
        AgentBillDto dto = pageable.getQuery();
        Integer type = dto.getType();// 1 月账单  2  日账单
        Date time = dto.getTime();

        SysUser currentUser = sysUserService.getCurrentUser();
        Agent agent = agentService.getAgentBySysAccountId(currentUser.getId());
        if(Objects.isNull(agent)){
            LeaseException.throwSystemException(LeaseExceEnums.AGENT_NOTEXISTS_ERROR);
        }

        String city = agent.getCity();
        Date nowDate = new Date();
        EntityWrapper<AgentBillDetail> wrapper = new EntityWrapper<>();
        wrapper.eq("type",type).eq("agent_id",agent.getId()).orderBy("ctime",false);
        SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");
        String timeFormat = null;
        if(Objects.nonNull(time)){
            timeFormat = monthFormat.format(time);
            wrapper.like("ctime",timeFormat);
        }
        Page<AgentBillDetail> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        return page;
    }

    private Agent checkAgent(){
        SysUser currentUser = sysUserService.getCurrentUser();
        Agent agent = agentService.getAgentBySysAccountId(currentUser.getId());
        if(Objects.isNull(agent)){
            LeaseException.throwSystemException(LeaseExceEnums.AGENT_NOTEXISTS_ERROR);
        }
        return agent;
    }

    @Override
    public Page<AgentBillDetailDto> getUserBillList(Pageable<AgentBillDto> pageable) {
        Agent agent = checkAgent();
        AgentBillDto dto = pageable.getQuery();
        Integer userId = dto.getUserId();
        Date time = dto.getTime();
        String userName = dto.getUserName();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        EntityWrapper<AgentBillDetail> wrapper = new EntityWrapper<>();
        wrapper.like("ctime",format.format(time)).eq("agent_id",agent.getId()).eq("type",3).orderBy("ctime",false);
        if(Objects.nonNull(userId)){
            wrapper.eq("user_id",userId);
        }
        if(Objects.nonNull(userName)){
            wrapper.like("user_name",userName);
        }
        Page<AgentBillDetail> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        List<AgentBillDetail> records = page.getRecords();

        Page<AgentBillDetailDto> dtoPage = new Page<>();
        ArrayList<AgentBillDetailDto> dtoList = new ArrayList<>();
        if(Objects.nonNull(records)){
            for(AgentBillDetail agentBillDetail : records){
                BigDecimal income = agentBillDetail.getIncome();
                BigDecimal refund = agentBillDetail.getRefund();
                //返回到一个字段给前端
                if(income.doubleValue() != 0d){
                    agentBillDetail.setNetIncome(income);
                }
                if(refund.doubleValue() != 0d){
                    agentBillDetail.setNetIncome(refund);
                }
                AgentBillDetailDto aDto = new AgentBillDetailDto();
                BeanUtils.copyProperties(agentBillDetail, aDto);
                dtoList.add(aDto);
            }
        }
        Page<AgentBillDetailDto> couponModelDtoPage = PageUtil.buildPageData(pageable, dtoList, page.getTotal());
        if(pageable.getSize() != 10){
            couponModelDtoPage.setCurrent(pageable.getCurrent());
            couponModelDtoPage.setSize(pageable.getSize());
        }
        return couponModelDtoPage;
    }

    @Override
    public HashMap<String,Object> getMonthBillIncome() {
        Agent agent = checkAgent();
        String city = agent.getCity();
        SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM");
        String monthStr = monthFormat.format(new Date());
        //本月
        Double nowMonth = agentBillDetailDao.getMonthBillIncome(city, monthStr);
        //上月
        Calendar c =  Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.MONTH, -1);
        Date m = c.getTime();
        //上月
        Double lastMonth = agentBillDetailDao.getMonthBillIncome(city, monthFormat.format(m));
        HashMap<String, Object> map = new HashMap<>();
        if(Objects.isNull(nowMonth)){
            map.put("thisMonth",0d);
        } else {
            map.put("thisMonth",nowMonth);
        }
        if(Objects.isNull(lastMonth)){
            map.put("lastMonth",0d);
        } else {
            map.put("lastMonth",lastMonth);
        }
        return map;
    }

}
