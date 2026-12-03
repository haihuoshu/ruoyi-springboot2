package com.ruoyi.system.dto;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 用户导入Dto（Excel 导入与导入模板模型）
 *
 * @author haihuoshu
 */
@Schema(description = "用户导入Dto")
@Data
public class SysUserImportDto implements Serializable {

    @Schema(description = "部门ID")
    @Excel(name = "部门编号", cellType = ColumnType.NUMERIC, prompt = "部门编号")
    private Long deptId;

    @Schema(description = "用户账号")
    @Excel(name = "登录名称")
    @NotBlank(message = "用户账号不能为空")
    @Size(max = 30, message = "用户账号长度不能超过30个字符")
    private String userName;

    @Schema(description = "用户昵称")
    @Excel(name = "用户名称")
    @NotBlank(message = "用户昵称不能为空")
    @Size(max = 30, message = "用户昵称长度不能超过30个字符")
    private String nickName;

    @Schema(description = "用户邮箱")
    @Excel(name = "用户邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过50个字符")
    private String email;

    @Schema(description = "手机号码")
    @Excel(name = "手机号码", cellType = ColumnType.TEXT)
    @Size(max = 11, message = "手机号码长度不能超过11个字符")
    private String phonenumber;

    @Schema(description = "用户性别（0男 1女 2未知）")
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    @Schema(description = "账号状态（0正常 1停用）")
    @Excel(name = "账号状态", readConverterExp = "0=正常,1=停用")
    private String status;

}