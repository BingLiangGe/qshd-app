package com.gizwits.lease.stat.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.lease.dms.dto.IndexDataQueryDto;
import com.gizwits.lease.stat.entity.StatUserWidget;
import com.gizwits.lease.stat.vo.StatUserWidgetVo;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 设备订单看板数据统计表 服务类
 * </p>
 *
 * @author gagi
 * @since 2017-07-18
 */
public interface StatUserWidgetService extends IService<StatUserWidget> {

    void setDataForWidget(Date today);

    StatUserWidgetVo widget(SysUser currentUser, List<Integer> ids);

    JSONObject getDashBordFirst(IndexDataQueryDto indexDataQueryDto);

    JSONObject getDashBordSecond(IndexDataQueryDto indexDataQueryDto);

    /**
     * 下拉框数据
     * @return
     */
    HashMap<String,Object> dropdownBox();

    JSONArray getDashBordThird(IndexDataQueryDto indexDataQueryDto);

    JSONObject getDashBordFourth(IndexDataQueryDto indexDataQueryDto);

}
