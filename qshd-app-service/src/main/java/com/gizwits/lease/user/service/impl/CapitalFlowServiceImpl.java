package com.gizwits.lease.user.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.enums.CapitalFlowType;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.user.dao.CapitalFlowDao;
import com.gizwits.lease.user.dto.CapitalFlowDto;
import com.gizwits.lease.user.dto.CapitalFlowExportDto;
import com.gizwits.lease.user.entity.CapitalFlow;
import com.gizwits.lease.user.service.CapitalFlowService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 资金流水业务实现类
 */
@Service
public class CapitalFlowServiceImpl extends ServiceImpl<CapitalFlowDao,CapitalFlow> implements CapitalFlowService {

    @Autowired
    private CapitalFlowDao capitalFlowDao;

    @Override
    public Page<CapitalFlowExportDto> pageList(Pageable<CapitalFlowDto> pageable) {
        Integer pageSize = pageable.getSize();
        Integer currentPage = pageable.getCurrent();
        CapitalFlowDto capitalFlowDto = pageable.getQuery();
        EntityWrapper<CapitalFlow> entityWrapper = new EntityWrapper<>();
        entityWrapper.like("ctime",capitalFlowDto.getStr());
        if(Objects.nonNull(capitalFlowDto.getName())){
            entityWrapper.eq("name",capitalFlowDto.getName());
        }
        if(Objects.nonNull(capitalFlowDto.getFeeType())){
            if(capitalFlowDto.getFeeType().equals(1)){
                entityWrapper.ne("current_amount",0);
            }else {
                entityWrapper.ne("mobile_peferences",0);
            }
        }
        if(Objects.nonNull(capitalFlowDto.getType())){
            entityWrapper.eq("type",capitalFlowDto.getType());
        }
        if(Objects.nonNull(capitalFlowDto.getUserId())){
            entityWrapper.eq("user_id",capitalFlowDto.getUserId());
        }
        if(Objects.nonNull(capitalFlowDto.getYear()) && Objects.nonNull(capitalFlowDto.getMonth())){
            String data = capitalFlowDto.getYear()+"-"+capitalFlowDto.getMonth();
            entityWrapper.like("ctime",data);
        }
        if(Objects.nonNull(capitalFlowDto.getTypes())){
            entityWrapper.in("type",capitalFlowDto.getTypes());
        }
        if(Objects.nonNull(capitalFlowDto.getBeginTime())){
            entityWrapper.ge("ctime",capitalFlowDto.getBeginTime());
        }
        if(Objects.nonNull(capitalFlowDto.getEndTime())){
            entityWrapper.lt("ctime",capitalFlowDto.getEndTime());
        }
        if(Objects.nonNull(capitalFlowDto.getCity())){
            entityWrapper.lt("city",capitalFlowDto.getCity());
        }
        entityWrapper.orderBy("id",false);
        pageable.setOrderByField("ctime");  // 前端传参错误...
        Page<CapitalFlow> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, entityWrapper);
        List<CapitalFlow> records = page.getRecords();
        List<CapitalFlowExportDto> capitalFlowExportDtos = new ArrayList<>();
        for(CapitalFlow capitalFlow : records){
            CapitalFlowExportDto capitalFlowExportDto = new CapitalFlowExportDto();
            BeanUtils.copyProperties(capitalFlow,capitalFlowExportDto);
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String formatStr = formatter.format(capitalFlowExportDto.getCtime());
            capitalFlowExportDto.setCtimeDesc(formatStr);
            capitalFlowExportDto.setTypeDesc(CapitalFlowType.get(capitalFlowExportDto.getType()));
            capitalFlowExportDto.setStatusDesc(IsTrueEnum.getDesc(capitalFlowExportDto.getStatus()));
            capitalFlowExportDtos.add(capitalFlowExportDto);
        }

        Page<CapitalFlowExportDto> dtoPage = PageUtil.buildPageData(pageable, capitalFlowExportDtos, page.getTotal());
        if(pageSize != 10){
            dtoPage.setSize(pageSize);
            dtoPage.setCurrent(currentPage);
        }
        return dtoPage;
    }

    @Override
    public Page<CapitalFlowDto> ledgerlist(Pageable<CapitalFlowDto> pageable) {
        List<String> strs = capitalFlowDao.findByCtime();

        List<CapitalFlowDto> capitalFlowDtos = new ArrayList<>();
        //的到所有月份 计算对应月份的总人数 与 支出 与 收入
        for(String s : strs){
            CapitalFlowDto capitalFlowDto = new CapitalFlowDto();
            capitalFlowDto.setStr(s);
            List<CapitalFlow> list = capitalFlowDao.selectList(new EntityWrapper<CapitalFlow>().like("ctime",s)
                     .groupBy("user_id,enterprise_id ,station_user_id"));
            Integer num = list.size(); //人数
            capitalFlowDto.setNum(num);
             List<CapitalFlow> capitalFlows = capitalFlowDao.selectList(new EntityWrapper<CapitalFlow>().like("ctime",s));

            Double expenditure = 0.0;
            Double profit = 0.0;
            Double discount = 0.0;
            for(CapitalFlow capitalFlow : capitalFlows){
                if(Objects.nonNull(capitalFlow.getCurrentAmount())){
                    // 计算支出 与收入
                    if(capitalFlow.getCurrentAmount().doubleValue() > 0){
                        expenditure += capitalFlow.getCurrentAmount().doubleValue();
                    }else if(capitalFlow.getCurrentAmount().doubleValue() < 0){
                        profit += capitalFlow.getCurrentAmount().doubleValue();
                    }
                    //的到 优惠金额
                    if(capitalFlow.getMobilePeferences().doubleValue() > 0){
                        discount += capitalFlow.getMobilePeferences().doubleValue();
                    }
                }
            }
            capitalFlowDto.setExpenditure(expenditure);
            capitalFlowDto.setProfit(new BigDecimal(profit).negate().doubleValue());
            capitalFlowDto.setDiscount(discount);
            capitalFlowDtos.add(capitalFlowDto);
        }
        return  PageUtil.buildPageData(pageable,capitalFlowDtos,capitalFlowDtos.size());
    }


}
