package com.ruoyi.system.mapper;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysUserRole;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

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
     * @return 结果
     */
    default int deleteUserRoleByUserId(Long userId) {
        return deleteByQuery(QueryWrapper.create()
                .and(SysUserRole::getUserId).eq(userId));
    }

    /**
     * 批量删除用户和角色关联
     *
     * @param ids 需要删除的用户ID
     * @return 结果
     */
    default int deleteUserRole(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return 0;
        }
        return deleteByQuery(QueryWrapper.create()
                .and(SysUserRole::getUserId).in(ids));
    }

    /**
     * 批量新增用户角色信息
     *
     * @param userRoleList 用户角色列表
     * @return 结果
     */
    default int batchUserRole(List<SysUserRole> userRoleList) {
        if (CollectionUtils.isEmpty(userRoleList)) {
            return 0;
        }
        return insertBatch(userRoleList);
    }

    /**
     * 删除用户和角色关联信息
     *
     * @param userRole 用户和角色关联信息
     * @return 结果
     */
    default int deleteUserRoleInfo(SysUserRole userRole) {
        return deleteByQuery(QueryWrapper.create()
                .and(SysUserRole::getUserId).eq(userRole.getUserId())
                .and(SysUserRole::getRoleId).eq(userRole.getRoleId()));
    }

    /**
     * 批量取消授权用户角色
     *
     * @param roleId 角色ID
     * @param userIds 需要删除的用户数据ID
     * @return 结果
     */
    default int deleteUserRoleInfos(Long roleId, Long[] userIds) {
        if (ArrayUtils.isEmpty(userIds)) {
            return 0;
        }
        return deleteByQuery(QueryWrapper.create()
                .and(SysUserRole::getRoleId).eq(roleId)
                .and(SysUserRole::getUserId).in(userIds));
    }

}