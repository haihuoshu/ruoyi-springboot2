package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "部门更新Dto")
@Data
public class SysDeptUpdateDto extends SysDeptCreateDto {

    @Schema(description = "部门ID")
    @NotNull(message = "部门ID不能为空")
    private Long id;

}