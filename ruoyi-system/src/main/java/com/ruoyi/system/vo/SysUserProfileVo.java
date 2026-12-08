package com.ruoyi.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 个人信息Vo（用户信息 + 角色组/岗位组）
 *
 * @author haihuoshu
 */
@Schema(description = "个人信息Vo")
@Data
public class SysUserProfileVo implements Serializable {

    @Schema(description = "用户信息")
    private SysUserVo user;

    @Schema(description = "用户所属角色组（多个以逗号分隔）")
    private String roleGroup;

    @Schema(description = "用户所属岗位组（多个以逗号分隔）")
    private String postGroup;

}