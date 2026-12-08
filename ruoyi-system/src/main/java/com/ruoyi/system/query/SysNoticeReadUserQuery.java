package com.ruoyi.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Schema(description = "公告已读用户查询参数")
@Data
public class SysNoticeReadUserQuery implements Serializable {

    @Schema(description = "当前页码（为空默认1）", example = "1")
    @Min(value = 1, message = "当前页码不能小于1")
    private Long pageNumber;

    @Schema(description = "每页条数（为空默认10）", example = "10")
    @Min(value = 1, message = "每页条数不能小于1")
    private Long pageSize;

    @Schema(description = "公告ID")
    @NotNull(message = "公告ID不能为空")
    private Long noticeId;

    @Schema(description = "搜索值（登录名称/用户名称模糊匹配）")
    private String searchValue;

}