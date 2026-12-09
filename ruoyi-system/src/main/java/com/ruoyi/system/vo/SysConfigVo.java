package com.ruoyi.system.vo;

import com.ruoyi.common.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "配置Vo")
@Data
public class SysConfigVo implements Serializable {

    @Schema(description = "配置ID")
    @Excel(name = "配置ID")
    private String id;

    @Schema(description = "配置名称")
    @Excel(name = "配置名称")
    private String configName;

    @Schema(description = "配置键")
    @Excel(name = "配置键")
    private String configKey;

    @Schema(description = "配置值")
    @Excel(name = "配置值")
    private String configValue;

    @Schema(description = "系统内置（Y是 N否）")
    @Excel(name = "系统内置", readConverterExp = "Y=是,N=否")
    private String configType;

    @Schema(description = "备注")
    @Excel(name = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @Excel(name = "创建时间")
    private LocalDateTime createdTime;

}
