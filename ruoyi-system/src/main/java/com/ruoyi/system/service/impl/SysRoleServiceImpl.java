package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.aspectj.DataScopeAspect;
import com.ruoyi.framework.security.context.PermissionContextHolder;
import com.ruoyi.system.converter.SysRoleConverter;
import com.ruoyi.system.domain.SysRoleDept;
import com.ruoyi.system.domain.SysRoleMenu;
import com.ruoyi.system.domain.SysUserRole;
import com.ruoyi.system.dto.*;
import com.ruoyi.system.entity.SysRole;
import com.ruoyi.system.mapper.SysRoleDeptMapper;
import com.ruoyi.system.mapper.SysRoleMapper;
import com.ruoyi.system.mapper.SysRoleMenuMapper;
import com.ruoyi.system.mapper.SysUserRoleMapper;
import com.ruoyi.system.query.SysDeptQuery;
import com.ruoyi.system.query.SysRoleQuery;
import com.ruoyi.system.service.SysDeptService;
import com.ruoyi.system.service.SysRoleService;
import com.ruoyi.system.vo.SysRoleDeptTreeVo;
import com.ruoyi.system.vo.SysRoleVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysRoleServiceImpl implements SysRoleService {

    /**
     * 超级管理员角色ID
     */
    private static final Long ADMIN_ROLE_ID = 1L;

    @Resource
    private SysRoleConverter sysRoleConverter;
    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;
    @Resource
    private SysRoleDeptMapper roleDeptMapper;
    @Resource
    private SysUserRoleMapper userRoleMapper;
    @Resource
    private SysDeptService deptService;

    /**
     * 分页查询角色列表
     *
     * @param query 角色查询参数
     * @return 角色分页对象
     */
    @Override
    public Page<SysRoleVo> pageRole(SysRoleQuery query) {
        return sysRoleMapper.selectPageByQuery(query, this.buildDataScopeSql())
                .map(sysRoleConverter::toVo);
    }

    /**
     * 查询角色列表（不分页，用于导出）
     *
     * @param query 角色查询参数
     * @return 角色列表
     */
    @Override
    public List<SysRoleVo> listRole(SysRoleQuery query) {
        return sysRoleConverter.toVo(sysRoleMapper.selectListByQuery(query, this.buildDataScopeSql()));
    }

    /**
     * 查询角色信息
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    @Override
    public SysRoleVo getRole(Long roleId) {
        SysRole role = this.validateRoleExists(roleId);
        this.checkRoleDataScope(roleId);
        return sysRoleConverter.toVo(role);
    }

    /**
     * 查询所有角色（用于选择框）
     *
     * @return 角色列表
     */
    @Override
    public List<SysRoleVo> listRoleAll() {
        return sysRoleConverter.toVo(sysRoleMapper.selectListByQuery(new SysRoleQuery(), this.buildDataScopeSql()));
    }

    /**
     * 根据用户ID查询角色列表（含用户是否持有标识）
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<SysRoleVo> listRoleByUserId(Long userId) {
        Set<Long> userRoleIds = sysRoleMapper.selectListByUserId(userId).stream()
                .map(SysRole::getId)
                .collect(Collectors.toSet());
        List<SysRoleVo> roles = this.listRoleAll();
        roles.forEach(role -> role.setFlag(userRoleIds.contains(Long.valueOf(role.getId()))));
        return roles;
    }

    /**
     * 根据用户ID查询角色权限字符集合
     *
     * @param userId 用户ID
     * @return 角色权限字符集合
     */
    @Override
    public Set<String> listRolePermsByUserId(Long userId) {
        List<SysRole> roles = sysRoleMapper.selectListByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (SysRole role : roles) {
            if (StringUtils.isNotEmpty(role.getRoleKey())) {
                permsSet.addAll(Arrays.asList(role.getRoleKey().trim().split(",")));
            }
        }
        return permsSet;
    }

    /**
     * 查询角色部门树信息（含选中部门ID列表）
     *
     * @param roleId 角色ID
     * @return 角色部门树信息
     */
    @Override
    public SysRoleDeptTreeVo listRoleDeptTree(Long roleId) {
        this.validateRoleExists(roleId);
        SysRoleDeptTreeVo vo = new SysRoleDeptTreeVo();
        vo.setCheckedKeys(deptService.listDeptIdsByRoleId(roleId));
        vo.setDepts(deptService.listDeptTree(new SysDeptQuery()));
        return vo;
    }

    /**
     * 新增角色
     *
     * @param dto 角色信息
     */
    @Override
    public void createRole(SysRoleCreateDto dto) {
        this.validateRoleNameUnique(null, dto.getRoleName());
        this.validateRoleKeyUnique(null, dto.getRoleKey());

        SysRole entity = sysRoleConverter.toEntity(dto);
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.ROLE_NORMAL));

        sysRoleMapper.insert(entity);
        this.insertRoleMenu(entity.getId(), dto.getMenuIds());
    }

    /**
     * 修改角色
     *
     * @param dto 角色信息
     */
    @Override
    public void updateRole(SysRoleUpdateDto dto) {
        this.validateRoleAllowed(dto.getId());
        this.checkRoleDataScope(dto.getId());
        this.validateRoleExists(dto.getId());
        this.validateRoleNameUnique(dto.getId(), dto.getRoleName());
        this.validateRoleKeyUnique(dto.getId(), dto.getRoleKey());

        SysRole entity = sysRoleConverter.toEntity(dto);
        sysRoleMapper.update(entity);

        // 重建角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(dto.getId());
        this.insertRoleMenu(dto.getId(), dto.getMenuIds());
    }

    /**
     * 修改角色状态
     *
     * @param dto 角色状态信息
     */
    @Override
    public void updateRoleStatus(SysRoleStatusDto dto) {
        this.validateRoleAllowed(dto.getId());
        this.checkRoleDataScope(dto.getId());
        this.validateRoleExists(dto.getId());

        SysRole entity = new SysRole();
        entity.setId(dto.getId());
        entity.setStatus(dto.getStatus());
        sysRoleMapper.update(entity);
    }

    /**
     * 修改角色数据权限
     *
     * @param dto 角色数据权限信息
     */
    @Override
    public void updateDataScope(SysRoleDataScopeDto dto) {
        this.validateRoleAllowed(dto.getId());
        this.checkRoleDataScope(dto.getId());
        this.validateRoleExists(dto.getId());

        SysRole entity = new SysRole();
        entity.setId(dto.getId());
        entity.setDataScope(dto.getDataScope());
        sysRoleMapper.update(entity);

        // 重建角色与部门关联（数据权限）
        roleDeptMapper.deleteRoleDeptByRoleId(dto.getId());
        if (StringUtils.equals(Constants.Dept.DATA_SCOPE_CUSTOM, dto.getDataScope())) {
            this.insertRoleDept(dto.getId(), dto.getDeptIds());
        }
    }

    /**
     * 批量删除角色
     *
     * @param roleIds 需要删除的角色ID
     */
    @Override
    public void deleteRole(List<Long> roleIds) {
        for (Long roleId : roleIds) {
            this.validateRoleAllowed(roleId);
            this.checkRoleDataScope(roleId);
            SysRole role = this.validateRoleExists(roleId);
            if (sysRoleMapper.countUserByRoleId(roleId) > 0) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenu(roleIds.toArray(new Long[0]));
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDept(roleIds.toArray(new Long[0]));
        sysRoleMapper.deleteBatchByIds(roleIds);
    }

    /**
     * 校验角色是否有数据权限
     *
     * @param roleIds 角色ID
     */
    @Override
    public void checkRoleDataScope(Long... roleIds) {
        if (SecurityUtils.isAdmin() || ArrayUtils.isEmpty(roleIds)) {
            return;
        }
        String dataScope = this.buildDataScopeSql();
        if (StringUtils.isBlank(dataScope)) {
            return;
        }
        for (Long roleId : roleIds) {
            if (Objects.isNull(roleId)) {
                continue;
            }
            if (sysRoleMapper.countByIdAndDataScope(roleId, dataScope) == 0) {
                throw new ServiceException("没有权限访问角色数据！");
            }
        }
    }

    /**
     * 批量取消授权用户角色
     *
     * @param dto 角色授权用户信息
     */
    @Override
    public void deleteAuthUsers(SysRoleAuthDto dto) {
        userRoleMapper.deleteUserRoleInfos(dto.getRoleId(), dto.getUserIds().toArray(new Long[0]));
    }

    /**
     * 批量授权用户角色
     *
     * @param dto 角色授权用户信息
     */
    @Override
    public void insertAuthUsers(SysRoleAuthDto dto) {
        this.checkRoleDataScope(dto.getRoleId());

        List<SysUserRole> list = new ArrayList<>();
        for (Long userId : dto.getUserIds()) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(dto.getRoleId());
            list.add(ur);
        }
        userRoleMapper.batchUserRole(list);
    }

    /**
     * 新增角色与菜单关联
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    private void insertRoleMenu(Long roleId, List<Long> menuIds) {
        if (CollectionUtils.isEmpty(menuIds)) {
            return;
        }
        List<SysRoleMenu> list = new ArrayList<>();
        for (Long menuId : menuIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(menuId);
            list.add(rm);
        }
        roleMenuMapper.batchRoleMenu(list);
    }

    /**
     * 新增角色与部门关联（数据权限）
     *
     * @param roleId  角色ID
     * @param deptIds 部门ID列表
     */
    private void insertRoleDept(Long roleId, List<Long> deptIds) {
        if (CollectionUtils.isEmpty(deptIds)) {
            return;
        }
        List<SysRoleDept> list = new ArrayList<>();
        for (Long deptId : deptIds) {
            SysRoleDept rd = new SysRoleDept();
            rd.setRoleId(roleId);
            rd.setDeptId(deptId);
            list.add(rd);
        }
        roleDeptMapper.batchRoleDept(list);
    }

    /**
     * 校验角色是否存在
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    private SysRole validateRoleExists(Long roleId) {
        SysRole role = sysRoleMapper.selectOneById(roleId);
        if (Objects.isNull(role)) {
            throw new ServiceException("角色不存在");
        }
        return role;
    }

    /**
     * 校验角色是否允许操作
     *
     * @param roleId 角色ID
     */
    private void validateRoleAllowed(Long roleId) {
        if (Objects.equals(ADMIN_ROLE_ID, roleId)) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
    }

    /**
     * 校验角色名称是否唯一
     *
     * @param roleId   角色ID
     * @param roleName 角色名称
     */
    private void validateRoleNameUnique(Long roleId, String roleName) {
        SysRole role = sysRoleMapper.selectOneByRoleName(roleName);
        if (Objects.nonNull(role) && ObjectUtils.notEqual(role.getId(), roleId)) {
            throw new ServiceException("角色名称已存在");
        }
    }

    /**
     * 校验权限字符是否唯一
     *
     * @param roleId  角色ID
     * @param roleKey 权限字符
     */
    private void validateRoleKeyUnique(Long roleId, String roleKey) {
        SysRole role = sysRoleMapper.selectOneByRoleKey(roleKey);
        if (Objects.nonNull(role) && ObjectUtils.notEqual(role.getId(), roleId)) {
            throw new ServiceException("权限字符已存在");
        }
    }

    /**
     * 构建当前登录用户的角色数据权限过滤SQL
     *
     * @return 数据权限过滤SQL，无过滤条件时返回空字符串
     */
    private String buildDataScopeSql() {
        Authentication authentication = SecurityUtils.getAuthentication();
        if (Objects.isNull(authentication) || !(authentication.getPrincipal() instanceof LoginUser)) {
            return StringUtils.EMPTY;
        }
        SysUser currentUser = ((LoginUser) authentication.getPrincipal()).getUser();
        // 超级管理员不过滤数据
        if (Objects.isNull(currentUser) || currentUser.isAdmin()) {
            return StringUtils.EMPTY;
        }
        return DataScopeAspect.buildDataScopeSql(currentUser, StringUtils.EMPTY, "d", "user_id", "id",
                PermissionContextHolder.getContext());
    }

}
