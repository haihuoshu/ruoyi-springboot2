package com.ruoyi.quartz.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.ScheduleConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.job.TaskException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.quartz.converter.SysJobConverter;
import com.ruoyi.quartz.dto.SysJobCreateDto;
import com.ruoyi.quartz.dto.SysJobRunDto;
import com.ruoyi.quartz.dto.SysJobStatusDto;
import com.ruoyi.quartz.dto.SysJobUpdateDto;
import com.ruoyi.quartz.entity.SysJob;
import com.ruoyi.quartz.mapper.SysJobMapper;
import com.ruoyi.quartz.query.SysJobQuery;
import com.ruoyi.quartz.service.SysJobService;
import com.ruoyi.quartz.util.CronUtils;
import com.ruoyi.quartz.util.ScheduleUtils;
import com.ruoyi.quartz.vo.SysJobVo;
import org.quartz.JobDataMap;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 定时任务调度表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysJobServiceImpl implements SysJobService {

    @Resource
    private Scheduler scheduler;
    @Resource
    private SysJobConverter sysJobConverter;
    @Resource
    private SysJobMapper sysJobMapper;

    /**
     * 项目启动时，初始化定时器 主要是防止手动修改数据库导致未同步到定时任务处理（注：不能手动修改数据库ID和任务组名，否则会导致脏数据）
     */
    @PostConstruct
    public void init() throws SchedulerException, TaskException {
        scheduler.clear();
        List<SysJob> jobList = sysJobMapper.selectJobAll();
        for (SysJob job : jobList) {
            ScheduleUtils.createScheduleJob(scheduler, job);
        }
    }

    /**
     * 分页查询定时任务列表
     *
     * @param query 定时任务查询参数
     * @return 定时任务分页对象
     */
    @Override
    public Page<SysJobVo> pageJob(SysJobQuery query) {
        return sysJobMapper.selectPageByQuery(query)
                .map(sysJobConverter::toVo);
    }

    /**
     * 查询定时任务列表（不分页，用于导出）
     *
     * @param query 定时任务查询参数
     * @return 定时任务列表
     */
    @Override
    public List<SysJobVo> listJob(SysJobQuery query) {
        return sysJobConverter.toVo(sysJobMapper.selectListByQuery(query));
    }

    /**
     * 查询定时任务信息
     *
     * @param jobId 任务ID
     * @return 定时任务信息
     */
    @Override
    public SysJobVo getJob(Long jobId) {
        return sysJobConverter.toVo(this.validateJobExists(jobId));
    }

    /**
     * 新增定时任务（新增后注册到调度器，默认暂停状态）
     *
     * @param dto 定时任务信息
     */
    @Override
    public void createJob(SysJobCreateDto dto) throws SchedulerException, TaskException {
        SysJob job = sysJobConverter.toEntity(dto);
        this.validateJob(job, "新增任务");

        // 与旧实体默认值语义保持一致：未传计划策略时默认 0（默认策略）
        if (Objects.isNull(job.getMisfirePolicy())) {
            job.setMisfirePolicy(ScheduleConstants.MISFIRE_DEFAULT);
        }
        job.setStatus(ScheduleConstants.Status.PAUSE.getValue());
        int rows = sysJobMapper.insert(job);
        if (rows > 0) {
            ScheduleUtils.createScheduleJob(scheduler, job);
        }
    }

    /**
     * 修改定时任务（修改后按新表达式重排调度器）
     *
     * @param dto 定时任务信息
     */
    @Override
    public void updateJob(SysJobUpdateDto dto) throws SchedulerException, TaskException {
        SysJob properties = this.validateJobExists(dto.getId());
        SysJob job = sysJobConverter.toEntity(dto);
        this.validateJob(job, "修改任务");

        int rows = sysJobMapper.update(job);
        if (rows > 0) {
            this.updateSchedulerJob(job, properties.getJobGroup());
        }
    }

    /**
     * 批量删除定时任务（同步移除调度器中的任务与触发器）
     *
     * @param jobIds 需要删除的任务ID
     */
    @Override
    public void deleteJob(List<Long> jobIds) throws SchedulerException {
        for (Long jobId : jobIds) {
            SysJob job = sysJobMapper.selectOneById(jobId);
            if (Objects.nonNull(job)) {
                this.deleteSchedulerJob(job);
            }
        }
    }

    /**
     * 修改定时任务状态（暂停/恢复调度）
     *
     * @param dto 任务状态信息
     */
    @Override
    public void changeStatus(SysJobStatusDto dto) throws SchedulerException {
        SysJob job = this.validateJobExists(dto.getId());
        job.setStatus(dto.getStatus());

        String status = job.getStatus();
        if (ScheduleConstants.Status.NORMAL.getValue().equals(status)) {
            this.resumeJob(job);
        } else if (ScheduleConstants.Status.PAUSE.getValue().equals(status)) {
            this.pauseJob(job);
        }
    }

    /**
     * 立即执行一次定时任务
     *
     * @param dto 任务执行信息
     * @return 是否触发成功（任务不存在或已过期返回 false）
     */
    @Override
    public boolean run(SysJobRunDto dto) throws SchedulerException {
        SysJob properties = sysJobMapper.selectOneById(dto.getId());
        // 参数
        JobDataMap dataMap = new JobDataMap();
        dataMap.put(ScheduleConstants.TASK_PROPERTIES, properties);
        JobKey jobKey = ScheduleUtils.getJobKey(dto.getId(), dto.getJobGroup());
        if (scheduler.checkExists(jobKey)) {
            scheduler.triggerJob(jobKey, dataMap);
            return true;
        }
        return false;
    }

    /**
     * 暂停任务
     *
     * @param job 调度信息
     */
    private void pauseJob(SysJob job) throws SchedulerException {
        job.setStatus(ScheduleConstants.Status.PAUSE.getValue());
        int rows = sysJobMapper.update(job);
        if (rows > 0) {
            scheduler.pauseJob(ScheduleUtils.getJobKey(job.getId(), job.getJobGroup()));
        }
    }

    /**
     * 恢复任务
     *
     * @param job 调度信息
     */
    private void resumeJob(SysJob job) throws SchedulerException {
        job.setStatus(ScheduleConstants.Status.NORMAL.getValue());
        int rows = sysJobMapper.update(job);
        if (rows > 0) {
            scheduler.resumeJob(ScheduleUtils.getJobKey(job.getId(), job.getJobGroup()));
        }
    }

    /**
     * 删除任务后，所对应的trigger也将被删除
     *
     * @param job 调度信息
     */
    private void deleteSchedulerJob(SysJob job) throws SchedulerException {
        int rows = sysJobMapper.deleteById(job.getId());
        if (rows > 0) {
            scheduler.deleteJob(ScheduleUtils.getJobKey(job.getId(), job.getJobGroup()));
        }
    }

    /**
     * 更新调度器中的任务（先移除旧任务，再按新表达式创建）
     *
     * @param job      任务对象
     * @param jobGroup 原任务组名
     */
    private void updateSchedulerJob(SysJob job, String jobGroup) throws SchedulerException, TaskException {
        // 判断是否存在
        JobKey jobKey = ScheduleUtils.getJobKey(job.getId(), jobGroup);
        if (scheduler.checkExists(jobKey)) {
            // 防止创建时存在数据问题 先移除，然后在执行创建操作
            scheduler.deleteJob(jobKey);
        }
        ScheduleUtils.createScheduleJob(scheduler, job);
    }

    /**
     * 校验任务是否存在
     *
     * @param jobId 任务ID
     * @return 任务信息
     */
    private SysJob validateJobExists(Long jobId) {
        SysJob job = sysJobMapper.selectOneById(jobId);
        if (Objects.isNull(job)) {
            throw new ServiceException("任务不存在");
        }
        return job;
    }

    /**
     * 校验 cron 表达式与调用目标字符串（白名单）
     *
     * @param job    任务对象
     * @param action 操作描述（新增任务/修改任务）
     */
    private void validateJob(SysJob job, String action) {
        String prefix = action + "'" + job.getJobName() + "'失败，";
        if (!CronUtils.isValid(job.getCronExpression())) {
            throw new ServiceException(prefix + "Cron表达式不正确");
        } else if (StringUtils.containsIgnoreCase(job.getInvokeTarget(), Constants.LOOKUP_RMI)) {
            throw new ServiceException(prefix + "目标字符串不允许'rmi'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{Constants.LOOKUP_LDAP, Constants.LOOKUP_LDAPS})) {
            throw new ServiceException(prefix + "目标字符串不允许'ldap(s)'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{Constants.HTTP, Constants.HTTPS})) {
            throw new ServiceException(prefix + "目标字符串不允许'http(s)'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), Constants.JOB_ERROR_STR)) {
            throw new ServiceException(prefix + "目标字符串存在违规");
        } else if (!ScheduleUtils.whiteList(job.getInvokeTarget())) {
            throw new ServiceException(prefix + "目标字符串不在白名单内");
        }
    }

}