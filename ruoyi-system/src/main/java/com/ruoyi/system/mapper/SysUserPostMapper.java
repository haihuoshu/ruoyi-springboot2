package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.system.entity.SysUserPost;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.Arrays;
import java.util.List;

/**
 * 用户与岗位关联表 数据层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysUserPostMapper extends BaseMapperPlus<SysUserPost> {

    /**
     * 通过用户ID删除用户和岗位关联
     *
     * @param userId 用户ID
     */
    default void deleteUserPostByUserId(Long userId) {
        deleteByQuery(QueryWrapper.create()
                .and(SysUserPost::getUserId).eq(userId));
    }

    /**
     * 批量删除用户和岗位关联
     *
     * @param ids 需要删除的用户ID
     */
    default void deleteUserPost(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return;
        }
        deleteByQuery(QueryWrapper.create()
                .and(SysUserPost::getUserId).in(Arrays.asList(ids)));
    }

    /**
     * 批量新增用户岗位信息
     *
     * @param userPostList 用户岗位列表
     */
    default void batchUserPost(List<SysUserPost> userPostList) {
        if (CollectionUtils.isEmpty(userPostList)) {
            return;
        }
        insertBatch(userPostList);
    }

}