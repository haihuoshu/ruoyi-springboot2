package com.ruoyi.system.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.dto.SysDictCreateDto;
import com.ruoyi.system.dto.SysDictUpdateDto;
import com.ruoyi.system.query.SysDictQuery;
import com.ruoyi.system.service.SysDictService;
import com.ruoyi.system.vo.SysDictVo;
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
 * 字典表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "字典管理")
@Validated
@RestController
@RequestMapping("/system/dict")
public class SysDictController extends BaseController {

    @Resource
    private SysDictService dictService;

    @Operation(summary = "分页查询字典数据列表（仅数据节点）")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/page")
    public R<List<SysDictVo>> page(@Valid SysDictQuery query) {
        Page<SysDictVo> page = dictService.pageDict(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "分页查询字典类别列表（仅类别节点）")
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/category/page")
    public R<List<SysDictVo>> categoryPage(@Valid SysDictQuery query) {
        Page<SysDictVo> page = dictService.pageDictCategory(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出字典类别列表")
    @Log(title = "字典管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysDictQuery query) {
        List<SysDictVo> list = dictService.listDict(query);
        ExcelUtil<SysDictVo> util = new ExcelUtil<>(SysDictVo.class);
        util.exportExcel(response, list, "字典类别");
    }

    @Operation(summary = "查询字典信息")
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @PostMapping(value = "/get/{dictId}")
    public R<SysDictVo> get(@PathVariable Long dictId) {
        return R.ok(dictService.getDict(dictId));
    }

    @Operation(summary = "根据字典类别查询字典数据")
    @PostMapping(value = "/data/{dictCategory}")
    public R<List<SysDictData>> data(@PathVariable String dictCategory) {
        return R.ok(dictService.getDictDataByCategory(dictCategory));
    }

    @Operation(summary = "获取字典类别选择框列表")
    @PostMapping("/optionselect")
    public R<List<SysDictVo>> optionselect() {
        return R.ok(dictService.listDictCategoryAll());
    }

    @Operation(summary = "新增字典")
    @Log(title = "字典管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysDictCreateDto dto) {
        dictService.createDict(dto);
        return R.ok();
    }

    @Operation(summary = "修改字典")
    @Log(title = "字典管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysDictUpdateDto dto) {
        dictService.updateDict(dto);
        return R.ok();
    }

    @Operation(summary = "删除字典")
    @Log(title = "字典管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @PostMapping("/delete/{dictIds}")
    public R<Void> delete(@PathVariable List<Long> dictIds) {
        dictService.deleteDict(dictIds);
        return R.ok();
    }

    @Operation(summary = "刷新字典缓存")
    @Log(title = "字典管理", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @PostMapping("/refreshCache")
    public R<Void> refreshCache() {
        dictService.refreshDictCache();
        return R.ok();
    }
}