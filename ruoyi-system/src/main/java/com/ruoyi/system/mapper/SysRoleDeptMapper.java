package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.system.entity.SysRoleDept;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.Arrays;
import java.util.List;

/**
 * 角色与部门关联表 数据层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysRoleDeptMapper extends BaseMapperPlus<SysRoleDept> {

    /**
     * 通过角色ID删除角色和部门关联
     *
     * @param roleId 角色ID
     */
    default void deleteRoleDeptByRoleId(Long roleId) {
        deleteByQuery(QueryWrapper.create()
                .and(SysRoleDept::getRoleId).eq(roleId));
    }

    /**
     * 批量删除角色部门关联信息
     *
     * @param ids 需要删除的角色ID
     */
    default void deleteRoleDept(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return;
        }
        deleteByQuery(QueryWrapper.create()
                .and(SysRoleDept::getRoleId).in(Arrays.asList(ids)));
    }

    /**
     * 批量新增角色部门信息
     *
     * @param roleDeptList 角色部门列表
     */
    default void batchRoleDept(List<SysRoleDept> roleDeptList) {
        if (CollectionUtils.isEmpty(roleDeptList)) {
            return;
        }
        insertBatch(roleDeptList);
    }

}