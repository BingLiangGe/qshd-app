package com.gizwits.lease.electricvehicle.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUploadDto;
import com.gizwits.lease.electricvehicle.dao.ElectricVehicleDao;
import com.gizwits.lease.electricvehicle.dao.ElectricVehicleUserDao;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicleUser;
import com.gizwits.lease.electricvehicle.entity.dto.ElectricVehicleUserDto;
import com.gizwits.lease.electricvehicle.entity.vo.ElectricVehicleUserListVo;
import com.gizwits.lease.electricvehicle.entity.vo.ElectricVehicleUserVo;
import com.gizwits.lease.electricvehicle.service.ElectricVehicleService;
import com.gizwits.lease.electricvehicle.service.ElectricVehicleUserService;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.enums.PointEnum;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class ElectricVehicleUserServiceImpl extends ServiceImpl<ElectricVehicleUserDao,ElectricVehicleUser> implements ElectricVehicleUserService {
    @Autowired
    private ElectricVehicleUserDao electricVehicleUserDao;


    @Autowired
    private ElectricVehicleService electricVehicleService;

    @Autowired
    private UserService userService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private ElectricVehicleUserService electricVehicleUserService;

    @Override
    public Page<ElectricVehicleUserListVo> list(Pageable<ElectricVehicleUserDto> queryPageable) {
        List<ElectricVehicleUserDto> list = electricVehicleUserDao.list(queryPageable,queryPageable.getQuery());
        List<ElectricVehicleUserListVo> electricVehicleUserVos = new ArrayList<>();
        for(ElectricVehicleUserDto electricVehicleUser:list){
            ElectricVehicleUserListVo electricVehicleUserVo = new ElectricVehicleUserListVo();
            electricVehicleUserVo.setCtime(electricVehicleUser.getUtime());
            electricVehicleUserVo.setUserId(electricVehicleUser.getUserId());
            if(electricVehicleUser.getElectricVehicleId() != null){
                ElectricVehicle electricVehicle = electricVehicleService.selectById(electricVehicleUser.getElectricVehicleId());
                electricVehicleUserVo.setLicensePlateNumber(electricVehicle.getLicensePlateNumber());
                electricVehicleUserVo.setFrameNumber(electricVehicle.getFrameNumber());
                electricVehicleUserVo.setAffiliatedEnterprises(electricVehicle.getAffiliatedEnterprises());
            }else {
                electricVehicleUserVo.setLicensePlateNumber(electricVehicleUser.getLicensePlateNumber());
                electricVehicleUserVo.setFrameNumber(electricVehicleUser.getFrameNumber());
                electricVehicleUserVo.setAffiliatedEnterprises(electricVehicleUser.getAffiliatedEnterprises());
            }
            User user = userService.selectById(electricVehicleUser.getUserId());
            if(Objects.nonNull(user)){
                electricVehicleUserVo.setMobile(user.getMobile());
            }
            electricVehicleUserVos.add(electricVehicleUserVo);
        }
        return PageUtil.buildPageData(queryPageable,electricVehicleUserVos,queryPageable.getTotal());
    }

    @Override
    public DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException {
        ElectricVehicleUserServiceImpl.ElectricVehicleUserDataImport electricVehicleDataImport = new ElectricVehicleUserServiceImpl.ElectricVehicleUserDataImport(is);
        electricVehicleDataImport.read();
        return electricVehicleDataImport.getResults();
    }

    @Override
    public Page<ElectricVehicleUserDto> listByFrameNumber(Pageable<ElectricVehicleUserDto> queryPageable) {
        List<ElectricVehicleUserDto> list = electricVehicleUserDao.listByFrameNumber(queryPageable.getQuery());
        return PageUtil.buildPageData(queryPageable,list,queryPageable.getTotal());
    }

    @Override
    public List<ElectricVehicleUser> fandElectricVehicleUser() {
        return electricVehicleUserDao.fandElectricVehicleUser();
    }

    private class ElectricVehicleUserDataImport extends SimpleDataImport {

        public ElectricVehicleUserDataImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("electric_vehicle_user", xlsFile, ElectricVehicleUserDto.class);
        }

        public ElectricVehicleUserDataImport(File xlsFile) throws IOException, InvalidFormatException {
            super("electric_vehicle_user", xlsFile, ElectricVehicleUserDto.class);
        }

        public ElectricVehicleUserDataImport(String xlsFile) throws IOException, InvalidFormatException {
            super("electric_vehicle_user", xlsFile, ElectricVehicleUserDto.class);
        }

        @Override
        protected Object getValue(DataImportTemplateItem item, Class type, Object content, MutableObject secValue) {
            if (item == null || type == null) return null;
            Object val = super.getValue(item, type, content, secValue);
            if (val != null) return val;
            return content;
        }

        @Override
        protected void doImport(Object bean, int rowIdx) {
            ElectricVehicleUserDto electricVehicleUserDto = (ElectricVehicleUserDto) bean;

            ElectricVehicle electricVehicle = electricVehicleService.selectOne(new EntityWrapper<ElectricVehicle>()
                    .eq("frame_number",electricVehicleUserDto.getFrameNumber())
                    .eq("is_deleted",false));
            if(electricVehicle == null){
                LeaseException.throwSystemException(LeaseExceEnums.INVALID_VEHICLE,":第"+rowIdx+"行");
                return;
            }
            //根据手机号码获取用户
            User user = userService.selectOne(new EntityWrapper<User>()
                    .eq("mobile",electricVehicleUserDto.getMobile())
                    .eq("is_deleted",IsTrueEnum.FALSE.getCode()));
            if(user == null){
                LeaseException.throwSystemException(LeaseExceEnums.INVALID_PERSON,":第"+rowIdx+"行");
                return;
            }
            Integer count = electricVehicleUserService.selectCount(new EntityWrapper<ElectricVehicleUser>()
                    .eq("electric_vehicle_id",electricVehicle.getId())
                    .eq("user_id",user.getId())
                    .eq("status",IsTrueEnum.FALSE.getCode()));
            if(count > 0){
                LeaseException.throwSystemException(LeaseExceEnums.USER_BOUND,":第"+rowIdx+"行");
                return;
            }
            Date newDate = new Date();
            //如果该车辆绑定过用户 设置绑定状态为已删除
            ElectricVehicleUser oldElectricVehicleUser = null;
            if(electricVehicle != null){
                oldElectricVehicleUser = selectOne(new EntityWrapper<ElectricVehicleUser>()
                        .eq("status",IsTrueEnum.FALSE)
                        .eq("electric_vehicle_id",electricVehicle.getId()));
                if(oldElectricVehicleUser != null){
                    oldElectricVehicleUser.setStatus(IsTrueEnum.TRUE.getCode());
                    oldElectricVehicleUser.setUtime(newDate);
                    updateById(oldElectricVehicleUser);

                }
            }
            if(user != null){
                ElectricVehicleUser electricVehicleUser = selectOne(new EntityWrapper<ElectricVehicleUser>()
                        .eq("user_id",user.getId())
                        .eq("status", IsTrueEnum.FALSE.getCode()));
                //如果该用户绑定过车辆 设置绑定过车辆的状态为删除
                if(electricVehicleUser != null){
                    electricVehicleUser.setStatus(IsTrueEnum.TRUE.getCode());
                    electricVehicleUser.setUtime(newDate);
                    updateById(electricVehicleUser);
                }
                ElectricVehicleUser vehicleUser = new ElectricVehicleUser();
                vehicleUser.setCtime(newDate);
                vehicleUser.setElectricVehicleId(electricVehicle.getId());
                vehicleUser.setStatus(IsTrueEnum.FALSE.getCode());
                vehicleUser.setUserId(user.getId());
                vehicleUser.setPointStatus(PointEnum.UNPAID.getCode());
                vehicleUser.setPointTime(null);
                vehicleUser.setUtime(newDate);

                //如果上一个上一个绑定人当前返点状态为 1,2，记录
                if(Objects.nonNull(oldElectricVehicleUser)){
                    Integer oldStatus = oldElectricVehicleUser.getPointStatus();
                    if(PointEnum.PAYMENTUNDETERMINED.getCode().equals(oldStatus) || PointEnum.PAYMENTSHAVEBEENDETERMINED.getCode().equals(oldStatus)){
                        vehicleUser.setOldUserId(oldElectricVehicleUser.getUserId());
                    }
                }

                insert(vehicleUser);

                electricVehicle.setUtime(newDate);
                electricVehicleService.selectById(electricVehicle);
            }
        }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }

}
