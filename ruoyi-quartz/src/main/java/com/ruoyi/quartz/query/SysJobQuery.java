package com.ruoyi.quartz.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;

@Schema(description = "定时任务查询参数")
@Data
public class SysJobQuery implements Serializable {

    @Schema(description = "当前页码（为空默认1）", example = "1")
    @Min(value = 1, message = "当前页码不能小于1")
    private Long pageNumber;

    @Schema(description = "每页条数（为空默认10）", example = "10")
    @Min(value = 1, message = "每页条数不能小于1")
    private Long pageSize;

    @Schema(description = "任务名称")
    private String jobName;

    @Schema(description = "任务组名")
    private String jobGroup;

    @Schema(description = "任务状态（0正常 1暂停）")
    private String status;

    @Schema(description = "调用目标字符串")
    private String invokeTarget;

}