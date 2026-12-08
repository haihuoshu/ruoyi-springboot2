package com.ruoyi.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "登录日志Vo")
@Data
public class SysLogininforVo implements Serializable {

    @Schema(description = "访问序号")
    @Excel(name = "序号")
    private String id;

    @Schema(description = "用户账号")
    @Excel(name = "用户账号")
    private String userName;

    @Schema(description = "登录状态（0成功 1失败）")
    @Excel(name = "登录状态", readConverterExp = "0=成功,1=失败")
    private String status;

    @Schema(description = "登录地址")
    @Excel(name = "登录地址")
    private String ipaddr;

    @Schema(description = "登录地点")
    @Excel(name = "登录地点")
    private String loginLocation;

    @Schema(description = "浏览器类型")
    @Excel(name = "浏览器")
    private String browser;

    @Schema(description = "操作系统")
    @Excel(name = "操作系统")
    private String os;

    @Schema(description = "提示消息")
    @Excel(name = "提示消息")
    private String msg;

    @Schema(description = "访问时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "访问时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;

}