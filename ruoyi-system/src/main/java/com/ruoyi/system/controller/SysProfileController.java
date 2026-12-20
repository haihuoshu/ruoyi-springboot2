package com.ruoyi.system.controller;

import com.github.haihuoshu.framework.security.SysPasswordService;
import com.github.haihuoshu.framework.security.TokenService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.file.MimeTypeUtils;
import com.ruoyi.system.dto.SysUserProfileDto;
import com.ruoyi.system.dto.SysUserPwdDto;
import com.ruoyi.system.service.SysUserService;
import com.ruoyi.system.vo.SysUserAvatarVo;
import com.ruoyi.system.vo.SysUserProfileVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 个人信息 控制层
 * <p>
 * 仅校验登录态，不做权限点校验（与原实现一致）。
 *
 * @author haihuoshu
 */
@Tag(name = "个人信息")
@Validated
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController extends BaseController {

    @Resource
    private SysUserService userService;
    @Resource
    private TokenService tokenService;
    @Resource
    private SysPasswordService passwordService;

    @Operation(summary = "查询个人信息")
    @PostMapping("/get")
    public R<SysUserProfileVo> get() {
        return R.ok(userService.getUserProfile(getUserId()));
    }

    @Operation(summary = "修改个人信息")
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PostMapping("/update")
    public R<Void> update(@RequestBody @Valid SysUserProfileDto dto) {
        LoginUser loginUser = getLoginUser();
        if (userService.updateUserProfile(loginUser.getUserId(), dto)) {
            // 更新缓存用户信息
            SysUser currentUser = loginUser.getUser();
            currentUser.setNickName(dto.getNickName());
            currentUser.setEmail(dto.getEmail());
            currentUser.setPhonenumber(dto.getPhonenumber());
            currentUser.setSex(dto.getSex());
            tokenService.setLoginUser(loginUser);
            return R.ok();
        }
        return R.fail("修改个人信息异常，请联系管理员");
    }

    @Operation(summary = "修改个人密码")
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PostMapping("/updatePwd")
    public R<Void> updatePwd(@RequestBody @Valid SysUserPwdDto dto) {
        LoginUser loginUser = getLoginUser();
        Long userId = loginUser.getUserId();
        SysUser user = userService.getUserById(userId);
        if (!passwordService.matches(user, dto.getOldPassword())) {
            return R.fail("修改密码失败，旧密码错误");
        }
        if (passwordService.matches(user, dto.getNewPassword())) {
            return R.fail("新密码不能与旧密码相同");
        }

        String newPassword = SecurityUtils.encryptPassword(dto.getNewPassword());
        if (userService.resetUserPwd(userId, newPassword)) {
            // 更新缓存用户密码&密码最后更新时间
            loginUser.getUser().setPwdUpdateDate(DateUtils.getNowDate());
            loginUser.getUser().setPassword(newPassword);
            tokenService.setLoginUser(loginUser);
            return R.ok();
        }
        return R.fail("修改密码异常，请联系管理员");
    }

    @Operation(summary = "上传个人头像")
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public R<SysUserAvatarVo> avatar(@RequestParam("avatarfile") MultipartFile file) throws Exception {
        if (!file.isEmpty()) {
            LoginUser loginUser = getLoginUser();
            String avatar = FileUploadUtils.upload(RuoYiConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION, true);
            if (userService.updateUserAvatar(loginUser.getUserId(), avatar)) {
                String oldAvatar = loginUser.getUser().getAvatar();
                if (StringUtils.isNotEmpty(oldAvatar)) {
                    FileUtils.deleteFile(RuoYiConfig.getProfile() + FileUtils.stripPrefix(oldAvatar));
                }
                // 更新缓存用户头像
                loginUser.getUser().setAvatar(avatar);
                tokenService.setLoginUser(loginUser);

                SysUserAvatarVo vo = new SysUserAvatarVo();
                vo.setImgUrl(avatar);
                return R.ok(vo);
            }
        }
        return R.fail(null, "上传图片异常，请联系管理员");
    }

}
