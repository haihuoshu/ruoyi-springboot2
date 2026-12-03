package com.ruoyi.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;
import java.time.LocalDate;

@Schema(description = "用户查询参数")
@Data
public class SysUserQuery implements Serializable {

    @Schema(description = "当前页码（为空默认1）", example = "1")
    @Min(value = 1, message = "当前页码不能小于1")
    private Long pageNumber;

    @Schema(description = "每页条数（为空默认10）", example = "10")
    @Min(value = 1, message = "每页条数不能小于1")
    private Long pageSize;

    @Schema(description = "用户账号")
    private String userName;

    @Schema(description = "手机号码")
    private String phonenumber;

    @Schema(description = "账号状态（0正常 1停用）")
    private String status;

    @Schema(description = "部门ID（含子部门）")
    private Long deptId;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "角色ID（查询已分配/未分配用户时使用）")
    private Long roleId;

}