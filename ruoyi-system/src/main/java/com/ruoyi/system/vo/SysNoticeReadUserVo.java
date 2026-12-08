package com.ruoyi.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "公告已读用户Vo")
@Data
public class SysNoticeReadUserVo implements Serializable {

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "登录名称")
    private String userName;

    @Schema(description = "用户名称")
    private String nickName;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "手机号码")
    private String phonenumber;

    @Schema(description = "阅读时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readTime;

}