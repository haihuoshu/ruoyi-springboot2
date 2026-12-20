package com.ruoyi.quartz.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.quartz.entity.SysJob;
import com.ruoyi.quartz.query.SysJobQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 定时任务调度表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysJobMapper extends BaseMapperPlus<SysJob> {

    /**
     * 构建定时任务查询条件
     *
     * @param query 定时任务查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysJobQuery query) {
        return QueryWrapper.create()
                .and(SysJob::getJobName).like(query.getJobName(), StringUtils::isNotBlank)
                .and(SysJob::getJobGroup).eq(query.getJobGroup(), StringUtils::isNotBlank)
                .and(SysJob::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(SysJob::getInvokeTarget).like(query.getInvokeTarget(), StringUtils::isNotBlank)
                .orderBy(SysJob::getId).asc();
    }

    /**
     * 根据查询参数分页查询定时任务
     *
     * @param query 定时任务查询参数
     * @return 定时任务分页对象
     */
    default Page<SysJob> selectPageByQuery(SysJobQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query));
    }

    /**
     * 根据查询参数查询定时任务列表（不分页，用于导出）
     *
     * @param query 定时任务查询参数
     * @return 定时任务列表
     */
    default List<SysJob> selectListByQuery(SysJobQuery query) {
        return selectListByQuery(buildQueryWrapper(query));
    }

    /**
     * 查询所有定时任务（用于启动时初始化调度器）
     *
     * @return 定时任务列表
     */
    default List<SysJob> selectJobAll() {
        return selectListByQuery(QueryWrapper.create());
    }

}