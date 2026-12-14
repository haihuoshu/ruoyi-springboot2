package com.ruoyi.quartz.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.ExcelReadConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "调度日志Vo")
@Data
@ExcelIgnoreUnannotated
public class SysJobLogVo implements Serializable {

    @Schema(description = "日志序号")
    @ExcelProperty(value = "日志序号", order = 0)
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

    @Schema(description = "日志信息")
    @ExcelProperty(value = "日志信息", order = 4)
    private String jobMessage;

    @Schema(description = "执行状态（0正常 1失败）")
    @ExcelProperty(value = "执行状态", order = 5)
    @ExcelReadConverter("0=正常,1=失败")
    private String status;

    @Schema(description = "异常信息")
    @ExcelProperty(value = "异常信息", order = 6)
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
