package com.ruoyi.system.controller;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.dto.SysNoticeCreateDto;
import com.ruoyi.system.dto.SysNoticeUpdateDto;
import com.ruoyi.system.query.SysNoticeQuery;
import com.ruoyi.system.query.SysNoticeReadUserQuery;
import com.ruoyi.system.service.SysNoticeReadService;
import com.ruoyi.system.service.SysNoticeService;
import com.ruoyi.system.vo.SysNoticeReadUserVo;
import com.ruoyi.system.vo.SysNoticeTopVo;
import com.ruoyi.system.vo.SysNoticeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 通知公告表 控制层
 *
 * @author haihuoshu
 */
@Tag(name = "通知公告")
@Validated
@RestController
@RequestMapping("/system/notice")
public class SysNoticeController extends BaseController {

    @Resource
    private SysNoticeService noticeService;
    @Resource
    private SysNoticeReadService noticeReadService;

    @Operation(summary = "分页查询公告列表")
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @PostMapping("/page")
    public R<List<SysNoticeVo>> page(@RequestBody @Valid SysNoticeQuery query) {
        Page<SysNoticeVo> page = noticeService.pageNotice(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

    @Operation(summary = "查询公告详情")
    @PreAuthorize("@ss.hasPermi('system:notice:query')")
    @PostMapping("/get/{noticeId}")
    public R<SysNoticeVo> get(@PathVariable Long noticeId) {
        return R.ok(noticeService.getNotice(noticeId));
    }

    @Operation(summary = "新增公告")
    @Log(title = "通知公告", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('system:notice:add')")
    @PostMapping("/create")
    public R<Void> create(@RequestBody @Valid SysNoticeCreateDto dto) {
        noticeService.createNotice(dto);
        return R.ok();
    }

    @Operation(summary = "修改公告")
    @Log(title = "通知公告", businessType = BusinessType.UPDATE)
    @PreAuthorize("@ss.hasPermi('system:notice:edit')")
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysNoticeUpdateDto dto) {
        noticeService.updateNotice(dto);
        return R.ok();
    }

    @Operation(summary = "删除公告")
    @Log(title = "通知公告", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('system:notice:remove')")
    @PostMapping("/delete/{noticeIds}")
    public R<Void> delete(@PathVariable List<Long> noticeIds) {
        noticeService.deleteNotice(noticeIds);
        return R.ok();
    }

    /**
     * 首页顶部公告列表（返回全部正常公告，带当前用户已读标记，最多5条）
     */
    @Operation(summary = "首页顶部公告列表")
    @PostMapping("/listTop")
    public R<SysNoticeTopVo> listTop() {
        Long userId = getUserId();
        List<SysNoticeVo> list = noticeReadService.listNoticeWithReadStatus(userId, 5);
        long unreadCount = list.stream().filter(n -> !Boolean.TRUE.equals(n.getIsRead())).count();

        SysNoticeTopVo vo = new SysNoticeTopVo();
        vo.setList(list);
        vo.setUnreadCount(unreadCount);
        return R.ok(vo);
    }

    /**
     * 标记公告已读
     */
    @Operation(summary = "标记公告已读")
    @PostMapping("/markRead")
    public AjaxResult markRead(Long noticeId) {
        Long userId = getUserId();
        noticeReadService.markRead(noticeId, userId);
        return success();
    }

    /**
     * 批量标记已读
     */
    @Operation(summary = "批量标记公告已读")
    @PostMapping("/markReadAll")
    public AjaxResult markReadAll(String ids) {
        Long userId = getUserId();
        Long[] noticeIds = Convert.toLongArray(ids);
        noticeReadService.markReadBatch(userId, noticeIds == null ? Collections.emptyList() : Arrays.asList(noticeIds));
        return success();
    }

    /**
     * 已读用户列表数据
     */
    @Operation(summary = "查询公告已读用户列表")
    @PreAuthorize("@ss.hasPermi('system:notice:list')")
    @PostMapping("/readUsers/list")
    public R<List<SysNoticeReadUserVo>> readUsersList(@RequestBody @Valid SysNoticeReadUserQuery query) {
        Page<SysNoticeReadUserVo> page = noticeReadService.pageReadUsers(query);
        return R.ok(page.getRecords(), page.getTotalRow());
    }

}
