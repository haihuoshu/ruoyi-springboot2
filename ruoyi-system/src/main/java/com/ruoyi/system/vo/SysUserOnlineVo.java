package com.ruoyi.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 当前在线会话Vo（数据来源为 Redis 登录令牌，无对应数据库表）
 *
 * @author haihuoshu
 */
@Schema(description = "在线用户Vo")
@Data
public class SysUserOnlineVo implements Serializable {

    @Schema(description = "会话编号")
    private String tokenId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "用户名称")
    private String userName;

    @Schema(description = "登录IP地址")
    private String ipaddr;

    @Schema(description = "登录地址")
    private String loginLocation;

    @Schema(description = "浏览器类型")
    private String browser;

    @Schema(description = "操作系统")
    private String os;

    @Schema(description = "登录时间（毫秒时间戳）")
    private Long loginTime;

}