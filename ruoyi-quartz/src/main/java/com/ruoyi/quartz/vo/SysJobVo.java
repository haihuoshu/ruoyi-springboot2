package com.ruoyi.quartz.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "定时任务Vo")
@Data
public class SysJobVo implements Serializable {

    @Schema(description = "任务序号")
    @Excel(name = "任务序号")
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

    @Schema(description = "cron执行表达式")
    @Excel(name = "执行表达式")
    private String cronExpression;

    @Schema(description = "cron计划策略（0默认 1立即触发执行 2触发一次执行 3不触发立即执行）")
    @Excel(name = "计划策略", readConverterExp = "0=默认,1=立即触发执行,2=触发一次执行,3=不触发立即执行")
    private String misfirePolicy;

    @Schema(description = "是否并发执行（0允许 1禁止）")
    @Excel(name = "并发执行", readConverterExp = "0=允许,1=禁止")
    private String concurrent;

    @Schema(description = "任务状态（0正常 1暂停）")
    @Excel(name = "任务状态", readConverterExp = "0=正常,1=暂停")
    private String status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "下次执行时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime nextValidTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

}