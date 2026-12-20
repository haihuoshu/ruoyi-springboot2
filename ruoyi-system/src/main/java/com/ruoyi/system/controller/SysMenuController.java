package com.ruoyi.system.controller;

import com.github.haihuoshu.framework.security.TokenService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.dto.SysMenuCreateDto;
import com.ruoyi.system.dto.SysMenuSortDto;
import com.ruoyi.system.dto.SysMenuUpdateDto;
import com.ruoyi.system.query.SysMenuQuery;
import com.ruoyi.system.service.SysMenuService;
import com.ruoyi.system.service.SysUserService;
import com.ruoyi.system.service.impl.SysPermissionService;
import com.ruoyi.system.vo.SysMenuVo;
import com.ruoyi.system.vo.SysRoleMenuTreeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 菜单权限表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "菜单管理")
@Validated
@RestController
@RequestMapping("/system/menu")
public class SysMenuController extends BaseController {

    @Resource
    private SysMenuService sysMenuService;

    @Resource
    private TokenService tokenService;

    @Resource
    private SysPermissionService permissionService;

    @Resource
    private SysUserService userService;

    @Operation(summary = "查询菜单列表")
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    @PostMapping("/list")
    public R<List<SysMenuVo>> list(@RequestBody @Valid SysMenuQuery query) {
        return R.ok(sysMenuService.listMenu(query));
    }

    @Operation(summary = "查询菜单信息")
    @PreAuthorize("@ss.hasPermi('system:menu:query')")
    @PostMapping("/get/{menuId}")
    public R<SysMenuVo> get(@PathVariable Long menuId) {
        return R.ok(sysMenuService.getMenu(menuId));
    }

    @Operation(summary = "查询菜单下拉树列表")
    @PostMapping("/treeselect")
    public R<List<TreeSelect>> treeselect(@RequestBody @Valid SysMenuQuery query) {
        return R.ok(sysMenuService.listMenuTree(query));
    }

    @Operation(summary = "查询角色菜单树列表")
    @PostMapping("/roleMenuTreeselect/{roleId}")
    public R<SysRoleMenuTreeVo> roleMenuTreeselect(@PathVariable Long roleId) {
        return R.ok(sysMenuService.listRoleMenuTree(roleId));
    }

    @Operation(summary = "新增菜单")
    @Log(title = "菜单管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysMenuCreateDto dto) {
        sysMenuService.createMenu(dto);
        return R.ok();
    }

    @Operation(summary = "修改菜单")
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysMenuUpdateDto dto) {
        sysMenuService.updateMenu(dto);
        // 菜单权限标识/状态等变更会影响非管理员在线用户权限，统一刷新
        tokenService.refreshAllOnlineUsers(userService::getUserById, permissionService::getMenuPermission);
        return R.ok();
    }

    @Operation(summary = "保存菜单排序")
    @Log(title = "菜单管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @PostMapping("/updateSort")
    public R<Void> updateSort(@RequestBody @Valid SysMenuSortDto dto) {
        sysMenuService.updateMenuSort(dto);
        return R.ok();
    }

    @Operation(summary = "删除菜单")
    @Log(title = "菜单管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:menu:remove')")
    @PostMapping("/delete/{menuId}")
    public R<Void> delete(@PathVariable Long menuId) {
        sysMenuService.deleteMenu(menuId);
        // 兜底刷新：若历史上存在残留角色菜单关联，避免在线用户仍持有已删除菜单权限
        tokenService.refreshAllOnlineUsers(userService::getUserById, permissionService::getMenuPermission);
        return R.ok();
    }
}