package com.ruoyi.quartz.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.exception.job.TaskException;
import com.ruoyi.quartz.dto.SysJobCreateDto;
import com.ruoyi.quartz.dto.SysJobRunDto;
import com.ruoyi.quartz.dto.SysJobStatusDto;
import com.ruoyi.quartz.dto.SysJobUpdateDto;
import com.ruoyi.quartz.query.SysJobQuery;
import com.ruoyi.quartz.vo.SysJobVo;
import org.quartz.SchedulerException;

import javax.validation.Valid;
import java.util.List;

/**
 * 定时任务调度表 服务层
 *
 * @author haihuoshu
 */
public interface SysJobService {

    /**
     * 分页查询定时任务列表
     *
     * @param query 定时任务查询参数
     * @return 定时任务分页对象
     */
    Page<SysJobVo> pageJob(@Valid SysJobQuery query);

    /**
     * 查询定时任务列表（不分页，用于导出）
     *
     * @param query 定时任务查询参数
     * @return 定时任务列表
     */
    List<SysJobVo> listJob(SysJobQuery query);

    /**
     * 查询定时任务信息
     *
     * @param jobId 任务ID
     * @return 定时任务信息
     */
    SysJobVo getJob(Long jobId);

    /**
     * 新增定时任务（新增后注册到调度器，默认暂停状态）
     *
     * @param dto 定时任务信息
     */
    void createJob(SysJobCreateDto dto) throws SchedulerException, TaskException;

    /**
     * 修改定时任务（修改后按新表达式重排调度器）
     *
     * @param dto 定时任务信息
     */
    void updateJob(SysJobUpdateDto dto) throws SchedulerException, TaskException;

    /**
     * 批量删除定时任务（同步移除调度器中的任务与触发器）
     *
     * @param jobIds 需要删除的任务ID
     */
    void deleteJob(List<Long> jobIds) throws SchedulerException;

    /**
     * 修改定时任务状态（暂停/恢复调度）
     *
     * @param dto 任务状态信息
     */
    void changeStatus(SysJobStatusDto dto) throws SchedulerException;

    /**
     * 立即执行一次定时任务
     *
     * @param dto 任务执行信息
     * @return 是否触发成功（任务不存在或已过期返回 false）
     */
    boolean run(SysJobRunDto dto) throws SchedulerException;

}