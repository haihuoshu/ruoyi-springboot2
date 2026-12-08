package com.ruoyi.quartz.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.quartz.query.SysJobLogQuery;
import com.ruoyi.quartz.service.SysJobLogService;
import com.ruoyi.quartz.vo.SysJobLogVo;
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
 * 定时任务调度日志表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "调度日志")
@Validated
@RestController
@RequestMapping("/monitor/jobLog")
public class SysJobLogController extends BaseController {

    @Resource
    private SysJobLogService jobLogService;

    @Operation(summary = "分页查询调度日志列表")
    @PreAuthorize("@ss.hasPermi('monitor:job:list')")
    @PostMapping("/page")
    public R<List<SysJobLogVo>> page(@RequestBody @Valid SysJobLogQuery query) {
        Page<SysJobLogVo> page = jobLogService.pageJobLog(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出调度日志列表")
    @Log(title = "任务调度日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:job:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysJobLogQuery query) {
        List<SysJobLogVo> list = jobLogService.listJobLog(query);
        ExcelUtil<SysJobLogVo> util = new ExcelUtil<>(SysJobLogVo.class);
        util.exportExcel(response, list, "调度日志");
    }

    @Operation(summary = "查询调度日志信息")
    @PreAuthorize("@ss.hasPermi('monitor:job:query')")
    @PostMapping("/get/{jobLogId}")
    public R<SysJobLogVo> get(@PathVariable Long jobLogId) {
        return R.ok(jobLogService.getJobLog(jobLogId));
    }

    @Operation(summary = "删除调度日志")
    @Log(title = "定时任务调度日志", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @PostMapping("/delete/{jobLogIds}")
    public R<Void> delete(@PathVariable List<Long> jobLogIds) {
        jobLogService.deleteJobLog(jobLogIds);
        return R.ok();
    }

    @Operation(summary = "清空调度日志")
    @Log(title = "调度日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @PostMapping("/clean")
    public R<Void> clean() {
        jobLogService.cleanJobLog();
        return R.ok();
    }

}