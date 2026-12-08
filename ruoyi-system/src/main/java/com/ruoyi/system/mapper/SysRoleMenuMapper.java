package com.ruoyi.system.mapper;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysRoleMenu;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色与菜单关联表 数据层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysRoleMenuMapper extends BaseMapperPlus<SysRoleMenu> {

    /**
     * 通过角色ID删除角色和菜单关联
     *
     * @param roleId 角色ID
     * @return 结果
     */
    default int deleteRoleMenuByRoleId(Long roleId) {
        return deleteByQuery(QueryWrapper.create()
                .and(SysRoleMenu::getRoleId).eq(roleId));
    }

    /**
     * 批量删除角色菜单关联信息
     *
     * @param ids 需要删除的角色ID
     * @return 结果
     */
    default int deleteRoleMenu(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return 0;
        }
        return deleteByQuery(QueryWrapper.create()
                .and(SysRoleMenu::getRoleId).in(ids));
    }

    /**
     * 批量新增角色菜单信息
     *
     * @param roleMenuList 角色菜单列表
     * @return 结果
     */
    default int batchRoleMenu(List<SysRoleMenu> roleMenuList) {
        if (CollectionUtils.isEmpty(roleMenuList)) {
            return 0;
        }
        return insertBatch(roleMenuList);
    }

}