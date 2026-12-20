package com.ruoyi.quartz.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.quartz.entity.SysJobLog;
import com.ruoyi.quartz.query.SysJobLogQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 定时任务调度日志表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysJobLogMapper extends BaseMapperPlus<SysJobLog> {

    /**
     * 构建调度日志查询条件
     *
     * @param query 调度日志查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysJobLogQuery query) {
        return QueryWrapper.create()
                .and(SysJobLog::getJobName).like(query.getJobName(), StringUtils::isNotBlank)
                .and(SysJobLog::getJobGroup).eq(query.getJobGroup(), StringUtils::isNotBlank)
                .and(SysJobLog::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(SysJobLog::getInvokeTarget).like(query.getInvokeTarget(), StringUtils::isNotBlank)
                .and(SysJobLog::getCreateTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysJobLog::getCreateTime).le(DateUtils.endOfDay(query.getEndDate()))
                .orderBy(SysJobLog::getId).desc();
    }

    /**
     * 根据查询参数分页查询调度日志
     *
     * @param query 调度日志查询参数
     * @return 调度日志分页对象
     */
    default Page<SysJobLog> selectPageByQuery(SysJobLogQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query));
    }

    /**
     * 根据查询参数查询调度日志列表（不分页，用于导出）
     *
     * @param query 调度日志查询参数
     * @return 调度日志列表
     */
    default List<SysJobLog> selectListByQuery(SysJobLogQuery query) {
        return selectListByQuery(buildQueryWrapper(query));
    }

    /**
     * 清空调度日志
     */
    default void cleanJobLog() {
        Db.updateBySql("truncate table sys_job_log");
    }

}