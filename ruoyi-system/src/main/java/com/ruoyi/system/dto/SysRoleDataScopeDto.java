package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Schema(description = "角色数据权限Dto")
@Data
public class SysRoleDataScopeDto implements Serializable {

    @Schema(description = "角色ID")
    @NotNull(message = "角色ID不能为空")
    private Long id;

    @Schema(description = "数据范围（1全部数据权限 2自定数据权限 3本部门数据权限 4本部门及以下数据权限 5仅本人数据权限）")
    @NotBlank(message = "数据范围不能为空")
    private String dataScope;

    @Schema(description = "部门ID列表（数据范围为自定数据权限时生效）")
    private List<Long> deptIds;

}