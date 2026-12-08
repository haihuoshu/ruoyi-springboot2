package com.ruoyi.quartz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Schema(description = "定时任务立即执行Dto")
@Data
public class SysJobRunDto implements Serializable {

    @Schema(description = "任务ID")
    @NotNull(message = "任务ID不能为空")
    private Long id;

    @Schema(description = "任务组名")
    @NotBlank(message = "任务组名不能为空")
    private String jobGroup;

}