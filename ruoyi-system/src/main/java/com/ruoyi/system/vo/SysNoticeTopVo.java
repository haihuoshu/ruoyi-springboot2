package com.ruoyi.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Schema(description = "首页顶部公告Vo")
@Data
public class SysNoticeTopVo implements Serializable {

    @Schema(description = "公告列表（带当前用户已读标记）")
    private List<SysNoticeVo> list;

    @Schema(description = "未读数量（本次返回列表中的未读条数）")
    private Long unreadCount;

}