package com.ruoyi.system.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ruoyi.common.core.domain.TreeSelect;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(description = "角色菜单树Vo")
@Data
public class SysRoleMenuTreeVo implements Serializable {

    @Schema(description = "选中的菜单ID列表（字符串，与树节点ID类型一致）")
    @JsonSerialize(contentUsing = ToStringSerializer.class)
    private List<Long> checkedKeys;

    @Schema(description = "菜单下拉树列表")
    private List<TreeSelect> menus;

}