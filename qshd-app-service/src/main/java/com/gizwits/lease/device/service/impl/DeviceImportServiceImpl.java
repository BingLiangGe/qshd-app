package com.gizwits.lease.device.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.model.HttpRespObject;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.HttpUtil;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.china.dao.ChinaAreaDao;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.constant.DeviceStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.DeviceExtBatteryUploadDto;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetUploadDto;
import com.gizwits.lease.device.entity.dto.DeviceResultDto;
import com.gizwits.lease.device.event.EventDeviceStatusTypeEnum;
import com.gizwits.lease.device.service.DeviceExtBatteryService;
import com.gizwits.lease.device.service.DeviceImportService;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.DeviceOriginType;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.EventUtil;
import com.gizwits.lease.util.MeituanPushLogUtil;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.utils.ObjectUtils;
import com.gizwits.lease.xls.SimpleDataImport;
import com.gizwits.lease.xls.bean.DataImportErrorWithTemplateItem;
import com.gizwits.lease.xls.bean.DataImportResult;
import com.gizwits.lease.xls.bean.DataImportTemplateItem;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.mutable.MutableObject;
import org.apache.ibatis.session.RowBounds;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author yuqing
 * @date 2018-04-17
 */
@Service
public class DeviceImportServiceImpl implements DeviceImportService {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ChinaAreaDao chinaAreaDao;

    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    private DeviceExtBatteryService deviceExtBatteryService;

    @Autowired
    private ProductService productService;
	
	@Autowired
	private EventUtil event;

	@Autowired
    private AgentService agentService;

    @Autowired
    private ChinaAreaService chinaAreaService;
    @Autowired
    private MeituanPushLogUtil meituanPushLogUtil;

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public DataImportResult importCabinet(File file) throws IOException, InvalidFormatException {
        DeviceExtCabinetDataImport deviceCabinetDataImport = new DeviceExtCabinetDataImport(file);
        deviceCabinetDataImport.imports();
        return deviceCabinetDataImport.getResults();
    }

    @Override
    public DataImportResult importCabinet(InputStream is) throws IOException, InvalidFormatException {
        DeviceExtCabinetDataImport deviceCabinetDataImport = new DeviceExtCabinetDataImport(is);
        deviceCabinetDataImport.imports();
        return deviceCabinetDataImport.getResults();
    }

    @Override
    public DataImportResult importBattery(File file) throws IOException, InvalidFormatException {
        DeviceExtBatteryDataImport deviceExtBatteryDataImport = new DeviceExtBatteryDataImport(file);
        deviceExtBatteryDataImport.read();
        return deviceExtBatteryDataImport.getResults();
    }

    @Override
    public DataImportResult importBattery(InputStream is) throws IOException, InvalidFormatException {
        DeviceExtBatteryDataImport deviceExtBatteryDataImport = new DeviceExtBatteryDataImport(is);
        deviceExtBatteryDataImport.read();
        return deviceExtBatteryDataImport.getResults();
    }

    private class DeviceExtBatteryDataImport extends SimpleDataImport {

        public DeviceExtBatteryDataImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("device_battery", xlsFile, DeviceExtBatteryUploadDto.class);
        }

        public DeviceExtBatteryDataImport(File xlsFile) throws IOException, InvalidFormatException {
            super("device_battery", xlsFile, DeviceExtBatteryUploadDto.class);
        }

        public DeviceExtBatteryDataImport(String xlsFile) throws IOException, InvalidFormatException {
            super("device_battery", xlsFile, DeviceExtBatteryUploadDto.class);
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
            DeviceExtBatteryUploadDto batteryUploadDto = (DeviceExtBatteryUploadDto) bean;
            if (deviceService.judgeMacIsExsit(batteryUploadDto.getMac())) {
                addError(batteryUploadDto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("mac"), DataImportErrorWithTemplateItem.DUPLICATE_ERROR), rowIdx);
                return;
            }
            SysUser sysUser = DeviceImportServiceImpl.this.sysUserService.getCurrentUserOwner();

            Device device = new Device();
            device.setSno(DeviceImportServiceImpl.this.deviceService.getSno());
            device.setMac(batteryUploadDto.getMac());
            device.setName(batteryUploadDto.getBarCode());
            device.setUtime(new Date());
            device.setCtime(device.getUtime());
            device.setStatus(0);
            device.setWorkStatus(DeviceStatus.OFFLINE.getCode());
            device.setOnlineStatus(2);
            device.setOwnerId(sysUser.getId());
            device.setSysUserId(sysUser.getId());
            device.setOrigin(DeviceOriginType.INPUT.getCode());
            //获取productKey
            String productKey = SpecialProduct.BOLIWEI_BATTERY_PK;
            Product product = productService.selectOne(new EntityWrapper<Product>().eq("gizwits_product_key",productKey).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if (!ParamUtil.isNullOrEmptyOrZero(product)){
                device.setProductId(product.getId());
                device.setProductName(product.getName());
            }
            device.setType(DeviceType.BATTERY.getType());

            DeviceImportServiceImpl.this.deviceService.insert(device);

            DeviceExtBattery deviceExtBattery = new DeviceExtBattery();
            deviceExtBattery.setSno(device.getSno());
            deviceExtBattery.setBarCode(batteryUploadDto.getBarCode());
            deviceExtBattery.setUtime(device.getUtime());

            deviceExtBatteryService.insert(deviceExtBattery);
            event.publish(device, EventDeviceStatusTypeEnum.USER_OPERATION, "导入订单");

            batteryUploadDto.setSno(device.getSno());
        }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }
    }

    private class DeviceExtCabinetDataImport extends SimpleDataImport {

        public DeviceExtCabinetDataImport(InputStream xlsFile) throws IOException, InvalidFormatException {
            super("device_cabinet", xlsFile, DeviceExtCabinetUploadDto.class);
        }

        public DeviceExtCabinetDataImport(File xlsFile) throws IOException, InvalidFormatException {
            super("device_cabinet", xlsFile, DeviceExtCabinetUploadDto.class);
        }

        public DeviceExtCabinetDataImport(String xlsFile) throws IOException, InvalidFormatException {
            super("device_cabinet", xlsFile, DeviceExtCabinetUploadDto.class);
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
            DeviceExtCabinetUploadDto cabinetDto = (DeviceExtCabinetUploadDto) bean;
            if (deviceService.judgeMacIsExsit(cabinetDto.getMac())) {
                addError(cabinetDto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("mac"), DataImportErrorWithTemplateItem.DUPLICATE_ERROR), rowIdx);
                return;
            }
            SysUser sysUser = DeviceImportServiceImpl.this.sysUserService.getCurrentUserOwner();
            Agent agent = agentService.getAgentBySysAccountId(sysUser.getId());

            DeviceLaunchArea deviceLaunchArea = parseDeviceLaunchArea(cabinetDto.getName(), cabinetDto.getGovernmentArea(), cabinetDto.getAddress(), cabinetDto, rowIdx, sysUser);

            if (deviceLaunchArea == null) {
                return;
            }

            DeviceImportServiceImpl.this.deviceLaunchAreaService.insert(deviceLaunchArea);

            Device device = new Device();
            BeanUtils.copyProperties(cabinetDto, device);
            device.setSno(DeviceImportServiceImpl.this.deviceService.getSno());
            device.setMac(StringUtils.lowerCase(device.getMac()));
            device.setUtime(new Date());
            device.setCtime(device.getUtime());
            device.setLaunchAreaId(deviceLaunchArea.getId());
            device.setLaunchAreaName(deviceLaunchArea.getAddress());
            device.setProvince(deviceLaunchArea.getProvince());
            device.setCity(deviceLaunchArea.getCity());
            if(Objects.nonNull(agent)){
                device.setAgentId(agent.getId());
            }
            if (device.getLatitude() == null && StringUtils.isNotBlank(deviceLaunchArea.getLatitude())) {
                device.setLatitude(new BigDecimal(deviceLaunchArea.getLatitude()));
            }
            if (device.getLongitude() == null && StringUtils.isNotBlank(deviceLaunchArea.getLongitude())) {
                device.setLongitude(new BigDecimal(deviceLaunchArea.getLongitude()));
            }

            device.setWorkStatus(DeviceStatus.OFFLINE.getCode());
            device.setOnlineStatus(2);
            device.setOwnerId(sysUser.getId());
            device.setSysUserId(sysUser.getId());
            device.setOrigin(DeviceOriginType.INPUT.getCode());
            //获取productKey
            String productKey = SpecialProduct.BOLIWEI_CABINET_PK;
            Product product = productService.selectOne(new EntityWrapper<Product>().eq("gizwits_product_key",productKey).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
            if (!ParamUtil.isNullOrEmptyOrZero(product)){
                device.setProductId(product.getId());
                device.setProductName(product.getName());
                //创建二维码
                device = deviceService.createQrcodeAndAuthDevice(device, product, sysUser, null);
            }

            device.setType(DeviceType.CABINET.getType());

            if (StringUtils.isNotEmpty (device.getHwVer ())){
                device.setHwVer (StringUtils.lowerCase(device.getHwVer ()));
            }

            DeviceImportServiceImpl.this.deviceService.insert(device);
            //event.publish(device.getSno(), EventDeviceStatusTypeEnum.USER_OPERATION, DeviceStatusEnum.INPUT, "导入订单");

            //新增换电柜，推送到美团项目  2020.01.13
            device = DeviceImportServiceImpl.this.deviceService.getCabinetDeviceByCabinetSno(device.getSno());
            DeviceResultDto deviceResultDto = new DeviceResultDto();
            BeanUtils.copyProperties(device, deviceResultDto);
            ChinaArea chinaArea = chinaAreaService.getAreaByName(deviceResultDto.getCity());
            if(Objects.nonNull(chinaArea)){
                deviceResultDto.setCityId(chinaArea.getCode());
            }else{
                deviceResultDto.setCityId(110100);
            }
            JSONArray jsonArray = new JSONArray();
            //新增换电站
            JSONObject deviceDto = new JSONObject();
            deviceDto.put("syncContent", 1);
            deviceDto.put("cabinet", deviceResultDto);
            jsonArray.add(deviceDto);
            //新增换电柜
            JSONObject deviceDto2 = new JSONObject();
            deviceDto2.put("syncContent", 2);
            deviceDto2.put("cabinet", deviceResultDto);
            jsonArray.add(deviceDto2);
            //String url = "http://meituan.qishilidian.com/meituan/cabinet/incrementsync";
            //HttpRespObject httpRespObject = HttpUtil.sendPost(url, jsonArray.toJSONString(), null);
            meituanPushLogUtil.meituanIncrementsync(jsonArray);
            cabinetDto.setSno(device.getSno());
        }

        public void imports() {
            this.read();
        }

        public DataImportResult getResults() {
            DataImportResult result = new DataImportResult(totalItems, errorItems);
            result.setBeans(getBeans());
            return result;
        }

        private DeviceLaunchArea parseDeviceLaunchArea(String name, String government, String address, DeviceExtCabinetUploadDto cabinetDto, int rowIdx, SysUser sysUser) {
            if (StringUtils.isBlank(government)) {
                addError(cabinetDto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("governmentArea"), DataImportErrorWithTemplateItem.NULL_VALUE_ERROR), rowIdx);
                return null;
            }
            String parts[] = government.split("/");
            ChinaArea[] chinaAreas = new ChinaArea[3];
            for (int i = 0; i < parts.length && i < chinaAreas.length; i++) {
                EntityWrapper<ChinaArea> wrapper = new EntityWrapper();
                wrapper.like("name", parts[i] + "%");
                List<ChinaArea> chinaAreaList = DeviceImportServiceImpl.this.chinaAreaDao.selectPage(new RowBounds(0, 10), wrapper);
                if (ObjectUtils.isNullOrEmpty(chinaAreaList)) {
                    addError(cabinetDto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("governmentArea"), DataImportErrorWithTemplateItem.UNKNOWN_ERROR, "无法找到 " + parts[i]), rowIdx);
                    return null;
                }
                ChinaArea chinaArea = findBestArea(chinaAreaList, parts[i], i);
                if (chinaArea == null) {
                    addError(cabinetDto, new DataImportErrorWithTemplateItem(templateBean.getItemByEnName("governmentArea"), DataImportErrorWithTemplateItem.UNKNOWN_ERROR, "无法找到 " + parts[i]), rowIdx);
                    return null;
                }
                chinaAreas[i] = chinaArea;
            }

            return AreaUtil.createDeviceLaunchAreaBy(name, chinaAreas, address, sysUser);
        }

        private ChinaArea findBestArea(List<ChinaArea> chinaAreas, String d, int idx) {
            if (chinaAreas.size() == 1) {
                return chinaAreas.get(0);
            }

            ChinaArea match = null;
            for (ChinaArea ca : chinaAreas) {
                if (Objects.equals(ca.getName(), d)) {
                    match = ca;
                    break;
                }
            }

            if (match != null && match.getParentCode() == 0 && idx != 0) {
                return null;
            }
            return match;
        }
    }
}
