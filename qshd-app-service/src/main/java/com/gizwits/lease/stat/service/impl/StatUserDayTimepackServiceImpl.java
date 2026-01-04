package com.gizwits.lease.stat.service.impl;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.stat.dao.StatUserDayDepositDao;
import com.gizwits.lease.stat.dto.*;
import com.gizwits.lease.stat.entity.StatUserDayDeposit;
import com.gizwits.lease.stat.entity.StatUserDayTimepack;
import com.gizwits.lease.stat.dao.StatUserDayTimepackDao;
import com.gizwits.lease.stat.service.StatUserDayTimepackService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.CalendarUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 每日用户租金收入统计 城市分账 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-01-29
 */
@Service
public class StatUserDayTimepackServiceImpl extends ServiceImpl<StatUserDayTimepackDao, StatUserDayTimepack> implements StatUserDayTimepackService {

    @Autowired
    private StatUserDayTimepackDao timepackDao;

    @Autowired
    private StatUserDayDepositDao depositDao;

    /**
     * 每日用户租金收入统计分页 城市分账
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<StatUserDayTimepackDto> getStatUserDayTimepackList(Pageable<StatUserDayTimepackQueryDto> pageable) {
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }
        StatUserDayTimepackQueryDto statUserDayTimepackQueryDto = pageable.getQuery();
        List<StatUserDayTimepackDto> list = timepackDao.getStatUserDayTimepackList(pageable, statUserDayTimepackQueryDto);

        Page<StatUserDayTimepackDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        return page;
    }

    @Override
    public List<RentUserDto> getRentUserDate(StatRentUserDto dto) {
        //返回数据
        List<RentUserDto> list = new ArrayList<>();
        //取两个日期中间的日期
        List<String> perDay = CalendarUtils.getPerDay(dto.getFromDate(), dto.getToDate());
        if(ParamUtil.isNullOrEmptyOrZero(perDay)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR.getCode(),"请输入正确的时间！");
        }
        for(String strDate : perDay){
            RentUserDto rentDto = new RentUserDto();
            Map<String,Integer> map = new HashMap<>();
            //一天新增在租用户数
            int newRentUser = 0;
            //一天在租用户总数
            int rentUserotal = 0;
            //查询一天各地区的月租信息（在租人数、月租新增）
            List<RentUserCountDto> rentUsers = depositDao.getRentUser(strDate);
            if(!ParamUtil.isNullOrEmptyOrZero(rentUsers)){
                for (RentUserCountDto rentUserDto : rentUsers){
                    map.put(rentUserDto.getCity(),rentUserDto.getUserCount());
                    rentUserDto.getNewUserCount();
                    //一天新增租户
                    newRentUser += rentUserDto.getNewUserCount();
                    //一天在租用户总数
                    rentUserotal += rentUserDto.getUserCount();
                }
            }
            rentDto.setRentUserTotal(rentUserotal);
            rentDto.setMap(map);
            rentDto.setNewRentUser(newRentUser);
            rentDto.setTimeStr(strDate);
            list.add(rentDto);
        }

        return list;
    }

}
