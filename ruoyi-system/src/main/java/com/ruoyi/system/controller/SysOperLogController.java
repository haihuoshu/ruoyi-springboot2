package com.ruoyi.system.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.query.SysOperLogQuery;
import com.ruoyi.system.service.SysOperLogService;
import com.ruoyi.system.vo.SysOperLogVo;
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
 * 操作日志表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "操作日志")
@Validated
@RestController
@RequestMapping("/monitor/operlog")
public class SysOperLogController extends BaseController {

    @Resource
    private SysOperLogService operLogService;

    @Operation(summary = "分页查询操作日志列表")
    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @PostMapping("/page")
    public R<List<SysOperLogVo>> page(@RequestBody @Valid SysOperLogQuery query) {
        Page<SysOperLogVo> page = operLogService.pageOperLog(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出操作日志列表")
    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysOperLogQuery query) {
        List<SysOperLogVo> list = operLogService.listOperLog(query);
        ExcelUtil<SysOperLogVo> util = new ExcelUtil<>(SysOperLogVo.class);
        util.exportExcel(response, list, "操作日志");
    }

    @Operation(summary = "删除操作日志")
    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @PostMapping("/delete/{operIds}")
    public R<Void> delete(@PathVariable List<Long> operIds) {
        operLogService.deleteOperLog(operIds);
        return R.ok();
    }

    @Operation(summary = "清空操作日志")
    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @PostMapping("/clean")
    public R<Void> clean() {
        operLogService.cleanOperLog();
        return R.ok();
    }

}
