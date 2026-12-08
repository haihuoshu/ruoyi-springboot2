package com.ruoyi.quartz.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.quartz.converter.SysJobLogConverter;
import com.ruoyi.quartz.entity.SysJobLog;
import com.ruoyi.quartz.mapper.SysJobLogMapper;
import com.ruoyi.quartz.query.SysJobLogQuery;
import com.ruoyi.quartz.service.SysJobLogService;
import com.ruoyi.quartz.vo.SysJobLogVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 定时任务调度日志表 服务层实现
 *
 * @author haihuoshu
 */
@Service
public class SysJobLogServiceImpl implements SysJobLogService {

    @Resource
    private SysJobLogConverter sysJobLogConverter;
    @Resource
    private SysJobLogMapper sysJobLogMapper;

    /**
     * 新增调度日志（由 Quartz 调度线程异步写入）
     *
     * @param jobLog 调度日志对象
     */
    @Override
    public void addJobLog(SysJobLog jobLog) {
        if (Objects.isNull(jobLog.getCreateTime())) {
            jobLog.setCreateTime(LocalDateTime.now());
        }

        sysJobLogMapper.insert(jobLog);
    }

    /**
     * 分页查询调度日志列表
     *
     * @param query 调度日志查询参数
     * @return 调度日志分页对象
     */
    @Override
    public Page<SysJobLogVo> pageJobLog(SysJobLogQuery query) {
        return sysJobLogMapper.selectPageByQuery(query)
                .map(sysJobLogConverter::toVo);
    }

    /**
     * 查询调度日志列表（不分页，用于导出）
     *
     * @param query 调度日志查询参数
     * @return 调度日志列表
     */
    @Override
    public List<SysJobLogVo> listJobLog(SysJobLogQuery query) {
        return sysJobLogConverter.toVo(sysJobLogMapper.selectListByQuery(query));
    }

    /**
     * 查询调度日志信息
     *
     * @param jobLogId 日志ID
     * @return 调度日志信息
     */
    @Override
    public SysJobLogVo getJobLog(Long jobLogId) {
        return sysJobLogConverter.toVo(sysJobLogMapper.selectOneById(jobLogId));
    }

    /**
     * 批量删除调度日志
     *
     * @param jobLogIds 需要删除的日志ID
     */
    @Override
    public void deleteJobLog(List<Long> jobLogIds) {
        sysJobLogMapper.deleteBatchByIds(jobLogIds);
    }

    /**
     * 清空调度日志
     */
    @Override
    public void cleanJobLog() {
        sysJobLogMapper.cleanJobLog();
    }

}