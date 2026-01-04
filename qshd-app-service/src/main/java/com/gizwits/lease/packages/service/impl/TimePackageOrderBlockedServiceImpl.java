package com.gizwits.lease.packages.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.entity.FeeStandardGive;
import com.gizwits.lease.fee.entity.FeeStandardPromotion;
import com.gizwits.lease.fee.service.FeeStandardGiveService;
import com.gizwits.lease.fee.service.FeeStandardPromotionService;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.dao.TimePackageOrderBlockedDao;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.dto.*;
import com.gizwits.lease.packages.entity.SysConfPackage;
import com.gizwits.lease.packages.entity.TimePackageBlocked;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.SysConfPackageService;
import com.gizwits.lease.packages.service.TimePackageOrderBlockedService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.product.service.ProductService;
import com.gizwits.lease.user.entity.TestUser;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.TestUserService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.utils.CalendarUtils;
import com.gizwits.lease.utils.TimeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 月卡冻结 服务实现类
 * </p>
 *
 * @author zsy
 * @since 2018-12-28
 */
@Service
@Slf4j
public class TimePackageOrderBlockedServiceImpl extends ServiceImpl<TimePackageOrderBlockedDao, TimePackageBlocked> implements TimePackageOrderBlockedService {

    @Override
    public TimePackageBlocked getTimePackageBlocked(Integer userId, String city) {
        return selectOne(new EntityWrapper<TimePackageBlocked>()
                .eq("user_id",userId)
//                .eq("activity_id",activityId)
                .like("city",city)
                .eq("is_blocked",PackageBlockedType.BLOCKED.getCode())
                .last("limit 1")
        );
    }

    @Override
    public Integer getCount(Integer userId, Integer activityId, String city) {
        return selectCount(new EntityWrapper<TimePackageBlocked>()
                .eq("user_id",userId)
                .eq("activity_id",activityId)
                .like("city",city)
        );
    }

    @Override
    public TimePackageBlocked getBlocked(Integer userId,String province,String city) {
        Wrapper<TimePackageBlocked> wrapper = new EntityWrapper<>();
        wrapper.eq("user_id",userId).eq("is_blocked",PackageBlockedType.BLOCKED.getCode());
        return selectOne(AreaUtil.wrapLike(wrapper, province, city)
                .orderBy("ctime",false).last("limit 1")
        );
    }
}
