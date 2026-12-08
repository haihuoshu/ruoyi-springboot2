package com.ruoyi.quartz.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.job.TaskException;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.quartz.dto.SysJobCreateDto;
import com.ruoyi.quartz.dto.SysJobRunDto;
import com.ruoyi.quartz.dto.SysJobStatusDto;
import com.ruoyi.quartz.dto.SysJobUpdateDto;
import com.ruoyi.quartz.query.SysJobQuery;
import com.ruoyi.quartz.service.SysJobService;
import com.ruoyi.quartz.vo.SysJobVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.quartz.SchedulerException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 定时任务调度表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "定时任务")
@Validated
@RestController
@RequestMapping("/monitor/job")
public class SysJobController extends BaseController {

    @Resource
    private SysJobService jobService;

    @Operation(summary = "分页查询定时任务列表")
    @PreAuthorize("@ss.hasPermi('monitor:job:list')")
    @PostMapping("/page")
    public R<List<SysJobVo>> page(@RequestBody @Valid SysJobQuery query) {
        Page<SysJobVo> page = jobService.pageJob(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出定时任务列表")
    @Log(title = "定时任务", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:job:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysJobQuery query) {
        List<SysJobVo> list = jobService.listJob(query);
        ExcelUtil<SysJobVo> util = new ExcelUtil<>(SysJobVo.class);
        util.exportExcel(response, list, "定时任务");
    }

    @Operation(summary = "查询定时任务信息")
    @PreAuthorize("@ss.hasPermi('monitor:job:query')")
    @PostMapping("/get/{jobId}")
    public R<SysJobVo> get(@PathVariable Long jobId) {
        return R.ok(jobService.getJob(jobId));
    }

    @Operation(summary = "新增定时任务")
    @Log(title = "定时任务", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('monitor:job:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysJobCreateDto dto) throws SchedulerException, TaskException {
        jobService.createJob(dto);
        return R.ok();
    }

    @Operation(summary = "修改定时任务")
    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('monitor:job:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysJobUpdateDto dto) throws SchedulerException, TaskException {
        jobService.updateJob(dto);
        return R.ok();
    }

    @Operation(summary = "修改定时任务状态")
    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
    @PostMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody @Valid SysJobStatusDto dto) throws SchedulerException {
        jobService.changeStatus(dto);
        return R.ok();
    }

    @Operation(summary = "立即执行一次定时任务")
    @Log(title = "定时任务", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
    @PostMapping("/run")
    public R<Void> run(@RequestBody @Valid SysJobRunDto dto) throws SchedulerException {
        boolean result = jobService.run(dto);
        return result ? R.ok() : R.fail("任务不存在或已过期！");
    }

    @Operation(summary = "删除定时任务")
    @Log(title = "定时任务", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @PostMapping("/delete/{jobIds}")
    public R<Void> delete(@PathVariable List<Long> jobIds) throws SchedulerException {
        jobService.deleteJob(jobIds);
        return R.ok();
    }

}