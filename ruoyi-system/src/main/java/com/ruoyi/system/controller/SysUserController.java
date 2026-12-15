package com.ruoyi.system.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.dto.*;
import com.ruoyi.system.query.SysDeptQuery;
import com.ruoyi.system.query.SysUserQuery;
import com.ruoyi.system.service.SysDeptService;
import com.ruoyi.system.service.SysUserService;
import com.ruoyi.system.vo.SysUserAuthRoleVo;
import com.ruoyi.system.vo.SysUserInfoVo;
import com.ruoyi.system.vo.SysUserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 用户表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "用户管理")
@Validated
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController {

    @Resource
    private SysUserService userService;

    @Resource
    private SysDeptService deptService;

    @Operation(summary = "分页查询用户列表")
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @PostMapping("/page")
    public R<List<SysUserVo>> page(@RequestBody @Valid SysUserQuery query) {
        Page<SysUserVo> page = userService.pageUser(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出用户列表")
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:user:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysUserQuery query) {
        List<SysUserVo> list = userService.listUser(query);
        ExcelUtil<SysUserVo> util = new ExcelUtil<>(SysUserVo.class);
        util.exportExcel(response, list, "用户数据");
    }

    @Operation(summary = "导入用户数据")
    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/importData")
    public R<String> importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<SysUserImportDto> util = new ExcelUtil<>(SysUserImportDto.class);
        List<SysUserImportDto> userList = util.importExcel(file.getInputStream());
        String message = userService.importUser(userList, updateSupport);
        return R.ok(message);
    }

    @Operation(summary = "下载用户导入模板")
    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<SysUserImportDto> util = new ExcelUtil<>(SysUserImportDto.class);
        util.importTemplateExcel(response, "用户数据");
    }

    @Operation(summary = "查询用户详情（含岗位/角色回显与选择框数据）")
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @PostMapping("/get/{userId}")
    public R<SysUserInfoVo> get(@PathVariable Long userId) {
        return R.ok(userService.getUserInfo(userId));
    }

    @Operation(summary = "获取新增表单初始数据（岗位/角色选择框）")
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @PostMapping("/get")
    public R<SysUserInfoVo> getInitData() {
        return R.ok(userService.getUserInfo(null));
    }

    @Operation(summary = "新增用户")
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysUserCreateDto dto) {
        userService.createUser(dto);
        return R.ok();
    }

    @Operation(summary = "修改用户")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysUserUpdateDto dto) {
        userService.updateUser(dto);
        return R.ok();
    }

    @Operation(summary = "重置用户密码")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @PostMapping("/resetPwd")
    public R<Void> resetPwd(@RequestBody @Valid SysUserResetPwdDto dto) {
        userService.resetPwd(dto);
        return R.ok();
    }

    @Operation(summary = "修改用户状态")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PostMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody @Valid SysUserStatusDto dto) {
        userService.updateUserStatus(dto);
        return R.ok();
    }

    @Operation(summary = "删除用户")
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @PostMapping("/delete/{userIds}")
    public R<Void> delete(@PathVariable List<Long> userIds) {
        userService.deleteUser(userIds);
        return R.ok();
    }

    @Operation(summary = "查询用户授权角色信息")
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @PostMapping("/authRole/{userId}")
    public R<SysUserAuthRoleVo> authRole(@PathVariable Long userId) {
        return R.ok(userService.getUserAuthRole(userId));
    }

    @Operation(summary = "用户授权角色")
    @Log(title = "用户管理", businessType = BusinessType.GRANT)
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PostMapping("/authRole")
    public R<Void> insertAuthRole(@RequestBody @Valid SysUserAuthRoleDto dto) {
        userService.insertUserAuth(dto);
        return R.ok();
    }

    @Operation(summary = "获取部门树列表")
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @PostMapping("/deptTree")
    public R<List<TreeSelect>> deptTree(@RequestBody SysDeptQuery query) {
        return R.ok(deptService.listDeptTree(query));
    }

}
