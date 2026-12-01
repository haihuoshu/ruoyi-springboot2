package com.ruoyi.system.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.aspectj.DataScopeAspect;
import com.ruoyi.framework.security.context.PermissionContextHolder;
import com.ruoyi.system.converter.SysDeptConverter;
import com.ruoyi.system.dto.SysDeptCreateDto;
import com.ruoyi.system.dto.SysDeptSortDto;
import com.ruoyi.system.dto.SysDeptUpdateDto;
import com.ruoyi.system.entity.SysDept;
import com.ruoyi.system.mapper.SysDeptMapper;
import com.ruoyi.system.mapper.SysRoleMapper;
import com.ruoyi.system.query.SysDeptQuery;
import com.ruoyi.system.service.SysDeptService;
import com.ruoyi.system.vo.SysDeptVo;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 部门表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysDeptServiceImpl implements SysDeptService {

    /**
     * 根部门父ID
     */
    private static final Long ROOT_PARENT_ID = 0L;
    /**
     * 根部门祖级列表
     */
    private static final String ROOT_ANCESTORS = "0";

    @Resource
    private SysDeptConverter sysDeptConverter;
    @Resource
    private SysDeptMapper sysDeptMapper;
    @Resource
    private SysRoleMapper sysRoleMapper;

    /**
     * 查询部门列表
     *
     * @param query 部门查询参数
     * @return 部门列表
     */
    @Override
    public List<SysDeptVo> listDept(SysDeptQuery query) {
        List<SysDept> depts = sysDeptMapper.selectListByQuery(query, this.buildDataScopeSql());
        return sysDeptConverter.toVo(depts);
    }

    /**
     * 查询部门列表（排除指定部门及其子部门）
     *
     * @param deptId 需要排除的部门ID
     * @return 部门列表
     */
    @Override
    public List<SysDeptVo> listDeptExclude(Long deptId) {
        List<SysDept> depts = sysDeptMapper.selectListByQuery(new SysDeptQuery(), this.buildDataScopeSql());
        depts.removeIf(dept -> Objects.equals(dept.getId(), deptId)
                || ArrayUtils.contains(StringUtils.split(dept.getAncestors(), ","), String.valueOf(deptId)));
        return sysDeptConverter.toVo(depts);
    }

    /**
     * 查询部门信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Override
    public SysDeptVo getDept(Long deptId) {
        SysDept dept = this.validateDeptExists(deptId);
        this.checkDeptDataScope(deptId);

        SysDeptVo vo = sysDeptConverter.toVo(dept);
        if (ObjectUtils.notEqual(ROOT_PARENT_ID, dept.getParentId())) {
            SysDept parent = sysDeptMapper.selectOneById(dept.getParentId());
            if (Objects.nonNull(parent)) {
                vo.setParentName(parent.getDeptName());
            }
        }
        return vo;
    }

    /**
     * 查询部门下拉树列表
     *
     * @param query 部门查询参数
     * @return 部门下拉树列表
     */
    @Override
    public List<TreeSelect> listDeptTree(SysDeptQuery query) {
        List<SysDept> depts = sysDeptMapper.selectListByQuery(query, this.buildDataScopeSql());
        return this.buildDeptTreeSelect(depts);
    }

    /**
     * 根据角色ID查询部门ID列表
     *
     * @param roleId 角色ID
     * @return 选中部门ID列表
     */
    @Override
    public List<Long> listDeptIdsByRoleId(Long roleId) {
        SysRole role = sysRoleMapper.selectRoleById(roleId);
        if (Objects.isNull(role)) {
            throw new ServiceException("角色不存在");
        }
        return sysDeptMapper.selectDeptListByRoleId(roleId, role.isDeptCheckStrictly());
    }

    /**
     * 新增部门
     *
     * @param dto 部门信息
     */
    @Override
    public void createDept(SysDeptCreateDto dto) {
        this.validateDeptNameUnique(null, dto.getParentId(), dto.getDeptName());

        SysDept entity = sysDeptConverter.toEntity(dto);
        if (Objects.equals(ROOT_PARENT_ID, dto.getParentId())) {
            entity.setAncestors(ROOT_ANCESTORS);
        } else {
            SysDept parent = this.validateDeptExists(dto.getParentId());
            // 如果父节点不为正常状态,则不允许新增子节点
            if (!StringUtils.equals(UserConstants.DEPT_NORMAL, parent.getStatus())) {
                throw new ServiceException("部门停用，不允许新增");
            }
            entity.setAncestors(parent.getAncestors() + "," + dto.getParentId());
        }

        sysDeptMapper.insert(entity);
    }

    /**
     * 修改部门
     *
     * @param dto 部门信息
     */
    @Override
    public void updateDept(SysDeptUpdateDto dto) {
        SysDept oldDept = this.validateDeptExists(dto.getId());
        this.checkDeptDataScope(dto.getId());

        this.validateDeptNameUnique(dto.getId(), dto.getParentId(), dto.getDeptName());

        if (Objects.equals(dto.getId(), dto.getParentId())) {
            throw new ServiceException("上级部门不能是自己");
        }
        if (StringUtils.equals(UserConstants.DEPT_DISABLE, dto.getStatus())
                && sysDeptMapper.countNormalChildrenByDeptId(dto.getId()) > 0) {
            throw new ServiceException("该部门包含未停用的子部门");
        }

        SysDept entity = sysDeptConverter.toEntity(dto);
        String newAncestors = this.buildAncestors(dto.getParentId());
        if (ArrayUtils.contains(StringUtils.split(newAncestors, ","), String.valueOf(dto.getId()))) {
            throw new ServiceException("上级部门不能是自己的子部门");
        }
        entity.setAncestors(newAncestors);

        // 祖级列表变化时同步更新所有子部门
        if (ObjectUtils.notEqual(oldDept.getAncestors(), newAncestors)) {
            this.updateDeptChildren(dto.getId(), newAncestors, oldDept.getAncestors());
        }

        sysDeptMapper.update(entity);

        // 如果该部门是启用状态，则启用该部门的所有上级部门
        if (StringUtils.equals(UserConstants.DEPT_NORMAL, dto.getStatus())
                && ObjectUtils.notEqual(ROOT_ANCESTORS, newAncestors)) {
            sysDeptMapper.updateDeptStatusNormal(Arrays.asList(Convert.toLongArray(newAncestors)));
        }
    }

    /**
     * 保存部门排序
     *
     * @param dto 部门排序信息
     */
    @Override
    public void updateDeptSort(SysDeptSortDto dto) {
        for (SysDeptSortDto.Item item : dto.getItems()) {
            SysDept entity = new SysDept();
            entity.setId(item.getId());
            entity.setOrderNum(item.getOrderNum());
            sysDeptMapper.update(entity);
        }
    }

    /**
     * 删除部门
     *
     * @param deptId 部门ID
     */
    @Override
    public void deleteDept(Long deptId) {
        if (sysDeptMapper.countChildByDeptId(deptId) > 0) {
            throw new ServiceException("存在下级部门,不允许删除");
        }
        if (sysDeptMapper.countUserByDeptId(deptId) > 0) {
            throw new ServiceException("部门存在用户,不允许删除");
        }
        this.checkDeptDataScope(deptId);

        sysDeptMapper.deleteById(deptId);
    }

    /**
     * 校验部门是否有数据权限
     *
     * @param deptId 部门ID
     */
    @Override
    public void checkDeptDataScope(Long deptId) {
        String dataScope = this.buildDataScopeSql();
        if (Objects.isNull(deptId) || StringUtils.isBlank(dataScope)) {
            return;
        }
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDept::getId).eq(deptId)
                .and(dataScope);
        if (sysDeptMapper.selectCountByQuery(wrapper) == 0) {
            throw new ServiceException("没有权限访问部门数据！");
        }
    }

    /**
     * 校验部门是否存在
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    private SysDept validateDeptExists(Long deptId) {
        SysDept dept = sysDeptMapper.selectOneById(deptId);
        if (Objects.isNull(dept)) {
            throw new ServiceException("部门不存在");
        }
        return dept;
    }

    /**
     * 校验同一父部门下部门名称是否唯一
     *
     * @param deptId   部门ID
     * @param parentId 父部门ID
     * @param deptName 部门名称
     */
    private void validateDeptNameUnique(Long deptId, Long parentId, String deptName) {
        SysDept dept = sysDeptMapper.selectOneByDeptName(deptName, parentId);
        if (Objects.nonNull(dept) && ObjectUtils.notEqual(dept.getId(), deptId)) {
            throw new ServiceException("部门名称已存在");
        }
    }

    /**
     * 根据父部门ID构建祖级列表
     *
     * @param parentId 父部门ID
     * @return 祖级列表
     */
    private String buildAncestors(Long parentId) {
        if (Objects.equals(ROOT_PARENT_ID, parentId)) {
            return ROOT_ANCESTORS;
        }
        SysDept parent = this.validateDeptExists(parentId);
        return parent.getAncestors() + "," + parentId;
    }

    /**
     * 修改子部门的祖级列表
     *
     * @param deptId       被修改的部门ID
     * @param newAncestors 新的祖级列表
     * @param oldAncestors 旧的祖级列表
     */
    private void updateDeptChildren(Long deptId, String newAncestors, String oldAncestors) {
        List<SysDept> children = sysDeptMapper.selectChildrenByDeptId(deptId);
        for (SysDept child : children) {
            SysDept entity = new SysDept();
            entity.setId(child.getId());
            entity.setAncestors(child.getAncestors().replaceFirst(oldAncestors, newAncestors));
            sysDeptMapper.update(entity);
        }
    }

    /**
     * 构建部门下拉树结构
     *
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    private List<TreeSelect> buildDeptTreeSelect(List<SysDept> depts) {
        List<Long> deptIds = depts.stream().map(SysDept::getId).collect(Collectors.toList());
        // 父节点不在列表中的作为顶级节点
        List<SysDept> roots = depts.stream()
                .filter(dept -> !deptIds.contains(dept.getParentId()))
                .collect(Collectors.toList());
        if (roots.isEmpty()) {
            roots = depts;
        }
        return roots.stream().map(root -> this.buildTreeSelect(root, depts)).collect(Collectors.toList());
    }

    /**
     * 递归构建下拉树节点
     *
     * @param dept  当前部门
     * @param depts 部门列表
     * @return 下拉树节点
     */
    private TreeSelect buildTreeSelect(SysDept dept, List<SysDept> depts) {
        TreeSelect node = new TreeSelect();
        node.setId(dept.getId());
        node.setLabel(dept.getDeptName());
        node.setDisabled(StringUtils.equals(UserConstants.DEPT_DISABLE, dept.getStatus()));
        node.setChildren(depts.stream()
                .filter(child -> Objects.equals(dept.getId(), child.getParentId()))
                .map(child -> this.buildTreeSelect(child, depts))
                .collect(Collectors.toList()));
        return node;
    }

    /**
     * 构建当前登录用户的部门数据权限过滤SQL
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
        return DataScopeAspect.buildDataScopeSql(currentUser, StringUtils.EMPTY, "sys_dept", "user_id", "id",
                PermissionContextHolder.getContext());
    }

}
