package com.ruoyi.common.annotation;

import java.lang.annotation.*;

/**
 * Excel 单元格文本格式注解
 * <p>
 * 用于为导出值追加后缀（如 毫秒）、为空值提供默认文本；导入时会去除匹配的后缀。
 *
 * @author ruoyi
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExcelValueFormat {

    /**
     * 后缀（如 毫秒）
     */
    String suffix() default "";

    /**
     * 空值默认文本
     */
    String defaultValue() default "";

}
