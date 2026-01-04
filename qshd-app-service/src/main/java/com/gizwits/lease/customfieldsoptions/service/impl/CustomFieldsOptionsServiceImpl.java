package com.gizwits.lease.customfieldsoptions.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.HttpUtil;
import com.gizwits.lease.customfieldsoptions.dao.CustomFieldsOptionsDao;
import com.gizwits.lease.customfieldsoptions.service.CustomFieldsOptionsService;
import com.gizwits.lease.dustomfieldsoptions.entity.CustomFieldsOptions;
import com.gizwits.lease.questionrecord.entity.QuestionRecord;
import com.gizwits.lease.util.UUIDUtils;
import com.gizwits.lease.utils.DateUtil;
import com.gizwits.lease.utils.sh256.SHA256Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Title: UdeskCustomFieldsOptionsServiceImpl
 * @Description:
 * @Auther:
 * @Version: 1.0
 * @create 2020/7/14 15:15
 */
@Service
public class CustomFieldsOptionsServiceImpl extends ServiceImpl<CustomFieldsOptionsDao, CustomFieldsOptions> implements CustomFieldsOptionsService {

    @Override
    public List<CustomFieldsOptions> getAllCustomType() {
        List<CustomFieldsOptions> allCustomAllType = selectList(new EntityWrapper<CustomFieldsOptions>().eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
        return allCustomAllType;
    }
}