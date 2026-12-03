package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

@Schema(description = "菜单创建Dto")
@Data
public class SysMenuCreateDto implements Serializable {

    @Schema(description = "父菜单ID")
    @NotNull(message = "父菜单ID不能为空")
    private Long parentId;

    @Schema(description = "菜单名称")
    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 50, message = "菜单名称不能超过50个字符")
    private String menuName;

    @Schema(description = "显示顺序")
    @NotNull(message = "显示顺序不能为空")
    private Integer orderNum;

    @Schema(description = "路由地址")
    @Size(max = 200, message = "路由地址不能超过200个字符")
    private String path;

    @Schema(description = "组件路径")
    @Size(max = 255, message = "组件路径不能超过255个字符")
    private String component;

    @Schema(description = "路由参数")
    @Size(max = 255, message = "路由参数不能超过255个字符")
    private String query;

    @Schema(description = "路由名称")
    @Size(max = 50, message = "路由名称不能超过50个字符")
    private String routeName;

    @Schema(description = "是否为外链（0是 1否）")
    private String isFrame;

    @Schema(description = "是否缓存（0缓存 1不缓存）")
    private String isCache;

    @Schema(description = "菜单类型（M目录 C菜单 F按钮）")
    @NotBlank(message = "菜单类型不能为空")
    private String menuType;

    @Schema(description = "显示状态（0显示 1隐藏）")
    private String visible;

    @Schema(description = "菜单状态（0正常 1停用）")
    private String status;

    @Schema(description = "权限标识")
    @Size(max = 100, message = "权限标识不能超过100个字符")
    private String perms;

    @Schema(description = "菜单图标")
    @Size(max = 100, message = "菜单图标不能超过100个字符")
    private String icon;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;

}