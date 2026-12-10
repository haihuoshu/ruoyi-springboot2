package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

@Schema(description = "字典创建Dto")
@Data
public class SysDictCreateDto implements Serializable {

    @Schema(description = "父字典ID（0为字典类别节点，否则为字典数据节点）")
    @NotNull(message = "父字典ID不能为空")
    private Long parentId;

    @Schema(description = "字典名称（类别节点必填）")
    @Size(max = 100, message = "字典名称不能超过100个字符")
    private String dictName;

    @Schema(description = "字典类别（类别节点必填，小写字母开头，可含数字与下划线）")
    @Size(max = 100, message = "字典类别不能超过100个字符")
    private String dictCategory;

    @Schema(description = "字典标签（数据节点必填）")
    @Size(max = 100, message = "字典标签不能超过100个字符")
    private String dictLabel;

    @Schema(description = "字典键值（数据节点必填）")
    @Size(max = 100, message = "字典键值不能超过100个字符")
    private String dictValue;

    @Schema(description = "字典排序")
    private Long dictSort;

    @Schema(description = "样式属性（其他样式扩展）")
    @Size(max = 100, message = "样式属性不能超过100个字符")
    private String cssClass;

    @Schema(description = "表格回显样式")
    @Size(max = 100, message = "表格回显样式不能超过100个字符")
    private String listClass;

    @Schema(description = "是否默认（Y是 N否）")
    private String isDefault;

    @Schema(description = "状态（0正常 1停用）")
    private String status;

    @Schema(description = "备注")
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;

}