package com.ruoyi.system.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.dto.SysDeptCreateDto;
import com.ruoyi.system.dto.SysDeptSortDto;
import com.ruoyi.system.dto.SysDeptUpdateDto;
import com.ruoyi.system.query.SysDeptQuery;
import com.ruoyi.system.service.SysDeptService;
import com.ruoyi.system.vo.SysDeptVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 部门表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "部门管理")
@Validated
@RestController
@RequestMapping("/system/dept")
public class SysDeptController extends BaseController {

    @Resource
    private SysDeptService sysDeptService;

    @Operation(summary = "查询部门列表")
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @PostMapping("/list")
    public R<List<SysDeptVo>> list(@RequestBody @Valid SysDeptQuery query) {
        return R.ok(sysDeptService.listDept(query));
    }

    @Operation(summary = "查询部门列表（排除节点）")
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @PostMapping("/list/exclude/{deptId}")
    public R<List<SysDeptVo>> excludeChild(@PathVariable Long deptId) {
        return R.ok(sysDeptService.listDeptExclude(deptId));
    }

    @Operation(summary = "查询部门信息")
    @PreAuthorize("@ss.hasPermi('system:dept:query')")
    @PostMapping("/get/{deptId}")
    public R<SysDeptVo> get(@PathVariable Long deptId) {
        return R.ok(sysDeptService.getDept(deptId));
    }

    @Operation(summary = "新增部门")
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysDeptCreateDto dto) {
        sysDeptService.createDept(dto);
        return R.ok();
    }

    @Operation(summary = "修改部门")
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysDeptUpdateDto dto) {
        sysDeptService.updateDept(dto);
        return R.ok();
    }

    @Operation(summary = "保存部门排序")
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @PostMapping("/updateSort")
    public R<Void> updateSort(@RequestBody @Valid SysDeptSortDto dto) {
        sysDeptService.updateDeptSort(dto);
        return R.ok();
    }

    @Operation(summary = "删除部门")
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dept:remove')")
    @PostMapping("/delete/{deptId}")
    public R<Void> delete(@PathVariable Long deptId) {
        sysDeptService.deleteDept(deptId);
        return R.ok();
    }
}
