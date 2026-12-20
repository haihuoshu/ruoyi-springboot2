package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.system.entity.SysUserRole;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.Arrays;
import java.util.List;

/**
 * 用户与角色关联表 数据层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapperPlus<SysUserRole> {

    /**
     * 通过用户ID删除用户和角色关联
     *
     * @param userId 用户ID
     */
    default void deleteUserRoleByUserId(Long userId) {
        deleteByQuery(QueryWrapper.create()
                .and(SysUserRole::getUserId).eq(userId));
    }

    /**
     * 批量删除用户和角色关联
     *
     * @param ids 需要删除的用户ID
     */
    default void deleteUserRole(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return;
        }
        deleteByQuery(QueryWrapper.create()
                .and(SysUserRole::getUserId).in(Arrays.asList(ids)));
    }

    /**
     * 批量新增用户角色信息
     *
     * @param userRoleList 用户角色列表
     */
    default void batchUserRole(List<SysUserRole> userRoleList) {
        if (CollectionUtils.isEmpty(userRoleList)) {
            return;
        }
        insertBatch(userRoleList);
    }

    /**
     * 批量取消授权用户角色
     *
     * @param roleId  角色ID
     * @param userIds 需要删除的用户数据ID
     */
    default void deleteUserRoleInfos(Long roleId, Long[] userIds) {
        if (ArrayUtils.isEmpty(userIds)) {
            return;
        }
        deleteByQuery(QueryWrapper.create()
                .and(SysUserRole::getRoleId).eq(roleId)
                .and(SysUserRole::getUserId).in(Arrays.asList(userIds)));
    }

}