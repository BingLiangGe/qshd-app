package com.gizwits.lease.activity.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.activity.entity.Activity;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * @author jw
 * @since 2020-02-13
 */
public interface ActivityService extends IService<Activity> {

    List<Activity> getAllActivity();

    boolean add (HttpServletRequest request, MultipartFile file, String title, String url, Integer status, Date begin_time, Date end_time);

}
