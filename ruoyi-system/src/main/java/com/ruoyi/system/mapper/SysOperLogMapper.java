package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysOperLog;
import com.ruoyi.system.query.SysOperLogQuery;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Objects;

/**
 * 操作日志表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysOperLogMapper extends BaseMapperPlus<SysOperLog> {

    /**
     * 构建操作日志查询条件
     *
     * @param query 操作日志查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysOperLogQuery query) {
        return QueryWrapper.create()
                .and(SysOperLog::getOperIp).like(query.getOperIp(), StringUtils::isNotBlank)
                .and(SysOperLog::getTitle).like(query.getTitle(), StringUtils::isNotBlank)
                .and(SysOperLog::getBusinessType).eq(query.getBusinessType(), Objects::nonNull)
                .and(SysOperLog::getBusinessType).in(query.getBusinessTypes(), CollectionUtils::isNotEmpty)
                .and(SysOperLog::getStatus).eq(query.getStatus(), Objects::nonNull)
                .and(SysOperLog::getOperName).like(query.getOperName(), StringUtils::isNotBlank)
                .and(SysOperLog::getOperTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysOperLog::getOperTime).le(DateUtils.endOfDay(query.getEndDate()))
                .orderBy(SysOperLog::getId).desc();
    }

    /**
     * 根据查询参数分页查询操作日志
     *
     * @param query 操作日志查询参数
     * @return 操作日志分页对象
     */
    default Page<SysOperLog> selectPageByQuery(SysOperLogQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query));
    }

    /**
     * 根据查询参数查询操作日志列表（不分页，用于导出）
     *
     * @param query 操作日志查询参数
     * @return 操作日志列表
     */
    default List<SysOperLog> selectListByQuery(SysOperLogQuery query) {
        return selectListByQuery(buildQueryWrapper(query));
    }

    /**
     * 清空操作日志
     */
    default void cleanOperLog() {
        Db.updateBySql("truncate table sys_oper_log");
    }

}
