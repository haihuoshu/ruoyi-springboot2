package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 用户修改密码Dto（个人信息页使用，替代原 Map 入参）
 *
 * @author haihuoshu
 */
@Schema(description = "用户修改密码Dto")
@Data
public class SysUserPwdDto implements Serializable {

    @Schema(description = "旧密码")
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    private String newPassword;

}