package com.ruoyi.system.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.dto.SysUserOnlineBatchLogoutDto;
import com.ruoyi.system.query.SysUserOnlineQuery;
import com.ruoyi.system.service.SysUserOnlineService;
import com.ruoyi.system.vo.SysUserOnlineVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 在线用户监控 控制层（会话数据存于 Redis，无数据库表，列表全量返回）
 *
 * @author haihuoshu
 */
@Tag(name = "在线用户")
@Validated
@RestController
@RequestMapping("/monitor/online")
public class SysUserOnlineController extends BaseController {

    @Resource
    private SysUserOnlineService userOnlineService;

    @Operation(summary = "查询在线用户列表")
    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    @PostMapping("/list")
    public R<List<SysUserOnlineVo>> list(@RequestBody @Valid SysUserOnlineQuery query) {
        List<SysUserOnlineVo> list = userOnlineService.listOnline(query);
        return R.ok(list, (long) list.size());
    }

    @Operation(summary = "强退用户")
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
    @PostMapping("/forceLogout/{tokenId}")
    public R<Void> forceLogout(@PathVariable("tokenId") String tokenId) {
        userOnlineService.forceLogout(tokenId);
        return R.ok();
    }

    @Operation(summary = "批量强退用户")
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @PreAuthorize("@ss.hasPermi('monitor:online:batchLogout')")
    @PostMapping("/batchLogout")
    public R<Void> batchLogout(@RequestBody @Valid SysUserOnlineBatchLogoutDto dto) {
        for (String tokenId : dto.getTokenIds()) {
            if (StringUtils.isNotEmpty(tokenId)) {
                // 复用单条强退逻辑；不存在的 token 删除为空操作，天然幂等
                userOnlineService.forceLogout(tokenId);
            }
        }
        return R.ok();
    }

}