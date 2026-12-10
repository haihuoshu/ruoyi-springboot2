package com.ruoyi.system.vo;

import com.ruoyi.common.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "字典Vo")
@Data
public class SysDictVo implements Serializable {

    @Schema(description = "字典ID")
    private String id;

    @Schema(description = "父字典ID（0为字典类别节点）")
    private String parentId;

    @Schema(description = "字典名称")
    @Excel(name = "字典名称")
    private String dictName;

    @Schema(description = "字典类别")
    @Excel(name = "字典类别")
    private String dictCategory;

    @Schema(description = "状态（0正常 1停用）")
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    @Schema(description = "备注")
    @Excel(name = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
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