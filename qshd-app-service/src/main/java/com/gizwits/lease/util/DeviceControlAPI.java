package com.gizwits.lease.util;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.enums.CommandLogType;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.enums.OrderType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.model.dto.DeviceHistoricalTrackDto;
import com.gizwits.lease.order.dto.SendCommadDto;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.entity.OrderBaseCommandLog;
import com.gizwits.lease.order.service.IOrderBaseCommandLogService;
import com.gizwits.lease.order.service.OrderBaseService;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.model.HttpRespObject;
import com.gizwits.boot.utils.HttpUtil;
import com.gizwits.boot.utils.MD5Kit;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.model.DeviceAddressModel;
import com.gizwits.lease.model.DeviceLocationGpsModel;
import com.gizwits.lease.model.LocationPoint;
import com.gizwits.lease.model.MapDataEntity;
import com.gizwits.lease.model.PlatformAccessToken;
import com.gizwits.lease.model.Position;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.redis.RedisService;

/**
 * Created by zhl on 2017/2/10.
 */
@Component
public class DeviceControlAPI {

    private static RedisService redisService;


    private  static  OrderBaseService orderBaseService;


    private  static IOrderBaseCommandLogService orderBaseCommandLogService;

    @Autowired(required = true)
    public void setRedisService(RedisService redisService) {
        DeviceControlAPI.redisService = redisService;
    }

    @Autowired(required = true)
    public void setOrderBaseService(OrderBaseService orderBaseService) {
        DeviceControlAPI.orderBaseService = orderBaseService;
    }

    @Autowired(required = true)
    public void setIOrderBaseCommandLogService(IOrderBaseCommandLogService orderBaseCommandLogService) {
        DeviceControlAPI.orderBaseCommandLogService = orderBaseCommandLogService;
    }

    private static Logger logger = LoggerFactory.getLogger("LEASE_LOG");

    /**
     * 高德地图经纬度URL
     */
    private static String GD_GET_COORDINATE_URL = "https://apilocate.amap.com/position?accesstype=0&imei={imei}&cdma=0&bts={mcc},{mnc},{lac1},{cellid1},{signal1}&nearbts={mcc},{mnc},{lac2},{cellid2},{signal2}{|}{mcc},{mnc},{lac3},{cellid3},{signal3}&output=json&key=";

    private static String GD_DISTANCE_CALCULATE = "https://restapi.amap.com/v3/distance";
    private static String GD_GEOCODE_REGEO = "https://restapi.amap.com/v3/geocode/regeo";

    /**
     * 获取平台access_token的url
     */
    public static String platformAccessToken = "https://enterpriseapi.gizwits.com/v1/products/PRODUCTKEY/access_token";

    /**
     * 机智云用户request_token
     */
    public static String GizwitsUserToken = "https://api.gizwits.com/app/request_token";


    public static String REMOTECONTROL = "https://enterpriseapi.gizwits.com/v1/products/PRODUCTKEY/devices/{did}/control";


    public static String GETADDRESSURL = "https://enterpriseapi.gizwits.com/dataapi/location/bs/dids/v1?product_key={productKey}&dids={dids}";

    public static String GETGPSPROTOCALURL = "https://enterpriseapi.gizwits.com/dataapi/location/gps/dids/v1?product_key={productKey}&dids={dids}";

    //http://enterpriseapi.gizwits.com/dataapi/location/gps/raw/

    //public static String DATAAPI_LOCATION_GPS_V1 = "http://enterpriseapi.gizwits.com/dataapi/location/gps/v1?product_key={product_key}&did={did}&start_time={start_time}&end_time={end_time}&coordinates={coordinates}";
    public static String DATAAPI_LOCATION_GPS_V1 = "https://enterpriseapi.gizwits.com/dataapi/location/gps/kv/{did}?product_key={product_key}&start={start}&end={end}&skip={skip}&limit={limit}&sort={sort}";
    //TODO 获取机智云电池设备历史坐标数据 2018-9-3 09:56:29 fzr

    public static String HISTORICALTRACK = "https://enterpriseapi.gizwits.com/dataapi/location/gps/raw/{did}?start={start}&end={end}&skip={skip}&limit={limit}&product_key={product_key}";
    /**
     * productKey      Product Key
     * did             Device Id
     * start_time      Start timestamp, great than, in seconds.
     * end_time        End timestamp, less or equal than, in seconds. 'end' must greater than 'start', and the time frame between 'start' and 'end' must less than 2 days.
     * coordinates    "baidu"|"gaode"|"google"
     */
    public static String GETGPSDEVICEHISTORICAL = "https://enterpriseapi.gizwits.com/dataapi/location/gps/v1?product_key={productKey}&did={dids}&start_time={start_time}&end_time={end_time}&coordinates={coordinates}";

    /**
     * 获取机智云UserToken
     *
     * @param productKey
     * @return
     */
    public static String getGizwitsUserToken(String productKey, boolean isForce){
        Product productEntity = JSONObject.parseObject(redisService.getProductData(productKey), Product.class);
        if (productEntity == null) {
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }

        String userToken = redisService.getGizwitsUserToken(productKey);
        if (!StringUtils.isBlank(userToken)&&!isForce) {//不为空
            return userToken;
        }

        Map headers = new HashedMap();
        headers.put("X-Gizwits-Application-Id", productEntity.getGizwitsAppId());
        headers.put("X-Gizwits-Application-Auth", MD5Kit.encode(productEntity.getGizwitsAppId() + productEntity.getGizwitsAppSecret()).toLowerCase());

        HttpRespObject rs = HttpUtil.sendPost(GizwitsUserToken, "", headers);
        JSONObject jsonObject = JSON.parseObject(rs.getContent().toString());
        if (jsonObject.containsKey("error_code") || jsonObject.getIntValue("error_code") == 5003
                || jsonObject.getIntValue("error_code") == 5004 || jsonObject.getIntValue("error_code") == 5005
                || jsonObject.getIntValue("error_code") == 5009 || jsonObject.getIntValue("error_code") == 5011) {
            rs = HttpUtil.sendPost(GizwitsUserToken, null, headers);
            jsonObject = JSON.parseObject(rs.getContent().toString());

            if (jsonObject.containsKey("error_code") || jsonObject.getIntValue("error_code") == 5003
                    || jsonObject.getIntValue("error_code") == 5004 || jsonObject.getIntValue("error_code") == 5005
                    || jsonObject.getIntValue("error_code") == 5009 || jsonObject.getIntValue("error_code") == 5011) {
                return null;
            }
        }
        redisService.cacheGizwitsUserToken(productKey, jsonObject.getString("token"), 50 * 60L);//机智云返回token的有效期是1小时,此处缓存50分钟
        return jsonObject.getString("token");
    }

    /**
     * 根据不同的Key,加载AccessToken
     *
     * @param productKey
     * @return
     */
    public static String getPlatformAccessToken(String productKey) {

        Product productEntity = JSONObject.parseObject(redisService.getProductData(productKey), Product.class);
        if (productEntity == null) {
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }

        String gizwitsAccessToken = redisService.getGizwitsAccessTokenPrefix(productKey);
        if (!StringUtils.isBlank(gizwitsAccessToken)) {//不为空
            return gizwitsAccessToken;
        }


        JSONObject jsonParam = new JSONObject();
        jsonParam.put("enterprise_id", productEntity.getGizwitsEnterpriseId());
        jsonParam.put("enterprise_secret", productEntity.getGizwitsEnterpriseSecret());
        jsonParam.put("product_secret", productEntity.getGizwitsProductSecret());

        HttpRespObject rs = HttpUtil.sendPost(platformAccessToken.replace("PRODUCTKEY", productEntity.getGizwitsProductKey()), jsonParam.toString(), null);
        JSONObject jsonObject = JSON.parseObject(rs.getContent().toString());

        if (jsonObject.containsKey("error_code") || jsonObject.getIntValue("error_code") == 5003
                || jsonObject.getIntValue("error_code") == 5004 || jsonObject.getIntValue("error_code") == 5005
                || jsonObject.getIntValue("error_code") == 5009 || jsonObject.getIntValue("error_code") == 5011) {

            rs = HttpUtil.sendPost(platformAccessToken.replace("PRODUCTKEY", productKey), jsonParam.toString(), null);
            jsonObject = JSON.parseObject(rs.getContent().toString());

            if (jsonObject.containsKey("error_code") || jsonObject.getIntValue("error_code") == 5003
                    || jsonObject.getIntValue("error_code") == 5004 || jsonObject.getIntValue("error_code") == 5005
                    || jsonObject.getIntValue("error_code") == 5009 || jsonObject.getIntValue("error_code") == 5011) {
                return null;
            }
        }
        PlatformAccessToken accessToken = PlatformAccessToken.fromJson(rs.getContent());
        //缓存AccessToken
        redisService.cacheGizwitsAccessToken(productKey, accessToken.getToken(), 5 * 24 * 60 * 60L);
        return accessToken.getToken();
    }

    /**
     * 设备控制（透传）
     */
    public static boolean remoteControlRaw(String productKey, String did, String raw,SendCommadDto sendCommadDto) {
        byte[] rawBytes = raw.getBytes();
        List<Byte> rawList = new LinkedList<>();
        // 拼接上05，为啥？别问我，云端文档也没有说明，但就是拼上了才正常
        rawList.add((byte) 0X05);
        for (byte b:rawBytes) {
            rawList.add(b);
        }
        return remoteControl(productKey, did, rawList.toArray(new Byte[rawList.size()]),sendCommadDto);
    }

    /**
     * 设备控制（数据点）
     */
    public static boolean remoteControl(String productKey, String did, JSONObject attrs, SendCommadDto sendCommadDto) {
        return remoteControl(productKey, did, (Object) attrs,sendCommadDto);
    }

    /**
     * 设备控制
     */
    private static boolean remoteControl(String productKey, String did, Object data, SendCommadDto sendCommadDto) {
        String accessToken = getPlatformAccessToken(productKey);
        if (StringUtils.isBlank(accessToken)) {
            logger.error("===> 控制设备失败!!!获取平台AccessToken失败,productKey[" + productKey + "]");
            return false;
        }

        JSONObject jsonParam = new JSONObject();
        if(data instanceof Byte[]){
            Byte[] raw = (Byte[]) data;
            logger.info("=====device control content(raw): " + Arrays.toString(raw));
            jsonParam.put("raw", raw);
        }else if(data instanceof JSONObject) {
            JSONObject attrs = (JSONObject) data;
            logger.info("=====device control content(attrs): " + attrs.toJSONString());
            jsonParam.put("attrs", attrs);
        }
        JSONObject jsonObject=null;
        HttpRespObject rs=null;
        try {
            rs= HttpUtil.sendPost(REMOTECONTROL.replace("PRODUCTKEY", productKey).replace("{did}", did), jsonParam.toString(),
                    getHeaders(accessToken));
            logger.warn("发送给机智云控制命令返回:{}",JSONObject.toJSONString(rs));

        }catch (Exception exception){
            logger.info("发送给机智云控制命令，机智云返回失败exception jsonObject:"+jsonObject);
            sendCommandFailToGizwitsCloud (sendCommadDto,rs);
            exception.printStackTrace ();
           if (Objects.nonNull (sendCommadDto)){
               return true;
           }

        }


        if (Objects.isNull(rs)){
            logger.info("发送给机智云控制命令，机智云返回失败=rs:"+rs);
            sendCommandFailToGizwitsCloud (sendCommadDto,rs);
            if (Objects.nonNull (sendCommadDto)){
                return true;
            }else{
                return  false;
            }
        }
        jsonObject = JSON.parseObject(rs.getContent().toString());
        if (Objects.isNull(jsonObject)){
            logger.info("发送给机智云控制命令，机智云返回失败=jsonObject:"+jsonObject);
            sendCommandFailToGizwitsCloud (sendCommadDto,rs);
            return  false;
        }


        if (jsonObject.containsKey("error_code")) {
            if (jsonObject.getIntValue("error_code") == 5009 || jsonObject.getIntValue("error_code") == 5011) {
                redisService.removeGizwitsAccessToken(productKey);//Token失效,从缓存中清除
                rs = HttpUtil.sendPost(REMOTECONTROL.replace("PRODUCTKEY", productKey).replace("{did}", did), jsonParam.toString(),
                        getHeaders(getPlatformAccessToken(productKey)));
            }else if (jsonObject.getIntValue("error_code") == 5305 || jsonObject.getString ("error_message").contains ("offline")){//设备离线了
                if(Objects.nonNull(sendCommadDto)){
                    OrderBase orderBaseForBorrow= sendCommadDto.getOrderBase ();
                    if (Objects.nonNull (orderBaseForBorrow))
                    if (SendCommadDto.BORROW_ORDER==sendCommadDto.getOrderType ()){
                        orderBaseForBorrow.setRemark (OrderAbnormalReason.SEND_ORDER_CMD_FAIL_DEV_OFFLINE.getDescription ());
                        String originReason = orderBaseForBorrow.getCommand ()+"--"+OrderAbnormalReason.SEND_ORDER_CMD_FAIL_DEV_OFFLINE.getDescription ();
                        if (originReason.length()>=700){
                            originReason=  originReason.substring(originReason.length()-700,originReason.length());
                        }
                        orderBaseForBorrow.setCommand (originReason);
                        orderBaseService.updateById (orderBaseForBorrow);
                    }
                }
            }
        }

        if (rs.isSuccess()) {
            return true;
        } else {
            logger.warn("===> Eapi error: "+rs.getContent());
            sendCommandFailToGizwitsCloud (sendCommadDto,rs);

            return false;
        }
    }

    /**
     * 订单过程中如果给机智云发送指令失败的时候记录消息发送失败
     * @param sendCommadDto
     */
    public static void sendCommandFailToGizwitsCloud(SendCommadDto sendCommadDto,HttpRespObject response){
        if (Objects.nonNull (sendCommadDto)){
            OrderBase orderBase= sendCommadDto.getOrderBase ();
            String orderType = sendCommadDto.getOrderType ();
            String cabinetMac = sendCommadDto.getCabintMac ();
            if (Objects.nonNull (orderBase)){
                String dateTime =   new SimpleDateFormat ("yyyy-MM-dd HH:mm:ss").format(new Date());
                orderBase.setRemark (OrderAbnormalReason.SEND_ORDER_CMD_FAIL.getDescription ());

                String originReason = orderBase.getCommand ()+dateTime+orderType+":"+cabinetMac+":网络异常,下单失败!";
                if (originReason.length()>=600){
                    originReason=  originReason.substring(originReason.length()-600,originReason.length());
                }
                orderBase.setCommand (originReason);
                logger.error ("orderBaseService="+orderBaseService+"   orderBase="+orderBase);
                orderBaseService.updateById (orderBase);

                try {
                    OrderBaseCommandLog commandLog = new OrderBaseCommandLog();
                    commandLog.setCtime(new Date());
                    commandLog.setOrderNo(orderBase.getOrderNo ());
                    commandLog.setOrderType("发送指令给机智云");
                    commandLog.setCabinetMac(cabinetMac);
                    if (Objects.isNull (response)){

                    }else{
                        String dataInfo = response.getContent ().toString ();
                        if (dataInfo.length ()>250){
                            dataInfo.substring (0,250);
                        }
                        commandLog.setDataInfo(dataInfo);
                    }

                    orderBaseCommandLogService.insert(commandLog);
                } catch (Exception ex) {
                    logger.error("日志自定义异常：{}", ex.getMessage());
                }


            }
        }


    }

    public static boolean remoteControl(String productKey, String did, String command,SendCommadDto sendCommadDto) {
        return remoteControl(productKey, did, JSONObject.parseObject(command),sendCommadDto);
    }

    /**
     * 获取设备实时状态
     *
     * @param did
     * @param gizwitsAppId
     * @return
     */
    public static String deviceNowTimeData(String did, String gizwitsAppId) {
        String result = "";
        Map<String, String> headers = new HashMap<String, String>();
        headers.put("X-Gizwits-Application-Id", gizwitsAppId);

        String url = "http://api.gizwits.com/app/devdata/" + did + "/latest";
        HttpRespObject httpRespObject = HttpUtil.sendGet(url,
                headers);
        if (!httpRespObject.isSuccess()) {
            logger.info("访问失败" + httpRespObject.getStatusCode());
        } else {
            result = httpRespObject.getContent().toString();
        }
        logger.info("机智云获取设备信息:" + result);
        return result;
    }

    /**
     * 下发设备状态查询指令,设备在2s内通过Netty上报所有的数据点
     *
     * @param did
     * @param productKey
     * @param username
     * @return
     */

    public static boolean sendDataQueryCommand(String did, String productKey, String username) {
        Product productEntity = JSONObject.parseObject(redisService.getProductData(productKey), Product.class);
        if (productEntity == null) {
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return false;
        }

        String result = "";
        Map<String, String> headers = new HashMap<String, String>();
        //  TODO:      需要修改
        headers.put("X-Gizwits-Application-Id", productEntity.getGizwitsAppId());
        headers.put("X-Gizwits-User-token", getGizwitsUserToken(productKey,true));

        String url = "http://api.gizwits.com/app/control/" + did;
        HttpRespObject httpRespObject = HttpUtil.sendPost(url, "{\"raw\": [5,255,255,255,255]}",
                headers);
        if (!httpRespObject.isSuccess()) {
            logger.info("访问失败" + httpRespObject.getStatusCode());
            return false;
        } else {

            return true;
        }
    }

    public static boolean sendDataQueryCommand(String did, String productKey) {
        String accessToken = getPlatformAccessToken(productKey);
        if (StringUtils.isBlank(accessToken)) {
            logger.error("===> 控制设备失败!!!获取平台AccessToken失败,productKey[" + productKey + "]");
            return false;
        }

        HttpRespObject rs = HttpUtil.sendPost(REMOTECONTROL.replace("PRODUCTKEY", productKey).replace("{did}", did), "{\"raw\": [18,255,255,255,255]}",
                getHeaders(accessToken));
        JSONObject jsonObject = JSON.parseObject(rs.getContent().toString());

        if (jsonObject.containsKey("error_code")) {
            if (jsonObject.getIntValue("error_code") == 5009 || jsonObject.getIntValue("error_code") == 5011) {
                redisService.removeGizwitsAccessToken(productKey);//Token失效,从缓存中清除
                rs = HttpUtil.sendPost(REMOTECONTROL.replace("PRODUCTKEY", productKey).replace("{did}", did), "{\"raw\": [18,255,255,255,255]}",
                        getHeaders(getPlatformAccessToken(productKey)));
            }
        }

        if (rs.isSuccess()) {

            return true;
        } else {
            return false;
        }
    }

    /**
     * 单数据点设备控制
     *
     * @param productKey
     * @param did
     * @param key
     * @param value
     * @return
     */
    public static boolean remoteControl(String productKey, String did, String key, Object value,SendCommadDto sendCommadDto) {
        if (StringUtils.isBlank(productKey) || StringUtils.isBlank(did) || StringUtils.isBlank(key) || StringUtils.isBlank(value.toString())) {
            logger.error("====> 传递参数错误,控制设备失败,productKey[" + productKey + "] did[" + did + "] key[" + key + "] value[" + value.toString() + "]");
            return false;
        }
        JSONObject attrs = new JSONObject();
        attrs.put(key, value);
        return remoteControl(productKey, did, attrs,sendCommadDto);
    }

    /**
     * 获取设备的经纬度信息
     *
     * @param productKey
     * @param did
     * @return
     */
    public static DeviceAddressModel getDeviceAddress(String productKey, String did) {
        String productInfo = redisService.getProductData(productKey);
        if (ParamUtil.isNullOrEmptyOrZero(productInfo)){
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }
        Product productEntity = JSONObject.parseObject(productInfo, Product.class);
        if (productEntity == null) {
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }

        Map<String, String> header = new HashMap<String, String>();
        header.put("X-Gizwits-ProductKey", productKey);
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        header.put("X-Gizwits-Timestamp", timestamp);
        header.put("X-Gizwits-Signature", MD5Kit.encode(productEntity.getGizwitsProductSecret() + timestamp).toLowerCase());


        HttpRespObject rs = HttpUtil.sendGet(GETADDRESSURL.replace("{productKey}", productKey).replace("{dids}", did), header);
        logger.info("===机智云获取设备位置结果code:{},content:{}====",rs.getStatusCode()+"",rs.getContent().toString());
        if (rs.getStatusCode() == 200) {
            if(rs.getContent().toString().equals("{}")){
                return null;
            }
            JSONArray jsonArray = JSON.parseArray(rs.getContent().toString());
            if (jsonArray != null && jsonArray.size() > 0) {
                JSONObject jsonObject1 = JSON.parseObject(jsonArray.get(0).toString());
                if (jsonObject1 != null) {
                    String provinceStr = jsonObject1.getString("province");
                    String cityStr = jsonObject1.getString("city");
                    String districtStr = jsonObject1.getString("district");
                    String roadStr = jsonObject1.getString("road");
                    String streetStr = jsonObject1.getString("street");
                    BigDecimal longitude = jsonObject1.getBigDecimal("longitude");
                    BigDecimal latitude = jsonObject1.getBigDecimal("latitude");
                    String address = provinceStr + cityStr + districtStr + roadStr + streetStr;

                    DeviceAddressModel deviceAddressDTO = new DeviceAddressModel(address, longitude, latitude);
                    deviceAddressDTO.setProvince(provinceStr);
                    deviceAddressDTO.setCity(cityStr);
                    deviceAddressDTO.setRoad(roadStr);
                    return deviceAddressDTO;
                }
            }
        }
        return null;
    }

    /**
     * 获取定位地址
     *
     * @param productKey
     * @param did
     * @return
     */
    public static DeviceLocationGpsModel getDeviceGpsLocation(String productKey, String did, String startTime, String endTime, String sort, String skip, String limit) {
        String productInfo = redisService.getProductData(productKey);
        if (ParamUtil.isNullOrEmptyOrZero(productInfo)){
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }
        Product productEntity = JSONObject.parseObject(productInfo, Product.class);
        if (productEntity == null) {
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }

        Map<String, String> header = new HashMap<String, String>();
        header.put("X-Gizwits-ProductKey", productKey);
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        header.put("X-Gizwits-Timestamp", timestamp);
        header.put("X-Gizwits-Signature", MD5Kit.encode(productEntity.getGizwitsProductSecret() + timestamp).toLowerCase());

        String url = DATAAPI_LOCATION_GPS_V1.replace("{product_key}", productKey)
                .replace("{did}", did)
                .replace("{start}", startTime)
                .replace("{end}", endTime)
                .replace("{skip}", skip)
                .replace("{limit}", limit)
                .replace("{sort}", sort);
        logger.info("===机智云获取GPS定位URL:{},Header:{}====",url, header);
        HttpRespObject rs = HttpUtil.sendGet(url, header);
        logger.info("===机智云获取GPS定位结果code:{},content:{}====",rs.getStatusCode()+"",rs.getContent().toString());
        DeviceLocationGpsModel result = new DeviceLocationGpsModel();
        if (rs.getStatusCode() == 200) {
            if(rs.getContent().toString().equals("{}")){
                return null;
            }
            result = JSON.parseObject(rs.getContent().toString(), DeviceLocationGpsModel.class);
        }else{
            result.setResult(rs.getStatusCode());
            result.setMsg(rs.getContent().toString());
        }
        return result;
    }


    /**
     * 获取设备的经纬度信息
     *
     * @param productKey
     * @param did
     * @return
     */
    public static DeviceAddressModel getDeviceGpsStandardProtocol(String productKey, String did) {
        String productInfo = redisService.getProductData(productKey);
        if (ParamUtil.isNullOrEmptyOrZero(productInfo)){
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }
        Product productEntity = JSONObject.parseObject(productInfo, Product.class);
        if (productEntity == null) {
            logger.error("===> 系统中不存在productKey[" + productKey + "]的产品信息");
            return null;
        }

        Map<String, String> header = new HashMap<String, String>();
        header.put("X-Gizwits-ProductKey", productKey);
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        header.put("X-Gizwits-Timestamp", timestamp);
        header.put("X-Gizwits-Signature", MD5Kit.encode(productEntity.getGizwitsProductSecret() + timestamp).toLowerCase());


        HttpRespObject rs = HttpUtil.sendGet(GETGPSPROTOCALURL.replace("{productKey}", productKey).replace("{dids}", did), header);
        logger.info("===机智云获取GPS标准协议结果code:{},content:{}====",rs.getStatusCode()+"",rs.getContent().toString());
        if (rs.getStatusCode() == 200) {
            if(rs.getContent().toString().equals("{}")){
                return null;
            }
            JSONArray jsonArray = JSON.parseArray(rs.getContent().toString());
            if (jsonArray != null && jsonArray.size() > 0) {
                JSONObject jsonObject1 = JSON.parseObject(jsonArray.get(0).toString());
                if (jsonObject1 != null && jsonObject1.containsKey("payload")) {
                    String payload = jsonObject1.getString("payload");
                    byte[] decode = Base64Utils.decode(payload.getBytes());
                    //logger.warn("base64解密：{},{}",decode,new String(decode));
                    Position position = GeoUtil.getPositionFromGpsStandardProtocol(decode);
                    //logger.info("转换计算结果：{}",position);
                    if (position != null) {
                        position = GeoUtil.gps84_To_Gcj02(position.getLatitude(), position.getLongitude());
                        //logger.info("gps84_To_Gcj02：{}",position);
                        if (position == null) return null;
                        return regeo(position.getLongitude(), position.getLatitude());
                    }
                }
            }
        }
        return null;
    }

    /**
     * 根据高德接口获取经纬度及详细地址信息
     *
     * @param mapDataEntity
     * @return
     */
    public static DeviceAddressModel getDeviceAddressByGDMap(MapDataEntity mapDataEntity) {
        try {
            String url = GD_GET_COORDINATE_URL.replace("{imei}", mapDataEntity.getImei()).replace("{mcc}", mapDataEntity.getMcc()).replace("{mnc}", mapDataEntity.getMnc()).replace("{lac1}", mapDataEntity.getLac1()).replace("{cellid1}", mapDataEntity.getCellid1()).replace("{signal1}", mapDataEntity.getRssi1()).replace("{lac2}", mapDataEntity.getLac2()).replace("{cellid2}", mapDataEntity.getCellid2()).replace("{signal2}", mapDataEntity.getRssi2()).replace("{lac3}", mapDataEntity.getLac3()).replace("{cellid3}", mapDataEntity.getCellid3()).replace("{signal3}", mapDataEntity.getRssi3()).replace("{|}", java.net.URLEncoder.encode("|", "GBK")) + SysConfigUtils.get(CommonSystemConfig.class).getGDMapLocationKey();
            String rs = HttpUtil.executeGet(url);
            logger.info("====高德地图获取,,调用高德返回结果:{}======"+rs);
            JSONObject jsonObject = JSON.parseObject(rs);
            if (jsonObject.getBoolean("status") && jsonObject.get("result") != null) {
                JSONObject result = JSONObject.parseObject(jsonObject.get("result").toString());
                DeviceAddressModel deviceAddressModel = new DeviceAddressModel();
                deviceAddressModel.setAddress(result.getString("desc"));
                deviceAddressModel.setCountry(result.getString("country"));
                deviceAddressModel.setProvince(result.getString("province"));
                deviceAddressModel.setCity(result.getString("city"));
                deviceAddressModel.setCityCode(result.getString("citycode"));
                deviceAddressModel.setAdcode(result.getString("adcode"));
                deviceAddressModel.setRoad(result.getString("road"));
                if(result.containsKey("location")){
                    String[] location = result.getString("location").split(",");
                    deviceAddressModel.setLongitude(new BigDecimal(location[0]));
                    deviceAddressModel.setLatitude(new BigDecimal(location[1]));
                    return deviceAddressModel;
                }
                return null;
            } else {
                return null;
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Long calculatePointDistance(LocationPoint sourcePoint, LocationPoint targetPoint){
        if(Objects.isNull(sourcePoint) || Objects.isNull(targetPoint)){
            logger.error("======获取两点位置出错,参数出现空值===");
            return null;
        }

        StringBuffer sb = new StringBuffer(GD_DISTANCE_CALCULATE);
        sb.append("?").append("origins=").append(sourcePoint.getLongitude()).append(",").append(sourcePoint.getLatitude()).append("&");
        sb.append("destination=").append(targetPoint.getLongitude()).append(",").append(targetPoint.getLatitude()).append("&");
        sb.append("output=json").append("&");
        sb.append("key=").append(SysConfigUtils.get(CommonSystemConfig.class).getGDMapWebApiKey());

        String rs = HttpUtil.executeGet(sb.toString());
        logger.info("====高德地图计算两点位置,,调用高德返回结果:{}======"+rs);
        if(StringUtils.isNotBlank(rs)){
            JSONObject jsonObject = JSON.parseObject(rs);
            if(jsonObject.containsKey("status") && jsonObject.getInteger("status").equals(1)
                    && jsonObject.containsKey("info") && jsonObject.getString("info").equals("OK")){
                JSONArray jsonArray = jsonObject.getJSONArray("results");
                if(Objects.nonNull(jsonArray)&&jsonArray.size()>0){
                    JSONObject resultJson = jsonArray.getJSONObject(0);
                    if(Objects.nonNull(resultJson) && resultJson.containsKey("distance")){
                        return resultJson.getLong("distance");
                    }
                }
            }
        }

        return null;
    }

    public static DeviceAddressModel regeo(Double longitude, Double latitude){
        if(Objects.isNull(longitude) || Objects.isNull(latitude)){
            logger.error("======获取逆地理编码出错,参数出现空值===");
            return null;
        }

        BigDecimal lg = new BigDecimal(longitude).setScale(6, BigDecimal.ROUND_HALF_UP);
        BigDecimal lt = new BigDecimal(latitude).setScale(6, BigDecimal.ROUND_HALF_UP);
        logger.warn("lg:{},lt:{}----{},{}", lg, lt, lt, lg);

        StringBuffer sb = new StringBuffer(GD_GEOCODE_REGEO);
        sb.append("?").append("location=").append(lg).append(",").append(lt).append("&");
        sb.append("output=json").append("&");
        sb.append("key=").append(SysConfigUtils.get(CommonSystemConfig.class).getGDMapWebApiKey());

        String rs = HttpUtil.executeGet(sb.toString());
        logger.info("====高德地图计算两点位置,,调用高德返回结果:{}======"+rs);
        if(StringUtils.isNotBlank(rs)){
            JSONObject jsonObject = JSON.parseObject(rs);
            if(jsonObject.containsKey("status") && jsonObject.getInteger("status").equals(1)
                    && jsonObject.containsKey("info") && jsonObject.getString("info").equals("OK")){
                JSONObject regeocode = jsonObject.getJSONObject("regeocode");
                if(Objects.nonNull(regeocode)){
                    JSONObject addressComponent = regeocode.getJSONObject("addressComponent");
                    DeviceAddressModel model = new DeviceAddressModel();
                    model.setLongitude(lg);
                    model.setLatitude(lt);
                    model.setAddress(regeocode.getString("formatted_address"));
                    if (Objects.nonNull(addressComponent)) {
                        model.setCountry(addressComponent.getString("country"));
                        model.setProvince(addressComponent.getString("province"));
                        model.setCity(addressComponent.getString("city"));
                        model.setCityCode(addressComponent.getString("citycode"));
                        model.setAdcode(addressComponent.getString("adcode"));
                        model.setRoad(addressComponent.getString("township"));
                    }
                    return model;
                }
            }
        }

        return null;
    }

    /**
     * 获取电池历史轨迹
     * @param did
     * @param showTime
     * @param productKey
     * @param productSecret
     * @return
     */
    public static List<DeviceHistoricalTrackDto> getHistoricalTrack(String did,Long showTime,String productKey,String productSecret,Date date){
        Calendar cal=Calendar.getInstance();
        String st = null;
        if(date != null){
            cal.setTime(date);
        }
        st = getSecondTimestampTwo(new Date());

//        cal.add(Calendar.DATE,day);
//        Date time=DateUtil.getDayStartTime(cal.getTime());
        Map<String,String> header = new HashMap<>();
        header.put("X-Gizwits-ProductKey",productKey);
        header.put("X-Gizwits-Timestamp",st);
        header.put("X-Gizwits-Signature", MD5Kit.encode(productSecret+st).toLowerCase());
        HttpRespObject rs = HttpUtil.sendGet(HISTORICALTRACK.replace("{did}", did)
                .replace("{start}", String.valueOf(showTime))
                .replace("{end}", st)
                .replace("{skip}", "0")
                .replace("{limit}", "1000")
                .replace("{product_key}", productKey), header);
        JSONObject jsonObject = JSONObject.parseObject(rs.getContent().toString());
        logger.info("===机智云获取电池轨迹标准协议结果code:{},content:{}====",rs.getStatusCode()+"",rs.getContent().toString());
        if(Objects.nonNull(jsonObject) && !jsonObject.containsKey("data")){
            LeaseException.throwSystemException(LeaseExceEnums.BATTERY_TRAJECTORY_HAS_NO_DATA);
        }
        Object strJson = jsonObject.get("data");
        JSONArray jsonArray = JSONArray.parseArray(strJson.toString());
        List<DeviceHistoricalTrackDto> list = new ArrayList<>();
        //未超过记录时间
        Long nts = 0L;
        for(int i = 0 ; i<jsonArray.size() ;i++){
            DeviceHistoricalTrackDto deviceHistoricalTrackDto = new DeviceHistoricalTrackDto();
            JSONObject jsonObject1 = (JSONObject) jsonArray.get(i);
            String payload = jsonObject1.getString("payload");
            String ctime = jsonObject1.getString("created_at");
            byte[] decode = Base64Utils.decode(payload.getBytes());
            Position position = GeoUtil.getPositionFromGpsStandardProtocol(decode);
            //当前记录时间
            Long ts = Long.valueOf(ctime);
            deviceHistoricalTrackDto.setCtime(Long.valueOf(ts));
            boolean isTrue = true;
            if(position != null){
//                if(i == 0){
//                    nts = ts;
//                    isTrue = true;
//                }else if(nts - ts > 300){
//                    isTrue = true;
//                    nts = ts;
//                }
                if(isTrue){
                    position = GeoUtil.gps84_To_Gcj02(position.getLatitude(), position.getLongitude());
                    if(position != null && position.getLatitude() != null && position.getLongitude() != null){
                        deviceHistoricalTrackDto.setLatitude(position.getLatitude());
                        deviceHistoricalTrackDto.setLongitude(position.getLongitude());
                        list.add(deviceHistoricalTrackDto);
                    }
                }
            }else{
                LeaseException.throwSystemException(LeaseExceEnums.BATTERY_TRAJECTORY_HAS_NO_DATA);
            }
        }
        return list;
    }



    /**
     * 拼装请求头
     *
     * @param accessToken
     * @return
     */
    public static Map<String, String> getHeaders(String accessToken) {
        Map<String, String> header = new HashMap<String, String>();
        header.put("Accept", "application/json");
        header.put("authorization", "token " + accessToken);

        return header;
    }

    /**
     * 获取精确到秒的时间戳
     * @param date
     * @return
     */
    public static String getSecondTimestampTwo(Date date){
        if (null == date) {
            return "";
        }
        String timestamp = String.valueOf(date.getTime()/1000);
        return timestamp;
    }

    public static void main(String[] args) {
        List<DeviceHistoricalTrackDto> list =DeviceControlAPI.getHistoricalTrack("3kcacs7sYJDx6FcRuNzAMQ",604800l,"7245c275e5f445d8beb4d51175828561","6f095be0267a477a8db155aa8b965bc4",null);
        for(DeviceHistoricalTrackDto deviceHistoricalTrackDto :list){
            System.out.println("时间戳");
            System.out.println(deviceHistoricalTrackDto.getCtime());
            System.out.println("纬度");
            System.out.println(deviceHistoricalTrackDto.getLatitude());
            System.out.println("经度");
            System.out.println(deviceHistoricalTrackDto.getLongitude());
        }
        System.out.println(list.size());
    }
}
