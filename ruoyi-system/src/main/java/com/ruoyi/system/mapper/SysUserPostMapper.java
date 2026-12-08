package com.ruoyi.system.mapper;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysUserPost;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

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
     * @return 结果
     */
    default int deleteUserPostByUserId(Long userId) {
        return deleteByQuery(QueryWrapper.create()
                .and(SysUserPost::getUserId).eq(userId));
    }

    /**
     * 批量删除用户和岗位关联
     *
     * @param ids 需要删除的用户ID
     * @return 结果
     */
    default int deleteUserPost(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return 0;
        }
        return deleteByQuery(QueryWrapper.create()
                .and(SysUserPost::getUserId).in(ids));
    }

    /**
     * 批量新增用户岗位信息
     *
     * @param userPostList 用户岗位列表
     * @return 结果
     */
    default int batchUserPost(List<SysUserPost> userPostList) {
        if (CollectionUtils.isEmpty(userPostList)) {
            return 0;
        }
        return insertBatch(userPostList);
    }

}