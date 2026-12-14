package com.ruoyi.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.ExcelReadConverter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "登录日志Vo")
@Data
@ExcelIgnoreUnannotated
public class SysLogininforVo implements Serializable {

    @Schema(description = "访问序号")
    @ExcelProperty(value = "序号", order = 0)
    private String id;

    @Schema(description = "用户账号")
    @ExcelProperty(value = "用户账号", order = 1)
    private String userName;

    @Schema(description = "登录状态（0成功 1失败）")
    @ExcelProperty(value = "登录状态", order = 2)
    @ExcelReadConverter("0=成功,1=失败")
    private String status;

    @Schema(description = "登录地址")
    @ExcelProperty(value = "登录地址", order = 3)
    private String ipaddr;

    @Schema(description = "登录地点")
    @ExcelProperty(value = "登录地点", order = 4)
    private String loginLocation;

    @Schema(description = "浏览器类型")
    @ExcelProperty(value = "浏览器", order = 5)
    private String browser;

    @Schema(description = "操作系统")
    @ExcelProperty(value = "操作系统", order = 6)
    private String os;

    @Schema(description = "提示消息")
    @ExcelProperty(value = "提示消息", order = 7)
    private String msg;

    @Schema(description = "访问时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "访问时间", order = 8)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;

}
