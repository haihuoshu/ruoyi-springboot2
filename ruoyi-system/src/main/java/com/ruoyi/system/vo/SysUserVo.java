package com.ruoyi.system.vo;

import com.ruoyi.common.annotation.ExcelReadConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "用户Vo")
@Data
@ExcelIgnoreUnannotated
public class SysUserVo implements Serializable {

    @Schema(description = "用户ID")
    private String id;

    @Schema(description = "部门ID")
    private String deptId;

    @Schema(description = "用户账号")
    @ExcelProperty(value = "登录名称", order = 0)
    private String userName;

    @Schema(description = "用户昵称")
    @ExcelProperty(value = "用户名称", order = 1)
    private String nickName;

    @Schema(description = "部门名称")
    @ExcelProperty(value = "部门名称", order = 2)
    private String deptName;

    @Schema(description = "部门负责人")
    @ExcelProperty(value = "部门负责人", order = 3)
    private String deptLeader;

    @Schema(description = "用户邮箱")
    @ExcelProperty(value = "用户邮箱", order = 4)
    private String email;

    @Schema(description = "手机号码")
    @ExcelProperty(value = "手机号码", order = 5)
    private String phonenumber;

    @Schema(description = "用户性别（0男 1女 2未知）")
    @ExcelProperty(value = "用户性别", order = 6)
    @ExcelReadConverter("0=男,1=女,2=未知")
    private String sex;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "账号状态（0正常 1停用）")
    @ExcelProperty(value = "账号状态", order = 7)
    @ExcelReadConverter("0=正常,1=停用")
    private String status;

    @Schema(description = "最后登录IP")
    @ExcelProperty(value = "最后登录IP", order = 8)
    private String loginIp;

    @Schema(description = "最后登录时间")
    @ExcelProperty(value = "最后登录时间", order = 9)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty(value = "创建时间", order = 10)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    @Schema(description = "是否为超级管理员")
    private Boolean admin = false;

}
