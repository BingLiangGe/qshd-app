package com.gizwits.lease.station.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.coupon.dto.InviterDetail;
import com.gizwits.lease.enums.ReturnCouponType;
import com.gizwits.lease.enums.StationActivateStatus;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.notice.dto.NoticePageDto;
import com.gizwits.lease.station.dto.*;
import com.gizwits.lease.station.entity.StationExtract;
import com.gizwits.lease.station.entity.StationUser;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.dao.StationmasterActivityDao;
import com.gizwits.lease.station.service.StationExtractService;
import com.gizwits.lease.station.service.StationUserService;
import com.gizwits.lease.station.service.StationmasterActivityService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.TimeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-05-27
 */
@Service
public class StationmasterActivityServiceImpl extends ServiceImpl<StationmasterActivityDao, StationmasterActivity> implements StationmasterActivityService {

    private static final Integer REBATE_CONDITIONS = 10; //活动结束后10天可提现

    @Autowired
    private StationmasterActivityDao dao;

    @Autowired
    private StationUserService stationUserService;

    @Autowired
    private StationExtractService stationExtractService;

    @Override
    public Page<StationmasterActivity> list(Pageable<StationUserQueryDto> pageable) {
        //更新活动状态
        updatStatus();
        StationUserQueryDto dto = pageable.getQuery();
        String name = dto.getName();
        Integer status = dto.getStatus();
        Date endTime = dto.getEndTime();
        Date beginTime = dto.getBeginTime();
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.orderBy("ctime",false);
        if(Objects.nonNull(name)){
            wrapper.like("name",name);
        }
        if(Objects.nonNull(status)){
            wrapper.eq("status",status);
        }
        if(Objects.nonNull(beginTime)){
            wrapper.ge("ctime",beginTime);
        }
        if(Objects.nonNull(endTime)){
            wrapper.le("ctime",endTime);
        }
        Page<StationmasterActivity> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        List<StationmasterActivity> records = page.getRecords();
        return page;
    }

    /**
     * 状态变更（活动状态）
     */
    public void updatStatus(){
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        wrapper.in("status",list);
        List<StationmasterActivity> stationmasterActivities = selectList(wrapper);

        for (StationmasterActivity sa : stationmasterActivities){
            updatActivtyStatus(sa);
        }
    }

    @Override
    public void updatActivtyStatus(StationmasterActivity activity){
        Date nowDate = new Date();
        Integer status = activity.getStatus();
        Date startTime = activity.getStartTime();
        Date endTime = activity.getEndTime();
        //更新活动状态
//          2 待上线  ---> 3 已上线 / 4 已结束
        if(StationActivateStatus.WAIT_ONLINE.getCode().equals(status)){
            if (startTime.before(nowDate) && endTime.after(nowDate)){ //2 待上线  ---> 3 已上线
                activity.setStatus(StationActivateStatus.ONLINEiNG.getCode());
                activity.setUtime(nowDate);
                activity.updateById();
            }
            if(endTime.before(nowDate)){ // 2 待上线  --->  4 已结束
                updateStatusEnd(activity);
            }
        }
//          3 已上线 --> 4 已结束
        if(StationActivateStatus.ONLINEiNG.getCode().equals(activity.getStatus())){
            if(endTime.before(nowDate)){
                updateStatusEnd(activity);
            }
        }

    }


    private void updateStatusEnd(StationmasterActivity sa){
        sa.setStatus(StationActivateStatus.END.getCode());
        sa.setUtime(new Date());
        sa.updateById();
    }

    @Override
    public Boolean add(ActivityDto dto) {
        Date startTime = dto.getStartTime();
        String city = dto.getCity();
        Integer rebateType = dto.getRebateType();
        //校验活动是否重复
        check(startTime,city);
        StationmasterActivity activity = new StationmasterActivity();
        activity.setName(dto.getName());
        activity.setCity(city);
        activity.setSinglePersonRebate(dto.getSinglePersonRebate());
        activity.setStartTime(startTime);
        activity.setEndTime(dto.getEndTime());
        Date date = new Date();
        activity.setCtime(date);
        activity.setUtime(date);
        activity.setStatus(StationActivateStatus.UNAUDITED.getCode());
        activity.setFullPersonRebate(dto.getFullPersonRebate());
        activity.setFullNumber(dto.getFullNumber());
        activity.setRebateType(rebateType);
        activity.setRebateMoney(dto.getRebateMoney());
        activity.setCustomized(dto.getCustomized());
        if(Objects.isNull(activity.getCustomized())){
            activity.setCustomized(0);
        }
        if(rebateType == 1){
            dto.setRebateNumber(1);
        }
        activity.setRebateNumber(dto.getRebateNumber());
        activity.setRebateStatus(StationActivateStatus.WAIT_ONLINE.getCode());
        return insert(activity);
    }

    /**
     *  检查活动是否重复，判断一个地区，同一时间段只能有一个活动
     * @param startTime
     * @return
     */
    private void check(Date startTime,String city){
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.eq("city",city);
        //如果开始时间在活动时间内，则证明有活动存在
        wrapper.gt("end_time",startTime);
        wrapper.lt("start_time",startTime);
        wrapper.ne("status",StationActivateStatus.REFUSE.getCode());
        StationmasterActivity stationmasterActivity = selectOne(wrapper);
        if(Objects.nonNull(stationmasterActivity)){
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVITY_CONFLICT);
        }
    }

    @Override
    public Boolean approval(ActivityDto dto) {
        Integer id = dto.getId();
        Integer type = dto.getType();
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.eq("id",id);
        StationmasterActivity sa = selectOne(wrapper);
        Integer status = sa.getStatus();
        Date startTime = sa.getStartTime();
        Date endTime = sa.getEndTime();
        Date nowDate = new Date();
        if( !StationActivateStatus.UNAUDITED.getCode().equals(status)){
            LeaseException.throwSystemException(LeaseExceEnums.ACTIVITY_CONFLICT);
        }
        //同意，可能有 待上线、已上线、已结束
        if(ActivityDto.AGREE.equals(type)){
            if(nowDate.before(startTime) && endTime.after(nowDate)){ //待上线
                sa.setStatus(StationActivateStatus.WAIT_ONLINE.getCode());
                sa.setUtime(nowDate);
                sa.setAuditTime(nowDate);
                return sa.updateById();
            } else if (startTime.before(nowDate) && endTime.after(nowDate)){ //已上线
                sa.setStatus(StationActivateStatus.ONLINEiNG.getCode());
                sa.setRebateStatus(StationActivateStatus.ONLINEiNG.getCode());
                sa.setUtime(nowDate);
                sa.setAuditTime(nowDate);
                return sa.updateById();
            }else if (endTime.before(nowDate)){ //已结束
                sa.setStatus(StationActivateStatus.END.getCode());
                sa.setUtime(nowDate);
                sa.setAuditTime(nowDate);
                return sa.updateById();
            }
        } else if (ActivityDto.REFUSE.equals(type)){ //拒绝   已拒绝
            sa.setStatus(StationActivateStatus.REFUSE.getCode());
            sa.setUtime(nowDate);
            sa.setAuditTime(nowDate);
            return sa.updateById();
        }
        return false;
    }

    @Override
    public StationmasterActivity getActivityByCityAndTime(String ciyt, Date time) {
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.eq("city",ciyt);
        wrapper.le("start_time",time);
        wrapper.ge("end_time",time);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        list.add(StationActivateStatus.END.getCode());
        wrapper.in("status",list);
        return selectOne(wrapper);
    }

    @Override
    public StationmasterActivity getActivityBy(String ciyt, Date time) {
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.eq("city",ciyt);
        wrapper.le("start_time",time);
        wrapper.ge("end_time",time);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        wrapper.in("status",list);
        return selectOne(wrapper);
    }

    @Override
    public Page<ActivityDetailDto> detailList(Pageable<StationUserQueryDto> pageable) {
        int size = pageable.getSize();
        int current = pageable.getCurrent();
        StationUserQueryDto dto = pageable.getQuery();
        Integer activityId = dto.getActivityId();
        if(Objects.isNull(activityId)){
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        List<ActivityDetailDto> stationUserDtos = dao.detailList(pageable, dto);
        Page<ActivityDetailDto> page = PageUtil.buildPageData(pageable, stationUserDtos, pageable.getTotal());
        if(size != 10){
            page.setSize(size);
            page.setCurrent(current);
        }
        return page;
    }

    @Override
    public List<ActivityTimeAndCityDto> getActivitys() {
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        Date nowDate = new Date();
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        wrapper.in("status",list);
        wrapper.le("start_time",nowDate);
        wrapper.gt("end_time",nowDate);
        List<StationmasterActivity> s = selectList(wrapper);
        ArrayList<ActivityTimeAndCityDto> objects = new ArrayList<>();
        if( !ParamUtil.isNullOrEmptyOrZero(s)){
            SimpleDateFormat format = new SimpleDateFormat("yyyy.MM.dd");
            for(StationmasterActivity sta : s){
                ActivityTimeAndCityDto dto = new ActivityTimeAndCityDto();
                dto.setCity(sta.getCity());
                Date startTime = sta.getStartTime();
                Date endTime = sta.getEndTime();
                String activityTime = format.format(startTime) + "-" + format.format(endTime);
//                dto.setActivityTime(activityTime);
                objects.add(dto);
            }
        }
        return objects;
    }

    @Override
    public Page<ActivityTimeAndCityDto> getActivityList(Pageable<ActivityDetailsQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        StationUser stationUser = stationUserService.getCurrentUser();
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.orderBy("start_time",false);
        String city = stationUser.getCity();
        if(Objects.nonNull(city)){
            wrapper.eq("city",city);
        }
        Date nowate = new Date();
        wrapper.le("start_time",nowate);
//        wrapper.ge("end_time",nowate);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        list.add(StationActivateStatus.END.getCode());
        wrapper.in("status",list);
        Page<StationmasterActivity> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        page = selectPage(page, wrapper);
        List<StationmasterActivity> records = page.getRecords();
        ArrayList<ActivityTimeAndCityDto> arrayList = new ArrayList<>();
        if( !ParamUtil.isNullOrEmptyOrZero(records)){
            for(StationmasterActivity sa : records){
                ActivityTimeAndCityDto activityTimeAndCityDto = new ActivityTimeAndCityDto();
                Integer status = sa.getStatus();
                Date endTime = sa.getEndTime();
                Date startTime = sa.getStartTime();
                int day = 0;
                Date nowDate = new Date();
                boolean end = endTime.before(nowDate);
               boolean online =  startTime.before(nowDate) && endTime.after(nowDate);
                //活动状态不准确，取活动时间判断活动状态
                if(end){
                    //计算活动结束是否大于10天
                    day = TimeUtils.dayDiff2(sa.getEndTime(),nowDate);
                }
                //查询是否已提现
                StationExtract stationExtract = stationExtractService.getStationExtracts(stationUser.getId(), sa.getId());
                //活动上线 0  活动结束，但不可提现 1  可提现 2  已提现 3
                if(online){
                    activityTimeAndCityDto.setType(0);
                } else if (end && day <= REBATE_CONDITIONS ) {
                    activityTimeAndCityDto.setType(1);
                } else if (end && day > REBATE_CONDITIONS && Objects.isNull(stationExtract)){
                    activityTimeAndCityDto.setType(2);
                } else if(Objects.nonNull(stationExtract)){
                    activityTimeAndCityDto.setType(3);
                }
                BeanUtils.copyProperties(sa, activityTimeAndCityDto);
                arrayList.add(activityTimeAndCityDto);
            }
        }
        Page<ActivityTimeAndCityDto> inviterDetailPage = PageUtil.buildPageData(pageable, arrayList, page.getTotal());
        if(size != 10){
            inviterDetailPage.setCurrent(current);
            inviterDetailPage.setSize(size);
        }

        return inviterDetailPage;
    }

    @Override
    public StationmasterActivity getActivityById(Integer id) {
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.eq("id",id);
        return selectOne(wrapper);
    }

    @Override
    public List<StationmasterActivity> getCanRebateActivity(String city) {
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.eq("city", city);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        wrapper.in("rebate_status",list);
        return selectList(wrapper);
    }

    @Override
    public StationmasterActivity getActivityByCityAndTimeAndRebateStatus(String ciyt, Date invitationTime) {
        EntityWrapper<StationmasterActivity> wrapper = new EntityWrapper<>();
        wrapper.eq("city",ciyt);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        wrapper.in("rebate_status",list);
        wrapper.gt("start_time", invitationTime);
        wrapper.lt("end_time", invitationTime);
        return selectOne(wrapper);
    }

}
