package com.gizwits.boot.sys.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.dto.SysRoleForAddDto;
import com.gizwits.boot.dto.SysRoleForDetailDto;
import com.gizwits.boot.dto.SysRoleForListDto;
import com.gizwits.boot.dto.SysRoleForPullDto;
import com.gizwits.boot.dto.SysRoleForQueryDto;
import com.gizwits.boot.sys.entity.SysPermission;
import com.gizwits.boot.sys.entity.SysRole;
import com.gizwits.boot.sys.service.SysRoleService;
import com.gizwits.boot.sys.service.SysUserService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;

/**
 * <p>
 * 系统角色表 前端控制器
 * </p>
 *
 * @author rongmc
 * @since 2017-06-20
 */
@RestController
@RequestMapping("/sys/sysRole")
public class SysRoleController extends BaseController {

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysUserService sysUserService;


    @GetMapping("/add")
    public ResponseObject<List<SysPermission>> add() {
        return success(sysUserService.getPermissionByUserId(sysUserService.getCurrentUser().getId()));
    }

    @PostMapping(value = "/add")
    public ResponseObject add(@RequestBody @Valid RequestObject<SysRoleForAddDto> requestObject) {
        sysRoleService.add(requestObject.getData());
        return success();
    }

    @PostMapping(value = "/getListByPage")
    public ResponseObject<Page<SysRoleForListDto>> getListByPage(@RequestBody @Valid RequestObject<Pageable<SysRoleForQueryDto>> requestObject) {
        return success(sysRoleService.getListByPage(requestObject.getData()));
    }

    @PostMapping("/detail")
    public ResponseObject<SysRoleForDetailDto> detail(@RequestBody RequestObject<Integer> requestObject) {
        return success(sysRoleService.detail(requestObject.getData()));
    }

    @PostMapping(value = "/update")
    public ResponseObject update(@RequestBody @Valid RequestObject<SysRoleForAddDto> requestObject) {
        sysRoleService.update(requestObject.getData());
        return success();
    }

    @PostMapping(value = "/delete")
    public ResponseObject<String > delete(@RequestBody RequestObject<List<Integer>> requestObject) {
        return success(sysRoleService.delete(requestObject.getData()));
    }

    @PostMapping("/pull")
    public ResponseObject<List<SysRoleForPullDto>> pull(@RequestBody RequestObject<String> body) {
        List<SysRole> roles = sysRoleService.getCreatedRolesBySysUserId(sysUserService.resolveOwnerAccessableUserIds(sysUserService.getCurrentUserOwner()));
        List<SysRoleForPullDto> sysRoleForPullDtos = new LinkedList<>();
        if (CollectionUtils.isNotEmpty(roles)) {
            roles.forEach(role -> sysRoleForPullDtos.add(new SysRoleForPullDto(role)));
        }
        return success(sysRoleForPullDtos);
    }
}
