package com.ruoyi.system.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户详情Vo（用户信息 + 岗位/角色回显与选择框数据）
 *
 * @author haihuoshu
 */
@Schema(description = "用户详情Vo")
@Data
public class SysUserInfoVo implements Serializable {

    @Schema(description = "用户信息（新增表单初始数据时为空）")
    private SysUserVo user;

    @Schema(description = "选中岗位ID列表（字符串，避免雪花ID精度丢失）")
    @JsonSerialize(contentUsing = ToStringSerializer.class)
    private List<Long> postIds;

    @Schema(description = "选中角色ID列表（字符串，避免雪花ID精度丢失）")
    @JsonSerialize(contentUsing = ToStringSerializer.class)
    private List<Long> roleIds;

    @Schema(description = "角色选择框列表")
    private List<SysRoleVo> roles;

    @Schema(description = "岗位选择框列表")
    private List<SysPostVo> posts;

}