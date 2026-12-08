package com.ruoyi.system.mapper;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryMethods;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysNotice;
import com.ruoyi.system.entity.SysNoticeRead;
import com.ruoyi.system.query.SysNoticeReadUserQuery;
import com.ruoyi.system.vo.SysNoticeReadUserVo;
import com.ruoyi.system.vo.SysNoticeVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 公告已读记录 数据访问层
 * <p>
 * 跨表统计/列表查询统一使用 QueryWrapper 构建，列别名与 Vo 字段的下划线映射保持一致。
 *
 * @author haihuoshu
 */
@Mapper
public interface SysNoticeReadMapper extends BaseMapperPlus<SysNoticeRead> {

    /**
     * 查询某用户未读公告数量（正常状态公告中未被该用户阅读的数量）
     *
     * @param userId 用户ID
     * @return 未读数量
     */
    default long selectUnreadCount(Long userId) {
        return selectCountByQuery(QueryWrapper.create()
                .from(SysNotice.class)
                .where(SysNotice::getStatus).eq(UserConstants.NORMAL)
                .and(QueryMethods.raw("not exists (select 1 from sys_notice_read r where r.notice_id = sys_notice.id and r.user_id = ?)", userId)));
    }

    /**
     * 查询带已读状态的公告列表（SQL 层限制条数，一次查询完成）
     *
     * @param userId 用户ID
     * @param limit  最多返回条数
     * @return 带 isRead 标记的公告列表
     */
    default List<SysNoticeVo> selectNoticeListWithReadStatus(Long userId, int limit) {
        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(QueryMethods.column("sys_notice.id"),
                        QueryMethods.column("sys_notice.notice_title"),
                        QueryMethods.column("sys_notice.notice_type"),
                        QueryMethods.column("sys_notice.status"),
                        QueryMethods.column("sys_notice.created_by"),
                        QueryMethods.column("sys_notice.created_time"),
                        QueryMethods.column("IF(r.notice_id IS NOT NULL, TRUE, FALSE)").as("is_read"))
                .from(SysNotice.class)
                .leftJoin("sys_notice_read").as("r")
                .on(QueryMethods.raw("r.notice_id = sys_notice.id and r.user_id = ?", userId))
                .where(SysNotice::getStatus).eq(UserConstants.NORMAL)
                .orderBy(SysNotice::getId).desc()
                .limit(limit);

        return selectListByQueryAs(queryWrapper, SysNoticeVo.class);
    }

    /**
     * 分页查询已阅读某公告的用户列表（支持按登录名/用户名模糊筛选）
     *
     * @param query 已读用户查询参数
     * @return 已读用户分页对象
     */
    default Page<SysNoticeReadUserVo> selectReadUserPage(SysNoticeReadUserQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        QueryWrapper queryWrapper = QueryWrapper.create()
                .select(QueryMethods.column("sys_user.id").as("user_id"),
                        QueryMethods.column("sys_user.user_name"),
                        QueryMethods.column("sys_user.nick_name"),
                        QueryMethods.column("sys_dept.dept_name"),
                        QueryMethods.column("sys_user.phonenumber"),
                        QueryMethods.column("sys_notice_read.read_time"))
                .from(SysNoticeRead.class)
                .innerJoin("sys_user").as("u").on("u.id = sys_notice_read.user_id")
                .leftJoin("sys_dept").as("d").on("d.id = sys_user.dept_id")
                .where(SysNoticeRead::getNoticeId).eq(query.getNoticeId())
                .orderBy(SysNoticeRead::getReadTime).desc();

        if (StringUtils.isNotBlank(query.getSearchValue())) {
            queryWrapper.and(QueryMethods.raw("(sys_user.user_name like concat('%', ?, '%') or sys_user.nick_name like concat('%', ?, '%'))",
                    query.getSearchValue(), query.getSearchValue()));
        }

        return paginateAs(pageNumber, pageSize, queryWrapper, SysNoticeReadUserVo.class);
    }

    /**
     * 公告删除时清理对应已读记录
     *
     * @param noticeIds 公告ID集合
     * @return 删除条数
     */
    default int deleteByNoticeIds(Collection<Long> noticeIds) {
        if (CollectionUtils.isEmpty(noticeIds)) {
            return 0;
        }
        return deleteByQuery(QueryWrapper.create()
                .and(SysNoticeRead::getNoticeId).in(noticeIds));
    }

}