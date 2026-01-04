package com.gizwits.boot.sys.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.PermissionTypeEnum;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.JwtAuthenticationDto;
import com.gizwits.boot.dto.LoginDto;
import com.gizwits.boot.dto.MenuDto;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.dto.SysRoleForDetailDto;
import com.gizwits.boot.dto.SysRoleForPullDto;
import com.gizwits.boot.dto.SysUserForAddDto;
import com.gizwits.boot.dto.SysUserForAddPageDto;
import com.gizwits.boot.dto.SysUserForDetailDto;
import com.gizwits.boot.dto.SysUserForListDto;
import com.gizwits.boot.dto.SysUserForQueryDto;
import com.gizwits.boot.dto.SysUserForUpdateDto;
import com.gizwits.boot.dto.SysUserForUpdatePwdDto;
import com.gizwits.boot.dto.SysUserForgetPasswordDto;
import com.gizwits.boot.dto.SysUserPersonalInfoUpdateDto;
import com.gizwits.boot.enums.SysUserStatus;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysPermission;
import com.gizwits.boot.sys.entity.SysRole;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserToRole;
import com.gizwits.boot.sys.entity.SysVersion;
import com.gizwits.boot.sys.service.SysPermissionService;
import com.gizwits.boot.sys.service.SysRoleService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.sys.service.SysUserToRoleService;
import com.gizwits.boot.sys.service.SysVersionService;
import com.gizwits.boot.utils.PasswordUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 系统用户表 前端控制器
 * </p>
 *
 * @author rongmc
 * @since 2017-06-20
 */
@RestController
@RequestMapping("/sys/sysUser")
public class SysUserController extends BaseController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private SysUserToRoleService sysUserToRoleService;

    @Autowired
    private SysPermissionService sysPermissionService;

    @Autowired
    private SysRoleService sysRoleService;

    @Autowired
    private SysVersionService sysVersionService;

    @GetMapping("/add")
    public ResponseObject<SysUserForAddPageDto> add() {

        List<SysRole> roles = sysRoleService.getCreatedRolesBySysUserId(sysUserService.getCurrentUser().getId());
        List<SysRoleForPullDto> sysRoleForPullDtos = new LinkedList<>();
        if (CollectionUtils.isNotEmpty(roles)) {
            roles.forEach(role -> sysRoleForPullDtos.add(new SysRoleForPullDto(role)));
        }
        SysUserForAddPageDto result = new SysUserForAddPageDto();
        result.setRoles(sysRoleForPullDtos);
        result.initStatus(SysUserStatus.values());
        return success(result);
    }

    @PostMapping(value = "/add")
    public ResponseObject add(@RequestBody @Valid RequestObject<SysUserForAddDto> requestObject) {

        sysUserService.add(requestObject.getData());
        return success();

    }

    @PostMapping(value = "/getListByPage")
    public ResponseObject<Page<SysUserForListDto>> getListByPage(@RequestBody @Valid RequestObject<Pageable<SysUserForQueryDto>> requestObject) {

        Page<SysUserForListDto> selectPage = sysUserService.getListByPage(requestObject.getData());
        return success(selectPage);
    }

    @PostMapping("/resetPwd")
    public ResponseObject resetPassword(@RequestBody @Valid RequestObject<SysUserForUpdatePwdDto> requestObject) {

        SysUserForUpdatePwdDto dto = requestObject.getData();
        SysUser current = sysUserService.getCurrentUser();
        if (!PasswordUtil.verify(dto.getOldPassword(), current.getPassword())) {
            throw new SystemException(SysExceptionEnum.ILLEGAL_USER_PASSWORD.getCode(), SysExceptionEnum.ILLEGAL_USER_PASSWORD.getMessage());
        }
        current.setPassword(PasswordUtil.generate(dto.getNewPassword()));
        current.setUtime(new Date());
        sysUserService.updateById(current);
        return success();
    }

    @PostMapping("/update")
    public ResponseObject update(@RequestBody @Valid RequestObject<SysUserForUpdateDto> requestObject) {

        return success(sysUserService.update(requestObject.getData()));
    }

    @PostMapping("/updateInfoPersonal")
    public ResponseObject updateInfoPersonal(@RequestBody @Valid RequestObject<SysUserPersonalInfoUpdateDto> requestObject) {

        return success(sysUserService.updateInfoPersonal(requestObject.getData()));
    }

    @PostMapping("/detail")
    public ResponseObject<SysUserForDetailDto> detail(@RequestBody RequestObject<Integer> requestObject) {

        return success(sysUserService.detail(requestObject.getData()));
    }

    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public ResponseObject<String> delete(@RequestBody @Valid RequestObject<List<Integer>> requestObject) {

        return success(sysUserService.delete(requestObject.getData()));
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ResponseObject<JwtAuthenticationDto> login(@RequestBody @Valid RequestObject<LoginDto> requestObject) {

        LoginDto loginDto = requestObject.getData();
        JwtAuthenticationDto tokenDto = sysUserService.login(loginDto);
        return success(tokenDto);
    }

    @RequestMapping(value = "/menu", method = RequestMethod.POST)
    public ResponseObject<List<MenuDto>> menu() {

        SysUser current = sysUserService.getCurrentUser();
        List<Integer> roleIds =
                sysUserToRoleService.getSysUserToRoleListByUserId(current.getId()).stream()
                        .map(SysUserToRole::getId).collect(Collectors.toList());
        List<Integer> permissionIds = null;
        if (roleIds.contains(sysRoleService.getSuperManagerRoleId())) {
            // AEP1.4需求：管理员只显示系统管理和产品管理
            SysPermission sysManage =
                    sysPermissionService.selectOne(new EntityWrapper<SysPermission>().eq("permission_name", "系统管理"));
            SysPermission productManage =
                    sysPermissionService.selectOne(new EntityWrapper<SysPermission>().eq("permission_name", "产品管理"));
            if (sysManage != null && productManage != null) {
                permissionIds = new ArrayList<>();
                permissionIds.add(sysManage.getId());
                permissionIds.add(productManage.getId());
                List<SysPermission> childPermission = sysPermissionService
                        .selectList(new EntityWrapper<SysPermission>().in("p_permission_id", permissionIds));
                permissionIds.addAll(childPermission.stream().map(SysPermission::getId).collect(Collectors.toList()));
            }
        }
        if (permissionIds == null) {
            permissionIds = sysUserToRoleService.getPermissionsByUserId(current.getId());
        }
        //根据权限ID查询权限
        List<MenuDto> menuDtos = sysPermissionService.getSysPermissionListByIdsAndType(
                permissionIds, PermissionTypeEnum.NAVIGATION_MENU.getKey());
        return success(menuDtos);
    }

    @RequestMapping(value = "/userDetailInfo", method = RequestMethod.POST)
    public ResponseObject<SysUserForDetailDto> userDetailInfo() {

        SysUser user = sysUserService.getCurrentUser();
        SysUserForDetailDto result = sysUserService.detail(user.getId());
        if (Objects.nonNull(result)) {
            result.setRoles(sysRoleService.selectBatchIds(result.getRoleIds()).stream().map(SysRoleForDetailDto::new).collect(Collectors.toList()));
            if (CollectionUtils.isNotEmpty(result.getRoles())) {
                result.setShareBenefitType(result.getRoles().stream().map(SysRoleForDetailDto::getShareBenefitType).collect(Collectors.toList()));
            }
            List<SysPermission> permissionList = sysUserService.getPermissionByUserId(user.getId());
            //由于只有admin和admin新建账号会记录与版本的对应关系，因此非admin建立的用户需要追溯到admin建立的roleId去判断
            List<SysVersion> versionList = sysVersionService.getVersionsByRoleIds(result.getRoleIds());
            result.setPermissions(sysVersionService.mergePermissionVersion(permissionList, versionList));
        }
        return success(result);
    }

    @RequestMapping(value = "/permissionTree", method = RequestMethod.POST)
    public ResponseObject<List<MenuDto>> permissionTree(@RequestBody @Valid RequestObject<Integer> requestObject) {

        Integer parentPermissionId = requestObject.getData();
        SysUser current = sysUserService.getCurrentUser();
        //根据权限ID查询权限
        List<MenuDto> menuDtos = sysPermissionService.getSysPermissionListByIdsAndPPermissionId(
                sysUserToRoleService.getPermissionsByUserId(current.getId()), parentPermissionId);
        return success(menuDtos);
    }

    @RequestMapping(value = "/messageAuthenticationCode", method = RequestMethod.POST)
    public ResponseObject messageAuthenticationCode(@RequestBody @Valid RequestObject<String> requestObject) {

        sysUserService.JudgeByMessage(requestObject.getData());
        return success();
    }

    @RequestMapping(value = "/forgetPassword", method = RequestMethod.POST)
    public ResponseObject forgetPassword(@RequestBody @Valid RequestObject<SysUserForgetPasswordDto> requestObject) {

        sysUserService.forgetPwd(requestObject.getData());
        return success();
    }

    @RequestMapping(value = "/updateAvatar", method = RequestMethod.POST)
    public ResponseObject updateAvatatar(@RequestParam(value = "file", required = false) MultipartFile file,
                                         @RequestParam(value = "userId", required = true) Integer usetId,
                                         @RequestParam(value = "phone", required = false) String phone,
                                         @RequestParam(value = "realName", required = false) String realName,
                                         @RequestParam(value = "email", required = false) String email
    ) {

        sysUserService.updateAvatar(file, usetId, phone, realName, email);
        return success();
    }
}
