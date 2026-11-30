package com.ruoyi.system.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.dto.SysConfigCreateDto;
import com.ruoyi.system.dto.SysConfigUpdateDto;
import com.ruoyi.system.query.SysConfigQuery;
import com.ruoyi.system.service.SysConfigService;
import com.ruoyi.system.vo.SysConfigVo;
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
 * 配置表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "配置管理")
@Validated
@RestController
@RequestMapping("/system/config")
public class SysConfigController extends BaseController {

    @Resource
    private SysConfigService configService;

    @Operation(summary = "分页查询配置列表")
    @PreAuthorize("@ss.hasPermi('system:config:list')")
    @PostMapping("/page")
    public R<List<SysConfigVo>> page(@RequestBody @Valid SysConfigQuery query) {
        Page<SysConfigVo> page = configService.pageConfig(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出配置列表")
    @Log(title = "配置管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:config:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysConfigQuery query) {
        Page<SysConfigVo> page = configService.pageConfig(query);
        ExcelUtil<SysConfigVo> util = new ExcelUtil<>(SysConfigVo.class);
        util.exportExcel(response, page.getRecords(), "参数数据");
    }

    @Operation(summary = "查询配置信息")
    @PreAuthorize("@ss.hasPermi('system:config:query')")
    @PostMapping(value = "/get/{configId}")
    public R<SysConfigVo> get(@PathVariable Long configId) {
        return R.ok(configService.getConfig(configId));
    }

    @Operation(summary = "查询配置值")
    @PostMapping(value = "/getValue/{configKey}")
    public R<String> getValue(@PathVariable String configKey) {
        return R.ok(configService.getConfigValue(configKey));
    }

    @Operation(summary = "新增配置")
    @Log(title = "配置管理", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:config:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysConfigCreateDto dto) {
        configService.insertConfig(dto);
        return R.ok();
    }

    @Operation(summary = "修改配置")
    @Log(title = "配置管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysConfigUpdateDto dto) {
        configService.updateConfig(dto);
        return R.ok();
    }

    @Operation(summary = "删除配置")
    @Log(title = "配置管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @PostMapping("/delete/{configIds}")
    public R<Void> delete(@PathVariable List<Long> configIds) {
        configService.deleteConfig(configIds);
        return R.ok();
    }

    @Operation(summary = "刷新配置缓存")
    @Log(title = "配置管理", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @PostMapping("/refreshCache")
    public R<Void> refreshCache() {
        configService.refreshConfigCache();
        return R.ok();
    }
}
