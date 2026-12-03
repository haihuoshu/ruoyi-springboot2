package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.system.domain.vo.RouterVo;
import com.ruoyi.system.dto.SysMenuCreateDto;
import com.ruoyi.system.dto.SysMenuSortDto;
import com.ruoyi.system.dto.SysMenuUpdateDto;
import com.ruoyi.system.query.SysMenuQuery;
import com.ruoyi.system.vo.SysMenuVo;
import com.ruoyi.system.vo.SysRoleMenuTreeVo;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;

/**
 * 菜单权限表 服务层
 *
 * @author haihuoshu
 */
public interface SysMenuService {

    /**
     * 查询当前用户的菜单列表
     *
     * @param query 菜单查询参数
     * @return 菜单列表
     */
    List<SysMenuVo> listMenu(@Valid SysMenuQuery query);

    /**
     * 查询当前用户的菜单下拉树列表
     *
     * @param query 菜单查询参数
     * @return 菜单下拉树列表
     */
    List<TreeSelect> listMenuTree(@Valid SysMenuQuery query);

    /**
     * 查询菜单信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    SysMenuVo getMenu(Long menuId);

    /**
     * 查询角色菜单树信息（含选中菜单ID列表）
     *
     * @param roleId 角色ID
     * @return 角色菜单树信息
     */
    SysRoleMenuTreeVo listRoleMenuTree(Long roleId);

    /**
     * 查询用户的前端路由列表
     *
     * @param userId 用户ID
     * @return 路由列表
     */
    List<RouterVo> listRouters(Long userId);

    /**
     * 根据用户ID查询权限标识集合
     *
     * @param userId 用户ID
     * @return 权限标识集合
     */
    Set<String> listMenuPermsByUserId(Long userId);

    /**
     * 根据角色ID查询权限标识集合
     *
     * @param roleId 角色ID
     * @return 权限标识集合
     */
    Set<String> listMenuPermsByRoleId(Long roleId);

    /**
     * 新增菜单
     *
     * @param dto 菜单信息
     */
    void createMenu(@Valid SysMenuCreateDto dto);

    /**
     * 修改菜单
     *
     * @param dto 菜单信息
     */
    void updateMenu(@Valid SysMenuUpdateDto dto);

    /**
     * 保存菜单排序
     *
     * @param dto 菜单排序信息
     */
    void updateMenuSort(@Valid SysMenuSortDto dto);

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     */
    void deleteMenu(Long menuId);

}