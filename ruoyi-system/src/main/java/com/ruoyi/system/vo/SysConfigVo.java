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

@Schema(description = "配置Vo")
@Data
@ExcelIgnoreUnannotated
public class SysConfigVo implements Serializable {

    @Schema(description = "配置ID")
    @ExcelProperty(value = "配置ID", order = 0)
    private String id;

    @Schema(description = "配置名称")
    @ExcelProperty(value = "配置名称", order = 1)
    private String configName;

    @Schema(description = "配置键")
    @ExcelProperty(value = "配置键", order = 2)
    private String configKey;

    @Schema(description = "配置值")
    @ExcelProperty(value = "配置值", order = 3)
    private String configValue;

    @Schema(description = "系统内置（Y是 N否）")
    @ExcelProperty(value = "系统内置", order = 4)
    @ExcelReadConverter("Y=是,N=否")
    private String configType;

    @Schema(description = "备注")
    @ExcelProperty(value = "备注", order = 5)
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty(value = "创建时间", order = 6)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

}
