package com.ruoyi.quartz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "定时任务更新Dto")
@Data
public class SysJobUpdateDto extends SysJobCreateDto {

    @Schema(description = "任务ID")
    @NotNull(message = "任务ID不能为空")
    private Long id;

}