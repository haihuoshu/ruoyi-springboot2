package com.ruoyi.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;
import java.time.LocalDate;

@Schema(description = "角色查询参数")
@Data
public class SysRoleQuery implements Serializable {

    @Schema(description = "当前页码（为空默认1）", example = "1")
    @Min(value = 1, message = "当前页码不能小于1")
    private Long pageNumber;

    @Schema(description = "每页条数（为空默认10）", example = "10")
    @Min(value = 1, message = "每页条数不能小于1")
    private Long pageSize;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "权限字符")
    private String roleKey;

    @Schema(description = "角色状态（0正常 1停用）")
    private String status;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

}