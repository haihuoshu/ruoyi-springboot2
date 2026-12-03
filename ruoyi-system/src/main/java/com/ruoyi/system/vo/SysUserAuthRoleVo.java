package com.ruoyi.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户授权角色Vo（用户信息 + 角色列表含持有标识）
 *
 * @author haihuoshu
 */
@Schema(description = "用户授权角色Vo")
@Data
public class SysUserAuthRoleVo implements Serializable {

    @Schema(description = "用户信息")
    private SysUserVo user;

    @Schema(description = "角色列表（flag 标识用户是否持有）")
    private List<SysRoleVo> roles;

}