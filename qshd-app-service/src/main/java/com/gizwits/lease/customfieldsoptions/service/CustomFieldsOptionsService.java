package com.gizwits.lease.customfieldsoptions.service;


import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.dustomfieldsoptions.entity.CustomFieldsOptions;

import java.util.List;

/**
 * @Title: UdeskCustomFieldsOptionsService
 * @Description: Udesk自定义字段
 * @Auther:
 * @Version: 1.0
 * @create 2020/7/14 15:13
 */
public interface CustomFieldsOptionsService extends IService<CustomFieldsOptions> {


    /**
     * Udesk自定义问题类型
     * @return
     */
    List<CustomFieldsOptions>  getAllCustomType();


}
