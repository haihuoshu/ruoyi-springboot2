package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "角色更新Dto")
@Data
public class SysRoleUpdateDto extends SysRoleCreateDto {

    @Schema(description = "角色ID")
    @NotNull(message = "角色ID不能为空")
    private Long id;

}