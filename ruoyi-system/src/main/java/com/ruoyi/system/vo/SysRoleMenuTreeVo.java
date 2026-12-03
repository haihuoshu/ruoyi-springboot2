package com.ruoyi.system.vo;

import com.ruoyi.common.core.domain.TreeSelect;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(description = "角色菜单树Vo")
@Data
public class SysRoleMenuTreeVo implements Serializable {

    @Schema(description = "选中的菜单ID列表")
    private List<Long> checkedKeys;

    @Schema(description = "菜单下拉树列表")
    private List<TreeSelect> menus;

}