package com.gizwits.lease.device.cabinet2.ota.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.cabinet2.ota.dto.*;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaPackage;
import com.baomidou.mybatisplus.service.IService;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * 2.0 柜子ota 升级包记录表 服务类
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-03-19
 */
public interface OtaPackageService extends IService<OtaPackage> {

    /**
     * 创建升级包之前先进行升级包的校验
     * @param otapackageDto
     * @return
     */
    void preCreateOtaPackageCheck(UploadOtaPackageDto otapackageDto);

     boolean createOtaPackage(UploadOtaPackageDto otapackageDto, MultipartFile file);

     boolean deletedOtaPackage(List<Integer> packageIds);

    OtaPackage getOtaPackageByVersionAndType(String version,Integer otaPackageType);

     OtaPackage getOtaPackageById(Integer packageId);

     Page<OtaPackageInfoDto> pageList(Pageable<OtaPackageQueryDto> pageable);

    void downLoadOtaPackage(OtaPackageDownLoadDto otaPackageDto, HttpServletResponse response, String range);

    String getOtaPackageCheckSum(OtaPackage otaPackage);

    //获取最后一个升级包的
    OtaPackage getLastOneOtaPackage(Integer otaPackageType);// OtapackageType.java

    List<OtaPackage> getOtaPackageByStatus(Integer otaPackageStatus);


    // //action: verify 代表开始验证，verifyOK 代表验证ok
    boolean verifyOtaPackage(OtaPackageVerifyDto otaPackageVerifyDto,String action);

    OtaPackage getLastOneVerifyOtaPackage();

}
