package com.gizwits.lease.device.cabinet2.ota.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet.enums.OtaPackageStatus;
import com.gizwits.lease.cabinet.enums.OtapackageType;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.cabinet2.ota.dto.*;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaPackage;
import com.gizwits.lease.cabinet2ota.dao.OtaPackageDao;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRule;
import com.gizwits.lease.device.cabinet2.ota.service.OtaPackageService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.device.cabinet2.ota.service.OtaRuleService;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.google.gson.Gson;
import org.apache.catalina.connector.ClientAbortException;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.math.BigInteger;
import java.rmi.dgc.Lease;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 2.0 柜子ota 升级包记录表 服务实现类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-03-19
 */
@Service
public class OtaPackageServiceImpl extends ServiceImpl<OtaPackageDao, OtaPackage> implements OtaPackageService {

    Logger logger = LoggerFactory.getLogger (OtaPackageServiceImpl.class);

    @Autowired
    DeviceService deviceService;

    @Autowired
    OtaRuleService otaRuleService;

    @Autowired
    BoliweiCtrlService boliweiCtrlService;

    @Autowired
    DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    RedisService redisService;

    @Value("${spring.profiles}")
    public   String runEnv ;

    private void checkPreCreateOtaPackage(UploadOtaPackageDto otapackageDto){
        boolean isInputVersionCodeIsNum = false;
        try {
            Integer.parseInt(otapackageDto.getVersion ());
            isInputVersionCodeIsNum =  true;
        } catch (NumberFormatException e) {
            logger.info ("无法解析输入的版本号:"+new Gson ().toJson (otapackageDto));
        }

        if (!isInputVersionCodeIsNum){
            LeaseException.throwSystemException (LeaseExceEnums.CABINET_OTA_PACKAGE_VER_NUM_ERROR);
        }

        OtaPackage otaPackageCheck = getOtaPackageByVersionAndType (otapackageDto.getVersion (),otapackageDto.getType ());
        if (Objects.nonNull (otaPackageCheck)){
            LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_EXISTS);
        }

        OtaPackage lastOtaPackage = getLastOneOtaPackage (otapackageDto.getType ());
        if (Objects.nonNull (lastOtaPackage)){

            int otaPackageVerson;
            int uploadOtaPackageVersion;

            otaPackageVerson = Integer.valueOf (lastOtaPackage.getVersion ());
            uploadOtaPackageVersion=Integer.valueOf (otapackageDto.getVersion ());

            if (otaPackageVerson>uploadOtaPackageVersion){
                LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_VERSION);
            }
        }

        if (StringUtils.isEmpty (otapackageDto.getChecksum ())){
            LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_CHECKSUM_NULL);
        }
    }


    @Override
    public void preCreateOtaPackageCheck(UploadOtaPackageDto otapackageDto) {
        checkPreCreateOtaPackage (otapackageDto);
    }

    @Override
    public boolean createOtaPackage(UploadOtaPackageDto otapackageDto, MultipartFile otaFile) {
        checkPreCreateOtaPackage (otapackageDto);
      Date nowDate = new Date ();
//        String projectPath = this.getClass().getProtectionDomain().getCodeSource().getLocation().getPath();
        String projectPath = "/www/ota/package/";
        //获取跟目录
        File pathFile = new File (projectPath);
        if(!pathFile.exists()) pathFile.mkdirs ();
        String firmwarePath="";
        if (OtapackageType.CABINET_APK.getType ().equals (otapackageDto.getType ())){
            firmwarePath = "/apk/";
        } else if (OtapackageType.CABINET_FIRMWARE.getType ().equals (otapackageDto.getType ())){
            firmwarePath = "/cabinet/";
        }else if (OtapackageType.DOOR_FIRMWARE.getType ().equals (otapackageDto.getType ())){
            firmwarePath = "/door/";
        }else if (OtapackageType.FIRE_SYS_FIRMWARE.getType ().equals (otapackageDto.getType ())){
            firmwarePath = "/fireControl/";
        }else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType ().equals (otapackageDto.getType ())){
            firmwarePath = "/pump/";
        }else {
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERROR);
        }
        File upload = new File(pathFile.getAbsolutePath(),firmwarePath);
        if(!upload.exists()) upload.mkdirs();
        String otaFilePath=upload.getAbsolutePath();
        logger.info ("文件保存路径:{}",otaFilePath);

        // 判断文件是否为空
        if (!otaFile.isEmpty()) {
                String otaFileName = otaFile.getOriginalFilename ();
                String suffix = otaFileName.substring(otaFileName.lastIndexOf(".") + 1);
                if (OtapackageType.CABINET_APK.getType ().equals (otapackageDto.getType ())){
                    if (!"apk".equals (suffix)){
                        LeaseException.throwSystemException (LeaseExceEnums.OTAR_FIRE_ERRO);
                    }
                }else if (OtapackageType.DOOR_FIRMWARE.getType ().equals (otapackageDto.getType ())
                        ||OtapackageType.FIRE_SYS_FIRMWARE.getType ().equals (otapackageDto.getType ())
                        ||OtapackageType.CABINET_PUMP_FIRMWARE.getType ().equals (otapackageDto.getType ())){
                    if (!"bin".equals (suffix)){
                        LeaseException.throwSystemException (LeaseExceEnums.OTAR_FIRE_ERRO);
                    }
                }else if (OtapackageType.CABINET_FIRMWARE.getType ().equals (otapackageDto.getType ())){
                    if (!"zip".equals (suffix)){
                        LeaseException.throwSystemException (LeaseExceEnums.OTAR_FIRE_ERRO);
                    }
                }
//                SimpleDateFormat simpleDateFormat = new SimpleDateFormat ("yyyy-MM-dd HH:mm:ss");
//                String dateTimeStr = simpleDateFormat.format (nowDate).replace (" ","-");
//                dateTimeStr =dateTimeStr.replace (":","-");
                otaFilePath = otaFilePath +"/"+otaFile.getOriginalFilename();
                // 转存文件
            try {
                otaFile.transferTo(new File(otaFilePath));
            } catch (IOException e) {
                e.printStackTrace ( );
            }

        }

        String otaPackageHost = SysConfigUtils.get(CommonSystemConfig.class).getHostWithContext();
        String downLoadUrl = otaPackageHost+"/app/device/cabinet/ota/download";
        logger.info ("runEnv="+runEnv);
        if ("dev".equals (runEnv)){
            downLoadUrl = "http://test.qishilidian.com/device/cabinet/ota/package/download";
        }else if ("uat".equals (runEnv)){
            downLoadUrl = "http://uatend.qishilidian.com/device/cabinet/ota/package/download";
        }else if ("prod".equals (runEnv)){
            downLoadUrl = "http://backend.qishiyidian.com/device/cabinet/ota/package/download";
        }
        logger.info ("ota 包下载请求路径为:"+downLoadUrl);


        OtaPackage otaPackage = new OtaPackage ();  //保存升级包的信息
        otaPackage.setVersion (otapackageDto.getVersion ());
        otaPackage.setContent (otapackageDto.getComment ());
        otaPackage.setDownLoadUrl (downLoadUrl);
        otaPackage.setPath (otaFilePath);
        otaPackage.setCtime (nowDate);
        otaPackage.setUtime (nowDate);
        otaPackage.setName (otapackageDto.getName ());
        otaPackage.setType (otapackageDto.getType ());//0.柜子apk  1.单元仓固件2.消防固件3.系统固件4.水泵固件
        String checkSum = getOtaPackageCheckSum (otaPackage);
        if (!otapackageDto.getChecksum ().toLowerCase ().equals (checkSum)){
            LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_CHECKSUM_ERROR);
        }
        otaPackage.setCheckSum (checkSum);
      return   insert (otaPackage);



    }

    @Override
    public boolean deletedOtaPackage(List<Integer> packageIds) {
        boolean result = false;
        if (Objects.isNull (packageIds)){
            LeaseException.throwSystemException (LeaseExceEnums.PARAMS_ERROR);
        }
        EntityWrapper<OtaPackage> entityWrapper  =new EntityWrapper<> ();
        entityWrapper.in ("id",packageIds);
        OtaPackage updateOtaPackage = new OtaPackage ();
        updateOtaPackage.setIsDeleted (DeleteStatus.DELETED.getCode ());
        result=update (updateOtaPackage,entityWrapper);
        if (result){
            for (int i = 0; i <packageIds.size () ; i++) {
                Integer packageId = packageIds.get (i);
                List<OtaRule> otaRuleList = otaRuleService.getOtaRuleByPackageId (packageId);
                for (int j = 0; j <otaRuleList.size () ; j++) {
                    otaRuleList.get (j).setIsDeleted (DeleteStatus.DELETED.getCode ());
                }
                if (otaRuleList.size ()>0){
                    otaRuleService.updateBatchById (otaRuleList);
                }
            }

        }
        return   result;
    }

    @Override
    public OtaPackage getOtaPackageByVersionAndType(String version,Integer otaPackageType) {
        EntityWrapper<OtaPackage> entityWrapper  =new EntityWrapper<> ();
        entityWrapper.eq ("version",version)
                .eq ("type",otaPackageType)
        .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
        .orderBy ("ctime",false)
        ;
        return selectOne (entityWrapper);
    }

    @Override
    public OtaPackage getOtaPackageById(Integer packageId) {
        EntityWrapper<OtaPackage> entityWrapper  =new EntityWrapper<> ();
        entityWrapper.eq ("id",packageId)
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false)
        ;
        return selectOne (entityWrapper);
    }

    @Override
    public OtaPackage getLastOneOtaPackage(Integer otaPackageType) { //用于运营管理后端创建ota 升级包的时候，检索最后一个升级包用于判定升级包的版本是迭代升高的，不能低于已经存在的最新的升级包的版本
        EntityWrapper<OtaPackage> entityWrapper  =new EntityWrapper<> ();
        entityWrapper
                .eq ("type",otaPackageType)
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false)
                .last ("limit 1")
        ;
        return selectOne (entityWrapper);
    }

    @Override
    public List<OtaPackage> getOtaPackageByStatus(Integer otaPackageStatus) {
        EntityWrapper<OtaPackage> entityWrapper  =new EntityWrapper<> ();
        entityWrapper
                .eq ("status",otaPackageStatus)
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false)
        ;
        return selectList (entityWrapper);
    }

    @Override
    public OtaPackage getLastOneVerifyOtaPackage() {//用于规则上线之后判定柜子当前版本和已经验证通过的软件版本号，是否需要进行升级推送
        EntityWrapper<OtaPackage> entityWrapper  =new EntityWrapper<> ();
        entityWrapper.eq ("status",OtaPackageStatus.VERIFICATION.getStatus ())
                .eq ("is_deleted", DeleteStatus.NOT_DELETED.getCode ())
                .orderBy ("ctime",false)
                .last ("limit 1")
        ;
        return selectOne (entityWrapper);
    }

    //action: verify 代表开始验证，verifyOK 代表验证ok
    @Override
    public boolean verifyOtaPackage(OtaPackageVerifyDto otaPackageVerifyDto,String action) {
        boolean result = false;
        Device cabinetDevice = deviceService.getDeviceByMac (otaPackageVerifyDto.getCabinetMac ());
        OtaPackage otaPackage = getOtaPackageById (otaPackageVerifyDto.getOtaPackageId ());
        if (Objects.isNull (cabinetDevice)){
            LeaseException.throwSystemException (LeaseExceEnums.DEVICE_DONT_EXISTS);
        }
        if (Objects.isNull (otaPackage)){
            LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_DONT_EXISTS);
        }

        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (cabinetDevice);
        if (!isNewCabinet){
            LeaseException.throwSystemException (LeaseExceEnums.OLD_CABINET_NOT_SUPPORT_OTA);
        }

        if ("verify".equals (action)){
            OtaPackageUpgradeNoticeDto otaPackageUpgradeNoticeDto = new OtaPackageUpgradeNoticeDto ();
            otaPackageUpgradeNoticeDto.setOta_type (OtaPackageUpgradeNoticeDto.TYPE_CHECK_OTAPACKAGE);
            otaPackageUpgradeNoticeDto.setOtaPackageId (otaPackageVerifyDto.getOtaPackageId ());
            Device cabinetDevcie = new Device ();
            cabinetDevcie.setMac (otaPackageVerifyDto.getCabinetMac ());

            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.PUSH_OTA.getType ());
            remoteControllerAndrCabinetDto.setOtaPackageUpgradeNoticeDto (otaPackageUpgradeNoticeDto);
            result=   boliweiCtrlService.remoteControllerAndrCabinet(cabinetDevcie,remoteControllerAndrCabinetDto);


        }else if ("getVerifyResult".equals (action)){
            if (OtapackageType.CABINET_APK.getType ().equals (otaPackage.getType ())){//柜子launcher
                Integer deviceVersion = CabinetVersionUtils.getAndroidDevCodeVer (cabinetDevice.getVersion ());

                if (deviceVersion.equals (otaPackage.getVersion ())){
                    otaPackage.setStatus (OtaPackageStatus.VERIFICATION.getStatus ());
                    result=  updateById (otaPackage);
                }else{
                    LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_VERIFY_FAIL);
                }
            }else if (OtapackageType.DOOR_FIRMWARE.getType ().equals (otaPackage.getType ())){ //单元仓固件
                List<DeviceExtCabinetDoor> deviceExtCabinetDoorList = deviceExtCabinetDoorService.getDeviceExtCabinetDoorList (cabinetDevice.getMac ());
                for (int i = 0; i <deviceExtCabinetDoorList.size () ; i++) {
                    if (otaPackage.getVersion ().equals (String.valueOf (deviceExtCabinetDoorList.get (i).getVer ()))){
                        result=true;
                        break;
                    }
                }
            }else if (OtapackageType.FIRE_SYS_FIRMWARE.getType ().equals (otaPackage.getType ())){//消防固件
                    if (otaPackage.getVersion ().equals (String.valueOf (cabinetDevice.getFireDeviceVer ()))){
                        result=true;
                    }
            }else if (OtapackageType.CABINET_FIRMWARE.getType ().equals (otaPackage.getType ())){//android 系统固件

            }


        }

        return  result;
    }

    @Override
    public Page<OtaPackageInfoDto> pageList(Pageable<OtaPackageQueryDto> pageable) {
        OtaPackageQueryDto queryDto = pageable.getQuery();
        if (pageable.getCurrent() < 1) {
            pageable.setCurrent(1);
        }


        Integer current = pageable.getCurrent ();
        Integer pageSize = pageable.getSize ();

        EntityWrapper<OtaPackage> entityWrapper = new EntityWrapper<> ();
        entityWrapper.eq ("is_deleted",DeleteStatus.NOT_DELETED.getCode ())
        .orderBy ("ctime",false);

        if (Objects.nonNull (queryDto.getId ())){
            entityWrapper.like ("id",queryDto.getId ()+"");
        }
        if (!StringUtils.isEmpty (queryDto.getVersion ())){
            entityWrapper.like ("version",queryDto.getVersion ());
        }
        if (!StringUtils.isEmpty (queryDto.getName ())){
            entityWrapper.like ("name",queryDto.getName ());
        }
        if (Objects.nonNull(queryDto.getType ())){
            entityWrapper.like ("type",queryDto.getType ()+"");
        }

        if (Objects.nonNull (queryDto.getBeginTime ())&&Objects.nonNull (queryDto.getEndTime ())){
            entityWrapper.gt ("ctime",queryDto.getBeginTime ());
            entityWrapper.lt ("ctime",queryDto.getEndTime ());
        }

        Page<OtaPackage> page = new Page<> ();
        page.setSize (pageSize);
        page.setCurrent (current);

        List<OtaPackageInfoDto> recordsOtaPackage = new ArrayList<> ();
        Page<OtaPackage> result =  selectPage (page,entityWrapper);
        for (int i = 0; i <result.getRecords ().size () ; i++) {
            OtaPackage otaPackage = result.getRecords ().get (i);
            OtaPackageInfoDto otaPackageInfoDto = new OtaPackageInfoDto ();
            otaPackageInfoDto.setVersion (otaPackage.getVersion ());
            otaPackageInfoDto.setContent (otaPackage.getContent ());
            otaPackageInfoDto.setDownLoadUrl (otaPackage.getDownLoadUrl ());
            otaPackageInfoDto.setPath (otaPackage.getPath ());
            otaPackageInfoDto.setCtime (otaPackage.getCtime ());
            otaPackageInfoDto.setName (otaPackage.getName ());
            otaPackageInfoDto.setType (otaPackage.getType ());//0.柜子apk  1.单元仓固件2.消防固件3.系统固件
            otaPackageInfoDto.setCheckSum (otaPackage.getCheckSum ());
            otaPackageInfoDto.setId (otaPackage.getId ());
            otaPackageInfoDto.setStatus (otaPackage.getStatus ());

            if (queryDto.isDetail ()){
                Integer allAndroidCabinetCount = deviceService.getAndroidCabinetCount ();
                Integer updateSuccessCount = deviceService.getAndroidCabinetUpdateSuccessCount (Integer.valueOf (otaPackage.getVersion ()));
                otaPackageInfoDto.setCabinetCount (allAndroidCabinetCount);
                otaPackageInfoDto.setUpdateSuccessCabinetCount (updateSuccessCount);
                otaPackageInfoDto.setFailCabinetCount (allAndroidCabinetCount-updateSuccessCount);
            }
            recordsOtaPackage.add (otaPackageInfoDto);
        }
        Page<OtaPackageInfoDto> resultOtaPackageInfo = new Page<> ();
        resultOtaPackageInfo.setRecords (recordsOtaPackage);
        resultOtaPackageInfo.setSize (pageSize);
        resultOtaPackageInfo.setCurrent (current);
        resultOtaPackageInfo.setTotal (result.getTotal ());
       return resultOtaPackageInfo;


    }

    @Override
    public void downLoadOtaPackage(OtaPackageDownLoadDto otaPackageDto, HttpServletResponse response, String range) {

        Device device = deviceService.getDeviceByMac (otaPackageDto.getCabinet_mac ());
        if (Objects.isNull (device )){
            LeaseException.throwSystemException (LeaseExceEnums.DEVICE_DONT_EXISTS);
        }

        OtaPackage otaPackage = getOtaPackageByVersionAndType (otaPackageDto.getOta_version (),otaPackageDto.getOta_type ());

        if (Objects.isNull (otaPackage)){
            LeaseException.throwSystemException (LeaseExceEnums.OTAPACKAGE_DONT_EXISTS);

        }

            File otaPackageFile = new File (otaPackage.getPath ());
            if (otaPackageFile.exists ()){
                //开始下载位置
                long startByte = 0;
                //结束下载位置
                long endByte = otaPackageFile.length() - 1;
                //有range的话
                if (range != null && range.contains("bytes=") && range.contains("-")) {
                    range = range.substring(range.lastIndexOf("=") + 1).trim();
                    String ranges[] = range.split("-");
                    try {
                        //判断range的类型
                        if (ranges.length == 1) {
                            //类型一：bytes=-2343
                            if (range.startsWith("-")) {
                                endByte = Long.parseLong(ranges[0]);
                            }
                            //类型二：bytes=2343-
                            else if (range.endsWith("-")) {
                                startByte = Long.parseLong(ranges[0]);
                            }
                        }
                        //类型三：bytes=22-2343
                        else if (ranges.length == 2) {
                            startByte = Long.parseLong(ranges[0]);
                            endByte = Long.parseLong(ranges[1]);
                        }

                    } catch (NumberFormatException e) {
                        startByte = 0;
                        endByte = otaPackageFile.length() - 1;
                    }
                }


                long contentLength = endByte - startByte + 1;
                //文件名
                String fileName = otaPackageFile.getName();
                //文件类型
//        String contentType = request.getServletContext().getMimeType(fileName);
                //各种响应头设置
                //参考资料：https://www.ibm.com/developerworks/cn/java/joy-down/index.html
                //坑爹地方一：看代码
                response.setHeader("Accept-Ranges", "bytes");
                //坑爹地方二：http状态码要为206
                response.setStatus(response.SC_PARTIAL_CONTENT);
                response.setContentType("application/octet-stream");
                response.setHeader("Content-Type", "application/octet-stream");
                //这里文件名换你想要的，inline表示浏览器直接实用（我方便测试用的）
                //参考资料：http://hw1287789687.iteye.com/blog/2188500
                response.setHeader("Content-Disposition", "inline;filename="+fileName);
                response.setHeader("Content-Length", String.valueOf(contentLength));
                //坑爹地方三：Content-Range，格式为
                // [要下载的开始位置]-[结束位置]/[文件总大小]
                response.setHeader("Content-Range", "bytes " + startByte + "-" + endByte + "/" + otaPackageFile.length());

                BufferedOutputStream outputStream = null;
                RandomAccessFile randomAccessFile = null;
                //已传送数据大小
                long transmitted = 0;
                int count=0;
                try {
                    randomAccessFile = new RandomAccessFile(otaPackageFile, "r");
                    outputStream = new BufferedOutputStream (response.getOutputStream());
                    byte[] buff = new byte[4096*10];
                    int len = 0;
                    randomAccessFile.seek(startByte);

                    //坑爹地方四：判断是否到了最后不足4096（buff的length）个byte这个逻辑（(transmitted + len) <= contentLength）要放前面！！！！！！！！
                    //不然会会先读取randomAccessFile，造成后面读取位置出错，找了一天才发现问题所在
                    while ((transmitted + len) <= contentLength && (len = randomAccessFile.read(buff)) != -1) {
                        outputStream.write(buff, 0, len);
                        transmitted += len;
                        //停一下，方便测试，用的时候删了就行了
//                        Thread.sleep(10);
                        count++;
                    }
                    //处理不足buff.length部分
                    if (transmitted < contentLength) {
                        len = randomAccessFile.read(buff, 0, (int) (contentLength - transmitted));
                        outputStream.write(buff, 0, len);
                        transmitted += len;
                    }

                    outputStream.flush();
                    response.flushBuffer();
                    randomAccessFile.close();
                    logger.info ("下载完毕:" + startByte + "-" + endByte + ":" + transmitted);


                } catch (ClientAbortException e) {
                    logger.info ("用户停止下载:" + startByte + "-" + endByte + "：" + transmitted+"  count:"+count);
                    //捕获此异常表示拥护停止下载
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    try {
                        if (randomAccessFile != null) {
                            randomAccessFile.close();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

            }

    }

    @Override
    public String getOtaPackageCheckSum(OtaPackage otaPackage) {

        try {
            MessageDigest crypt = MessageDigest.getInstance("MD5");
            byte[] bytes = new byte[1024];
            int byteCount;
            FileInputStream fileInputStream = new FileInputStream (otaPackage.getPath ());

            while ((byteCount=fileInputStream.read (bytes))>0){
                crypt.update (bytes,0,byteCount);
            }
            BigInteger bigInteger =new BigInteger (1,crypt.digest ());

            String sha = bigInteger.toString (16);

            fileInputStream.close ();

            return  sha;

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace ( );
        } catch (FileNotFoundException e) {
            e.printStackTrace ( );
        } catch (IOException e) {
            e.printStackTrace ( );
        }
        return null;
    }
}
