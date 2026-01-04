package com.gizwits.boot.sys.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.PageDto;
import com.gizwits.boot.dto.SysConfigForUpdateDto;
import com.gizwits.boot.sys.entity.SysConfig;
import com.gizwits.boot.sys.service.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Date;

/**
 * <p>
 * 系统配置表,用来动态添加常量配置 前端控制器
 * </p>
 *
 * @author rongmc
 * @since 2017-06-20
 */
@RestController
@RequestMapping("/sys/sysConfig")
public class SysConfigController extends BaseController {

    @Autowired
    private SysConfigService sysConfigService;

    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public ResponseObject add(@RequestBody @Valid RequestObject<SysConfig> requestObject) {

        SysConfig sysConfig = requestObject.getData();
        sysConfig.setCtime(new Date());
        sysConfig.setUtime(new Date());
        sysConfigService.insert(sysConfig);
        return success();
    }

    @RequestMapping(value = "/getListByPage", method = RequestMethod.POST)
    public ResponseObject<Page<SysConfig>> getListByPage(@RequestBody @Valid RequestObject<PageDto> requestObject) {

        PageDto pageDto = requestObject.getData();
        Page<SysConfig> selectPage = sysConfigService.getListByPage(pageDto);
        return success(selectPage);
    }

    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public ResponseObject<Boolean> update(@RequestBody RequestObject<SysConfigForUpdateDto> requestObject) {

        return success(sysConfigService.update(requestObject.getData()));
    }

    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public ResponseObject<Boolean> delete(@RequestBody @Valid RequestObject<Integer> requestObject) {

        return success(sysConfigService.deleteById(requestObject.getData()));
    }

}
