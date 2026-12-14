package com.ruoyi.common.annotation;

import java.lang.annotation.*;

/**
 * Excel 导入导出值转换注解
 * <p>
 * 导出时将字段值按表达式转换为可读文本，导入时按表达式反向还原。
 * 例：0=男,1=女,2=未知
 *
 * @author ruoyi
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExcelReadConverter {

    /**
     * 转换表达式，格式为 值=显示文本，多项以英文逗号分隔
     */
    String value();

    /**
     * 多值分隔符
     */
    String separator() default ",";

}
