package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysPost;
import com.ruoyi.system.query.SysPostQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 岗位表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysPostMapper extends BaseMapperPlus<SysPost> {

    /**
     * 构建岗位列表查询条件
     *
     * @param query 岗位查询参数
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysPostQuery query) {
        return QueryWrapper.create()
                .and(SysPost::getPostCode).like(query.getPostCode(), StringUtils::isNotBlank)
                .and(SysPost::getPostName).like(query.getPostName(), StringUtils::isNotBlank)
                .and(SysPost::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(SysPost::getCreatedTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysPost::getCreatedTime).le(DateUtils.endOfDay(query.getEndDate()))
                .orderBy(SysPost::getPostSort).asc();
    }

    /**
     * 根据查询参数分页查询岗位列表
     *
     * @param query 岗位查询参数
     * @return 岗位分页对象
     */
    default Page<SysPost> selectPageByQuery(SysPostQuery query) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query));
    }

    /**
     * 根据查询参数查询岗位列表（不分页，用于导出）
     *
     * @param query 岗位查询参数
     * @return 岗位列表
     */
    default List<SysPost> selectListByQuery(SysPostQuery query) {
        return selectListByQuery(buildQueryWrapper(query));
    }

    /**
     * 查询所有岗位（按显示顺序升序，用于选择框）
     *
     * @return 岗位列表
     */
    default List<SysPost> selectPostAll() {
        QueryWrapper wrapper = QueryWrapper.create()
                .orderBy(SysPost::getPostSort).asc();

        return selectListByQuery(wrapper);
    }

    /**
     * 根据岗位名称查询岗位
     *
     * @param postName 岗位名称
     * @return 岗位信息
     */
    default SysPost selectOneByPostName(String postName) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysPost::getPostName).eq(postName);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据岗位编码查询岗位
     *
     * @param postCode 岗位编码
     * @return 岗位信息
     */
    default SysPost selectOneByPostCode(String postCode) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysPost::getPostCode).eq(postCode);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据岗位ID统计用户分配数
     *
     * @param postId 岗位ID
     * @return 用户分配数
     */
    default long countUserByPostId(Long postId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .from("sys_user_post")
                .and("post_id = " + postId);

        return Db.selectCountByQuery(wrapper);
    }

    /**
     * 根据用户ID查询岗位ID列表
     *
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    List<Long> selectPostListByUserId(Long userId);

    /**
     * 根据用户名查询所属岗位列表
     *
     * @param userName 用户名
     * @return 岗位列表
     */
    List<SysPost> selectPostsByUserName(String userName);

}