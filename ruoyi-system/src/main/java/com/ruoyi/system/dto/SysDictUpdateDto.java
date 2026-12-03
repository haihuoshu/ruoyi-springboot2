package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "字典更新Dto")
@Data
public class SysDictUpdateDto extends SysDictCreateDto {

    @Schema(description = "字典ID")
    @NotNull(message = "字典ID不能为空")
    private Long id;

}