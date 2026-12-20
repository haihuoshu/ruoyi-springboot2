package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysRole;
import com.ruoyi.system.query.SysRoleQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysRoleMapper extends BaseMapperPlus<SysRole> {

    /**
     * 构建数据权限过滤条件（角色可见性取决于持有该角色的用户所属部门）
     *
     * @param dataScope 数据权限过滤SQL
     * @return 数据权限过滤条件
     */
    static String buildDataScopeCondition(String dataScope) {
        return "id in (select ur.role_id from sys_user_role ur"
                + " left join sys_user u on u.id = ur.user_id"
                + " left join sys_dept d on u.dept_id = d.id where " + dataScope + ")";
    }

    /**
     * 构建角色列表查询条件
     *
     * @param query     角色查询参数
     * @param dataScope 数据权限过滤SQL
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysRoleQuery query, String dataScope) {
        return QueryWrapper.create()
                .and(SysRole::getRoleName).like(query.getRoleName(), StringUtils::isNotBlank)
                .and(SysRole::getRoleKey).like(query.getRoleKey(), StringUtils::isNotBlank)
                .and(SysRole::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(SysRole::getCreatedTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysRole::getCreatedTime).le(DateUtils.endOfDay(query.getEndDate()))
                .and(qw -> qw.and(buildDataScopeCondition(dataScope)), StringUtils.isNotBlank(dataScope))
                .orderBy(SysRole::getRoleSort).asc();
    }

    /**
     * 根据查询参数分页查询角色列表
     *
     * @param query     角色查询参数
     * @param dataScope 数据权限过滤SQL
     * @return 角色分页对象
     */
    default Page<SysRole> selectPageByQuery(SysRoleQuery query, String dataScope) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query, dataScope));
    }

    /**
     * 根据查询参数查询角色列表（不分页，用于导出与选择框）
     *
     * @param query     角色查询参数
     * @param dataScope 数据权限过滤SQL
     * @return 角色列表
     */
    default List<SysRole> selectListByQuery(SysRoleQuery query, String dataScope) {
        return selectListByQuery(buildQueryWrapper(query, dataScope));
    }

    /**
     * 根据角色名称查询角色
     *
     * @param roleName 角色名称
     * @return 角色信息
     */
    default SysRole selectOneByRoleName(String roleName) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysRole::getRoleName).eq(roleName);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据权限字符查询角色
     *
     * @param roleKey 权限字符
     * @return 角色信息
     */
    default SysRole selectOneByRoleKey(String roleKey) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysRole::getRoleKey).eq(roleKey);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据角色ID统计用户分配数
     *
     * @param roleId 角色ID
     * @return 用户分配数
     */
    default long countUserByRoleId(Long roleId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .from("sys_user_role")
                .and("role_id = " + roleId);

        return Db.selectCountByQuery(wrapper);
    }

    /**
     * 根据角色ID与数据权限统计角色数（用于数据权限校验）
     *
     * @param roleId    角色ID
     * @param dataScope 数据权限过滤SQL
     * @return 角色数
     */
    default long countByIdAndDataScope(Long roleId, String dataScope) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysRole::getId).eq(roleId)
                .and(qw -> qw.and(buildDataScopeCondition(dataScope)), StringUtils.isNotBlank(dataScope));

        return selectCountByQuery(wrapper);
    }

    /**
     * 根据用户ID查询角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> selectListByUserId(Long userId);

    /**
     * 根据用户名查询角色列表
     *
     * @param userName 用户名
     * @return 角色列表
     */
    List<SysRole> selectListByUserName(String userName);

}