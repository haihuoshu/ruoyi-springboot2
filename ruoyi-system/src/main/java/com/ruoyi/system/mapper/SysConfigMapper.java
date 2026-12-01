package com.ruoyi.system.mapper;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysConfig;
import com.ruoyi.system.query.SysConfigQuery;
import org.apache.ibatis.annotations.Mapper;

/**
 * 配置表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysConfigMapper extends BaseMapperPlus<SysConfig> {

    /**
     * 根据查询参数分页查询配置列表
     *
     * @param query 配置查询参数
     * @return 配置分页对象
     */
    default Page<SysConfig> selectPageByQuery(SysConfigQuery query) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysConfig::getConfigName).like(query.getConfigName(), StringUtils::isNotBlank)
                .and(SysConfig::getConfigKey).like(query.getConfigKey(), StringUtils::isNotBlank)
                .and(SysConfig::getConfigType).eq(query.getConfigType(), StringUtils::isNotBlank)
                .and(SysConfig::getCreatedTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysConfig::getCreatedTime).le(DateUtils.endOfDay(query.getEndDate()))
                .orderBy(SysConfig::getCreatedTime).desc();

        return paginate(query.getPageNumber(), query.getPageSize(), wrapper);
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
