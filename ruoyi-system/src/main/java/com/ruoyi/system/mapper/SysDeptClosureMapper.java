package com.ruoyi.system.mapper;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysDeptClosure;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门闭包表 数据访问层
 * <p>
 * 维护与查询部门层级闭包关系（sys_dept_closure），替代部门表原祖级列表字段。
 * <p>
 * 查询类方法使用 MyBatis-Flex 实体（{@link SysDeptClosure}）与 lambda 条件；
 * 写入类方法保留 XML 手写 SQL：闭包维护涉及 UNION ALL、同表派生表子查询
 * （规避 MySQL 同表 DELETE 子查询限制）与 CROSS JOIN 交叉积深度计算，
 * 实体插入无法安全表达，故维持裸参数调用。
 *
 * @author haihuoshu
 */
@Mapper
public interface SysDeptClosureMapper extends BaseMapperPlus<SysDeptClosure> {

    /**
     * 新增部门时维护闭包关系：插入自身关系（depth=0）与所有祖先的组合
     * <p>
     * 父部门ID为0（根部门）时仅插入自身关系。
     *
     * @param deptId   部门ID
     * @param parentId 父部门ID（0为根部门）
     * @return 影响行数
     */
    int insertSelfAndAncestorLinks(@Param("deptId") Long deptId, @Param("parentId") Long parentId);

    /**
     * 删除部门时清除整个子树的闭包关系（含自身关系）
     *
     * @param deptId 部门ID
     * @return 影响行数
     */
    int deleteSubtree(@Param("deptId") Long deptId);

    /**
     * 父级变更时拆除子树与外部祖先的关系（保留子树内部关系与自身关系）
     *
     * @param deptId 部门ID
     * @return 影响行数
     */
    int detachSubtree(@Param("deptId") Long deptId);

    /**
     * 父级变更时将子树挂接到新父部门（按新父部门的祖先集合重建组合关系）
     * <p>
     * 新父部门ID为0（根部门）时不插入任何新关系（子树内部关系保持不变）。
     *
     * @param deptId      部门ID
     * @param newParentId 新父部门ID（0为根部门）
     * @return 影响行数
     */
    int attachSubtree(@Param("deptId") Long deptId, @Param("newParentId") Long newParentId);

    /**
     * 父级变更时重挂整个子树（拆除旧祖先关系并挂接到新父部门）
     *
     * @param deptId      部门ID
     * @param newParentId 新父部门ID（0为根部门）
     */
    default void moveSubtree(Long deptId, Long newParentId) {
        detachSubtree(deptId);
        attachSubtree(deptId, newParentId);
    }

    /**
     * 查询部门的所有祖先部门ID（不含自身，按层级升序）
     *
     * @param descendantId 部门ID
     * @return 祖先部门ID列表
     */
    default List<Long> selectAncestorIdsByDescendantId(Long descendantId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDeptClosure::getDescendantId).eq(descendantId)
                .and(SysDeptClosure::getAncestorId).ne(descendantId)
                .orderBy(SysDeptClosure::getDepth).asc();

        return selectListByQuery(wrapper).stream()
                .map(SysDeptClosure::getAncestorId)
                .collect(Collectors.toList());
    }

    /**
     * 查询部门自身及所有后代部门ID
     *
     * @param ancestorId 部门ID
     * @return 部门ID列表（含自身）
     */
    default List<Long> selectDescendantIdsByAncestorId(Long ancestorId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDeptClosure::getAncestorId).eq(ancestorId);

        return selectListByQuery(wrapper).stream()
                .map(SysDeptClosure::getDescendantId)
                .collect(Collectors.toList());
    }

    /**
     * 统计两个部门是否存在祖先-后代关系（用于上级部门环检测）
     *
     * @param ancestorId   祖先部门ID
     * @param descendantId 后代部门ID
     * @return 关系数
     */
    default long countLink(Long ancestorId, Long descendantId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDeptClosure::getAncestorId).eq(ancestorId)
                .and(SysDeptClosure::getDescendantId).eq(descendantId);

        return selectCountByQuery(wrapper);
    }
}
