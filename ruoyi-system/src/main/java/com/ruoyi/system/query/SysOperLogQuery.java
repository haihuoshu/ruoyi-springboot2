package com.ruoyi.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "操作日志查询参数")
@Data
public class SysOperLogQuery implements Serializable {

    @Schema(description = "当前页码（为空默认1）", example = "1")
    @Min(value = 1, message = "当前页码不能小于1")
    private Long pageNumber;

    @Schema(description = "每页条数（为空默认10）", example = "10")
    @Min(value = 1, message = "每页条数不能小于1")
    private Long pageSize;

    @Schema(description = "操作地址")
    private String operIp;

    @Schema(description = "操作模块")
    private String title;

    @Schema(description = "业务类型（0其它 1新增 2修改 3删除 4授权 5导出 6导入 7强退 8生成代码 9清空数据）")
    private Integer businessType;

    @Schema(description = "业务类型集合（多选）")
    private List<Integer> businessTypes;

    @Schema(description = "操作状态（0正常 1异常）")
    private Integer status;

    @Schema(description = "操作人员")
    private String operName;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

}
