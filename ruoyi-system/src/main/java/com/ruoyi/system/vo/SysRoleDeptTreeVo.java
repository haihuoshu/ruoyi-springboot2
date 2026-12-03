package com.ruoyi.system.vo;

import com.ruoyi.common.core.domain.TreeSelect;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(description = "角色部门树Vo")
@Data
public class SysRoleDeptTreeVo implements Serializable {

    @Schema(description = "选中部门ID列表")
    private List<Long> checkedKeys;

    @Schema(description = "部门下拉树列表")
    private List<TreeSelect> depts;

}