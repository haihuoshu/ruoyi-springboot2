package com.ruoyi.quartz.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.keygen.KeyGenerators;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 定时任务调度日志表
 * <p>
 * 调度日志由 Quartz 调度线程异步写入，无创建人/更新人等审计语义，
 * 且调度线程中无安全上下文，故不继承 BaseEntity，仅使用雪花主键。
 *
 * @author haihuoshu
 */
@Table(value = "sys_job_log")
@Data
public class SysJobLog implements Serializable {

    /**
     * 任务日志ID
     */
    @Id(keyType = KeyType.Generator, value = KeyGenerators.flexId)
    private Long id;

    /**
     * 任务名称
     */
    private String jobName;
    /**
     * 任务组名
     */
    private String jobGroup;
    /**
     * 调用目标字符串
     */
    private String invokeTarget;
    /**
     * 日志信息
     */
    private String jobMessage;
    /**
     * 执行状态（0正常 1失败）
     */
    private String status;
    /**
     * 异常信息
     */
    private String exceptionInfo;
    /**
     * 执行开始时间
     */
    private LocalDateTime startTime;
    /**
     * 执行结束时间
     */
    private LocalDateTime endTime;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}