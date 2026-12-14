package com.ruoyi.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;
import java.time.LocalDate;

@Schema(description = "字典查询参数")
@Data
public class SysDictQuery implements Serializable {

    @Schema(description = "当前页码（与pageNumber等价，优先使用；为空默认1）", example = "1")
    @Min(value = 1, message = "当前页码不能小于1")
    private Long pageNum;

    @Schema(description = "当前页码（兼容旧参数，pageNum优先；为空默认1）", example = "1")
    @Min(value = 1, message = "当前页码不能小于1")
    private Long pageNumber;

    @Schema(description = "每页条数（为空默认10）", example = "10")
    @Min(value = 1, message = "每页条数不能小于1")
    private Long pageSize;

    @Schema(description = "字典类别（数据分页时按类别编码精确过滤）")
    private String dictCategory;

    @Schema(description = "字典标签")
    private String dictLabel;

    @Schema(description = "字典键值")
    private String dictValue;

    @Schema(description = "状态（0正常 1停用）")
    private String status;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

}