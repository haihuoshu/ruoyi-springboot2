package com.ruoyi.system.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 在线用户查询参数（无数据库表，不做服务端分页，仅保留原有过滤条件）
 *
 * @author haihuoshu
 */
@Schema(description = "在线用户查询参数")
@Data
public class SysUserOnlineQuery implements Serializable {

    @Schema(description = "登录IP地址")
    private String ipaddr;

    @Schema(description = "用户名称")
    private String userName;

}