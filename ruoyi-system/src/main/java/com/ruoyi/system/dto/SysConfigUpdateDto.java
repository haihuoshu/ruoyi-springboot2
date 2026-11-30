package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "配置更新Dto")
@Data
public class SysConfigUpdateDto extends SysConfigCreateDto {

    @Schema(description = "配置ID")
    @NotNull(message = "配置ID不能为空")
    private Long id;

}
