package com.gizwits.lease.work.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.common.MessageCodeConfig;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysRole;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserToRole;
import com.gizwits.boot.sys.service.SysRoleService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.sys.service.SysUserToRoleService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.QueryResolverUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.ThirdPartyUserType;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceAlarm;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.DeviceMaintainerDto;
import com.gizwits.lease.device.service.DeviceAlarmService;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.enums.*;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import com.gizwits.lease.message.entity.SysMessage;
import com.gizwits.lease.message.entity.SysMessageToUser;
import com.gizwits.lease.message.service.SysMessageService;
import com.gizwits.lease.message.service.SysMessageToUserService;
import com.gizwits.lease.model.DeleteDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.product.entity.ProductDataPoint;
import com.gizwits.lease.product.service.ProductDataPointService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.JiGuangUtil;
import com.gizwits.lease.utils.ObjectUtils;
import com.gizwits.lease.utils.WorkOrderTemplate;
import com.gizwits.lease.work.dao.WorkOrderDao;
import com.gizwits.lease.work.dto.*;
import com.gizwits.lease.work.entity.WorkOrder;
import com.gizwits.lease.work.entity.WorkTime;
import com.gizwits.lease.work.service.WorkOrderService;
import com.gizwits.lease.work.service.WorkTimeService;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.RandomUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 工单 服务实现类
 * </p>
 *
 * @author Joke
 * @since 2017-10-19
 */
@Service
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderDao, WorkOrder> implements WorkOrderService {

    private static final Logger logger = LoggerFactory.getLogger(WorkOrderServiceImpl.class);

    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private ProductDataPointService productDataPointService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceAlarmService deviceAlarmService;
    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;
    @Autowired
    private SysMessageService sysMessageService;
    @Autowired
    private SysMessageToUserService sysMessageToUserService;
    @Autowired
    private SysUserToRoleService sysUserToRoleService;
    @Autowired
    private SysRoleService sysRoleService;
    @Autowired
    private WorkTimeService workTimeService;
    @Autowired
    private AgentService agentService;
    @Autowired
    private OperatorService operatorService;

    @Override
    public List<WorkDateDto> getWorkDate(String workOrderId) {
        Calendar now = Calendar.getInstance();
        Calendar calendar = Calendar.getInstance();
        Calendar checkedStartTime = null;
        Calendar checkedEndTime = null;
        // 如果指定了工单号，并且该工单选择过上门时间，将会标记出已选择的上门时间
        if (StringUtils.isNotBlank(workOrderId)) {
            WorkOrder workOrder = selectById(workOrderId);
            if(workOrder.getWorkDate() != null) {
                checkedStartTime = Calendar.getInstance();
                checkedStartTime.set(workOrder.getWorkDate().getYear() + 1900, workOrder.getWorkDate().getMonth(),
                        workOrder.getWorkDate().getDate(), workOrder.getWorkStartTime().getHours(),
                        workOrder.getWorkStartTime().getMinutes());
                checkedEndTime = Calendar.getInstance();
                checkedEndTime.set(workOrder.getWorkDate().getYear() + 1900, workOrder.getWorkDate().getMonth(),
                        workOrder.getWorkDate().getDate(), workOrder.getWorkEndTime().getHours(),
                        workOrder.getWorkEndTime().getMinutes());
            }
        }
        List<WorkDateDto> workDateDtoList = new LinkedList<>();
        // 找出数据库设定的所有时间段
        EntityWrapper<WorkTime> wrapper = new EntityWrapper<>();
        wrapper.eq("del", 0).orderBy("start_time");
        List<WorkTime> workTimeList = workTimeService.selectList(wrapper);
        // 可选的上门时间为当前时间的T+6天
        for (int i = 0; i < 7; i++) {
            WorkDateDto workDateDto = new WorkDateDto();
            workDateDto.setDate(calendar.getTime());
            List<WorkDateDto.WorkTimeDto> workTimeDtoList;
            Date minStartTime = null;
            // 需要过滤掉当天已经过去的时间段
            if (calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                    calendar.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)) {
                minStartTime = now.getTime();
            }
            // 判断是否工单选中的日期，做标记
            if (checkedStartTime != null && checkedStartTime.get(Calendar.YEAR) == calendar.get(Calendar.YEAR)
                    && checkedStartTime.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)) {
                workDateDto.setChecked(true);
                workTimeDtoList = initWorkTimeDtoList(workTimeList, checkedStartTime.getTime(), checkedEndTime.getTime(), minStartTime);
            } else {
                workTimeDtoList = initWorkTimeDtoList(workTimeList, null, null, minStartTime);
            }
            workDateDto.setTimeList(workTimeDtoList);
            workDateDtoList.add(workDateDto);
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
        return workDateDtoList;
    }

    private List<WorkDateDto.WorkTimeDto> initWorkTimeDtoList(List<WorkTime> workTimeList, Date checkedStartTime, Date checkedEndTime, Date minStartTime){
        List<WorkDateDto.WorkTimeDto> workTimeDtoList = new LinkedList<>();
        for (WorkTime workTime:workTimeList) {
            // 需要过滤掉当天已经过去的时间段
            if(minStartTime != null){
                int minStartTimeMinutesOfDay = minStartTime.getHours()*60+minStartTime.getMinutes();
                int startTimeMinutesOfDay = workTime.getStartTime().getHours()*60+workTime.getStartTime().getMinutes();
                if(startTimeMinutesOfDay<minStartTimeMinutesOfDay)continue;
            }
            WorkDateDto.WorkTimeDto dto = new WorkDateDto.WorkTimeDto();
            dto.setStartTime(workTime.getStartTime());
            dto.setEndTime(workTime.getEndTime());
            // 判断是否工单选中的时间段，做标记
            if (checkedStartTime != null && checkedStartTime.getHours() == workTime.getStartTime().getHours()
                        && checkedStartTime.getMinutes() == workTime.getStartTime().getMinutes()
                        && checkedEndTime.getHours() == workTime.getEndTime().getHours()
                        && checkedEndTime.getMinutes() == workTime.getEndTime().getMinutes()) {
                dto.setChecked(true);
            }
            workTimeDtoList.add(dto);
        }
        return workTimeDtoList;
    }

    @Override
    public WorkOrderOperationInfo checkMac(String allMac) {
        String[] macArray = allMac.split(",");
        if (macArray.length == 0) return null;

        SysUser handler = null;
        DeviceLaunchArea launchArea = null;
        for (String oneMac : macArray) {
            Device device = deviceService.selectOne(new EntityWrapper<Device>().eq("mac", oneMac).eq("is_deleted", 0));
            if (device == null) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }
            if (handler == null) {
                handler = sysUserService.selectById(device.getOwnerId());
            } else if (!device.getOwnerId().equals(handler.getId())) {
                LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_OWNER_DIFF);
            }
            if (launchArea == null) {
                launchArea = deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
            } else if (!device.getLaunchAreaId().equals(launchArea.getId())) {
                LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_LAUNCH_DIFF);
            }
        }
        WorkOrderOperationInfo operationInfo = new WorkOrderOperationInfo();
        if (handler != null) {
            operationInfo.setHandlerId(handler.getId());
            operationInfo.setHandlerName(ObjectUtils.ifNull(handler.getNickName(), handler.getUsername()));
        }
        if (launchArea != null) {
            operationInfo.setLaunchAreaId(launchArea.getId());
            operationInfo.setLaunchAreaName(launchArea.getName());
            if (launchArea.getMaintainerId() != null) {
                SysUser maintainer = sysUserService.selectById(launchArea.getMaintainerId());
                operationInfo.setMaintainerId(maintainer.getId());
                operationInfo.setMaintainerName(ObjectUtils.ifNull(maintainer.getNickName(), maintainer.getUsername()));
            }
        }
        return operationInfo;
    }

    @Override
    public Page<WorkOrderHandlerDto> handlerList(Pageable<WorkOrderHandlerListDto> pageable) {
        SysUser userOwner = sysUserService.getCurrentUserOwner();
        List<Integer> sysUserIds = sysUserService.resolveSysUserAllSubIds(userOwner);
        List<WorkOrderHandlerDto> list = null;
        switch (pageable.getQuery().getType()) {
            case 1:
                list = baseMapper.selectOperatorHandler(pageable, sysUserIds);
                break;
            case 2:
                list = baseMapper.selectAgentHandler(pageable, sysUserIds);
                break;
        }
        Page<WorkOrderHandlerDto> result = new Page<>();
        BeanUtils.copyProperties(pageable, result);
        result.setRecords(list);
        return result;
    }

    @Override
    public Page<WorkOrderLaunchAreaDto> launchAreaList(Pageable<WorkOrderLaunchAreaListDto> pageable) {
        List<WorkOrderLaunchAreaDto> list = null;
        if (pageable.getQuery() != null && pageable.getQuery().getOwnerId() != null) {
            list = baseMapper.selectLaunchArea(pageable, Collections.singletonList(pageable.getQuery().getOwnerId()));
        } else {
            SysUser userOwner = sysUserService.getCurrentUserOwner();
            List<Integer> sysUserIds = sysUserService.resolveSysUserAllSubIds(userOwner);
            list = baseMapper.selectLaunchArea(pageable, sysUserIds);
        }
        Page<WorkOrderLaunchAreaDto> result = new Page<>();
        BeanUtils.copyProperties(pageable, result);
        result.setRecords(list);
        return result;
    }

    @Override
    public List<DeviceMaintainerDto> maintainerList(WorkOrderMaintainerListDto dto) {
        List<DeviceMaintainerDto> deviceMaintainers = new ArrayList<>();
        if (dto.getLaunchAreaId() == null) {
            SysUser currentUser = sysUserService.getCurrentUser();
            SysUser userOwner;
            if (dto.getHandlerId() == null) {
                userOwner  = sysUserService.getSysUserOwner(currentUser);
            }else {
                userOwner = sysUserService.selectById(dto.getHandlerId());
            }
            // 找到维护人员角色id
            Integer roleId = sysRoleService.getRoleIdBySysUserId(userOwner.getId());
            if (!ParamUtil.isNullOrEmptyOrZero(roleId)) {
                List<SysUser> maintainUsers = baseMapper.selectMaintainer(roleId, dto.getKeyword());
                for (SysUser user : maintainUsers) {
                    // 去掉自己
                    if(user.getId().equals(currentUser.getId())){
                        continue;
                    }
                    deviceMaintainers.add(toDeviceMaintainerDto(user));
                }
            }
        }else{
            DeviceLaunchArea launchArea = deviceLaunchAreaService.selectById(dto.getLaunchAreaId());
            if (launchArea.getMaintainerId() != null) {
                SysUser maintainer = sysUserService.selectById(launchArea.getMaintainerId());
                deviceMaintainers.add(toDeviceMaintainerDto(maintainer));
            }
        }
        return deviceMaintainers;
    }

    private DeviceMaintainerDto toDeviceMaintainerDto(SysUser sysUser) {
        DeviceMaintainerDto deviceMaintainerDto = new DeviceMaintainerDto();
        deviceMaintainerDto.setId(sysUser.getId());
        deviceMaintainerDto.setName(sysUser.getUsername());
        deviceMaintainerDto.setAvatar(sysUser.getAvatar());
        SysUser sysUserOwner = sysUserService.getSysUserOwner(sysUser);
        Operator operator = operatorService.getOperatorByAccountId(sysUserOwner.getId());
        if (operator != null) {
            deviceMaintainerDto.setOwner(operator.getName());
        }else {
            Agent agent = agentService.getAgentBySysAccountId(sysUserOwner.getId());
            if(agent!=null){
                deviceMaintainerDto.setOwner(agent.getName());
            }else {
                deviceMaintainerDto.setOwner(ObjectUtils.ifNull(sysUserOwner.getNickName(), sysUserOwner.getUsername()));
            }
        }
        return deviceMaintainerDto;
    }

    @Override
    public void manualAdd(WorkOrderManualAddDto dto, List<MultipartFile> files) {
        SysUser currentUser = sysUserService.getCurrentUser();
        WorkOrderSource source = WorkOrderSource.MANUAL;
        WorkOrder forSave = new WorkOrder();
        forSave.setId(generateId(source));
        forSave.setSource(source.getCode());

        // 客户信息
        forSave.setUserName(dto.getUserName());
        forSave.setUserMobile(dto.getUserMobile());
        forSave.setUserDescription(dto.getUserDescription());
        forSave.setWorkDate(dto.getWorkDate());
        forSave.setWorkStartTime(dto.getWorkStartTime());
        forSave.setWorkEndTime(dto.getWorkEndTime());

        // 工单信息
        forSave.setType(dto.getType());
        if(!dto.getType().equals(WorkOrderType.INSTALL.getCode()) && StringUtils.isBlank(dto.getMac())){
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAC_BLANK);
        }
        setOperationInfo(forSave, dto.getMac(), dto.getHandlerId(), dto.getLaunchAreaId(), dto.getMaintainerId(), dto.getAddress());
        if (forSave.getHandlerId() == null) {
            // 如果没有处理人，当前创建人为临时处理人，只设置handlerId，用于列表展示时过滤
            forSave.setHandlerId(currentUser.getId());
        }
        forSave.setDescription(dto.getDescription());

        forSave.setCreatorId(currentUser.getId());
        forSave.setCreatorName(ObjectUtils.ifNull(currentUser.getNickName(), currentUser.getUsername()));

        // 工单状态
        if (Objects.nonNull(forSave.getMaintainerId())) {
            // 若存在指派对象，则工单状态直接从【待受理状态】流转至【待处理状态】
            forSave.setStatus(WorkOrderStatus.PENDING.getCode());
        } else {
            // 若没有指派对象，则工单状态直接从【待受理状态】流转为【已受理状态】
            forSave.setStatus(WorkOrderStatus.ACCEPTED.getCode());
        }

        // 上传图片
        String picUrl = uploadPictures(files);
        forSave.setPictureUrl(picUrl);

        if (insert(forSave) && Objects.nonNull(forSave.getMaintainerId())) {
            sendMessage(forSave);
        }
    }


    @Override
    public void appReport(WorkOrderAppReportDto dto, List<MultipartFile> files, Integer userBrowserAgentType) {
        WorkOrderSource source;
        if (userBrowserAgentType.equals(ThirdPartyUserType.WEIXIN.getCode())) {
            source = WorkOrderSource.WX_REPORT;
        } else {
            source = WorkOrderSource.APP_REPORT;
        }
        WorkOrder forSave = new WorkOrder();
        forSave.setId(generateId(source));
        forSave.setSource(source.getCode());

        // 客户信息，优先获取前端填写的信息，如果没有再获取当前登录用户在数据库的信息
        User user = userService.getCurrentUser();
        forSave.setUserId(user.getId());
        if (StringUtils.isNotBlank(dto.getUserName())) {
            forSave.setUserName(dto.getUserName());
        } else {
            forSave.setUserName(ObjectUtils.ifNull(user.getNickname(), user.getUsername()));
        }
        if (StringUtils.isNotBlank(dto.getMobile())) {
            forSave.setUserMobile(dto.getMobile());
        } else {
            forSave.setUserMobile(user.getMobile());
        }
        forSave.setUserDescription(dto.getUserDescription());

        // 工单信息
        forSave.setType(WorkOrderType.MAINTAIN.getCode());
        Device device = deviceService.getDeviceInfoBySno(dto.getSno());
        setOperationInfo(forSave, device.getMac(), null, null, null, dto.getAddress());
        DeviceAlarm deviceAlarm = new DeviceAlarm();
        deviceAlarm.setAttr(dto.getAttr());
        ProductDataPoint dataPoint =
                productDataPointService.getProductDataPointByProductIdAndIdentityName(device, deviceAlarm);
        String fault;
        if (ParamUtil.isNullOrEmptyOrZero(dataPoint.getRemark()) || dataPoint.getRemark().equals(".....")) {
            fault = dataPoint.getShowName();
        } else {
            fault = dataPoint.getRemark();
        }
        forSave.setDescription(WorkOrderTemplate.generateAppReportDesc(forSave.getUserName(), device.getName(), fault));

        forSave.setCreatorId(forSave.getHandlerId());
        forSave.setCreatorName(forSave.getHandlerName());

        // 工单状态
        forSave.setStatus(WorkOrderStatus.INITIAL.getCode());

        // 上传图片
        String picUrl = uploadPictures(files);
        forSave.setPictureUrl(picUrl);

        if (insert(forSave) && Objects.nonNull(forSave.getMaintainerId())) {
            sendMessage(forSave);
        }
    }


    @Override
    public void transform(WorkOrderTransformDto dto) {
        SysUser currentUser = sysUserService.getCurrentUser();
        WorkOrderSource source = WorkOrderSource.TRANSFORM;
        // 找出所有故障记录
        List<DeviceAlarm> deviceAlarmList = deviceAlarmService.selectBatchIds(dto.getDeviceAlarmIds());
        // 找出所有相关设备（去重）
        List<String> snoList =
                deviceAlarmList.stream().map(DeviceAlarm::getSno).distinct().collect(Collectors.toList());
        List<Device> deviceList = deviceService.selectBatchIds(snoList);
        // 找出所有相关投放点（去重）
        List<Integer> launchAreaIdList =
                deviceList.stream().map(Device::getLaunchAreaId).distinct().collect(Collectors.toList());
        if (launchAreaIdList.stream().anyMatch(Objects::isNull)) {
            // 没有投放点无法建工单
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_WITHOUT_LAUNCH_AREA);
        }
        // 根据投放点创建工单
        List<WorkOrder> forSaveList = new LinkedList<>();
        launchAreaIdList.forEach(launchAreaId -> {
            WorkOrder forSave = new WorkOrder();
            forSave.setId(generateId(source));
            forSave.setSource(source.getCode());

            // 客户信息（转化工单没有用户信息）

            // 工单信息
            // 找出当前投放点下的故障，按设备分组
            Map<Device, List<DeviceAlarm>> deviceAlarmMap =
                    deviceList.stream().filter(device -> device.getLaunchAreaId().equals(launchAreaId))
                            .collect(Collectors.toMap(device -> device, device -> deviceAlarmList.stream()
                                    .filter(deviceAlarm -> deviceAlarm.getSno().equals(device.getSno()))
                                    .collect(Collectors.toList())));
            forSave.setType(WorkOrderType.MAINTAIN.getCode());
            String mac = deviceAlarmMap.keySet().stream().map(Device::getMac).reduce((mac1, mac2) -> mac1 + "," + mac2).get();
            setOperationInfo(forSave, mac, null, launchAreaId, null, null);
            if (forSave.getHandlerId() == null) {
                // 如果没有处理人，当前创建人为临时处理人，只设置handlerId，用于列表展示时过滤
                forSave.setHandlerId(sysUserService.getSysUserOwner(currentUser).getId());
            }
            forSave.setDescription(WorkOrderTemplate.generateTransformDesc(deviceAlarmMap));

            // 工单状态
            if (Objects.nonNull(forSave.getMaintainerId())) {
                // 若存在指派对象，则工单状态直接从【待受理状态】流转至【待处理状态】
                forSave.setStatus(WorkOrderStatus.PENDING.getCode());
            } else {
                // 若没有指派对象，则工单状态直接从【待受理状态】流转为【已受理状态】
                forSave.setStatus(WorkOrderStatus.ACCEPTED.getCode());
            }

            forSave.setCreatorId(currentUser.getId());
            forSave.setCreatorName(ObjectUtils.ifNull(currentUser.getNickName(), currentUser.getUsername()));
            forSaveList.add(forSave);
        });

        if (insertBatch(forSaveList)) {
            forSaveList.stream().filter(workOrder -> workOrder.getMaintainerId() != null).forEach(this::sendMessage);
        }
    }

    @Override
    public void fromAbnormalOrder(OrderBase orderBase) {
        WorkOrderSource source = WorkOrderSource.ABNORMAL_ORDER;
        WorkOrder forSave = new WorkOrder();
        forSave.setId(generateId(source));
        forSave.setSource(source.getCode());

        // 客户信息
        User user = userService.selectById(orderBase.getUserId());
        forSave.setUserName(user.getNickname());
        forSave.setUserMobile(user.getMobile());

        // 工单信息
        forSave.setType(WorkOrderType.MAINTAIN.getCode());
        setOperationInfo(forSave, orderBase.getMac(), orderBase.getSysUserId(), null, null, null);

        forSave.setDescription(WorkOrderTemplate.generateAbnormalOrderDesc(orderBase));
        SysUser sysUser = sysUserService.selectById(orderBase.getSysUserId());
        forSave.setCreatorId(sysUser.getId());
        forSave.setCreatorName(ObjectUtils.ifNull(sysUser.getNickName(), sysUser.getUsername()));

        // 工单状态
        if (Objects.nonNull(forSave.getMaintainerId())) {
            // 若存在指派对象，则工单状态直接从【待受理状态】流转至【待处理状态】
            forSave.setStatus(WorkOrderStatus.PENDING.getCode());
        } else {
            // 若没有指派对象，则工单状态直接从【待受理状态】流转为【已受理状态】
            forSave.setStatus(WorkOrderStatus.ACCEPTED.getCode());
        }

        if (insert(forSave) && Objects.nonNull(forSave.getMaintainerId())) {
            sendMessage(forSave);
        }
    }

    @Override
    public DeleteDto delete(List<String> ids) {
        DeleteDto deleteDto = new DeleteDto();
        List<String> fails = new LinkedList<>();
        int count = 0;
        EntityWrapper<WorkOrder> wrapper = new EntityWrapper<>();
        wrapper.in("id", ids);
        WorkOrder forDelete = new WorkOrder();
        forDelete.setDel(true);
        forDelete.setUtime(new Date());
        update(forDelete, wrapper);
        deleteDto.setSucceed(count);
        deleteDto.setFails(fails);
        return deleteDto;
    }

    @Override
    public void edit(WorkOrderEditDto dto, List<MultipartFile> files) {
        WorkOrder workOrder = select(dto.getId());
        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setId(dto.getId());
        // 客户信息
        forUpdate.setUserName(dto.getUserName());
        forUpdate.setUserMobile(dto.getUserMobile());
        forUpdate.setUserDescription(dto.getUserDescription());
        forUpdate.setWorkDate(dto.getWorkDate());
        forUpdate.setWorkStartTime(dto.getWorkStartTime());
        forUpdate.setWorkEndTime(dto.getWorkEndTime());
        if (workOrder.getStatus().equals(WorkOrderStatus.INITIAL.getCode())) {
            // 待受理状态可编辑所有字段
            forUpdate.setType(dto.getType());
            if(!dto.getType().equals(WorkOrderType.INSTALL.getCode()) && StringUtils.isBlank(dto.getMac())){
                LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAC_BLANK);
            }
            setOperationInfo(forUpdate, dto.getMac(), dto.getHandlerId(), dto.getLaunchAreaId(), dto.getMaintainerId(), dto.getAddress());
            forUpdate.setDescription(dto.getDescription());
            // 工单状态
            if (Objects.nonNull(forUpdate.getMaintainerId())) {
                // 若存在指派对象，则工单状态直接从【待受理状态】流转至【待处理状态】
                forUpdate.setStatus(WorkOrderStatus.PENDING.getCode());
            }
        }else if (workOrder.getStatus().equals(WorkOrderStatus.ACCEPTED.getCode())){
            // 已受理状态不可编辑工单类型
            if(!workOrder.getType().equals(WorkOrderType.INSTALL.getCode()) && StringUtils.isBlank(dto.getMac())){
                LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAC_BLANK);
            }
            setOperationInfo(forUpdate, dto.getMac(), dto.getHandlerId(), dto.getLaunchAreaId(), dto.getMaintainerId(), dto.getAddress());
            forUpdate.setDescription(dto.getDescription());
            // 工单状态
            if (Objects.nonNull(forUpdate.getMaintainerId())) {
                // 若存在指派对象，则工单状态直接从【已受理状态】流转至【待处理状态】
                forUpdate.setStatus(WorkOrderStatus.PENDING.getCode());
            }
        }else if (workOrder.getStatus().equals(WorkOrderStatus.PENDING.getCode())){
            // 待处理状态不可编辑工单类型、mac、处理人、投放点、维护人
            forUpdate.setAddress(dto.getAddress());
            forUpdate.setDescription(dto.getDescription());
        }else if (workOrder.getStatus().equals(WorkOrderStatus.PROCESSING.getCode())){
            // 处理中状态不可编辑工单类型、mac、处理人、投放点、维护人
            forUpdate.setAddress(dto.getAddress());
            forUpdate.setDescription(dto.getDescription());
        }else{
            // 已完成和关闭的订单不能修改
            return;
        }

        String uploadedFiles = uploadPictures(files);
        if (StringUtils.isNotEmpty(uploadedFiles)) {
            if (StringUtils.isNotEmpty(workOrder.getPictureUrl())) {
                forUpdate.setPictureUrl(workOrder.getPictureUrl() + ";" + uploadedFiles);
            } else {
                forUpdate.setPictureUrl(uploadedFiles);
            }
        }

        forUpdate.setUtime(new Date());
        // 换了维护人员，重新发送消息
        if (updateById(forUpdate) && Objects.nonNull(forUpdate.getMaintainerId())
                && !forUpdate.getMaintainerId().equals(workOrder.getMaintainerId())) {
            sendMessage(forUpdate);
        }
    }

    @Override
    public void edit(WorkOrderEditDto dto) {
        edit(dto, new ArrayList<>());
    }

    @Override
    public void accept(String id) {
        WorkOrder workOrder = select(id);
        if (!workOrder.getStatus().equals(WorkOrderStatus.INITIAL.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_CANT_ACCEPT);
        }

        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setId(workOrder.getId());
        forUpdate.setStatus(WorkOrderStatus.ACCEPTED.getCode());
        forUpdate.setUtime(new Date());
        updateById(forUpdate);
    }

    @Override
    public void allot(WorkOrderAllotDto dto) {
        EntityWrapper<WorkOrder> wrapper = new EntityWrapper<>();
        wrapper.in("id", dto.getIds());
        List<WorkOrder> workOrderList = selectList(wrapper);

        if (workOrderList.stream()
                .anyMatch(workOrder -> !workOrder.getStatus().equals(WorkOrderStatus.ACCEPTED.getCode()))) {
            // 只有受理中才能分配人员
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_CANT_ALLOT);
        }
        if (workOrderList.stream().anyMatch(workOrder -> workOrder.getMaintainerId() != null)) {
            // 已有维护人员的工单不能分配，需要修改维护人员的话，请到详情页修改
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_HAS_MAINTAINER);
        }

        SysUser maintainer = sysUserService.selectById(dto.getMaintainerId());
        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setMaintainerId(maintainer.getId());
        forUpdate.setMaintainerName(ObjectUtils.ifNull(maintainer.getNickName(), maintainer.getUsername()));
        forUpdate.setMaintainerMobile(maintainer.getMobile());
        forUpdate.setStatus(WorkOrderStatus.PENDING.getCode());
        forUpdate.setUtime(new Date());
        update(forUpdate, wrapper);
        workOrderList = selectList(wrapper);
        workOrderList.forEach(this::sendMessage);
    }

    @Override
    public void process(String id) {
        WorkOrder workOrder = select(id);
        if (!workOrder.getStatus().equals(WorkOrderStatus.PENDING.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_CANT_PROCESS);
        }

        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setId(id);
        forUpdate.setStatus(WorkOrderStatus.PROCESSING.getCode());
        forUpdate.setUtime(new Date());
        updateById(forUpdate);
    }

    @Override
    public void scan(WorkOrderScanDto dto) {
        WorkOrder workOrder = select(dto.getId());
        if (!workOrder.getStatus().equals(WorkOrderStatus.PROCESSING.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_NOT_PROCESSING);
        }
        SysUser currentUser = sysUserService.getCurrentUser();
        if (!workOrder.getMaintainerId().equals(currentUser.getId())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAINTAINER_NOT_MATCH);
        }
        Device device = deviceService.getDeviceByQrcode(dto.getQrcode());
        if (Objects.isNull(device)) {
            LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (!device.getLaunchAreaId().equals(workOrder.getLaunchAreaId())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_DEVICE_NOT_IN_LAUNCH_AREA);
        }

        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setId(workOrder.getId());
        forUpdate.setMac(StringUtils.isBlank(workOrder.getMac()) ? device.getMac() :
                workOrder.getMac() + "," + device.getMac());
        forUpdate.setUtime(new Date());
        updateById(forUpdate);
    }

    @Override
    public void complete(String id) {
        WorkOrder workOrder = select(id);
        if (!workOrder.getStatus().equals(WorkOrderStatus.PROCESSING.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_NOT_PROCESSING);
        }
        SysUser currentUser = sysUserService.getCurrentUser();
        if (!workOrder.getMaintainerId().equals(currentUser.getId())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAINTAINER_NOT_MATCH);
        }

        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setId(workOrder.getId());
        forUpdate.setStatus(WorkOrderStatus.COMPLETED.getCode());
        forUpdate.setUtime(new Date());
        forUpdate.setCompleteTime(new Date());
        updateById(forUpdate);
    }

    @Override
    public void transferMaintainer(WorkOrderTransferDto dto) {
        WorkOrder workOrder = select(dto.getId());
        if(!workOrder.getStatus().equals(WorkOrderStatus.PENDING.getCode())
                && !workOrder.getStatus().equals(WorkOrderStatus.PROCESSING.getCode())){
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_STATUS_WRONG);
        }
        SysUser maintainer = sysUserService.selectById(dto.getMaintainerId());
        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setId(workOrder.getId());
        forUpdate.setMaintainerId(maintainer.getId());
        forUpdate.setMaintainerName(ObjectUtils.ifNull(maintainer.getNickName(), maintainer.getUsername()));
        forUpdate.setMaintainerMobile(maintainer.getMobile());

        updateById(forUpdate);
    }

    @Override
    public void close(String id) {
        WorkOrder workOrder = select(id);
        if (!workOrder.getStatus().equals(WorkOrderStatus.INITIAL.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_CANT_CLOSE);
        }

        WorkOrder forUpdate = new WorkOrder();
        forUpdate.setId(workOrder.getId());
        forUpdate.setStatus(WorkOrderStatus.CLOSED.getCode());
        forUpdate.setUtime(new Date());
        updateById(forUpdate);
    }

    @Override
    public Page<WorkOrderListDto> list(Pageable<WorkOrderQueryDto> pageable) {
        SysUser currentUser = sysUserService.getCurrentUserOwner();
        WorkOrderQueryDto query = pageable.getQuery();
        if (query == null) {
            query = new WorkOrderQueryDto();
        }
        Integer currentId = currentUser.getId();
        //工单列表创建人和维护人员均可查看

        Page<WorkOrder> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        EntityWrapper<WorkOrder> wrapper = new EntityWrapper<>();
        wrapper.eq("del", false);
        wrapper.and("(maintainer_id = "+currentId+" or creator_id ="+currentId+" or handler_id = "+currentId+")");
        page = selectPage(page, QueryResolverUtils.parse(query, wrapper));
        List<WorkOrderListDto> dtoList =
                page.getRecords().stream().map(this::getWorkOrderListDto).collect(Collectors.toList());
        Page<WorkOrderListDto> result = new Page<>();
        BeanUtils.copyProperties(page, result);
        result.setRecords(dtoList);
        return result;
    }

    @Override
    public WorkOrderDetailDto detail(String id) {
        WorkOrder workOrder = select(id);
        if (ParamUtil.isNullOrEmptyOrZero(workOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.ENTITY_NOT_EXISTS);
        }
        return getWorkOrderDetailDto(workOrder);
    }

    @Override
    public Page<WorkOrderListDto> appList(Pageable<WorkOrderQueryDto> pageable) {
        return list(pageable);
    }

    @Override
    public WorkOrderDetailDto appDetail(String id) {
        return detail(id);
    }

    @Override
    public WorkOrderCountDto appCount() {
        SysUser currentUser = sysUserService.getCurrentUser();
        return baseMapper.appCount(currentUser.getId());
    }

    private void setOperationInfo(WorkOrder forSave, String mac, Integer handlerId, Integer launchAreaId, Integer maintainerId, String address) {
        Device device = null;
        SysUser handler = null;
        DeviceLaunchArea launchArea = null;
        SysUser maintainer = null;

        // 获取设备，用于获取其投放点和运营商
        if (StringUtils.isNotBlank(mac)) {
            forSave.setMac(mac);
            String oneMac = mac.split(",")[0];
            device = deviceService.selectOne(new EntityWrapper<Device>().eq("is_deleted",DeleteStatus.NOT_DELETED.getCode()).eq("mac", oneMac));
            if (device == null) {
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }
        } else {
            // 为了在update时清空mac
            forSave.setMac("");
        }

        // 投放点优先获取前端填写的投放点，没有的话获取设备的投放点
        if (launchAreaId != null) {
            launchArea = deviceLaunchAreaService.getLaunchAreaInfoById(launchAreaId);
        } else if (device != null) {
            launchArea = deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
        }
        if (launchArea != null) {
            forSave.setLaunchAreaId(launchArea.getId());
            forSave.setLaunchAreaName(launchArea.getName());
        }

        // 处理人优先获取前端填写的处理人，没有的话获取设备的拥有者，没有的话获取投放点的拥有者
        if (handlerId != null) {
            handler = sysUserService.selectById(handlerId);
        } else if (device != null) {
            handler = sysUserService.selectById(device.getOwnerId());
        } else if (launchArea != null) {
            handler = sysUserService.selectById(launchArea.getOwnerId());
        }
        if (handler != null) {
            forSave.setHandlerId(handler.getId());
            forSave.setHandlerName(ObjectUtils.ifNull(handler.getNickName(), handler.getUsername()));
        }

        // 维护人员优先获取前端填写的维护人员，没有的话获取投放点的维护人员
        if (maintainerId != null) {
            maintainer = sysUserService.selectById(maintainerId);
        } else if (launchArea != null) {
            if (launchArea.getMaintainerId() != null)
                maintainer = sysUserService.selectById(launchArea.getMaintainerId());
        }
        if (maintainer != null) {
            forSave.setMaintainerId(maintainer.getId());
            forSave.setMaintainerName(ObjectUtils.ifNull(maintainer.getNickName(), maintainer.getUsername()));
            forSave.setMaintainerMobile(maintainer.getMobile());
        }

        // 地址优先获取前端填写的地址，没有的话获取投放点的地址
        if (StringUtils.isNotBlank(address)) {
            forSave.setAddress(address);
        } else if (launchArea != null) {
            StringBuilder sb = new StringBuilder();
            if (StringUtils.isNotBlank(launchArea.getProvince())) sb.append(launchArea.getProvince());
            if (StringUtils.isNotBlank(launchArea.getCity())) sb.append(launchArea.getCity());
            if (StringUtils.isNotBlank(launchArea.getArea())) sb.append(launchArea.getArea());
            if (StringUtils.isNotBlank(launchArea.getAddress())) sb.append(launchArea.getAddress());
            forSave.setAddress(sb.toString());
        }
    }

    private void sendMessage(WorkOrder workOrder) {
        SysMessage sysMessage = new SysMessage();
        sysMessage.setMessageType(MessageType.WORK_ORDER_MESSAGE.getCode());
        sysMessage.setTitle(MessageType.WORK_ORDER_MESSAGE.getName());
        sysMessage.setContent(StringUtils.isBlank(workOrder.getDescription()) ?
                WorkOrderTemplate.generateDefaultDesc(workOrder) : workOrder.getDescription());
        sysMessage.setAddresserId(workOrder.getCreatorId());
        sysMessage.setAddresserName(workOrder.getCreatorName());
        sysMessage.setCtime(new Date());
        sysMessage.setIsBindWx(0);
        sysMessage.setIsRead(0);
        sysMessage.setIsSend(1);
        sysMessage.setMessageType(MessageType.WORK_ORDER_MESSAGE.getCode());
        if (sysMessageService.insert(sysMessage)) {
            SysMessageToUser sysMessageToUser = new SysMessageToUser();
            sysMessageToUser.setSysMessageId(sysMessage.getId());
            sysMessageToUser.setUserId(workOrder.getMaintainerId());
            sysMessageToUser.setUsername(workOrder.getMaintainerName());
            SysUserToRole sysUserToRole = sysUserToRoleService
                    .selectOne(new EntityWrapper<SysUserToRole>().eq("user_id", sysMessageToUser.getUserId()));
            SysRole sysRole = sysRoleService.selectById(sysUserToRole.getRoleId());
            sysMessageToUser.setRoleId(sysRole.getId());
            sysMessageToUser.setRoleName(sysRole.getRoleName());
            sysMessageToUser.setIsRead(0);
            sysMessageToUser.setIsSend(1);
            sysMessageToUser.setUserType(UserType.SYSTEM_USER.getCode());
            sysMessageToUser.setCtime(new Date());
            sysMessageToUserService.insert(sysMessageToUser);
            Map<String, String> map = new HashMap<>();
            map.put("message_id", sysMessage.getId() + "");
            map.put("message_type", sysMessage.getMessageType() + "");
            SysUser sysUser = sysUserService.selectById(workOrder.getMaintainerId());
            if (!ParamUtil.isNullOrEmptyOrZero(sysUser)) {
                //极光推送
                CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
                String appkey = commonSystemConfig.getJiGuangAppKey();
                String appSecret = commonSystemConfig.getjiGuangAppSecret();
                JiGuangUtil.testSendPush(appkey, appSecret, sysMessage.getContent(), sysUser.getMobile(), map);
            }
        }
    }

    private WorkOrderListDto getWorkOrderListDto(WorkOrder workOrder) {
        WorkOrderListDto dto = new WorkOrderListDto();
        BeanUtils.copyProperties(workOrder, dto);
        dto.setStatusStr(WorkOrderStatus.get(workOrder.getStatus()).getName());
        dto.setTypeStr(WorkOrderType.get(workOrder.getType()).getName());
        dto.setSourceStr(WorkOrderSource.get(workOrder.getSource()).getName());
        return dto;
    }

    private WorkOrderDetailDto getWorkOrderDetailDto(WorkOrder workOrder) {
        WorkOrderDetailDto dto = new WorkOrderDetailDto();
        BeanUtils.copyProperties(workOrder, dto);
        dto.setStatusStr(WorkOrderStatus.get(workOrder.getStatus()).getName());
        dto.setTypeStr(WorkOrderType.get(workOrder.getType()).getName());
        dto.setSourceStr(WorkOrderSource.get(workOrder.getSource()).getName());
        return dto;
    }

    // private void setAddress(WorkOrder forSave, DeviceLaunchArea launchArea) {
    //     StringBuilder sb = new StringBuilder();
    //     if (Objects.nonNull(launchArea.getProvince())) sb.append(launchArea.getProvince());
    //     if (Objects.nonNull(launchArea.getCity())) sb.append(launchArea.getCity());
    //     if (Objects.nonNull(launchArea.getArea())) sb.append(launchArea.getArea());
    //     if (Objects.nonNull(launchArea.getAddress())) sb.append(launchArea.getAddress());
    //     forSave.setAddress(sb.toString());
    // }
    //
    // private void setMaintainer(WorkOrder forSave, Integer maintainerId) {
    //     if (Objects.nonNull(maintainerId)) {
    //         SysUserDeleteHelper maintainer = sysUserService.selectById(maintainerId);
    //         if (ParamUtil.isNullOrEmptyOrZero(maintainer)) {
    //             LeaseException.throwSystemException(LeaseExceEnums.MAINTAINER_NOT_EXIT);
    //         }
    //         forSave.setMaintainerId(maintainer.getId());
    //         forSave.setMaintainerName(ObjectUtils.ifNull(maintainer.getNickName(), maintainer.getUsername()));
    //         forSave.setMaintainerMobile(maintainer.getMobile());
    //     }
    // }

    private String generateId(WorkOrderSource source) {
        String id = source.getCode() + String.valueOf(System.currentTimeMillis()) + RandomUtils.nextInt(4);
        return id;
    }

    @Override
    public void updateStatus(WorkOrderUpdateDto dto) {
        switch (dto.getStatus()) {
            case 1:
                break;
            case 2:
                accept(dto.getId());
                break;
            case 3:
                complete(dto.getId());
                break;
            case 4:
                close(dto.getId());
                break;
            default:
                break;

        }
    }

    private WorkOrder select(String id) {
        return selectOne(new EntityWrapper<WorkOrder>().eq("id", id).eq("del", DeleteStatus.NOT_DELETED.getCode()));
    }

    private String uploadPictures(List<MultipartFile> fileList) {
        List<String> files = new ArrayList<>();
        if (fileList != null && fileList.size() > 0) {
            if (fileList.size() > 5) {
                LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_TOO_MANY_PICTURES);
            }

            for (MultipartFile file : fileList) {
                String originalFilename = file.getOriginalFilename();
                logger.info("upload file name {}", originalFilename);
                int index = originalFilename.lastIndexOf(".");
                if (index < 0) {
                    LeaseException.throwSystemException(LeaseExceEnums.IMAGE_SUFFIX_NOT_SUPPORT);
                }
                String suffixList = SysConfigUtils.get(MessageCodeConfig.class).getPictureType();
                String suffix = originalFilename.substring(index + 1);
                if (!suffixList.contains(suffix.trim().toLowerCase())) {
                    LeaseException.throwSystemException(LeaseExceEnums.IMAGE_SUFFIX_NOT_SUPPORT);
                }

                try {
                    String newFilename = UUID.randomUUID() + "." + suffix;
                    String fileURL = SysConfigUtils.get(CommonSystemConfig.class).getWorkOrderImageURL() + newFilename;
                    files.add(fileURL);

                    String filePath = SysConfigUtils.get(CommonSystemConfig.class).getWorkOrderImagePath() + newFilename;
                    File newFile = new File(filePath);
                    File dir = newFile.getParentFile();
                    if (!dir.exists()) dir.mkdirs();
                    file.transferTo(newFile);
                } catch (Exception ex) {
                    logger.error("==============>工单图片上传失败，原因：" + ex);
                    ex.printStackTrace();
                    LeaseException.throwSystemException(LeaseExceEnums.UPLOAD_IMAGE_FAIL);
                }
            }
        }
        return StringUtils.join(files, ";");
    }

    @Override
    public void insertWorkOrder(Date ctime) {
        String username = com.gizwits.lease.util.RandomUtils.getChineseName();
        WorkOrderManualAddDto dto = new WorkOrderManualAddDto();
        dto.setUserName(username);
        String mobile = com.gizwits.lease.util.RandomUtils.getTel();
        dto.setUserMobile(mobile);
        CommonSystemConfig commonSystemConfig = SysConfigUtils.get(CommonSystemConfig.class);
        String str = commonSystemConfig.getDefaultManufacturerRoleId();
        String[] ids = str.split(",");
        Random random = new Random();
        String id = ids[random.nextInt(ids.length)];
        Integer roleId = Integer.parseInt(id);
        SysUser currentUser = sysUserService.getUsersByRoleId(roleId).get(0);
        int type = random.nextInt(3) + 1;
        dto.setType(type);
        if (type != 1) {
            EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("is_deleted", 0).eq("sys_user_id", currentUser.getId());
            List<String> macs = deviceService.selectList(entityWrapper).stream().map(Device::getMac).collect(Collectors.toList());
            if (!ParamUtil.isNullOrEmptyOrZero(macs)) {
                String mac = macs.get(random.nextInt(macs.size()));
                dto.setMac(mac);
            }else {
                return;
            }
        }
        dto.setHandlerId(0);
        dto.setLaunchAreaId(0);
        dto.setMaintainerId(0);
        WorkOrder workOrder = maAdd(dto, currentUser);
        workOrder.setUtime(ctime);
        workOrder.setCtime(ctime);
        //随机一个工单状态
        int num = random.nextInt(6) + 1;
        workOrder.setStatus(num);
        updateById(workOrder);
    }


    private WorkOrder maAdd(WorkOrderManualAddDto dto, SysUser currentUser) {
        WorkOrderSource source = WorkOrderSource.MANUAL;
        WorkOrder forSave = new WorkOrder();
        forSave.setId(generateId(source));
        forSave.setSource(source.getCode());

        // 客户信息
        forSave.setUserName(dto.getUserName());
        forSave.setUserMobile(dto.getUserMobile());
        forSave.setUserDescription(dto.getUserDescription());

        // 工单信息
        forSave.setType(dto.getType());
        if (!dto.getType().equals(WorkOrderType.INSTALL.getCode()) && StringUtils.isBlank(dto.getMac())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAC_BLANK);
        }
        setOperationInfo(forSave, dto.getMac(), dto.getHandlerId(), dto.getLaunchAreaId(), dto.getMaintainerId(), dto.getAddress());
        if (forSave.getHandlerId() == null) {
            // 如果没有处理人，当前创建人为临时处理人，只设置handlerId，用于列表展示时过滤
            SysUser handleUser = sysUserService.getSysUserOwner(currentUser);
            forSave.setHandlerId(handleUser.getId());
            forSave.setHandlerName(handleUser.getUsername());
        }
        String desc = WorkOrderTemplate.generateDefaultDesc(forSave);
        forSave.setDescription(desc);

        forSave.setCreatorId(currentUser.getId());
        forSave.setCreatorName(ObjectUtils.ifNull(currentUser.getNickName(), currentUser.getUsername()));

        // 工单状态
        if (Objects.nonNull(forSave.getMaintainerId())) {
            // 若存在指派对象，则工单状态直接从【待受理状态】流转至【待处理状态】
            forSave.setStatus(WorkOrderStatus.PENDING.getCode());
        } else {
            // 若没有指派对象，则工单状态直接从【待受理状态】流转为【已受理状态】
            forSave.setStatus(WorkOrderStatus.ACCEPTED.getCode());
        }
        insert(forSave);
        return forSave;
    }
}
