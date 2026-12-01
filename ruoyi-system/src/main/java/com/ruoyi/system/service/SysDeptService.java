package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.system.dto.SysDeptCreateDto;
import com.ruoyi.system.dto.SysDeptSortDto;
import com.ruoyi.system.dto.SysDeptUpdateDto;
import com.ruoyi.system.query.SysDeptQuery;
import com.ruoyi.system.vo.SysDeptVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 部门表 服务层
 *
 * @author haihuoshu
 */
public interface SysDeptService {

    /**
     * 查询部门列表
     *
     * @param query 部门查询参数
     * @return 部门列表
     */
    List<SysDeptVo> listDept(@Valid SysDeptQuery query);

    /**
     * 查询部门列表（排除指定部门及其子部门）
     *
     * @param deptId 需要排除的部门ID
     * @return 部门列表
     */
    List<SysDeptVo> listDeptExclude(Long deptId);

    /**
     * 查询部门信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    SysDeptVo getDept(Long deptId);

    /**
     * 查询部门下拉树列表
     *
     * @param query 部门查询参数
     * @return 部门下拉树列表
     */
    List<TreeSelect> listDeptTree(@Valid SysDeptQuery query);

    /**
     * 根据角色ID查询部门ID列表
     *
     * @param roleId 角色ID
     * @return 选中部门ID列表
     */
    List<Long> listDeptIdsByRoleId(Long roleId);

    /**
     * 新增部门
     *
     * @param dto 部门信息
     */
    void createDept(@Valid SysDeptCreateDto dto);

    /**
     * 修改部门
     *
     * @param dto 部门信息
     */
    void updateDept(@Valid SysDeptUpdateDto dto);

    /**
     * 保存部门排序
     *
     * @param dto 部门排序信息
     */
    void updateDeptSort(@Valid SysDeptSortDto dto);

    /**
     * 删除部门
     *
     * @param deptId 部门ID
     */
    void deleteDept(Long deptId);

    /**
     * 校验部门是否有数据权限
     *
     * @param deptId 部门ID
     */
    void checkDeptDataScope(Long deptId);

}
