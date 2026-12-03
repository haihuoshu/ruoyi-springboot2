package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "岗位更新Dto")
@Data
public class SysPostUpdateDto extends SysPostCreateDto {

    @Schema(description = "岗位ID")
    @NotNull(message = "岗位ID不能为空")
    private Long id;

}