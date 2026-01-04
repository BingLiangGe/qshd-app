package com.gizwits.lease.meituan.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.constant.DeviceWorkStatus;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.device.entity.dto.*;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceLaunchAreaService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.meituan.dto.MeiTuanBatteryDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.DeviceExtCabinetService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.*;

@Slf4j
@RestController
@EnableSwagger2
@Api(description = "电池柜")
@RequestMapping("/meituan/cabinet")
public class MeituanDeviceCabinetController extends BaseController {


    @Autowired
    private DeviceService deviceService;
    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    private DeviceExtCabinetService deviceExtCabinetService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private ChinaAreaService chinaAreaService;
    @Autowired
    private DeviceLaunchAreaService deviceLaunchAreaService;


    @Autowired
    OrderBaseService orderBaseService;
    @Autowired
    private UserService userService;

    Logger logger = LoggerFactory.getLogger(MeituanDeviceCabinetController.class);

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询附近电池柜列表", consumes = "application/json")
    @PostMapping("/cabinetPosition")
    public ResponseObject<List<DeviceExtCabinetPositionDto>> cabinetPosition(@RequestBody @Valid RequestObject<DevicePositionQueryDto> requestObject) {
        if(requestObject.getAppKey().equals("meituan")){
            return success(deviceExtCabinetService.findByPosition(requestObject.getData()));
        }
        LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        return success();
    }
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询电池柜电池信息", consumes = "application/json")
    @PostMapping("/cabinetDoorList")
    public ResponseObject cabinetDoorList(@RequestBody @Valid RequestObject<DeviceExtCabinetDoorQueryDto> requestObject) {
        if(requestObject.getAppKey().equals("meituan")){
            Pageable<DeviceExtCabinetDoorQueryDto> queryDto =new Pageable<>();
            DeviceExtCabinetDoorQueryDto doorQueryDto = requestObject.getData();
            queryDto.setQuery(doorQueryDto);
            String sno = queryDto.getQuery().getSno();
            Device device = deviceService.selectById(sno);
            if (Objects.isNull(device)){
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_DONT_EXISTS);
            }
            if(device.getOnlineStatus().equals(DeviceWorkStatus.OFFLINE.getCode())){
                LeaseException.throwSystemException(LeaseExceEnums.DEVICE_OFFLINE);
            }
            Page<DeviceExtCabinetDoorDto> pageDoor = deviceExtCabinetDoorService.list(queryDto);
            return success(pageDoor.getRecords());
        }
        LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        return success();
    }
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询电柜详情", consumes = "application/json")
    @PostMapping("/cabinetInfo")
    public ResponseObject<DeviceExtCabinetDto> cabinetInfo(@RequestBody RequestObject<String> requestObject) {
        if(requestObject.getAppKey().equals("meituan")){
            return success(deviceExtCabinetService.getForApp(requestObject.getData()));
        }
        LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        return success();
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询同步电柜总数", consumes = "application/json")
    @PostMapping("/cabinetCoutn")
    public ResponseObject cabinetCoutn(@RequestBody RequestObject<DeviceCabinetCountDto> requestObject) {
        logger.info("美团-查询同步电柜总数tid={}"+requestObject.getData().getTid());
        Integer cabinetCoutn = requestObject.getData().getSyncContent();
        if(cabinetCoutn.equals(1)){
            return success(deviceService.selectCount(new EntityWrapper<Device>().eq("type",1)
                    .eq("is_deleted",0)));
        }else if(cabinetCoutn.equals(2)){
            return success(deviceService.selectCount(new EntityWrapper<Device>().eq("type",1)
                    .eq("is_deleted",0)));
        }else if(cabinetCoutn.equals(3)){
            return success(feeStandardService.selectCount(new EntityWrapper<FeeStandard>().eq("is_deleted",0)));
        }
        return success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询同步电柜分页列表", notes = "美团-查询同步电柜分页列表", consumes = "application/json")
    @RequestMapping(value = "/list", method = RequestMethod.POST)
    public ResponseObject list(@RequestBody @Valid RequestObject<DeviceCabinetListDto> requestObject) {
        DeviceCabinetListDto deviceCabinetListDto = requestObject.getData();
        Integer syncContent = deviceCabinetListDto.getSyncContent();
        String tid = deviceCabinetListDto.getTid();
        Integer mtMaxSize = deviceCabinetListDto.getMtMaxSize();
        String nextKey = deviceCabinetListDto.getNextKey();
        // 消除反斜杠
        if(Objects.nonNull(nextKey)){
            if(nextKey.indexOf("/") >= 0){
                nextKey = StringEscapeUtils.unescapeJavaScript(nextKey);
            }
        }

        Pagination pagination = null;
        log.info("nextKey={}",nextKey);
        if(Objects.isNull(nextKey) || nextKey.equals("")){
            pagination = new Pagination();
        }else {
            pagination = new Pagination();
            JSONObject object = (JSONObject) JSONObject.parse(nextKey);
            int total = Integer.valueOf(object.get("total").toString());
            int size =Integer.valueOf(object.get("size").toString());
//            int pages = Integer.valueOf(object.get("pages").toString());
            int current = Integer.valueOf(object.get("current").toString());
//            pagination = (Pagination) JSONObject.parse(nextKey);
            pagination.setTotal(total);
            pagination.setSize(size);
            pagination.setCurrent(current);
        }

        Pageable<Device> pageable = new Pageable<>();
        Device deviceQueryDto = pageable.getQuery();
        if(Objects.isNull(deviceQueryDto)){
            deviceQueryDto = new Device();
        }
        deviceQueryDto.setType(1);
        logger.info("美团-查询同步电柜分页列表tid={}",tid);


        log.info("pagination={}",pagination);
        if(Objects.nonNull(mtMaxSize)){
            pageable.setSize(mtMaxSize);
        }

        pageable.setCurrent(pagination.getCurrent());

        pageable.setQuery(deviceQueryDto);

        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        Integer total = 0;
        List<Device> list = null;
        List<FeeStandard> feeStandards = null;
        List<DeviceShowDto> deviceShowDtos = new ArrayList<>();
        Map<String,Object> map = new HashMap<>();
        if(syncContent.equals(2) || syncContent.equals(1)){
            total = deviceService.selectCount(new EntityWrapper<Device>().eq("type",1)
                    .eq("is_deleted",0));
            list = deviceService.selectList(new EntityWrapper<Device>().eq("type",1)
                    .eq("is_deleted",0).last("limit "+start+","+mtMaxSize));
            for(Device device : list){
                DeviceLaunchArea deviceLaunchArea = deviceLaunchAreaService.getLaunchAreaInfoById(device.getLaunchAreaId());
                String deviceCity =device.getCity();
                String deviceAddress = device.getLaunchAreaName();
                if (!ParamUtil.isNullOrEmptyOrZero(deviceLaunchArea)) {
                    deviceCity=deviceLaunchArea.getCity();
                    deviceAddress=deviceLaunchArea.getAddress();
                }
                ChinaArea chinaArea = chinaAreaService.selectOne(new EntityWrapper<ChinaArea>()
                        .eq("name",deviceCity));

                DeviceShowDto deviceShowDto = new DeviceShowDto();

                BeanUtils.copyProperties(device, deviceShowDto);

                //chinaArea判空，为空设置深圳市代码  2020-05-09
                if(Objects.nonNull(chinaArea)){
                    deviceShowDto.setCityId(chinaArea.getCode());
                }else{
                    deviceShowDto.setCityId(440300);
                }
                deviceShowDtos.add(deviceShowDto);

                 deviceShowDto.setAddress(deviceAddress);

            }
            map.put("list",deviceShowDtos);

        }else if(syncContent.equals(3)){
            total = feeStandardService.selectCount(new EntityWrapper<FeeStandard>().eq("is_deleted",0));
            feeStandards = feeStandardService.selectList(new EntityWrapper<FeeStandard>()
                    .eq("is_deleted",0).last("limit "+start+","+mtMaxSize));
            List<Map<String,Object>> mapList = new ArrayList<>();
            for(FeeStandard feeStandard : feeStandards){
                ChinaArea chinaArea = chinaAreaService.selectOne(new EntityWrapper<ChinaArea>()
                        .eq("name",feeStandard.getCity()));
                Map<String,Object> objectMap = new HashMap<>();
                objectMap.put("cityId",chinaArea.getCode());
                objectMap.put("cityName", feeStandard.getCity());
                mapList.add(objectMap);

            }
            map.put("list",mapList);
        }

        if(current*pagesize < total){
            pagination.setSize(pageable.getSize());
            pagination.setCurrent(pageable.getCurrent()+1);
            pagination.setTotal(total);
            nextKey = JSONObject.toJSONString(pagination);
        }else if(current*pagesize >= total){
            nextKey = "#";
        }else {
            nextKey = null;
        }
        if (Objects.isNull(pageable.getQuery())) {
            pageable.setQuery(new Device());
        }
        log.info("nextKey={}",nextKey);
        map.put("nextKey",nextKey);

        return success(map);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-换电柜电池仓信息批量查询", consumes = "application/json")
    @PostMapping("/doorsinfobatchquery")
    public ResponseObject doorsinfobatchquery(@RequestBody RequestObject<DeviceCabinetListDto> requestObject) {
        logger.info("美团-换电柜电池仓信息批量查询tid={}"+requestObject.getData().getTid());
        String[] arry = requestObject.getData().getCabinetSnos().split(",");
        List<Map<String,Object>> list = new ArrayList<>();
        for(String s : arry ){
            Device d = deviceService.selectById(s);
            DeviceExtCabinetDto deviceExtCabinetDto = deviceExtCabinetService.getForApp(s);

            Map<String,Object> map = new HashMap<>();
            map.put("cabinetSno",s);
            map.put("borrowBarValue",d.getBorrowBarValue());
            map.put("replaceableNum",deviceExtCabinetDto.getBorrowAvail());
            map.put("emptyNum",deviceExtCabinetDto.getRepayAvail());
            list.add(map);
        }
        DeviceCabinetReturnDto deviceCabinetReturnDto = new DeviceCabinetReturnDto();
        deviceCabinetReturnDto.setCabinetList(list);
        deviceCabinetReturnDto.setDoorList(new ArrayList<>());
        return success(deviceCabinetReturnDto);
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "美团-查询⽤户持有的电池信息", consumes = "application/json")
    @PostMapping("/mybatteryquery")
    public ResponseObject mybatteryquery(@RequestBody RequestObject<MeiTuanBatteryDto> requestObject) {
        logger.info("美团-查询⽤户持有的电池信息tid={}"+requestObject.getData().getTid());
        MeiTuanBatteryDto data = requestObject.getData();
        User user = userService.selectOne(new EntityWrapper<User>().eq("mt_driver_id", data.getMtDriverId()));
        OrderBase orderBase = orderBaseService.selectOne(new EntityWrapper<OrderBase>().eq("user_id", user.getId()).eq("order_status", OrderStatus.USING.getCode()));

        Map<String,Object> map = new HashMap<>();
        map.put("mtDriverId",data.getMtDriverId());

        if(Objects.nonNull(orderBase)){
            map.put("cabinetSn",orderBase.getSno());
            map.put("batteryTime",orderBase.getCtime().getTime()/1000);
            map.put("batterySno",orderBase.getBatterySn());
        } else {
            map.put("cabinetSn",null);
            map.put("batteryTime",null);
            map.put("batterySno",null);
        }
        map.put("battyModelDesc",null);
        List<Map<String,Object>> list = new ArrayList<>();
        if(Objects.nonNull(orderBase)){
            list.add(map);
        }
        DeviceMyBatteryDto deviceMyBatteryDto = new DeviceMyBatteryDto();
        deviceMyBatteryDto.setMtDriverId(data.getMtDriverId());
        deviceMyBatteryDto.setBrrowBatteryInfos(list);
        return success(deviceMyBatteryDto);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "电柜详情", consumes = "application/json")
    @PostMapping("/cabinet")
    public ResponseObject<DeviceExtCabinetDto> cabinet(@RequestBody RequestObject<String> requestObject) {
        return success(deviceExtCabinetService.getForApp(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "站点最近可用柜子", notes = "站点最近可用柜子", consumes = "application/json")
    @PostMapping("/latelyCabinet")
    public ResponseObject latelyCabinet(@RequestBody @Valid RequestObject<String> requestObject) {
        LatelyDeviceDto latelyDeviceDto = deviceService.latelyCabinet(requestObject.getData());
        return success(latelyDeviceDto);
    }

}
