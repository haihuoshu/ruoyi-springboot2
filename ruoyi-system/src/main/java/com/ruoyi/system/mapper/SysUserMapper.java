package com.ruoyi.system.mapper;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.mybatis.BaseMapperPlus;
import com.ruoyi.system.entity.SysUser;
import com.ruoyi.system.query.SysUserQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Objects;

/**
 * 用户表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysUserMapper extends BaseMapperPlus<SysUser> {

    /**
     * 构建数据权限过滤条件（通过子查询关联用户所属部门，避免联表去重）
     *
     * @param dataScope 数据权限过滤SQL
     * @return 数据权限过滤条件
     */
    static String buildDataScopeCondition(String dataScope) {
        return "id in (select u.id from sys_user u"
                + " left join sys_dept d on u.dept_id = d.id where " + dataScope + ")";
    }

    /**
     * 构建部门过滤条件（含子部门）
     *
     * @param deptId 部门ID
     * @return 部门过滤条件
     */
    static String buildDeptCondition(Long deptId) {
        return "(dept_id = " + deptId
                + " or dept_id in (select id from sys_dept where find_in_set(" + deptId + ", ancestors)))";
    }

    /**
     * 构建用户列表查询条件
     *
     * @param query     用户查询参数
     * @param dataScope 数据权限过滤SQL
     * @return 查询条件
     */
    static QueryWrapper buildQueryWrapper(SysUserQuery query, String dataScope) {
        return QueryWrapper.create()
                .and(SysUser::getUserName).like(query.getUserName(), StringUtils::isNotBlank)
                .and(SysUser::getPhonenumber).like(query.getPhonenumber(), StringUtils::isNotBlank)
                .and(SysUser::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .and(SysUser::getCreatedTime).ge(DateUtils.startOfDay(query.getStartDate()))
                .and(SysUser::getCreatedTime).le(DateUtils.endOfDay(query.getEndDate()))
                .and(qw -> qw.and(buildDeptCondition(query.getDeptId())), Objects.nonNull(query.getDeptId()))
                .and(qw -> qw.and(buildDataScopeCondition(dataScope)), StringUtils.isNotBlank(dataScope))
                .orderBy(SysUser::getId).asc();
    }

    /**
     * 构建角色授权用户列表查询条件
     *
     * @param query     用户查询参数（roleId 必填）
     * @param dataScope 数据权限过滤SQL
     * @param allocated true 查询已分配用户，false 查询未分配用户
     * @return 查询条件
     */
    static QueryWrapper buildAuthUserQueryWrapper(SysUserQuery query, String dataScope, boolean allocated) {
        String roleCondition = allocated
                ? "id in (select user_id from sys_user_role where role_id = " + query.getRoleId() + ")"
                : "id not in (select user_id from sys_user_role where role_id = " + query.getRoleId() + ")";
        return QueryWrapper.create()
                .and(SysUser::getUserName).like(query.getUserName(), StringUtils::isNotBlank)
                .and(SysUser::getPhonenumber).like(query.getPhonenumber(), StringUtils::isNotBlank)
                .and(qw -> qw.and(roleCondition), Objects.nonNull(query.getRoleId()))
                .and(qw -> qw.and(buildDataScopeCondition(dataScope)), StringUtils.isNotBlank(dataScope))
                .orderBy(SysUser::getId).asc();
    }

    /**
     * 根据查询参数分页查询用户列表
     *
     * @param query     用户查询参数
     * @param dataScope 数据权限过滤SQL
     * @return 用户分页对象
     */
    default Page<SysUser> selectPageByQuery(SysUserQuery query, String dataScope) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildQueryWrapper(query, dataScope));
    }

    /**
     * 根据查询参数查询用户列表（不分页，用于导出）
     *
     * @param query     用户查询参数
     * @param dataScope 数据权限过滤SQL
     * @return 用户列表
     */
    default List<SysUser> selectListByQuery(SysUserQuery query, String dataScope) {
        return selectListByQuery(buildQueryWrapper(query, dataScope));
    }

    /**
     * 分页查询已分配指定角色的用户列表
     *
     * @param query     用户查询参数（roleId 必填）
     * @param dataScope 数据权限过滤SQL
     * @return 用户分页对象
     */
    default Page<SysUser> selectAllocatedPage(SysUserQuery query, String dataScope) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildAuthUserQueryWrapper(query, dataScope, true));
    }

    /**
     * 分页查询未分配指定角色的用户列表
     *
     * @param query     用户查询参数（roleId 必填）
     * @param dataScope 数据权限过滤SQL
     * @return 用户分页对象
     */
    default Page<SysUser> selectUnallocatedPage(SysUserQuery query, String dataScope) {
        Long pageNumber = ObjectUtils.defaultIfNull(query.getPageNumber(), 1L);
        Long pageSize = ObjectUtils.defaultIfNull(query.getPageSize(), 10L);

        return paginate(pageNumber, pageSize, buildAuthUserQueryWrapper(query, dataScope, false));
    }

    /**
     * 根据用户账号查询用户
     *
     * @param userName 用户账号
     * @return 用户信息
     */
    default SysUser selectOneByUserName(String userName) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysUser::getUserName).eq(userName);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据手机号码查询用户
     *
     * @param phonenumber 手机号码
     * @return 用户信息
     */
    default SysUser selectOneByPhonenumber(String phonenumber) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysUser::getPhonenumber).eq(phonenumber);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据邮箱查询用户
     *
     * @param email 用户邮箱
     * @return 用户信息
     */
    default SysUser selectOneByEmail(String email) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysUser::getEmail).eq(email);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据用户ID与数据权限统计用户数（用于数据权限校验）
     *
     * @param userId    用户ID
     * @param dataScope 数据权限过滤SQL
     * @return 用户数
     */
    default long countByIdAndDataScope(Long userId, String dataScope) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysUser::getId).eq(userId)
                .and(qw -> qw.and(buildDataScopeCondition(dataScope)), StringUtils.isNotBlank(dataScope));

        return selectCountByQuery(wrapper);
    }

    /**
     * 根据用户名查询用户（含部门与角色，供登录认证使用）
     *
     * @param userName 用户名
     * @return 用户信息（common 认证模型）
     */
    com.ruoyi.common.core.domain.entity.SysUser selectUserByUserName(String userName);

    /**
     * 根据用户ID查询用户（含部门与角色，供个人信息使用）
     *
     * @param userId 用户ID
     * @return 用户信息（common 认证模型）
     */
    com.ruoyi.common.core.domain.entity.SysUser selectUserById(Long userId);

}