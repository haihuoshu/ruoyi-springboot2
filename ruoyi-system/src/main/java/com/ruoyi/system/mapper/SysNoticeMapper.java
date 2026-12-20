package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysNotice;
import com.ruoyi.system.query.SysNoticeQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知公告表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysNoticeMapper extends BaseMapperPlus<SysNotice> {

    /**
     * 构建公告列表查询条件
     *
     * @param query 公告查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysNoticeQuery query) {
        return QueryWrapper.create()
                .and(SysNotice::getNoticeTitle).like(query.getNoticeTitle(), StringUtils::isNotBlank)
                .and(SysNotice::getNoticeType).eq(query.getNoticeType(), StringUtils::isNotBlank)
                .and(SysNotice::getCreatedBy).like(query.getCreatedBy(), StringUtils::isNotBlank)
                .orderBy(SysNotice::getId).desc();
    }

    /**
     * 根据查询参数分页查询公告列表
     *
     * @param query 公告查询参数
     * @return 公告分页对象
     */
    default Page<SysNotice> selectPageByQuery(SysNoticeQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query));
    }

}
