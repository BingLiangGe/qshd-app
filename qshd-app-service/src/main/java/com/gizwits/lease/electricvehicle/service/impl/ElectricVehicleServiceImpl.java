package com.gizwits.lease.electricvehicle.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUploadDto;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.impl.DeviceImportServiceImpl;
import com.gizwits.lease.electricvehicle.dao.ElectricVehicleDao;
import com.gizwits.lease.electricvehicle.dao.ElectricVehicleUserDao;
import com.gizwits.lease.electricvehicle.dao.EnterpriseDao;
import com.gizwits.lease.electricvehicle.dao.RegressionStatisticsDao;
import com.gizwits.lease.electricvehicle.entity.ElectricVehicle;
import com.gizwits.lease.electricvehicle.entity.Enterprise;
import com.gizwits.lease.electricvehicle.entity.RegressionStatistics;
import com.gizwits.lease.electricvehicle.entity.dto.ElectricVehicleUserDto;
import com.gizwits.lease.electricvehicle.service.ElectricVehicleService;
import com.gizwits.lease.enums.DeviceOriginType;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.enums.PointEnum;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

@Service
public class ElectricVehicleServiceImpl extends ServiceImpl<ElectricVehicleDao, ElectricVehicle>  implements ElectricVehicleService {

    @Autowired
    private ElectricVehicleDao electricVehicleDao;

    @Autowired
    private  EnterpriseDao enterpriseDao;

    @Autowired
    private ElectricVehicleUserDao electricVehicleUserDao;

    @Autowired
    private TimePackageOrderService timePackageOrderService;

    @Autowired
    private RegressionStatisticsDao regressionStatisticsDao;

    @Override
    public DataImportResult importVehicle(InputStream is) throws IOException, InvalidFormatException {
        ElectricVehicleServiceImpl.ElectricVehicleDataImport electricVehicleDataImport = new ElectricVehicleServiceImpl.ElectricVehicleDataImport(is);
        electricVehicleDataImport.read();
        return electricVehicleDataImport.getResults();
    }

    @Override
    public Boolean doesItExist(ElectricVehicle electricVehicle) {
        EntityWrapper entityWrapper = new EntityWrapper();
        entityWrapper.eq("license_plate_number",electricVehicle.getLicensePlateNumber());
        entityWrapper.eq("frame_number",electricVehicle.getFrameNumber());
        List<ElectricVehicle> list = electricVehicleDao.selectList(entityWrapper);
        if(list.size() > 0){
            return true;
        }else{
            return false;
        }
    }

    private class ElectricVehicleDataImport extends SimpleDataImport {

        public ElectricVehicleDataImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("electric_vehicle", xlsFile, ElectricVehicle.class);
        }

        public ElectricVehicleDataImport(File xlsFile) throws IOException, InvalidFormatException {
            super("electric_vehicle", xlsFile, ElectricVehicle.class);
        }

        public ElectricVehicleDataImport(String xlsFile) throws IOException, InvalidFormatException {
            super("electric_vehicle", xlsFile, ElectricVehicle.class);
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
            ElectricVehicle electricVehicle = (ElectricVehicle) bean;
            Enterprise enterprise = enterpriseDao.selectByName(electricVehicle.getAffiliatedEnterprises());
            if(enterprise == null){
                String message = electricVehicle.getAffiliatedEnterprises();
                LeaseException.throwSystemException(LeaseExceEnums.BUSINESSDOESNOTEXIST,message);
            }
            Boolean isTrue =doesItExist(electricVehicle);
            if(isTrue){
                String messqge = "第"+rowIdx+"行:车架号:"+electricVehicle.getFrameNumber() +" 车牌号:"+ electricVehicle.getLicensePlateNumber();
                LeaseException.throwSystemException(LeaseExceEnums.VEHICLESALREADYEXIST,messqge);
            }
            electricVehicle.setEnterpriseId(enterprise.getId());
            electricVehicle.setUtime(new Date());
            electricVehicle.setCtime(new Date());
            electricVehicle.setDeleted(false);
            electricVehicleDao.insert(electricVehicle);
        }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }

    @Override
    public Page<ElectricVehicle> list(Pageable<ElectricVehicle> queryPageable) {
        List<ElectricVehicle> list = electricVehicleDao.list(queryPageable.getQuery());
        return PageUtil.buildPageData(queryPageable,list,queryPageable.getTotal());
    }

    @Override
    public Integer useElectricVehicle(Integer enterpriseId) {
        return electricVehicleDao.useElectricVehicle(enterpriseId);
    }

    @Override
    public Integer lastUseElectricVehicle(Integer enterpriseId) {
        return electricVehicleDao.lastUseElectricVehicle(enterpriseId);
    }

    @Override
    public Integer countVehicle() {
        return electricVehicleDao.countVehicle();
    }

    @Override
    public Integer nowReturnPoint() {
//        //先取出所以返点车辆
//        List<ElectricVehicleUserDto> list = electricVehicleUserDao.list(new ElectricVehicleUserDto());
//        Integer i = 0;
//        for (ElectricVehicleUserDto electricVehicleUser : list) {
//            Date ctime = electricVehicleUser.getCtime();
//            Date now = new Date();
//                //TODO 查询当前用户有没有在绑定时间内购买过月卡
//                TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>()
//                        .eq("user_id", electricVehicleUser.getUserId())
//                        .ge("pay_time", ctime)
//                        .le("pay_time", now)
//                        .groupBy("user_id")
//                        .orderBy("pay_time", false));
//                //TODO 如果有缴费过
//                if (timePackageOrder != null) {
//                    int sum = DateUtil.dayDiff(ctime, now);
//                    //TODO 超过了退款时间 给当前用户添加一条优惠券的key
//                    if (sum >= 10) {
//                        i++;
//                    }
//                }
//        }
        List<RegressionStatistics> regressionStatisticsList = regressionStatisticsDao.selectList(new EntityWrapper<RegressionStatistics>()
                .like("point_time", DateUtil.date2HumanText(new Date(), "yyyy-MM"))
                .eq("point_status", PointEnum.REBATE.getCode()));


        return regressionStatisticsList.size();
    }
}
