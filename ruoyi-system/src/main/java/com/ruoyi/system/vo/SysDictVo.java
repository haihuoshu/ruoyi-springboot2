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

@Schema(description = "字典Vo")
@Data
@ExcelIgnoreUnannotated
public class SysDictVo implements Serializable {

    @Schema(description = "字典ID")
    private String id;

    @Schema(description = "父字典ID（0为字典类别节点）")
    private String parentId;

    @Schema(description = "字典名称")
    @ExcelProperty(value = "字典名称", order = 0)
    private String dictName;

    @Schema(description = "字典类别")
    @ExcelProperty(value = "字典类别", order = 1)
    private String dictCategory;

    @Schema(description = "状态（0正常 1停用）")
    @ExcelProperty(value = "状态", order = 2)
    @ExcelReadConverter("0=正常,1=停用")
    private String status;

    @Schema(description = "备注")
    @ExcelProperty(value = "备注", order = 3)
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty(value = "创建时间", order = 4)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    @Schema(description = "字典标签")
    private String dictLabel;

    @Schema(description = "字典键值")
    private String dictValue;

    @Schema(description = "字典排序")
    private Long dictSort;

    @Schema(description = "样式属性（其他样式扩展）")
    private String cssClass;

    @Schema(description = "表格回显样式")
    private String listClass;

    @Schema(description = "是否默认（Y是 N否）")
    private String isDefault;

}
