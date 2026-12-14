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

@Schema(description = "角色Vo")
@Data
@ExcelIgnoreUnannotated
public class SysRoleVo implements Serializable {

    @Schema(description = "角色ID")
    private String id;

    @Schema(description = "角色名称")
    @ExcelProperty(value = "角色名称", order = 0)
    private String roleName;

    @Schema(description = "权限字符")
    @ExcelProperty(value = "角色权限", order = 1)
    private String roleKey;

    @Schema(description = "显示顺序")
    @ExcelProperty(value = "角色排序", order = 2)
    private Integer roleSort;

    @Schema(description = "数据范围（1全部数据权限 2自定数据权限 3本部门数据权限 4本部门及以下数据权限 5仅本人数据权限）")
    @ExcelProperty(value = "数据范围", order = 3)
    @ExcelReadConverter("1=所有数据权限,2=自定义数据权限,3=本部门数据权限,4=本部门及以下数据权限,5=仅本人数据权限")
    private String dataScope;

    @Schema(description = "菜单树选择项是否关联显示")
    private Boolean menuCheckStrictly;

    @Schema(description = "部门树选择项是否关联显示")
    private Boolean deptCheckStrictly;

    @Schema(description = "角色状态（0正常 1停用）")
    @ExcelProperty(value = "角色状态", order = 4)
    @ExcelReadConverter("0=正常,1=停用")
    private String status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty(value = "创建时间", order = 5)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    @Schema(description = "用户是否存在此角色标识")
    private Boolean flag = false;

}
