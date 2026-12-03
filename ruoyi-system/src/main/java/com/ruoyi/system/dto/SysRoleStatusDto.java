package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Schema(description = "角色状态修改Dto")
@Data
public class SysRoleStatusDto implements Serializable {

    @Schema(description = "角色ID")
    @NotNull(message = "角色ID不能为空")
    private Long id;

    @Schema(description = "角色状态（0正常 1停用）")
    @NotBlank(message = "角色状态不能为空")
    private String status;

}