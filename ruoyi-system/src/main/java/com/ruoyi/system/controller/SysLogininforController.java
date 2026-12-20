package com.ruoyi.system.controller;

import com.github.haihuoshu.framework.security.SysPasswordService;
import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.query.SysLogininforQuery;
import com.ruoyi.system.service.SysLogininforService;
import com.ruoyi.system.vo.SysLogininforVo;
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
 * 系统访问记录表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "登录日志")
@Validated
@RestController
@RequestMapping("/monitor/logininfor")
public class SysLogininforController extends BaseController {

    @Resource
    private SysLogininforService logininforService;
    @Resource
    private SysPasswordService passwordService;

    @Operation(summary = "分页查询登录日志列表")
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @PostMapping("/page")
    public R<List<SysLogininforVo>> page(@RequestBody @Valid SysLogininforQuery query) {
        Page<SysLogininforVo> page = logininforService.pageLogininfor(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "导出登录日志列表")
    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, @RequestBody SysLogininforQuery query) {
        List<SysLogininforVo> list = logininforService.listLogininfor(query);
        ExcelUtil<SysLogininforVo> util = new ExcelUtil<>(SysLogininforVo.class);
        util.exportExcel(response, list, "登录日志");
    }

    @Operation(summary = "删除登录日志")
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @PostMapping("/delete/{infoIds}")
    public R<Void> delete(@PathVariable List<Long> infoIds) {
        logininforService.deleteLogininfor(infoIds);
        return R.ok();
    }

    @Operation(summary = "清空登录日志")
    @Log(title = "登录日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @PostMapping("/clean")
    public R<Void> clean() {
        logininforService.cleanLogininfor();
        return R.ok();
    }

    @Operation(summary = "账户解锁")
    @Log(title = "账户解锁", businessType = BusinessType.OTHER)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:unlock')")
    @PostMapping("/unlock/{userName}")
    public R<Void> unlock(@PathVariable("userName") String userName) {
        passwordService.clearLoginRecordCache(userName);
        return R.ok();
    }

}