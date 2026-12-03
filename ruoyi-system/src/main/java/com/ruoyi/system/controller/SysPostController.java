package com.ruoyi.system.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.dto.SysPostCreateDto;
import com.ruoyi.system.dto.SysPostUpdateDto;
import com.ruoyi.system.query.SysPostQuery;
import com.ruoyi.system.service.SysPostService;
import com.ruoyi.system.vo.SysPostVo;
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
 * 岗位表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "岗位管理")
@Validated
@RestController
@RequestMapping("/system/post")
public class SysPostController extends BaseController {

    @Resource
    private SysPostService postService;

    @Operation(summary = "分页查询岗位列表")
    @PreAuthorize("@ss.hasPermi('system:post:list')")
    @PostMapping("/page")
    public R<List<SysPostVo>> page(@RequestBody @Valid SysPostQuery query) {
        Page<SysPostVo> page = postService.pagePost(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出岗位列表")
    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:post:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysPostQuery query) {
        List<SysPostVo> list = postService.listPost(query);
        ExcelUtil<SysPostVo> util = new ExcelUtil<>(SysPostVo.class);
        util.exportExcel(response, list, "岗位数据");
    }

    @Operation(summary = "查询岗位信息")
    @PreAuthorize("@ss.hasPermi('system:post:query')")
    @PostMapping(value = "/get/{postId}")
    public R<SysPostVo> get(@PathVariable Long postId) {
        return R.ok(postService.getPost(postId));
    }

    @Operation(summary = "获取岗位选择框列表")
    @PostMapping("/optionselect")
    public R<List<SysPostVo>> optionselect() {
        return R.ok(postService.listPostAll());
    }

    @Operation(summary = "新增岗位")
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:post:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysPostCreateDto dto) {
        postService.createPost(dto);
        return R.ok();
    }

    @Operation(summary = "修改岗位")
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:post:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysPostUpdateDto dto) {
        postService.updatePost(dto);
        return R.ok();
    }

    @Operation(summary = "删除岗位")
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:post:remove')")
    @PostMapping("/delete/{postIds}")
    public R<Void> delete(@PathVariable List<Long> postIds) {
        postService.deletePost(postIds);
        return R.ok();
    }
}