package com.ruoyi.quartz.entity;

import com.github.haihuoshu.framework.mybatis.BaseEntity;
import com.github.haihuoshu.framework.mybatis.UpdateOnDuplicate;
import com.mybatisflex.annotation.Table;
import com.ruoyi.common.constant.ScheduleConstants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.quartz.util.CronUtils;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 定时任务调度表
 *
 * @author haihuoshu
 */
@Table(value = "sys_job")
@Data
public class SysJob extends BaseEntity {

    /**
     * 任务名称
     */
    @UpdateOnDuplicate
    private String jobName;
    /**
     * 任务组名
     */
    @UpdateOnDuplicate
    private String jobGroup;
    /**
     * 调用目标字符串
     */
    @UpdateOnDuplicate
    private String invokeTarget;
    /**
     * cron执行表达式
     */
    @UpdateOnDuplicate
    private String cronExpression;
    /**
     * cron计划策略（0默认 1立即触发执行 2触发一次执行 3不触发立即执行）
     */
    @UpdateOnDuplicate
    private String misfirePolicy = ScheduleConstants.MISFIRE_DEFAULT;
    /**
     * 是否并发执行（0允许 1禁止）
     */
    @UpdateOnDuplicate
    private String concurrent;
    /**
     * 任务状态（0正常 1暂停）
     */
    @UpdateOnDuplicate
    private String status;
    /**
     * 备注
     */
    @UpdateOnDuplicate
    private String remark;

    /**
     * 下次执行时间（由 cron 表达式实时推导，非数据库字段）
     *
     * @return 下次执行时间，表达式为空时返回 null
     */
    public LocalDateTime getNextValidTime() {
        if (StringUtils.isNotEmpty(cronExpression)) {
            Date next = CronUtils.getNextExecution(cronExpression);
            if (next != null) {
                return LocalDateTime.ofInstant(next.toInstant(), ZoneId.systemDefault());
            }
        }
        return null;
    }

}