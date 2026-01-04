package com.gizwits.lease.china.service.impl;

import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.china.entity.ChinaArea;
import com.gizwits.lease.china.dao.ChinaAreaDao;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.lease.china.entity.china.dto.AreaDto;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * <p>
 * 全国省市行政编码表 服务实现类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-15
 */
@Service
public class ChinaAreaServiceImpl extends ServiceImpl<ChinaAreaDao, ChinaArea> implements ChinaAreaService {
	
    @Override
    public List<AreaDto> getAreas(Integer code) {
        EntityWrapper<ChinaArea> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("parent_code",code);
        List<AreaDto> areaDtos = new ArrayList<>();
        List<ChinaArea> chinaAreaList =  selectList(entityWrapper);
        for(ChinaArea area:chinaAreaList){
            AreaDto areaDto = new AreaDto();
            String name = area.getName();
            areaDto.setName(name);
            areaDto.setCode(area.getCode());
            areaDtos.add(areaDto);
        }
        return areaDtos;
    }

    public Integer getCodeByCode(Integer code){
        EntityWrapper<ChinaArea> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("parent_code",code);
        return selectOne(entityWrapper).getCode();
    }

    public ChinaArea getAreaByName(String name, String parentName){
        EntityWrapper<ChinaArea> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("name",name).eq("parent_name",parentName);
        return selectOne(entityWrapper);
    }

    /**
     * code = 0表示获取省份和直辖市
     * 随机生成省份，城市
     *
     * @param code
     * @return
     */
    @Override
    public AreaDto getArea(Integer code) {
        Random random = new Random();
        List<AreaDto> list = getAreas(code);
        AreaDto areaDto = null;
        if (!ParamUtil.isNullOrEmptyOrZero(list)) {
            areaDto = list.get(random.nextInt(list.size()));
        }
        return areaDto;
    }

    @Override
    public ChinaArea getAreaByName(String name) {
        EntityWrapper<ChinaArea> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("name",name);
        return selectOne(entityWrapper);
    }
}
