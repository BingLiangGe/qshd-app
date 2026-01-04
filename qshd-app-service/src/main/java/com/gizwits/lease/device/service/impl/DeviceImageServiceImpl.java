package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.device.dao.DeviceImageDao;
import com.gizwits.lease.device.entity.DeviceImage;
import com.gizwits.lease.device.entity.dto.DeviceImageQueryDto;
import com.gizwits.lease.device.service.DeviceImageService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.util.FileUtils;
import com.gizwits.lease.util.PageUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Objects;


@Service
public class DeviceImageServiceImpl extends ServiceImpl<DeviceImageDao, DeviceImage> implements DeviceImageService {


    @Override
    public Page<DeviceImage> listPage(Pageable<DeviceImageQueryDto> queryDtoPageable) {
        DeviceImageQueryDto deviceImageQueryDto = queryDtoPageable.getQuery();
        EntityWrapper entityWrapper = new EntityWrapper();
        entityWrapper.eq("sno",deviceImageQueryDto.getSno());
        entityWrapper.orderBy("id",false);
        List<DeviceImage> list = selectList(entityWrapper);
        return PageUtil.buildPageData(queryDtoPageable,list,list.size());
    }

    @Override
    public boolean add(DeviceImageQueryDto deviceImageQueryDto,HttpServletRequest request,MultipartFile file) {
        DeviceImage deviceImage = null;
        if(Objects.nonNull(deviceImageQueryDto.getId())){
            deviceImage = selectOne(new EntityWrapper<DeviceImage>().eq("id",deviceImageQueryDto.getId()));
        }
//        MultipartFile file = deviceImageQueryDto.getFile();
        Boolean falg = false;
        String visit = null;
        if(Objects.nonNull(file)){
            String finame = file.getOriginalFilename();
            if (!finame.contains(".")) {
                LeaseException.throwSystemException(LeaseExceEnums.FILE_SUFFIX_ERROT);
            }
            String last = finame.substring(finame.lastIndexOf(".")+1);
            if (!last.equals("png")) {
                LeaseException.throwSystemException(LeaseExceEnums.FILE_SUFFIX_ERROT);
            }
            String localPath = SysConfigUtils.get(CommonSystemConfig.class).getDeviceImaPath();
            // 上传成功或者失败的提示
            visit = FileUtils.upload(file, localPath, file.getOriginalFilename());
            if (visit != null){
                falg = true;
            }
        }
        if(Objects.isNull(deviceImage)){
            deviceImage = new DeviceImage();
        }
        if(Objects.nonNull(deviceImageQueryDto.getSno())){
            deviceImage.setSno(deviceImageQueryDto.getSno());
        }
        if(Objects.nonNull(deviceImageQueryDto.getDescribe())){
            deviceImage.setDescribe(deviceImageQueryDto.getDescribe());
        }
        if(Objects.nonNull(deviceImageQueryDto.getImgName())){
            deviceImage.setImgName(deviceImageQueryDto.getImgName());
        }
        if(falg){
            StringBuffer url = request.getRequestURL();
            String tempContextUrl = url.delete(url.length() - request.getRequestURI().length(), url.length()).append("/").toString();
            deviceImage.setUrl(tempContextUrl+SysConfigUtils.get(CommonSystemConfig.class).getDeviceImaVisitPath()+visit);
        }

        falg = insertOrUpdate(deviceImage);

        return falg;

    }
}
