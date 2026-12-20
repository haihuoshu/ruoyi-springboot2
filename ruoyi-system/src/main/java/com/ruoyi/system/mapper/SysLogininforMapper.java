package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysLogininfor;
import com.ruoyi.system.query.SysLogininforQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 系统访问记录表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysLogininforMapper extends BaseMapperPlus<SysLogininfor> {

    /**
     * 构建登录日志查询条件
     *
     * @param query 登录日志查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysLogininforQuery query) {
        return QueryWrapper.create()
                .and(SysLogininfor::getIpaddr).like(query.getIpaddr(), StringUtils::isNotBlank)
                .and(SysLogininfor::getUserName).like(query.getUserName(), StringUtils::isNotBlank)
                .and(SysLogininfor::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(SysLogininfor::getLoginTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysLogininfor::getLoginTime).le(DateUtils.endOfDay(query.getEndDate()))
                .orderBy(SysLogininfor::getId).desc();
    }

    /**
     * 根据查询参数分页查询登录日志
     *
     * @param query 登录日志查询参数
     * @return 登录日志分页对象
     */
    default Page<SysLogininfor> selectPageByQuery(SysLogininforQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query));
    }

    /**
     * 根据查询参数查询登录日志列表（不分页，用于导出）
     *
     * @param query 登录日志查询参数
     * @return 登录日志列表
     */
    default List<SysLogininfor> selectListByQuery(SysLogininforQuery query) {
        return selectListByQuery(buildQueryWrapper(query));
    }

    /**
     * 清空登录日志
     */
    default void cleanLogininfor() {
        Db.updateBySql("truncate table sys_logininfor");
    }

}