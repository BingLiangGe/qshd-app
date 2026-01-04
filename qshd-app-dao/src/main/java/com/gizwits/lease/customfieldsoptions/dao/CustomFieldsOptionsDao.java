package com.gizwits.lease.customfieldsoptions.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.dustomfieldsoptions.entity.CustomFieldsOptions;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Title: CustomFieldsOptionsDao
 * @Description: udesk自定义字段options值选项
 * @Auther: geliangbin
 * @Version: 1.0
 * @create 2020/7/14 14:48
 */
public interface CustomFieldsOptionsDao extends BaseMapper<CustomFieldsOptions> {

    /**
     * 批量插入
     * @param list
     * @return
     */
    int insertBatch(@Param("list") List list);
}
