package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.dto.*;
import com.ruoyi.system.query.SysRoleQuery;
import com.ruoyi.system.vo.SysRoleDeptTreeVo;
import com.ruoyi.system.vo.SysRoleVo;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;

/**
 * 角色表 服务层
 *
 * @author haihuoshu
 */
public interface SysRoleService {

    /**
     * 分页查询角色列表
     *
     * @param query 角色查询参数
     * @return 角色分页对象
     */
    Page<SysRoleVo> pageRole(@Valid SysRoleQuery query);

    /**
     * 查询角色列表（不分页，用于导出）
     *
     * @param query 角色查询参数
     * @return 角色列表
     */
    List<SysRoleVo> listRole(SysRoleQuery query);

    /**
     * 查询角色信息
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    SysRoleVo getRole(Long roleId);

    /**
     * 查询所有角色（用于选择框）
     *
     * @return 角色列表
     */
    List<SysRoleVo> listRoleAll();

    /**
     * 根据用户ID查询角色列表（含用户是否持有标识）
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRoleVo> listRoleByUserId(Long userId);

    /**
     * 根据用户ID查询角色权限字符集合
     *
     * @param userId 用户ID
     * @return 角色权限字符集合
     */
    Set<String> listRolePermsByUserId(Long userId);

    /**
     * 查询角色部门树信息（含选中部门ID列表）
     *
     * @param roleId 角色ID
     * @return 角色部门树信息
     */
    SysRoleDeptTreeVo listRoleDeptTree(Long roleId);

    /**
     * 新增角色
     *
     * @param dto 角色信息
     */
    void createRole(@Valid SysRoleCreateDto dto);

    /**
     * 修改角色
     *
     * @param dto 角色信息
     */
    void updateRole(@Valid SysRoleUpdateDto dto);

    /**
     * 修改角色状态
     *
     * @param dto 角色状态信息
     */
    void updateRoleStatus(@Valid SysRoleStatusDto dto);

    /**
     * 修改角色数据权限
     *
     * @param dto 角色数据权限信息
     */
    void updateDataScope(@Valid SysRoleDataScopeDto dto);

    /**
     * 批量删除角色
     *
     * @param roleIds 需要删除的角色ID
     */
    void deleteRole(List<Long> roleIds);

    /**
     * 校验角色是否有数据权限
     *
     * @param roleIds 角色ID
     */
    void checkRoleDataScope(Long... roleIds);

    /**
     * 批量取消授权用户角色
     *
     * @param dto 角色授权用户信息
     */
    void deleteAuthUsers(@Valid SysRoleAuthDto dto);

    /**
     * 批量授权用户角色
     *
     * @param dto 角色授权用户信息
     */
    void insertAuthUsers(@Valid SysRoleAuthDto dto);

}
