package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.system.entity.SysRoleMenu;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.Arrays;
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
     */
    default void deleteRoleMenuByRoleId(Long roleId) {
        deleteByQuery(QueryWrapper.create()
                .and(SysRoleMenu::getRoleId).eq(roleId));
    }

    /**
     * 批量删除角色菜单关联信息
     *
     * @param ids 需要删除的角色ID
     */
    default void deleteRoleMenu(Long[] ids) {
        if (ArrayUtils.isEmpty(ids)) {
            return;
        }
        deleteByQuery(QueryWrapper.create()
                .and(SysRoleMenu::getRoleId).in(Arrays.asList(ids)));
    }

    /**
     * 批量新增角色菜单信息
     *
     * @param roleMenuList 角色菜单列表
     */
    default void batchRoleMenu(List<SysRoleMenu> roleMenuList) {
        if (CollectionUtils.isEmpty(roleMenuList)) {
            return;
        }
        insertBatch(roleMenuList);
    }

}