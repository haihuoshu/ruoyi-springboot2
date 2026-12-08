package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.bean.BeanValidators;
import com.ruoyi.framework.aspectj.DataScopeAspect;
import com.ruoyi.framework.security.context.PermissionContextHolder;
import com.ruoyi.system.converter.SysUserConverter;
import com.ruoyi.system.domain.SysUserPost;
import com.ruoyi.system.domain.SysUserRole;
import com.ruoyi.system.dto.*;
import com.ruoyi.system.entity.SysDept;
import com.ruoyi.system.entity.SysPost;
import com.ruoyi.system.entity.SysRole;
import com.ruoyi.system.entity.SysUser;
import com.ruoyi.system.mapper.*;
import com.ruoyi.system.query.SysUserQuery;
import com.ruoyi.system.service.*;
import com.ruoyi.system.vo.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysUserServiceImpl implements SysUserService {

    private static final Logger log = LoggerFactory.getLogger(SysUserServiceImpl.class);

    /**
     * 超级管理员角色ID
     */
    private static final String ADMIN_ROLE_ID = "1";

    @Resource
    private SysUserConverter sysUserConverter;
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysRoleMapper roleMapper;
    @Resource
    private SysPostMapper postMapper;
    @Resource
    private SysDeptMapper deptMapper;
    @Resource
    private SysUserRoleMapper userRoleMapper;
    @Resource
    private SysUserPostMapper userPostMapper;
    @Resource
    private SysConfigService configService;
    @Resource
    private SysDeptService deptService;
    @Resource
    private SysRoleService roleService;
    @Resource
    private SysPostService postService;
    @Resource
    protected Validator validator;

    /**
     * 分页查询用户列表
     *
     * @param query 用户查询参数
     * @return 用户分页对象
     */
    @Override
    public Page<SysUserVo> pageUser(SysUserQuery query) {
        Page<SysUserVo> page = userMapper.selectPageByQuery(query, this.buildDataScopeSql())
                .map(sysUserConverter::toVo);
        this.fillVoExtras(page.getRecords());
        return page;
    }

    /**
     * 查询用户列表（不分页，用于导出）
     *
     * @param query 用户查询参数
     * @return 用户列表
     */
    @Override
    public List<SysUserVo> listUser(SysUserQuery query) {
        List<SysUserVo> list = sysUserConverter.toVo(userMapper.selectListByQuery(query, this.buildDataScopeSql()));
        this.fillVoExtras(list);
        return list;
    }

    /**
     * 查询用户详情（含岗位/角色回显与选择框数据）
     *
     * @param userId 用户ID（为空时仅返回选择框数据，用于新增表单）
     * @return 用户详情
     */
    @Override
    public SysUserInfoVo getUserInfo(Long userId) {
        SysUserInfoVo vo = new SysUserInfoVo();
        if (Objects.nonNull(userId)) {
            this.checkUserDataScope(userId);
            SysUser user = this.validateUserExists(userId);
            SysUserVo userVo = sysUserConverter.toVo(user);
            this.fillVoExtras(Collections.singletonList(userVo));
            vo.setUser(userVo);
            vo.setPostIds(postService.listPostIdsByUserId(userId));
            vo.setRoleIds(roleMapper.selectListByUserId(userId).stream()
                    .map(SysRole::getId)
                    .collect(Collectors.toList()));
        }
        List<SysRoleVo> roles = roleService.listRoleAll();
        vo.setRoles(SecurityUtils.isAdmin(userId) ? roles : roles.stream()
                .filter(r -> !ADMIN_ROLE_ID.equals(r.getId()))
                .collect(Collectors.toList()));
        vo.setPosts(postService.listPostAll());
        return vo;
    }

    /**
     * 查询用户授权角色信息（含角色持有标识）
     *
     * @param userId 用户ID
     * @return 用户授权角色信息
     */
    @Override
    public SysUserAuthRoleVo getUserAuthRole(Long userId) {
        SysUser user = this.validateUserExists(userId);
        SysUserVo userVo = sysUserConverter.toVo(user);
        this.fillVoExtras(Collections.singletonList(userVo));

        List<SysRoleVo> roles = roleService.listRoleByUserId(userId);
        SysUserAuthRoleVo vo = new SysUserAuthRoleVo();
        vo.setUser(userVo);
        vo.setRoles(SecurityUtils.isAdmin(userId) ? roles : roles.stream()
                .filter(r -> !ADMIN_ROLE_ID.equals(r.getId()))
                .collect(Collectors.toList()));
        return vo;
    }

    /**
     * 新增用户
     *
     * @param dto 用户信息
     */
    @Override
    public void createUser(SysUserCreateDto dto) {
        deptService.checkDeptDataScope(dto.getDeptId());
        roleService.checkRoleDataScope(this.toRoleIdArray(dto.getRoleIds()));
        this.validateUserNameUnique(null, dto.getUserName());
        this.validatePhoneUnique(null, dto.getPhonenumber());
        this.validateEmailUnique(null, dto.getEmail());
        if (StringUtils.isBlank(dto.getPassword())) {
            throw new ServiceException("用户密码不能为空");
        }

        SysUser entity = sysUserConverter.toEntity(dto);
        entity.setPassword(SecurityUtils.encryptPassword(dto.getPassword()));
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.NORMAL));

        userMapper.insert(entity);
        this.insertUserPost(entity.getId(), dto.getPostIds());
        this.insertUserRole(entity.getId(), dto.getRoleIds());
    }

    /**
     * 修改用户
     *
     * @param dto 用户信息
     */
    @Override
    public void updateUser(SysUserUpdateDto dto) {
        this.validateUserAllowed(dto.getId());
        this.checkUserDataScope(dto.getId());
        this.validateUserExists(dto.getId());
        deptService.checkDeptDataScope(dto.getDeptId());
        roleService.checkRoleDataScope(this.toRoleIdArray(dto.getRoleIds()));
        this.validateUserNameUnique(dto.getId(), dto.getUserName());
        this.validatePhoneUnique(dto.getId(), dto.getPhonenumber());
        this.validateEmailUnique(dto.getId(), dto.getEmail());

        SysUser entity = sysUserConverter.toEntity(dto);
        // 修改用户不更新密码，密码通过重置密码接口维护
        entity.setPassword(null);
        userMapper.update(entity);

        // 重建用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(dto.getId());
        this.insertUserRole(dto.getId(), dto.getRoleIds());
        // 重建用户与岗位关联
        userPostMapper.deleteUserPostByUserId(dto.getId());
        this.insertUserPost(dto.getId(), dto.getPostIds());
    }

    /**
     * 修改用户状态
     *
     * @param dto 用户状态信息
     */
    @Override
    public void updateUserStatus(SysUserStatusDto dto) {
        this.validateUserAllowed(dto.getId());
        this.checkUserDataScope(dto.getId());
        this.validateUserExists(dto.getId());

        SysUser entity = new SysUser();
        entity.setId(dto.getId());
        entity.setStatus(dto.getStatus());
        userMapper.update(entity);
    }

    /**
     * 重置用户密码
     *
     * @param dto 重置密码信息
     */
    @Override
    public void resetPwd(SysUserResetPwdDto dto) {
        this.validateUserAllowed(dto.getId());
        this.checkUserDataScope(dto.getId());
        this.validateUserExists(dto.getId());

        this.resetUserPwd(dto.getId(), SecurityUtils.encryptPassword(dto.getPassword()));
    }

    /**
     * 批量删除用户
     *
     * @param userIds 需要删除的用户ID
     */
    @Override
    public void deleteUser(List<Long> userIds) {
        if (userIds.contains(SecurityUtils.getUserId())) {
            throw new ServiceException("当前用户不能删除");
        }
        for (Long userId : userIds) {
            this.validateUserAllowed(userId);
            this.checkUserDataScope(userId);
        }
        // 删除用户与角色关联
        userRoleMapper.deleteUserRole(userIds.toArray(new Long[0]));
        // 删除用户与岗位关联
        userPostMapper.deleteUserPost(userIds.toArray(new Long[0]));
        userMapper.deleteBatchByIds(userIds);
    }

    /**
     * 用户授权角色
     *
     * @param dto 用户授权角色信息
     */
    @Override
    public void insertUserAuth(SysUserAuthRoleDto dto) {
        this.checkUserDataScope(dto.getUserId());
        roleService.checkRoleDataScope(this.toRoleIdArray(dto.getRoleIds()));

        userRoleMapper.deleteUserRoleByUserId(dto.getUserId());
        this.insertUserRole(dto.getUserId(), dto.getRoleIds());
    }

    /**
     * 校验用户是否有数据权限
     *
     * @param userId 用户ID
     */
    @Override
    public void checkUserDataScope(Long userId) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        String dataScope = this.buildDataScopeSql();
        if (StringUtils.isBlank(dataScope)) {
            return;
        }
        if (userMapper.countByIdAndDataScope(userId, dataScope) == 0) {
            throw new ServiceException("没有权限访问用户数据！");
        }
    }

    /**
     * 分页查询已分配指定角色的用户列表
     *
     * @param query 用户查询参数（roleId 必填）
     * @return 用户分页对象
     */
    @Override
    public Page<SysUserVo> pageAllocatedUser(SysUserQuery query) {
        this.validateRoleId(query);
        Page<SysUserVo> page = userMapper.selectAllocatedPage(query, this.buildDataScopeSql())
                .map(sysUserConverter::toVo);
        this.fillVoExtras(page.getRecords());
        return page;
    }

    /**
     * 分页查询未分配指定角色的用户列表
     *
     * @param query 用户查询参数（roleId 必填）
     * @return 用户分页对象
     */
    @Override
    public Page<SysUserVo> pageUnallocatedUser(SysUserQuery query) {
        this.validateRoleId(query);
        Page<SysUserVo> page = userMapper.selectUnallocatedPage(query, this.buildDataScopeSql())
                .map(sysUserConverter::toVo);
        this.fillVoExtras(page.getRecords());
        return page;
    }

    /**
     * 导入用户数据
     *
     * @param userList        用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @return 结果
     */
    @Override
    public String importUser(List<SysUserImportDto> userList, Boolean isUpdateSupport) {
        if (CollectionUtils.isEmpty(userList)) {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (SysUserImportDto dto : userList) {
            try {
                // 验证是否存在这个用户
                SysUser u = userMapper.selectOneByUserName(dto.getUserName());
                if (Objects.isNull(u)) {
                    BeanValidators.validateWithException(validator, dto);
                    deptService.checkDeptDataScope(dto.getDeptId());
                    String password = configService.getConfigValue("sys.user.initPassword");
                    SysUser entity = sysUserConverter.toEntity(dto);
                    entity.setPassword(SecurityUtils.encryptPassword(password));
                    userMapper.insert(entity);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、账号 ").append(dto.getUserName()).append(" 导入成功");
                } else if (isUpdateSupport) {
                    BeanValidators.validateWithException(validator, dto);
                    this.validateUserAllowed(u.getId());
                    this.checkUserDataScope(u.getId());
                    deptService.checkDeptDataScope(dto.getDeptId());
                    SysUser entity = sysUserConverter.toEntity(dto);
                    entity.setId(u.getId());
                    entity.setDeptId(u.getDeptId());
                    userMapper.update(entity);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、账号 ").append(dto.getUserName()).append(" 更新成功");
                } else {
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、账号 ").append(dto.getUserName()).append(" 已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>" + failureNum + "、账号 " + dto.getUserName() + " 导入失败：";
                failureMsg.append(msg).append(e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }

    /**
     * 查询个人信息（用户信息 + 角色组/岗位组）
     *
     * @param userId 用户ID
     * @return 个人信息
     */
    @Override
    public SysUserProfileVo getUserProfile(Long userId) {
        com.ruoyi.common.core.domain.entity.SysUser user = this.getUserById(userId);
        if (Objects.isNull(user)) {
            throw new ServiceException("用户不存在");
        }

        SysUserProfileVo vo = new SysUserProfileVo();
        vo.setUser(sysUserConverter.toVo(user));
        vo.setRoleGroup(this.selectUserRoleGroup(user.getUserName()));
        vo.setPostGroup(this.selectUserPostGroup(user.getUserName()));
        return vo;
    }

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserRoleGroup(String userName) {
        List<SysRole> list = roleMapper.selectListByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysRole::getRoleName).collect(Collectors.joining(","));
    }

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    @Override
    public String selectUserPostGroup(String userName) {
        List<SysPost> list = postMapper.selectPostsByUserName(userName);
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return list.stream().map(SysPost::getPostName).collect(Collectors.joining(","));
    }

    /**
     * 修改用户个人信息
     *
     * @param userId 用户ID
     * @param dto    个人信息
     * @return 结果
     */
    @Override
    public boolean updateUserProfile(Long userId, SysUserProfileDto dto) {
        this.validatePhoneUnique(userId, dto.getPhonenumber());
        this.validateEmailUnique(userId, dto.getEmail());

        SysUser entity = new SysUser();
        entity.setId(userId);
        entity.setNickName(dto.getNickName());
        entity.setEmail(dto.getEmail());
        entity.setPhonenumber(dto.getPhonenumber());
        entity.setSex(dto.getSex());
        return userMapper.update(entity) > 0;
    }

    /**
     * 修改用户头像
     *
     * @param userId 用户ID
     * @param avatar 头像地址
     * @return 结果
     */
    @Override
    public boolean updateUserAvatar(Long userId, String avatar) {
        SysUser entity = new SysUser();
        entity.setId(userId);
        entity.setAvatar(avatar);
        return userMapper.update(entity) > 0;
    }

    /**
     * 更新用户登录信息（IP和登录时间）
     *
     * @param userId    用户ID
     * @param loginIp   登录IP地址
     * @param loginDate 登录时间
     */
    @Override
    public void updateLoginInfo(Long userId, String loginIp, LocalDateTime loginDate) {
        SysUser entity = new SysUser();
        entity.setId(userId);
        entity.setLoginIp(loginIp);
        entity.setLoginDate(loginDate);
        userMapper.update(entity);
    }

    /**
     * 重置用户密码（个人信息修改密码使用，密码已加密）
     *
     * @param userId   用户ID
     * @param password 密码（已加密）
     * @return 结果
     */
    @Override
    public boolean resetUserPwd(Long userId, String password) {
        SysUser entity = new SysUser();
        entity.setId(userId);
        entity.setPassword(password);
        entity.setPwdUpdateDate(LocalDateTime.now());
        return userMapper.update(entity) > 0;
    }

    /**
     * 注册用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Override
    public boolean registerUser(SysUser user) {
        return userMapper.insert(user) > 0;
    }

    /**
     * 校验用户账号是否唯一
     *
     * @param userName 用户账号
     * @return 结果
     */
    @Override
    public boolean checkUserNameUnique(String userName) {
        return Objects.isNull(userMapper.selectOneByUserName(userName));
    }

    /**
     * 根据用户名查询用户（含部门与角色，供登录认证使用）
     *
     * @param userName 用户名
     * @return 用户信息（common 认证模型）
     */
    @Override
    public com.ruoyi.common.core.domain.entity.SysUser getUserByUserName(String userName) {
        return userMapper.selectUserByUserName(userName);
    }

    /**
     * 根据用户ID查询用户（含部门与角色，供个人信息使用）
     *
     * @param userId 用户ID
     * @return 用户信息（common 认证模型）
     */
    @Override
    public com.ruoyi.common.core.domain.entity.SysUser getUserById(Long userId) {
        return userMapper.selectUserById(userId);
    }

    /**
     * 填充Vo附加信息（管理员标识、部门名称与负责人）
     *
     * @param vos 用户Vo列表
     */
    private void fillVoExtras(List<SysUserVo> vos) {
        if (CollectionUtils.isEmpty(vos)) {
            return;
        }
        Set<Long> deptIds = vos.stream()
                .map(SysUserVo::getDeptId)
                .filter(StringUtils::isNotBlank)
                .map(Long::valueOf)
                .collect(Collectors.toSet());
        Map<Long, SysDept> deptMap = deptIds.isEmpty() ? Collections.emptyMap()
                : deptMapper.selectListByIds(deptIds).stream()
                .collect(Collectors.toMap(SysDept::getId, Function.identity()));
        for (SysUserVo vo : vos) {
            vo.setAdmin(SecurityUtils.isAdmin(Long.valueOf(vo.getId())));
            if (StringUtils.isNotBlank(vo.getDeptId())) {
                SysDept dept = deptMap.get(Long.valueOf(vo.getDeptId()));
                if (Objects.nonNull(dept)) {
                    vo.setDeptName(dept.getDeptName());
                    vo.setDeptLeader(dept.getLeader());
                }
            }
        }
    }

    /**
     * 新增用户与角色关联
     *
     * @param userId  用户ID
     * @param roleIds 角色ID列表
     */
    private void insertUserRole(Long userId, List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        List<SysUserRole> list = new ArrayList<>(roleIds.size());
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        userRoleMapper.batchUserRole(list);
    }

    /**
     * 新增用户与岗位关联
     *
     * @param userId  用户ID
     * @param postIds 岗位ID列表
     */
    private void insertUserPost(Long userId, List<Long> postIds) {
        if (CollectionUtils.isEmpty(postIds)) {
            return;
        }
        List<SysUserPost> list = new ArrayList<>(postIds.size());
        for (Long postId : postIds) {
            SysUserPost up = new SysUserPost();
            up.setUserId(userId);
            up.setPostId(postId);
            list.add(up);
        }
        userPostMapper.batchUserPost(list);
    }

    /**
     * 校验用户是否存在
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    private SysUser validateUserExists(Long userId) {
        SysUser user = userMapper.selectOneById(userId);
        if (Objects.isNull(user)) {
            throw new ServiceException("用户不存在");
        }
        return user;
    }

    /**
     * 校验用户是否允许操作
     *
     * @param userId 用户ID
     */
    private void validateUserAllowed(Long userId) {
        if (SecurityUtils.isAdmin(userId)) {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }

    /**
     * 校验用户账号是否唯一
     *
     * @param userId   用户ID
     * @param userName 用户账号
     */
    private void validateUserNameUnique(Long userId, String userName) {
        SysUser user = userMapper.selectOneByUserName(userName);
        if (Objects.nonNull(user) && ObjectUtils.notEqual(user.getId(), userId)) {
            throw new ServiceException("登录账号已存在");
        }
    }

    /**
     * 校验手机号码是否唯一
     *
     * @param userId      用户ID
     * @param phonenumber 手机号码
     */
    private void validatePhoneUnique(Long userId, String phonenumber) {
        if (StringUtils.isBlank(phonenumber)) {
            return;
        }
        SysUser user = userMapper.selectOneByPhonenumber(phonenumber);
        if (Objects.nonNull(user) && ObjectUtils.notEqual(user.getId(), userId)) {
            throw new ServiceException("手机号码已存在");
        }
    }

    /**
     * 校验邮箱是否唯一
     *
     * @param userId 用户ID
     * @param email  用户邮箱
     */
    private void validateEmailUnique(Long userId, String email) {
        if (StringUtils.isBlank(email)) {
            return;
        }
        SysUser user = userMapper.selectOneByEmail(email);
        if (Objects.nonNull(user) && ObjectUtils.notEqual(user.getId(), userId)) {
            throw new ServiceException("邮箱账号已存在");
        }
    }

    /**
     * 校验角色授权查询的角色ID
     *
     * @param query 用户查询参数
     */
    private void validateRoleId(SysUserQuery query) {
        if (Objects.isNull(query.getRoleId())) {
            throw new ServiceException("角色ID不能为空");
        }
    }

    /**
     * 角色ID列表转数组（供角色数据权限校验）
     *
     * @param roleIds 角色ID列表
     * @return 角色ID数组
     */
    private Long[] toRoleIdArray(List<Long> roleIds) {
        return CollectionUtils.isEmpty(roleIds) ? null : roleIds.toArray(new Long[0]);
    }

    /**
     * 构建当前登录用户的用户数据权限过滤SQL
     *
     * @return 数据权限过滤SQL，无过滤条件时返回空字符串
     */
    private String buildDataScopeSql() {
        Authentication authentication = SecurityUtils.getAuthentication();
        if (Objects.isNull(authentication) || !(authentication.getPrincipal() instanceof LoginUser)) {
            return StringUtils.EMPTY;
        }
        com.ruoyi.common.core.domain.entity.SysUser currentUser =
                ((LoginUser) authentication.getPrincipal()).getUser();
        // 超级管理员不过滤数据
        if (Objects.isNull(currentUser) || currentUser.isAdmin()) {
            return StringUtils.EMPTY;
        }
        return DataScopeAspect.buildDataScopeSql(currentUser, "u", "d", "id", "id",
                PermissionContextHolder.getContext());
    }

}
