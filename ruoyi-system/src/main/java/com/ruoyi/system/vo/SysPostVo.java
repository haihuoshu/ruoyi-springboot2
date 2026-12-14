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

@Schema(description = "岗位Vo")
@Data
@ExcelIgnoreUnannotated
public class SysPostVo implements Serializable {

    @Schema(description = "岗位ID")
    private String id;

    @Schema(description = "岗位编码")
    @ExcelProperty(value = "岗位编码", order = 0)
    private String postCode;

    @Schema(description = "岗位名称")
    @ExcelProperty(value = "岗位名称", order = 1)
    private String postName;

    @Schema(description = "显示顺序")
    @ExcelProperty(value = "岗位排序", order = 2)
    private Integer postSort;

    @Schema(description = "状态（0正常 1停用）")
    @ExcelProperty(value = "状态", order = 3)
    @ExcelReadConverter("0=正常,1=停用")
    private String status;

    @Schema(description = "备注")
    @ExcelProperty(value = "备注", order = 4)
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty(value = "创建时间", order = 5)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

}
