package com.ruoyi.quartz.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.quartz.entity.SysJobLog;
import com.ruoyi.quartz.query.SysJobLogQuery;
import com.ruoyi.quartz.vo.SysJobLogVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 定时任务调度日志表 服务层
 *
 * @author haihuoshu
 */
public interface SysJobLogService {

    /**
     * 新增调度日志（由 Quartz 调度线程异步写入）
     *
     * @param jobLog 调度日志对象
     */
    void addJobLog(SysJobLog jobLog);

    /**
     * 分页查询调度日志列表
     *
     * @param query 调度日志查询参数
     * @return 调度日志分页对象
     */
    Page<SysJobLogVo> pageJobLog(@Valid SysJobLogQuery query);

    /**
     * 查询调度日志列表（不分页，用于导出）
     *
     * @param query 调度日志查询参数
     * @return 调度日志列表
     */
    List<SysJobLogVo> listJobLog(SysJobLogQuery query);

    /**
     * 查询调度日志信息
     *
     * @param jobLogId 日志ID
     * @return 调度日志信息
     */
    SysJobLogVo getJobLog(Long jobLogId);

    /**
     * 批量删除调度日志
     *
     * @param jobLogIds 需要删除的日志ID
     */
    void deleteJobLog(List<Long> jobLogIds);

    /**
     * 清空调度日志
     */
    void cleanJobLog();

}