package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysConfig;
import com.ruoyi.system.query.SysConfigQuery;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 配置表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysConfigMapper extends BaseMapperPlus<SysConfig> {

    /**
     * 构建配置查询条件
     *
     * @param query 配置查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysConfigQuery query) {
        return QueryWrapper.create()
                .and(SysConfig::getConfigName).like(query.getConfigName(), StringUtils::isNotBlank)
                .and(SysConfig::getConfigKey).like(query.getConfigKey(), StringUtils::isNotBlank)
                .and(SysConfig::getConfigType).eq(query.getConfigType(), StringUtils::isNotBlank)
                .and(SysConfig::getCreatedTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysConfig::getCreatedTime).le(DateUtils.endOfDay(query.getEndDate()))
                .orderBy(SysConfig::getCreatedTime).desc();
    }

    /**
     * 根据查询参数分页查询配置列表
     *
     * @param query 配置查询参数
     * @return 配置分页对象
     */
    default Page<SysConfig> selectPageByQuery(SysConfigQuery query) {
        return paginate(query.getPageNumber(), query.getPageSize(), buildQueryWrapper(query));
    }

    /**
     * 根据查询参数查询配置列表（不分页，用于导出）
     *
     * @param query 配置查询参数
     * @return 配置列表
     */
    default List<SysConfig> selectListByQuery(SysConfigQuery query) {
        return selectListByQuery(buildQueryWrapper(query));
    }

    /**
     * 根据配置键查询配置
     *
     * @param configKey 配置键
     * @return 配置信息
     */
    default SysConfig selectOneByConfigKey(String configKey) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysConfig::getConfigKey).eq(configKey);

        return selectOneByQuery(wrapper);
    }
}
