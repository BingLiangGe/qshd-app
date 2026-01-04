package com.gizwits.lease.activity.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.utils.PictureUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.activity.dao.ActivityDao;
import com.gizwits.lease.activity.entity.Activity;
import com.gizwits.lease.activity.service.ActivityService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.util.FileUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * @author jw
 * @since 2020-02-13
 */
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityDao, Activity> implements ActivityService {

    @Override
    public List<Activity> getAllActivity() {
        List<Activity> allActivity =  selectList(new EntityWrapper<Activity>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        return allActivity;
    }

    @Override
    public boolean add(HttpServletRequest request, MultipartFile file, String title, String urlTo, Integer status, Date begin_time, Date end_time) {
        String imgUrl = "";
        Boolean falg = false;
        String visit = null;
        if(file != null) {
            String filename = file.getOriginalFilename();
            //判断是否为限制文件类型
            if (!PictureUtils.checkFile(filename)) {
                //限制文件类型，
                throw new SystemException(SysExceptionEnum.PICTURE_SUFFIX_ERROR.getCode(), SysExceptionEnum.PICTURE_SUFFIX_ERROR.getMessage());
            }
            //限制文件大小
            long size = file.getSize();
            if (!PictureUtils.checkSize(size)) {
                throw new SystemException(SysExceptionEnum.PICTURE_OUT_OF_SIZE.getCode(), SysExceptionEnum.PICTURE_OUT_OF_SIZE.getMessage());
            }
            String localPath = SysConfigUtils.get(CommonSystemConfig.class).getActivityImgPath();
            // 上传成功或者失败的提示
            visit = FileUtils.upload(file, localPath, filename);
            if (visit != null){
                falg = true;
            }
        }
        if(falg){
            StringBuffer url = request.getRequestURL();
            String tempContextUrl = url.delete(url.length() - request.getRequestURI().length(), url.length()).append("/").toString();
            imgUrl = tempContextUrl+SysConfigUtils.get(CommonSystemConfig.class).getActivityImgVisitPath()+visit;

            Activity activity = new Activity();
            activity.setTitle(title);
            activity.setPicture(imgUrl);
            activity.setUrl(urlTo);
            activity.setStatus(status);
            activity.setBeginTime(begin_time);
            activity.setEndTime(end_time);
            activity.setCtime(new Date());
            activity.setUtime(new Date());
            activity.setSysUserId(1);
            activity.setSysUserName("初始化");
            insert(activity);
            return true;
        }else{
            return false;
        }
    }
}
