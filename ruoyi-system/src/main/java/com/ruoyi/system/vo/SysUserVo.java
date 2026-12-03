package com.ruoyi.system.vo;

import com.ruoyi.common.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "用户Vo")
@Data
public class SysUserVo implements Serializable {

    @Schema(description = "用户ID")
    private String id;

    @Schema(description = "部门ID")
    private String deptId;

    @Schema(description = "用户账号")
    @Excel(name = "登录名称")
    private String userName;

    @Schema(description = "用户昵称")
    @Excel(name = "用户名称")
    private String nickName;

    @Schema(description = "部门名称")
    @Excel(name = "部门名称")
    private String deptName;

    @Schema(description = "部门负责人")
    @Excel(name = "部门负责人")
    private String deptLeader;

    @Schema(description = "用户邮箱")
    @Excel(name = "用户邮箱")
    private String email;

    @Schema(description = "手机号码")
    @Excel(name = "手机号码")
    private String phonenumber;

    @Schema(description = "用户性别（0男 1女 2未知）")
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "账号状态（0正常 1停用）")
    @Excel(name = "账号状态", readConverterExp = "0=正常,1=停用")
    private String status;

    @Schema(description = "最后登录IP")
    @Excel(name = "最后登录IP")
    private String loginIp;

    @Schema(description = "最后登录时间")
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    @Schema(description = "是否为超级管理员")
    private Boolean admin = false;

}