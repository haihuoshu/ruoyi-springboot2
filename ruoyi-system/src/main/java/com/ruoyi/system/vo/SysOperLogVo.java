package com.ruoyi.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.ExcelReadConverter;
import com.ruoyi.common.annotation.ExcelValueFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "操作日志Vo")
@Data
@ExcelIgnoreUnannotated
public class SysOperLogVo implements Serializable {

    @Schema(description = "操作序号")
    @ExcelProperty(value = "操作序号", order = 0)
    private String id;

    @Schema(description = "操作模块")
    @ExcelProperty(value = "操作模块", order = 1)
    private String title;

    @Schema(description = "业务类型（0其它 1新增 2修改 3删除 4授权 5导出 6导入 7强退 8生成代码 9清空数据）")
    @ExcelProperty(value = "业务类型", order = 2)
    @ExcelReadConverter("0=其它,1=新增,2=修改,3=删除,4=授权,5=导出,6=导入,7=强退,8=生成代码,9=清空数据")
    private Integer businessType;

    @Schema(description = "请求方法")
    @ExcelProperty(value = "请求方法", order = 3)
    private String method;

    @Schema(description = "请求方式")
    @ExcelProperty(value = "请求方式", order = 4)
    private String requestMethod;

    @Schema(description = "操作类别（0其它 1后台用户 2手机端用户）")
    @ExcelProperty(value = "操作类别", order = 5)
    @ExcelReadConverter("0=其它,1=后台用户,2=手机端用户")
    private Integer operatorType;

    @Schema(description = "操作人员")
    @ExcelProperty(value = "操作人员", order = 6)
    private String operName;

    @Schema(description = "部门名称")
    @ExcelProperty(value = "部门名称", order = 7)
    private String deptName;

    @Schema(description = "请求地址")
    @ExcelProperty(value = "请求地址", order = 8)
    private String operUrl;

    @Schema(description = "操作地址")
    @ExcelProperty(value = "操作地址", order = 9)
    private String operIp;

    @Schema(description = "操作地点")
    @ExcelProperty(value = "操作地点", order = 10)
    private String operLocation;

    @Schema(description = "请求参数")
    @ExcelProperty(value = "请求参数", order = 11)
    private String operParam;

    @Schema(description = "返回参数")
    @ExcelProperty(value = "返回参数", order = 12)
    private String jsonResult;

    @Schema(description = "操作状态（0正常 1异常）")
    @ExcelProperty(value = "状态", order = 13)
    @ExcelReadConverter("0=正常,1=异常")
    private Integer status;

    @Schema(description = "错误消息")
    @ExcelProperty(value = "错误消息", order = 14)
    private String errorMsg;

    @Schema(description = "操作时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "操作时间", order = 15)
    @ColumnWidth(30)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operTime;

    @Schema(description = "消耗时间")
    @ExcelProperty(value = "消耗时间", order = 16)
    @ExcelValueFormat(suffix = "毫秒")
    private Long costTime;

}
