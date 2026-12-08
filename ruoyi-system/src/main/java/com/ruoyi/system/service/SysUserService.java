package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.dto.*;
import com.ruoyi.system.entity.SysUser;
import com.ruoyi.system.query.SysUserQuery;
import com.ruoyi.system.vo.SysUserAuthRoleVo;
import com.ruoyi.system.vo.SysUserInfoVo;
import com.ruoyi.system.vo.SysUserProfileVo;
import com.ruoyi.system.vo.SysUserVo;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户表 服务层
 *
 * @author haihuoshu
 */
public interface SysUserService {

    /**
     * 分页查询用户列表
     *
     * @param query 用户查询参数
     * @return 用户分页对象
     */
    Page<SysUserVo> pageUser(@Valid SysUserQuery query);

    /**
     * 查询用户列表（不分页，用于导出）
     *
     * @param query 用户查询参数
     * @return 用户列表
     */
    List<SysUserVo> listUser(SysUserQuery query);

    /**
     * 查询用户详情（含岗位/角色回显与选择框数据）
     *
     * @param userId 用户ID（为空时仅返回选择框数据，用于新增表单）
     * @return 用户详情
     */
    SysUserInfoVo getUserInfo(Long userId);

    /**
     * 查询用户授权角色信息（含角色持有标识）
     *
     * @param userId 用户ID
     * @return 用户授权角色信息
     */
    SysUserAuthRoleVo getUserAuthRole(Long userId);

    /**
     * 新增用户
     *
     * @param dto 用户信息
     */
    void createUser(@Valid SysUserCreateDto dto);

    /**
     * 修改用户
     *
     * @param dto 用户信息
     */
    void updateUser(@Valid SysUserUpdateDto dto);

    /**
     * 修改用户状态
     *
     * @param dto 用户状态信息
     */
    void updateUserStatus(@Valid SysUserStatusDto dto);

    /**
     * 重置用户密码
     *
     * @param dto 重置密码信息
     */
    void resetPwd(@Valid SysUserResetPwdDto dto);

    /**
     * 批量删除用户
     *
     * @param userIds 需要删除的用户ID
     */
    void deleteUser(List<Long> userIds);

    /**
     * 用户授权角色
     *
     * @param dto 用户授权角色信息
     */
    void insertUserAuth(@Valid SysUserAuthRoleDto dto);

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户ID
     */
    void checkUserDataScope(Long userId);

    /**
     * 分页查询已分配指定角色的用户列表
     *
     * @param query 用户查询参数（roleId 必填）
     * @return 用户分页对象
     */
    Page<SysUserVo> pageAllocatedUser(@Valid SysUserQuery query);

    /**
     * 分页查询未分配指定角色的用户列表
     *
     * @param query 用户查询参数（roleId 必填）
     * @return 用户分页对象
     */
    Page<SysUserVo> pageUnallocatedUser(@Valid SysUserQuery query);

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @return 结果
     */
    String importUser(List<SysUserImportDto> userList, Boolean isUpdateSupport);

    /**
     * 查询个人信息（用户信息 + 角色组/岗位组）
     *
     * @param userId 用户ID
     * @return 个人信息
     */
    SysUserProfileVo getUserProfile(Long userId);

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    String selectUserRoleGroup(String userName);

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    String selectUserPostGroup(String userName);

    /**
     * 修改用户个人信息
     *
     * @param userId 用户ID
     * @param dto    个人信息
     * @return 结果
     */
    boolean updateUserProfile(Long userId, @Valid SysUserProfileDto dto);

    /**
     * 修改用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    boolean updateUserAvatar(Long userId, String avatar);

    /**
     * 更新用户登录信息（IP和登录时间）
     *
     * @param userId    用户ID
     * @param loginIp   登录IP地址
     * @param loginDate 登录时间
     */
    void updateLoginInfo(Long userId, String loginIp, LocalDateTime loginDate);

    /**
     * 重置用户密码（个人信息修改密码使用，密码已加密）
     *
     * @param userId   用户ID
     * @param password 密码（已加密）
     * @return 结果
     */
    boolean resetUserPwd(Long userId, String password);

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    boolean registerUser(SysUser user);

    /**
     * 校验用户账号是否唯一
     *
     * @param userName 用户账号
     * @return 结果
     */
    boolean checkUserNameUnique(String userName);

    /**
     * 根据用户名查询用户（含部门与角色，供登录认证使用）
     *
     * @param userName 用户名
     * @return 用户信息（common 认证模型）
     */
    com.ruoyi.common.core.domain.entity.SysUser getUserByUserName(String userName);

    /**
     * 根据用户ID查询用户（含部门与角色，供个人信息使用）
     *
     * @param userId 用户ID
     * @return 用户信息（common 认证模型）
     */
    com.ruoyi.common.core.domain.entity.SysUser getUserById(Long userId);

}
