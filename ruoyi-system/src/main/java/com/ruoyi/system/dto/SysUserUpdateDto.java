package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "用户更新Dto")
@Data
public class SysUserUpdateDto extends SysUserCreateDto {

    @Schema(description = "用户ID")
    @NotNull(message = "用户ID不能为空")
    private Long id;

}