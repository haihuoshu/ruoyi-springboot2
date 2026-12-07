package com.ruoyi.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "公告更新Dto")
@Data
public class SysNoticeUpdateDto extends SysNoticeCreateDto {

    @Schema(description = "公告ID")
    @NotNull(message = "公告ID不能为空")
    private Long id;

}
