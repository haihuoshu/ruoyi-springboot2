package com.ruoyi.system.mapper;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysDept;
import com.ruoyi.system.query.SysDeptQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * 部门表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysDeptMapper extends BaseMapperPlus<SysDept> {

    /**
     * 根据查询参数查询部门列表
     *
     * @param query     部门查询参数
     * @param dataScope 数据权限过滤SQL
     * @return 部门列表
     */
    default List<SysDept> selectListByQuery(SysDeptQuery query, String dataScope) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDept::getDeptName).like(query.getDeptName(), StringUtils::isNotBlank)
                .and(SysDept::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(qw -> qw.and(dataScope), StringUtils.isNotBlank(dataScope))
                .orderBy(SysDept::getParentId).asc()
                .orderBy(SysDept::getOrderNum).asc();

        return selectListByQuery(wrapper);
    }

    /**
     * 根据部门名称与父部门ID查询部门
     *
     * @param deptName 部门名称
     * @param parentId 父部门ID
     * @return 部门信息
     */
    default SysDept selectOneByDeptName(String deptName, Long parentId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDept::getDeptName).eq(deptName)
                .and(SysDept::getParentId).eq(parentId);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据部门ID查询所有子部门
     *
     * @param deptId 部门ID
     * @return 子部门列表
     */
    default List<SysDept> selectChildrenByDeptId(Long deptId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and("find_in_set(" + deptId + ", ancestors)");

        return selectListByQuery(wrapper);
    }

    /**
     * 根据部门ID统计正常状态的子部门数
     *
     * @param deptId 部门ID
     * @return 正常状态的子部门数
     */
    default long countNormalChildrenByDeptId(Long deptId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDept::getStatus).eq(UserConstants.DEPT_NORMAL)
                .and("find_in_set(" + deptId + ", ancestors)");

        return selectCountByQuery(wrapper);
    }

    /**
     * 根据部门ID统计直接子部门数
     *
     * @param deptId 部门ID
     * @return 直接子部门数
     */
    default long countChildByDeptId(Long deptId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDept::getParentId).eq(deptId);

        return selectCountByQuery(wrapper);
    }

    /**
     * 根据部门ID统计未删除的用户数
     *
     * @param deptId 部门ID
     * @return 用户数
     */
    default long countUserByDeptId(Long deptId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .from("sys_user")
                .and("dept_id = " + deptId)
                .and("del_flag = '0'");

        return Db.selectCountByQuery(wrapper);
    }

    /**
     * 批量启用部门
     *
     * @param deptIds 部门ID集合
     */
    default void updateDeptStatusNormal(Collection<Long> deptIds) {
        SysDept entity = new SysDept();
        entity.setStatus(UserConstants.DEPT_NORMAL);

        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysDept::getId).in(deptIds);

        updateByQuery(entity, wrapper);
    }

    /**
     * 根据角色ID查询部门ID列表
     *
     * @param roleId            角色ID
     * @param deptCheckStrictly 部门树选择项是否关联显示
     * @return 选中部门ID列表
     */
    List<Long> selectDeptListByRoleId(@Param("roleId") Long roleId, @Param("deptCheckStrictly") boolean deptCheckStrictly);

}
