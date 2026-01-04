package com.gizwits.lease.device.service;

import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.DeviceImage;
import com.gizwits.lease.device.entity.dto.DeviceImageQueryDto;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;


public interface DeviceImageService extends IService<DeviceImage> {

    Page<DeviceImage> listPage(Pageable<DeviceImageQueryDto> queryDtoPageable);

    boolean add(DeviceImageQueryDto deviceImageQueryDto,HttpServletRequest request,MultipartFile files);
}
