package com.ruoyi.quartz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Schema(description = "定时任务状态修改Dto")
@Data
public class SysJobStatusDto implements Serializable {

    @Schema(description = "任务ID")
    @NotNull(message = "任务ID不能为空")
    private Long id;

    @Schema(description = "任务状态（0正常 1暂停）")
    @NotBlank(message = "任务状态不能为空")
    private String status;

}