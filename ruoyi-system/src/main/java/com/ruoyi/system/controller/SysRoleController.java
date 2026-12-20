package com.ruoyi.system.controller;

import com.github.haihuoshu.framework.security.TokenService;
import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.dto.*;
import com.ruoyi.system.query.SysRoleQuery;
import com.ruoyi.system.query.SysUserQuery;
import com.ruoyi.system.service.SysRoleService;
import com.ruoyi.system.service.SysUserService;
import com.ruoyi.system.service.impl.SysPermissionService;
import com.ruoyi.system.vo.SysRoleDeptTreeVo;
import com.ruoyi.system.vo.SysRoleVo;
import com.ruoyi.system.vo.SysUserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 角色表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "角色管理")
@Validated
@RestController
@RequestMapping("/system/role")
public class SysRoleController extends BaseController {

    @Resource
    private SysRoleService roleService;

    @Resource
    private TokenService tokenService;

    @Resource
    private SysPermissionService permissionService;

    @Resource
    private SysUserService userService;

    @Operation(summary = "分页查询角色列表")
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @PostMapping("/page")
    public R<List<SysRoleVo>> page(@RequestBody @Valid SysRoleQuery query) {
        Page<SysRoleVo> page = roleService.pageRole(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出角色列表")
    @Log(title = "角色管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:role:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysRoleQuery query) {
        List<SysRoleVo> list = roleService.listRole(query);
        ExcelUtil<SysRoleVo> util = new ExcelUtil<>(SysRoleVo.class);
        util.exportExcel(response, list, "角色数据");
    }

    @Operation(summary = "查询角色信息")
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @PostMapping("/get/{roleId}")
    public R<SysRoleVo> get(@PathVariable Long roleId) {
        return R.ok(roleService.getRole(roleId));
    }

    @Operation(summary = "获取角色选择框列表")
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @PostMapping("/optionselect")
    public R<List<SysRoleVo>> optionselect() {
        return R.ok(roleService.listRoleAll());
    }

    @Operation(summary = "新增角色")
    @Log(title = "角色管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysRoleCreateDto dto) {
        roleService.createRole(dto);
        return R.ok();
    }

    @Operation(summary = "修改角色")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysRoleUpdateDto dto) {
        roleService.updateRole(dto);
        // 刷新所有持有该角色的在线用户信息与权限
        refreshRoleUsers(dto.getId());
        return R.ok();
    }

    @Operation(summary = "修改角色数据权限")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PostMapping("/dataScope")
    public R<Void> dataScope(@RequestBody @Valid SysRoleDataScopeDto dto) {
        roleService.updateDataScope(dto);
        // 数据范围变更后刷新持有该角色在线用户缓存中的角色数据范围
        refreshRoleUsers(dto.getId());
        return R.ok();
    }

    @Operation(summary = "修改角色状态")
    @Log(title = "角色管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PostMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody @Valid SysRoleStatusDto dto) {
        roleService.updateRoleStatus(dto);
        // 状态变更影响角色权限与数据范围生效，刷新持有该角色在线用户
        refreshRoleUsers(dto.getId());
        return R.ok();
    }

    @Operation(summary = "删除角色")
    @Log(title = "角色管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    @PostMapping("/delete/{roleIds}")
    public R<Void> delete(@PathVariable List<Long> roleIds) {
        roleService.deleteRole(roleIds);
        return R.ok();
    }

    @Operation(summary = "分页查询已分配用户角色列表")
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @PostMapping("/authUser/allocatedList")
    public R<List<SysUserVo>> allocatedList(@RequestBody @Valid SysUserQuery query) {
        Page<SysUserVo> page = userService.pageAllocatedUser(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "分页查询未分配用户角色列表")
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @PostMapping("/authUser/unallocatedList")
    public R<List<SysUserVo>> unallocatedList(@RequestBody @Valid SysUserQuery query) {
        Page<SysUserVo> page = userService.pageUnallocatedUser(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "取消授权用户")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PostMapping("/authUser/cancel")
    public R<Void> cancelAuthUser(@RequestBody @Valid SysRoleAuthDto dto) {
        roleService.deleteAuthUsers(dto);
        refreshUsers(dto.getUserIds());
        return R.ok();
    }

    @Operation(summary = "批量取消授权用户")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PostMapping("/authUser/cancelAll")
    public R<Void> cancelAuthUserAll(@RequestBody @Valid SysRoleAuthDto dto) {
        roleService.deleteAuthUsers(dto);
        refreshUsers(dto.getUserIds());
        return R.ok();
    }

    @Operation(summary = "批量选择用户授权")
    @Log(title = "角色管理", businessType = BusinessType.GRANT)
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PostMapping("/authUser/selectAll")
    public R<Void> selectAuthUserAll(@RequestBody @Valid SysRoleAuthDto dto) {
        roleService.insertAuthUsers(dto);
        refreshUsers(dto.getUserIds());
        return R.ok();
    }

    @Operation(summary = "获取对应角色部门树列表")
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @PostMapping("/deptTree/{roleId}")
    public R<SysRoleDeptTreeVo> deptTree(@PathVariable Long roleId) {
        return R.ok(roleService.listRoleDeptTree(roleId));
    }

    /**
     * 刷新持有指定角色的在线用户信息与权限
     */
    private void refreshRoleUsers(Long roleId) {
        tokenService.refreshPermissionByRoleId(roleId, userService::getUserById, permissionService::getMenuPermission);
    }

    /**
     * 刷新指定用户的在线信息与权限
     */
    private void refreshUsers(List<Long> userIds) {
        tokenService.refreshPermissionByUserIds(userIds, userService::getUserById, permissionService::getMenuPermission);
    }
}
