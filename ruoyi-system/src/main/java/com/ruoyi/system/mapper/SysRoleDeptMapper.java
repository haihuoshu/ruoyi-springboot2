package com.ruoyi.system.mapper;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysRoleDept;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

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
     * @return 结果
     */
    default int deleteRoleDeptByRoleId(Long roleId) {
        return deleteByQuery(QueryWrapper.create()
                .and(SysRoleDept::getRoleId).eq(roleId));
    }

    /**
     * 批量删除角色部门关联信息
     *
     * @param ids 需要删除的角色ID
     * @return 结果
     */
    default int deleteRoleDept(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return 0;
        }
        return deleteByQuery(QueryWrapper.create()
                .and(SysRoleDept::getRoleId).in(ids));
    }

    /**
     * 查询部门使用数量
     *
     * @param deptId 部门ID
     * @return 结果
     */
    default int selectCountRoleDeptByDeptId(Long deptId) {
        return (int) selectCountByQuery(QueryWrapper.create()
                .and(SysRoleDept::getDeptId).eq(deptId));
    }

    /**
     * 批量新增角色部门信息
     *
     * @param roleDeptList 角色部门列表
     * @return 结果
     */
    default int batchRoleDept(List<SysRoleDept> roleDeptList) {
        if (CollectionUtils.isEmpty(roleDeptList)) {
            return 0;
        }
        return insertBatch(roleDeptList);
    }

}