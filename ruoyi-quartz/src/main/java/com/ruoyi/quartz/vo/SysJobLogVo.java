package com.ruoyi.quartz.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "调度日志Vo")
@Data
public class SysJobLogVo implements Serializable {

    @Schema(description = "日志序号")
    @Excel(name = "日志序号")
    private String id;

    @Schema(description = "任务名称")
    @Excel(name = "任务名称")
    private String jobName;

    @Schema(description = "任务组名")
    @Excel(name = "任务组名")
    private String jobGroup;

    @Schema(description = "调用目标字符串")
    @Excel(name = "调用目标字符串")
    private String invokeTarget;

    @Schema(description = "日志信息")
    @Excel(name = "日志信息")
    private String jobMessage;

    @Schema(description = "执行状态（0正常 1失败）")
    @Excel(name = "执行状态", readConverterExp = "0=正常,1=失败")
    private String status;

    @Schema(description = "异常信息")
    @Excel(name = "异常信息")
    private String exceptionInfo;

    @Schema(description = "执行开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "执行结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

}