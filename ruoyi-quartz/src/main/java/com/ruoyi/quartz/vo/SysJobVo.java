package com.ruoyi.quartz.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.ExcelReadConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "定时任务Vo")
@Data
@ExcelIgnoreUnannotated
public class SysJobVo implements Serializable {

    @Schema(description = "任务序号")
    @ExcelProperty(value = "任务序号", order = 0)
    private String id;

    @Schema(description = "任务名称")
    @ExcelProperty(value = "任务名称", order = 1)
    private String jobName;

    @Schema(description = "任务组名")
    @ExcelProperty(value = "任务组名", order = 2)
    private String jobGroup;

    @Schema(description = "调用目标字符串")
    @ExcelProperty(value = "调用目标字符串", order = 3)
    private String invokeTarget;

    @Schema(description = "cron执行表达式")
    @ExcelProperty(value = "执行表达式", order = 4)
    private String cronExpression;

    @Schema(description = "cron计划策略（0默认 1立即触发执行 2触发一次执行 3不触发立即执行）")
    @ExcelProperty(value = "计划策略", order = 5)
    @ExcelReadConverter("0=默认,1=立即触发执行,2=触发一次执行,3=不触发立即执行")
    private String misfirePolicy;

    @Schema(description = "是否并发执行（0允许 1禁止）")
    @ExcelProperty(value = "并发执行", order = 6)
    @ExcelReadConverter("0=允许,1=禁止")
    private String concurrent;

    @Schema(description = "任务状态（0正常 1暂停）")
    @ExcelProperty(value = "任务状态", order = 7)
    @ExcelReadConverter("0=正常,1=暂停")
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
